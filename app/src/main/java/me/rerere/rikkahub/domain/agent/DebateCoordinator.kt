package me.rerere.rikkahub.domain.agent

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import me.rerere.ai.core.MessageRole
import me.rerere.ai.ui.UIMessage
import me.rerere.ai.ui.UIMessagePart
import me.rerere.ai.ui.toText
import me.rerere.rikkahub.data.ai.GenerationChunk
import me.rerere.rikkahub.data.ai.GenerationHandler
import me.rerere.rikkahub.data.ai.prompts.AgentPrompts
import me.rerere.rikkahub.data.ai.tools.SearchTools
import me.rerere.rikkahub.data.ai.transformers.Base64ImageToLocalFileTransformer
import me.rerere.rikkahub.data.ai.transformers.DocumentAsPromptTransformer
import me.rerere.rikkahub.data.ai.transformers.OcrTransformer
import me.rerere.rikkahub.data.ai.transformers.PlaceholderTransformer
import me.rerere.rikkahub.data.ai.transformers.RegexOutputTransformer
import me.rerere.rikkahub.data.ai.transformers.ThinkTagTransformer
import me.rerere.rikkahub.data.datastore.SettingsStore
import me.rerere.rikkahub.data.datastore.getCurrentAssistant
import me.rerere.rikkahub.data.datastore.getCurrentChatModel
import me.rerere.rikkahub.data.db.dao.AgentSessionDAO
import me.rerere.rikkahub.data.db.entity.AgentSessionEntity
import me.rerere.rikkahub.data.db.entity.AgentStepEntity
import me.rerere.rikkahub.data.model.toMessageNode
import me.rerere.rikkahub.service.ChatService
import me.rerere.search.SearchServiceOptions
import java.util.UUID
import kotlin.uuid.Uuid

class DebateCoordinator(
    private val generationHandler: GenerationHandler,
    private val settingsStore: SettingsStore,
    private val agentSessionDao: AgentSessionDAO,
    private val appScope: CoroutineScope,
    private val chatService: ChatService
) {
    private val _currentSessionState = MutableStateFlow<AgentState>(AgentState.Idle)
    val currentSessionState = _currentSessionState.asStateFlow()

    private var currentJob: Job? = null

    private val inputTransformers = listOf(
        PlaceholderTransformer,
        DocumentAsPromptTransformer,
        OcrTransformer,
    )

    private val outputTransformers = listOf(
        ThinkTagTransformer,
        Base64ImageToLocalFileTransformer,
        RegexOutputTransformer,
    )

    fun startDebate(chatId: String, topic: String) {
        currentJob?.cancel()
        currentJob = appScope.launch(Dispatchers.IO) {
            val sessionId = UUID.randomUUID().toString()
            try {
                val session = AgentSessionEntity(
                    sessionId = sessionId,
                    chatId = chatId,
                    topic = topic,
                    status = "RUNNING",
                    createdAt = System.currentTimeMillis(),
                    configJson = "{}"
                )
                agentSessionDao.insertSession(session)
                _currentSessionState.value = AgentState.Researching(1, "Starting research...")

                val settings = settingsStore.settingsFlow.first()
                val model = settings.getCurrentChatModel() ?: throw IllegalStateException("No model selected")
                val assistant = settings.getCurrentAssistant()

                // 1. Research Phase
                val searchTool = SearchTools.getSearchTool(
                    settings.searchServices.getOrElse(settings.searchServiceSelected) { SearchServiceOptions.DEFAULT }
                )

                val researchMessages = listOf(
                    UIMessage.system(AgentPrompts.RESEARCHER_SYSTEM_PROMPT),
                    UIMessage.user("Topic: $topic")
                )

                var finalResearchMessages: List<UIMessage> = emptyList()

                generationHandler.generateText(
                    settings = settings,
                    model = model,
                    messages = researchMessages,
                    assistant = assistant,
                    tools = listOf(searchTool),
                    maxSteps = 10,
                    inputTransformers = inputTransformers,
                    outputTransformers = outputTransformers
                ).collect { chunk ->
                    if (chunk is GenerationChunk.Messages) {
                        finalResearchMessages = chunk.messages
                        val lastMsg = chunk.messages.lastOrNull()
                        if (lastMsg != null) {
                            val log = if (lastMsg.role == MessageRole.TOOL) "Searching..." else lastMsg.toText().takeLast(100)
                            _currentSessionState.value = AgentState.Researching(1, log)
                        }
                    }
                }

                val researchReport = finalResearchMessages.lastOrNull { it.role == MessageRole.ASSISTANT }?.toText()
                    ?: throw IllegalStateException("Research failed to produce output")

                agentSessionDao.insertStep(
                    AgentStepEntity(
                        stepId = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        stepType = "RESEARCH",
                        content = researchReport,
                        toolCalls = "[]",
                        sequenceIndex = 0
                    )
                )

                // 2. Proponent Phase
                _currentSessionState.value = AgentState.Debating(1, "Proponent", "Thinking...")
                val proPrompt = AgentPrompts.proponentPrompt(topic, researchReport)
                val proMessages = listOf(UIMessage.user(proPrompt))
                var proArg = ""

                generationHandler.generateText(
                    settings = settings,
                    model = model,
                    messages = proMessages,
                    assistant = assistant,
                    inputTransformers = inputTransformers,
                    outputTransformers = outputTransformers
                ).collect { chunk ->
                     if (chunk is GenerationChunk.Messages) {
                        val msg = chunk.messages.lastOrNull()?.toText() ?: ""
                        proArg = msg
                        _currentSessionState.value = AgentState.Debating(1, "Proponent", msg)
                     }
                }

                agentSessionDao.insertStep(
                    AgentStepEntity(
                        stepId = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        stepType = "DEBATE_PRO",
                        content = proArg,
                        toolCalls = "[]",
                        sequenceIndex = 1
                    )
                )

                // 3. Opponent Phase
                _currentSessionState.value = AgentState.Debating(1, "Opponent", "Thinking...")
                val conPrompt = AgentPrompts.opponentPrompt(topic, researchReport, proArg)
                val conMessages = listOf(UIMessage.user(conPrompt))
                var conArg = ""

                generationHandler.generateText(
                    settings = settings,
                    model = model,
                    messages = conMessages,
                    assistant = assistant,
                    inputTransformers = inputTransformers,
                    outputTransformers = outputTransformers
                ).collect { chunk ->
                    if (chunk is GenerationChunk.Messages) {
                        val msg = chunk.messages.lastOrNull()?.toText() ?: ""
                        conArg = msg
                        _currentSessionState.value = AgentState.Debating(1, "Opponent", msg)
                    }
                }

                agentSessionDao.insertStep(
                    AgentStepEntity(
                        stepId = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        stepType = "DEBATE_CON",
                        content = conArg,
                        toolCalls = "[]",
                        sequenceIndex = 2
                    )
                )

                // 4. Judge Phase
                _currentSessionState.value = AgentState.Judging("Synthesizing...")
                val history = "Proponent: $proArg\n\nOpponent: $conArg"
                val judgePrompt = AgentPrompts.judgePrompt(topic, history)
                val judgeMessages = listOf(UIMessage.user(judgePrompt))
                var finalAnswer = ""

                generationHandler.generateText(
                    settings = settings,
                    model = model,
                    messages = judgeMessages,
                    assistant = assistant,
                    inputTransformers = inputTransformers,
                    outputTransformers = outputTransformers
                ).collect { chunk ->
                    if (chunk is GenerationChunk.Messages) {
                        val msg = chunk.messages.lastOrNull()?.toText() ?: ""
                        finalAnswer = msg
                        _currentSessionState.value = AgentState.Judging(msg)
                    }
                }

                agentSessionDao.insertStep(
                    AgentStepEntity(
                        stepId = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        stepType = "JUDGE",
                        content = finalAnswer,
                        toolCalls = "[]",
                        sequenceIndex = 3
                    )
                )

                // Finish
                val completedSession = session.copy(status = "COMPLETED")
                agentSessionDao.insertSession(completedSession)
                _currentSessionState.value = AgentState.Completed(finalAnswer)

                // Save to ChatService
                val chatUuid = Uuid.parse(chatId)
                val currentConversation = chatService.getConversationFlow(chatUuid).value
                val newMessage = UIMessage(
                    role = MessageRole.ASSISTANT,
                    parts = listOf(UIMessagePart.Text(finalAnswer)),
                    isAgentThought = false
                )
                val updatedConversation = currentConversation.copy(
                    messageNodes = currentConversation.messageNodes + newMessage.toMessageNode()
                )
                chatService.saveConversation(chatUuid, updatedConversation)

            } catch (e: Exception) {
                e.printStackTrace()
                _currentSessionState.value = AgentState.Failed(e.message ?: "Unknown error")
                val failedSession = agentSessionDao.getSession(sessionId).first()?.copy(status = "FAILED")
                if (failedSession != null) {
                    agentSessionDao.insertSession(failedSession)
                }
            }
        }
    }

    fun stop() {
        currentJob?.cancel()
        _currentSessionState.value = AgentState.Idle
    }
}

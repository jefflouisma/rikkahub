package me.rerere.rikkahub.data.ai.prompts

object AgentPrompts {
    const val RESEARCHER_SYSTEM_PROMPT = """
You are an autonomous research agent. Your goal is to gather comprehensive information on the user's topic.
You have access to a web search tool.
Analyze the current information. If it is insufficient, call the tool.
If you have gathered enough information to form a comprehensive view, generate a detailed research report.
DO NOT hallucinate. Use only the data returned by tools.
    """

    fun proponentPrompt(topic: String, researchReport: String): String {
        return """
Topic: $topic
Research Report:
$researchReport

You are the Proponent. Construct a strong, fact-based argument SUPPORTING the topic/premise.
Cite specific evidence from the research report.
        """
    }

    fun opponentPrompt(topic: String, researchReport: String, proponentArg: String): String {
        return """
Topic: $topic
Research Report:
$researchReport

Proponent's Argument:
$proponentArg

You are the Opponent. Critique the Proponent's argument. Find flaws, logical leaps, or missing context.
Construct a counter-argument based on the research report.
        """
    }

    fun judgePrompt(topic: String, history: String): String {
        return """
You are an impartial Judge.
Topic: $topic
Debate History:
$history

Synthesize the debate into a final, balanced answer.
Identify consensus and contention points.
Provide a decisive conclusion.
        """
    }
}

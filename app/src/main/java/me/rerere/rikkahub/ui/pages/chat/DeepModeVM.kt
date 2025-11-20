package me.rerere.rikkahub.ui.pages.chat

import androidx.lifecycle.ViewModel
import me.rerere.rikkahub.domain.agent.DebateCoordinator

class DeepModeVM(
    private val debateCoordinator: DebateCoordinator
) : ViewModel() {
    val state = debateCoordinator.currentSessionState

    fun startDeepMode(chatId: String, topic: String) {
        debateCoordinator.startDebate(chatId, topic)
    }

    fun stop() {
        debateCoordinator.stop()
    }
}

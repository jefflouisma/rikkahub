package me.rerere.rikkahub.domain.agent

sealed interface AgentState {
    data object Idle : AgentState
    data class Researching(val iteration: Int, val log: String) : AgentState
    data class Debating(val round: Int, val role: String, val log: String) : AgentState
    data class Judging(val log: String) : AgentState
    data class Completed(val answer: String) : AgentState
    data class Failed(val error: String) : AgentState
}

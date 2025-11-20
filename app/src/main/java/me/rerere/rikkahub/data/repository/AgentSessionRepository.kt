package me.rerere.rikkahub.data.repository

import kotlinx.coroutines.flow.Flow
import me.rerere.rikkahub.data.db.dao.AgentSessionDAO
import me.rerere.rikkahub.data.db.entity.AgentSessionEntity
import me.rerere.rikkahub.data.db.entity.AgentStepEntity

class AgentSessionRepository(
    private val agentSessionDao: AgentSessionDAO
) {
    fun getSession(sessionId: String): Flow<AgentSessionEntity?> = agentSessionDao.getSession(sessionId)

    fun getSteps(sessionId: String): Flow<List<AgentStepEntity>> = agentSessionDao.getSteps(sessionId)
}

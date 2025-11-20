package me.rerere.rikkahub.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import me.rerere.rikkahub.data.db.entity.AgentSessionEntity
import me.rerere.rikkahub.data.db.entity.AgentStepEntity

@Dao
interface AgentSessionDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AgentSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStep(step: AgentStepEntity)

    @Query("SELECT * FROM agent_sessions WHERE session_id = :sessionId")
    fun getSession(sessionId: String): Flow<AgentSessionEntity?>

    @Query("SELECT * FROM agent_steps WHERE session_id = :sessionId ORDER BY sequence_index ASC")
    fun getSteps(sessionId: String): Flow<List<AgentStepEntity>>

    @Query("DELETE FROM agent_sessions WHERE session_id = :sessionId")
    suspend fun deleteSession(sessionId: String)
}

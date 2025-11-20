package me.rerere.rikkahub.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "agent_steps",
    foreignKeys = [
        ForeignKey(
            entity = AgentSessionEntity::class,
            parentColumns = ["session_id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["session_id"])]
)
data class AgentStepEntity(
    @PrimaryKey
    @ColumnInfo(name = "step_id")
    val stepId: String,

    @ColumnInfo(name = "session_id")
    val sessionId: String,

    @ColumnInfo(name = "step_type")
    val stepType: String, // "RESEARCH", "DEBATE_PRO", "DEBATE_CON", "JUDGE"

    @ColumnInfo(name = "content")
    val content: String,

    @ColumnInfo(name = "tool_calls")
    val toolCalls: String, // JSON array

    @ColumnInfo(name = "sequence_index")
    val sequenceIndex: Int
)

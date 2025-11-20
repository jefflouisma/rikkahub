package me.rerere.rikkahub.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agent_sessions")
data class AgentSessionEntity(
    @PrimaryKey
    @ColumnInfo(name = "session_id")
    val sessionId: String,

    @ColumnInfo(name = "chat_id")
    val chatId: String,

    @ColumnInfo(name = "topic")
    val topic: String,

    @ColumnInfo(name = "status")
    val status: String, // "RUNNING", "COMPLETED", "FAILED"

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "config_json")
    val configJson: String
)

package me.rerere.rikkahub.ui.components.ai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.rerere.rikkahub.domain.agent.AgentState

@Composable
fun ReasoningTrace(
    state: AgentState,
    onStop: () -> Unit
) {
    AnimatedVisibility(visible = state !is AgentState.Idle && state !is AgentState.Completed) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (state) {
                            is AgentState.Researching -> "Deep Researching (Step ${state.iteration})"
                            is AgentState.Debating -> "Debating (Round ${state.round}: ${state.role})"
                            is AgentState.Judging -> "Synthesizing Answer"
                            is AgentState.Failed -> "Failed: ${state.error}"
                            else -> ""
                        },
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onStop) {
                        Icon(Icons.Rounded.Stop, contentDescription = "Stop")
                    }
                }

                if (state !is AgentState.Failed) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                Spacer(modifier = Modifier.padding(4.dp))

                val logText = when (state) {
                    is AgentState.Researching -> state.log
                    is AgentState.Debating -> state.log
                    is AgentState.Judging -> state.log
                    else -> ""
                }
                Text(
                    text = logText,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3
                )
            }
        }
    }
}

package me.rerere.rikkahub.data.ai.prompts

import org.junit.Assert.assertTrue
import org.junit.Test

class AgentPromptsTest {
    @Test
    fun testProponentPrompt() {
        val prompt = AgentPrompts.proponentPrompt("Is AI sentient?", "AI is code.")
        assertTrue(prompt.contains("Is AI sentient?"))
        assertTrue(prompt.contains("AI is code."))
        assertTrue(prompt.contains("Proponent"))
        assertTrue(prompt.contains("SUPPORTING"))
    }

    @Test
    fun testOpponentPrompt() {
        val prompt = AgentPrompts.opponentPrompt("Is AI sentient?", "AI is code.", "It thinks therefore it is.")
        assertTrue(prompt.contains("Is AI sentient?"))
        assertTrue(prompt.contains("AI is code."))
        assertTrue(prompt.contains("It thinks therefore it is."))
        assertTrue(prompt.contains("Opponent"))
        assertTrue(prompt.contains("Critique"))
    }

    @Test
    fun testJudgePrompt() {
        val prompt = AgentPrompts.judgePrompt("Is AI sentient?", "Pro: Yes\nCon: No")
        assertTrue(prompt.contains("Is AI sentient?"))
        assertTrue(prompt.contains("Pro: Yes"))
        assertTrue(prompt.contains("Judge"))
        assertTrue(prompt.contains("Synthesize"))
    }
}

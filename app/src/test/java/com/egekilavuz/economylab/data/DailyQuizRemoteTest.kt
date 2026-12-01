package com.egekilavuz.economylab.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyQuizRemoteTest {

    private fun question(id: String) = JsonDailyQuestion(
        id = id,
        q = "Soru $id",
        choices = listOf("A", "B"),
        correctIndex = 0,
        explain = "Açıklama"
    )

    @Test
    fun parsePayload_readsVersionAndMonths() {
        val json = """
            {
              "_version": 17,
              "months": {
                "2026-12": [
                  {"id":"a","q":"Soru?","choices":["A","B"],"correctIndex":0,"explain":"Çünkü"}
                ]
              }
            }
        """.trimIndent()

        val payload = parseDailyQuizPayload(json)
        assertEquals(17, payload?.version)
        assertEquals(1, payload?.months?.get("2026-12")?.size)
        assertEquals("a", payload?.months?.get("2026-12")?.first()?.id)
    }

    @Test
    fun parsePayload_invalidOrEmptyReturnsNull() {
        assertNull(parseDailyQuizPayload("bozuk-json"))
        assertNull(parseDailyQuizPayload("""{"_version":1,"months":{}}"""))
    }

    @Test
    fun pickDailyQuestions_excludesUsedWhenEnoughUnseen() {
        val pool = (1..10).map { question("q$it") }
        val used = (1..5).map { "q$it" }.toSet()
        val picked = pickDailyQuestions(pool, used, "2026-12", 1)
        assertEquals(5, picked.size)
        assertTrue(picked.none { it.id in used })
    }

    @Test
    fun pickDailyQuestions_usesPoolWhenNotEnoughUnseen() {
        val pool = (1..6).map { question("q$it") }
        val used = (1..5).map { "q$it" }.toSet()
        val picked = pickDailyQuestions(pool, used, "2026-12", 1)
        assertEquals(5, picked.size)
    }

    @Test
    fun pickDailyQuestions_isDeterministicForSameDay() {
        val pool = (1..20).map { question("q$it") }
        val first = pickDailyQuestions(pool, emptySet(), "2026-12", 15).map { it.id }
        val second = pickDailyQuestions(pool, emptySet(), "2026-12", 15).map { it.id }
        assertEquals(first, second)
    }

    @Test
    fun pickDailyQuestions_emptyPoolReturnsEmpty() {
        assertTrue(pickDailyQuestions(emptyList(), emptySet(), "2026-12", 1).isEmpty())
    }
}

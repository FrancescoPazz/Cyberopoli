package com.unibo.cyberopoli.game

import com.unibo.cyberopoli.data.models.game.questions.chanceQuestions
import com.unibo.cyberopoli.data.models.game.questions.hackerStatements
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionCatalogTest {
    @Test
    fun chanceQuestionsAreWellFormed() {
        val questions = chanceQuestions()
        assertTrue(questions.isNotEmpty())
        questions.forEachIndexed { i, q ->
            assertTrue("question $i needs at least two options", q.optionsRes.size >= 2)
            assertTrue("question $i correct index out of range", q.correctIndex in q.optionsRes.indices)
            assertTrue("question $i must award points", q.points > 0)
            assertEquals("question $i has duplicate options", q.optionsRes.size, q.optionsRes.toSet().size)
        }
    }

    @Test
    fun chanceQuestionsAreNotRepeated() {
        val titles = chanceQuestions().map { it.titleRes }
        assertEquals(titles.size, titles.toSet().size)
    }

    @Test
    fun hackerStatementsAreWellFormed() {
        val statements = hackerStatements()
        assertTrue(statements.isNotEmpty())
        statements.forEachIndexed { i, s -> assertTrue("statement $i must cost points", s.points > 0) }
        assertEquals(statements.size, statements.map { it.titleRes }.toSet().size)
    }
}

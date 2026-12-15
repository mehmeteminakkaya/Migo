package com.example.migo

import com.example.migo.data.model.CareerTaskPlanner
import com.example.migo.data.model.CareerRecommendation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CareerTaskPlannerTest {
    @Test
    fun build_usesAtMostFourAiStepsAndAddsCoreTasks() {
        val tasks = CareerTaskPlanner.build(
            targetCareer = "Android Geliştirici",
            nextSteps = listOf("Kotlin", "Compose", "Test", "Portföy", "Fazladan")
        )

        assertEquals(7, tasks.size)
        assertEquals(listOf("ai_0", "ai_1", "ai_2", "ai_3"), tasks.take(4).map { it.id })
        assertTrue(tasks.any { it.id == "market" })
        assertTrue(tasks.any { it.id == "profile" })
        assertTrue(tasks.any { it.id == "practice" })
    }

    @Test
    fun build_removesDuplicateTaskTitlesIgnoringCase() {
        val tasks = CareerTaskPlanner.build(
            targetCareer = "Veri Analisti",
            nextSteps = listOf("SQL öğren", "sql öğren", "Dashboard oluştur")
        )

        assertEquals(tasks.size, tasks.map { it.title.lowercase() }.distinct().size)
    }

    @Test
    fun build_startsWithClassLevelTaskAndNeverTurnsRequirementsIntoTasks() {
        val tasks = CareerTaskPlanner.build(
            targetCareer = "Android Geliştirici",
            nextSteps = listOf("Bir portföy projesi yayınla"),
            recommendation = CareerRecommendation(
                title = "Mobil Uygulama Geliştirme",
                reason = "Mobil ürün geliştirme",
                requirements = listOf("Bilgisayar mühendisliği veya ilgili alanda lisans derecesi", "Kotlin", "Git")
            ),
            classLevel = "3. sınıf"
        )

        assertEquals("level_focus", tasks.first().id)
        assertTrue("başlangıç rolünü" in tasks.first().title.lowercase())
        assertTrue(tasks.none { "derece" in it.title.lowercase() || "kanıtla" in it.title.lowercase() })
        assertTrue(tasks.any { it.category == "Portföy" })
    }

    @Test
    fun build_turnsMarkdownParagraphIntoReadableTask() {
        val tasks = CareerTaskPlanner.build(
            targetCareer = "Yazılım Geliştirici",
            nextSteps = listOf(
                "1. **Staj ve proje deneyimi**: 3. sınıftan itibaren yazılım, veri bilimi veya siber güvenlik alanlarında staj yaparak pratik deneyim kazan."
            )
        )

        val task = tasks.first { it.id == "ai_0" }
        assertEquals("Staj ya da eşdeğer proje (isteğe bağlı)", task.title)
        assertEquals("Uygulama", task.category)
        assertFalse(task.title.contains("**"))
        assertFalse(task.title.startsWith("1."))
        assertTrue(task.description.contains("yoksa aynı kazanımı"))
    }
}

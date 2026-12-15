package com.example.migo

import com.example.migo.data.model.CareerActionPlan
import com.example.migo.data.model.CareerAnalysis
import com.example.migo.data.model.CareerPlanAction
import com.example.migo.data.model.CareerPlanWeek
import com.example.migo.data.model.CareerSession
import com.example.migo.data.model.CareerTask
import com.example.migo.data.model.UserProfile
import com.example.migo.ui.main.earnedPoints
import com.example.migo.ui.main.effectiveTasks
import com.example.migo.ui.main.shouldRestoreFromCloud
import com.example.migo.ui.main.toggleTask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Ana sayfa patikası ile Planım aynı görev listesini kullanmalı. */
class UnifiedTaskListTest {
    private val plan = CareerActionPlan(
        title = "Rota",
        objective = "",
        weeks = listOf(
            CareerPlanWeek(
                1, "Başla", "Keşif", "",
                listOf(
                    CareerPlanAction("w1_a1", "Ürün özetini yaz", "Tek sayfa", 45, "Özet"),
                    CareerPlanAction("w1_a2", "Rakipleri incele", "İki uygulama", 30, "Not")
                )
            ),
            CareerPlanWeek(2, "Yap", "", "", listOf(CareerPlanAction("w2_a1", "Prototip", "Figma", 60, "Ekran")))
        )
    )

    private fun session(actionPlan: CareerActionPlan? = plan, tasks: List<CareerTask> = emptyList()) = CareerSession(
        profile = UserProfile("Test", "Üniversite", "Bilgisayar Mühendisliği", "3. sınıf"),
        interests = emptyList(),
        skills = emptyList(),
        analysis = CareerAnalysis("", "", emptyList(), emptyList(), nextSteps = listOf("Portfolyo hazırla")),
        targetCareer = "Mobil Geliştirici",
        tasks = tasks,
        actionPlan = actionPlan
    )

    @Test
    fun withPlanTheTaskListIsThePlanPlusCvTasks() {
        val starter = CareerTask("starter", "Başlangıç görevi", "Genel", 20)
        val cv = CareerTask("cv_abc", "CV'ye ölçülebilir sonuç ekle", "CV", 25)

        val tasks = session(tasks = listOf(starter, cv)).effectiveTasks()

        assertEquals(listOf("w1_a1", "w1_a2", "w2_a1", "cv_abc"), tasks.map { it.id })
        assertEquals("Keşif", tasks[0].category)
        assertEquals("Hafta 2", tasks[2].category)
        assertEquals(45, tasks[0].durationMinutes)
    }

    @Test
    fun completedStarterTasksSurvivePlanCreationAndPointsDoNotDrop() {
        val starter = CareerTask("starter", "Başlangıç görevi", "Genel", 20)
        val before = session(actionPlan = null, tasks = listOf(starter)).copy(completedTaskIds = setOf("starter"))
        val pointsBefore = before.earnedPoints()

        val after = before.copy(actionPlan = plan)

        assertEquals("starter", after.effectiveTasks().first().id)
        assertEquals(pointsBefore, after.earnedPoints())
    }

    @Test
    fun cloudPullNeverReplacesLocalProgressWithLessProgress() {
        val local = session().copy(completedTaskIds = setOf("w1_a1", "w1_a2"))
        val staleRemote = session().copy(completedTaskIds = setOf("w1_a1"))
        val aheadRemote = session().copy(completedTaskIds = setOf("w1_a1", "w1_a2", "w2_a1"))

        assertEquals(false, shouldRestoreFromCloud(local, staleRemote))
        assertEquals(true, shouldRestoreFromCloud(local, aheadRemote))
        assertEquals(true, shouldRestoreFromCloud(null, staleRemote))
    }

    @Test
    fun withoutPlanStarterTasksAreKept() {
        val tasks = session(actionPlan = null).effectiveTasks()
        assertTrue(tasks.isNotEmpty())
        assertTrue(tasks.none { it.id.startsWith("w1_") })
    }

    @Test
    fun togglingAPlanStepDoesNotDuplicateTheList() {
        val toggled = session().toggleTask("w1_a1")
        assertTrue("w1_a1" in toggled.completedTaskIds)
        assertEquals(listOf("w1_a1", "w1_a2", "w2_a1"), toggled.effectiveTasks().map { it.id })
    }
}

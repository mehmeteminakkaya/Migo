package com.example.migo

import com.example.migo.ui.main.splitCoachStep
import org.junit.Assert.assertEquals
import org.junit.Test

class CoachStepSplitTest {
    @Test
    fun splitsShortTitleBeforeColon() {
        assertEquals("GitHub'a koy" to "Projeyi README ile yayınla.", splitCoachStep("GitHub'a koy: projeyi README ile yayınla."))
    }

    @Test
    fun keepsStepWithoutColonAsUntitledSentence() {
        val (title, detail) = splitCoachStep("bu hafta 2.5 saat ayır ve vb. kaynakları tara.")
        assertEquals("", title)
        assertEquals("Bu hafta 2.5 saat ayır ve vb. kaynakları tara.", detail)
    }

    @Test
    fun capitalizesTurkishDottedI() {
        assertEquals("İlanları karşılaştır.", splitCoachStep("ilanları karşılaştır.").second)
    }
}

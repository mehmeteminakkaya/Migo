package com.example.migo.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.migo.ui.theme.ClayOrange
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.migo.data.model.CareerPlanAction
import com.example.migo.data.model.CareerPlanWeek
import com.example.migo.data.model.CareerSession
import com.example.migo.data.model.CareerTask
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.ClayBanner
import com.example.migo.ui.components.ClayButton
import com.example.migo.ui.components.ClayCard
import com.example.migo.ui.components.ClayImage
import com.example.migo.ui.components.ClayProgressBar
import com.example.migo.ui.components.ClayTone
import com.example.migo.ui.components.ClayTones
import com.example.migo.ui.components.MascotSays
import com.example.migo.ui.theme.ClayMint
import com.example.migo.ui.theme.ClayMintSoft
import java.util.Locale

@Composable
internal fun RoadmapScreen(
    session: CareerSession,
    isPlanLoading: Boolean,
    errorMessage: String?,
    onGeneratePlan: () -> Unit,
    onToggleTask: (String) -> Unit
) {
    val tasks = session.effectiveTasks()
    val completedTaskIds = session.effectiveCompletedTaskIds()
    // Ana sayfa ile aynı liste: plan varsa plan adımları + CV görevleri.
    val planActionIds = session.actionPlan?.weeks?.flatMap { it.actions }.orEmpty().map { it.id }.toSet()
    val progressIds = tasks.map { it.id }
    val completedCount = progressIds.count { it in completedTaskIds }
    val total = progressIds.size.coerceAtLeast(1)
    val progress = completedCount.toFloat() / total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Yol haritan", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Hedefine giden adımları kendi ritminde tamamla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ClayImage(ClayArt.tabPlan, 64.dp)
        }

        Spacer(Modifier.height(16.dp))
        ClayBanner(
            eyebrow = "Hedef rota",
            title = session.targetCareer,
            trailing = {
                Text("%${(progress * 100).toInt()}", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
        )
        Spacer(Modifier.height(10.dp))
        ClayProgressBar(progress)
        Spacer(Modifier.height(6.dp))
        Text(
            "$completedCount tamamlandı • ${(progressIds.size - completedCount).coerceAtLeast(0)} adım kaldı",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(22.dp))
        val plan = session.actionPlan
        if (plan != null) {
            Text("30 günlük AI rotan", style = MaterialTheme.typography.titleLarge)
            if (plan.objective.isNotBlank()) {
                Text(
                    plan.objective,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            // Tek vurgu rengi: haftalar renk renk değil, sıradaki adım öne çıksın.
            val currentId = tasks.firstOrNull { it.id !in completedTaskIds }?.id
            plan.weeks.forEach { week ->
                ActionPlanWeek(
                    week = week,
                    tone = ClayTones.Primary,
                    currentId = currentId,
                    completedTaskIds = completedTaskIds,
                    onToggleAction = onToggleTask
                )
                Spacer(Modifier.height(18.dp))
            }
        } else {
            ActionPlanEmptyState(isLoading = isPlanLoading, errorMessage = errorMessage, onGeneratePlan = onGeneratePlan)
            Spacer(Modifier.height(22.dp))
        }

        // Plan varken burada yalnızca planda olmayan görevler listelenir: CV analizinden eklenenler ve
        // plan öncesinde tamamlanmış başlangıç adımları.
        val offPlan = if (plan == null) tasks else tasks.filter { it.id !in planActionIds }
        val groups = if (plan == null) {
            listOf("Başlangıç adımları" to offPlan)
        } else {
            listOf(
                "CV'den eklenen görevler" to offPlan.filter { it.id.startsWith(CV_TASK_ID_PREFIX) },
                "Tamamlanan başlangıç adımları" to offPlan.filterNot { it.id.startsWith(CV_TASK_ID_PREFIX) }
            )
        }
        groups.filter { it.second.isNotEmpty() }.forEach { (title, groupTasks) ->
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            groupTasks.forEachIndexed { index, task ->
                RoadmapTaskCard(
                    step = index + 1,
                    task = task,
                    completed = task.id in completedTaskIds,
                    onClick = { onToggleTask(task.id) }
                )
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(10.dp))
        }
        if (progress == 1f) {
            Spacer(Modifier.height(14.dp))
            CompletedPlanCard()
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ActionPlanEmptyState(
    isLoading: Boolean,
    errorMessage: String?,
    onGeneratePlan: () -> Unit
) {
    ClayCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                ClayImage(if (isLoading) ClayArt.mascotThink else ClayArt.tabPlan, 120.dp)
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.BottomEnd).size(26.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (isLoading) "Rotan hazırlanıyor" else "30 gününü görünür bir rotaya çevir",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Migo AI bölümünü, sınıfını ve hedef branşını dört haftalık ölçülebilir çıktılara dönüştürür.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))
            ClayButton(
                text = if (isLoading) "AI planlıyor…" else "30 günlük planı oluştur",
                onClick = onGeneratePlan,
                enabled = !isLoading,
                tone = ClayTones.Success,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActionPlanWeek(
    week: CareerPlanWeek,
    tone: ClayTone,
    currentId: String?,
    completedTaskIds: Set<String>,
    onToggleAction: (String) -> Unit
) {
    val completed = week.actions.count { it.id in completedTaskIds }
    val progress = if (week.actions.isEmpty()) 0f else completed.toFloat() / week.actions.size
    Column {
        ClayBanner(
            eyebrow = "Hafta ${week.number} · $completed/${week.actions.size}",
            title = week.title,
            tone = tone,
            trailing = {
                ClayImage(if (progress >= 1f) ClayArt.chest else ClayArt.xp, 48.dp)
            }
        )
        if (week.focus.isNotBlank() || week.outcome.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            if (week.focus.isNotBlank()) {
                Text(week.focus, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (week.outcome.isNotBlank()) {
                Text(
                    "Hafta sonu çıktısı: ${week.outcome}",
                    style = MaterialTheme.typography.labelMedium,
                    color = tone.shade
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        ClayProgressBar(progress, color = tone.face, height = 10.dp)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            week.actions.forEachIndexed { index, action ->
                PlanActionCard(
                    action = action,
                    number = index + 1,
                    completed = action.id in completedTaskIds,
                    isCurrent = action.id == currentId,
                    tone = tone,
                    onToggle = { onToggleAction(action.id) }
                )
            }
        }
    }
}

/**
 * Plan görev kartı. Tamamlama yalnızca soldaki rozetten yapılır (kartın tamamı değil): kaydırırken
 * yanlışlıkla görev işaretlenmesin; rozete tekrar dokunmak geri alır.
 */
@Composable
private fun PlanActionCard(
    action: CareerPlanAction,
    number: Int,
    completed: Boolean,
    isCurrent: Boolean,
    tone: ClayTone,
    onToggle: () -> Unit
) {
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        color = if (completed) ClayMintSoft else MaterialTheme.colorScheme.surface,
        borderColor = when {
            completed -> ClayMint.copy(alpha = 0.5f)
            isCurrent -> ClayOrange
            else -> MaterialTheme.colorScheme.outline
        },
        contentPadding = PaddingValues(14.dp)
    ) {
        if (isCurrent) {
            Text("SIRADAKİ", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = ClayOrange)
            Spacer(Modifier.height(6.dp))
        }
        Row(verticalAlignment = Alignment.Top) {
            StepToggle(number = number, completed = completed, tone = tone, onToggle = onToggle)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        action.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (completed) Color(0xFF2B2340).copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface
                    )
                    Text("${action.durationMinutes} dk", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (action.description.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(action.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** 48dp dokunma alanlı tamamla/geri al rozeti; ekran okuyucuya onay kutusu olarak görünür. */
@Composable
private fun StepToggle(number: Int, completed: Boolean, tone: ClayTone, onToggle: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .toggleable(value = completed, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { stateDescription = if (completed) "Tamamlandı" else "Tamamlanmadı" },
        contentAlignment = Alignment.Center
    ) { StepBadge(number = number, completed = completed, tone = tone) }
}

@Composable
private fun StepBadge(number: Int, completed: Boolean, tone: ClayTone) {
    if (completed) {
        ClayImage(ClayArt.nodeDone, 40.dp, contentDescription = "Tamamlandı")
    } else {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tone.face.copy(alpha = 0.14f))
                .border(2.dp, tone.face, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(number.toString(), style = MaterialTheme.typography.titleMedium, color = tone.shade)
        }
    }
}

@Composable
private fun RoadmapTaskCard(
    step: Int,
    task: CareerTask,
    completed: Boolean,
    onClick: () -> Unit
) {
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        color = if (completed) ClayMintSoft else MaterialTheme.colorScheme.surface,
        borderColor = if (completed) ClayMint.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            StepToggle(number = step, completed = completed, tone = ClayTones.Primary, onToggle = onClick)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (completed) "TAMAMLANDI" else "ADIM $step",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = if (completed) ClayMint else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.weight(1f))
                    Text("${task.durationMinutes} dk", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun CompletedPlanCard() {
    MascotSays(
        text = "Harika! Mevcut yol haritandaki tüm adımları tamamladın.",
        pose = ClayArt.mascotWave,
        mascotSize = 84.dp
    )
}

package com.example.migo.ui.main

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.migo.data.model.CareerSession
import com.example.migo.data.model.CoachMessage
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.ClayButton
import com.example.migo.ui.components.ClayCard
import com.example.migo.ui.components.ClayImage
import com.example.migo.ui.theme.ClayRed
import com.example.migo.ui.theme.ClayRedSoft
import com.example.migo.ui.theme.ClaySky
import com.example.migo.ui.theme.ClayViolet
import com.example.migo.ui.theme.ClayVioletShade
import com.example.migo.ui.theme.ClayVioletSoft

/** A coach question that could not be answered; kept out of the saved thread and offered for retry. */
internal data class CoachFailure(val question: String, val message: String)

@Composable
internal fun CoachScreen(
    session: CareerSession,
    messages: List<CoachMessage>,
    isLoading: Boolean,
    failure: CoachFailure?,
    onDismissFailure: () -> Unit,
    onQuestion: (String) -> Unit,
    onNewConversation: () -> Unit
) {
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val sendQuestion: (String) -> Unit = send@{ rawQuestion ->
        val question = rawQuestion.trim()
        if (question.isEmpty() || isLoading) return@send
        input = ""
        onQuestion(question)
    }

    LaunchedEffect(messages.size, isLoading, failure) {
        val lastItem = messages.size - 1 + (if (failure != null) 1 else 0)
        if (lastItem >= 0) listState.animateScrollToItem(lastItem)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CoachHeader(
            targetCareer = session.targetCareer,
            onNewConversation = {
                if (!isLoading) {
                    input = ""
                    onNewConversation()
                }
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(messages) { index, message ->
                // Index 0 is the app's own local greeting, not AI output; every later coach reply is reportable.
                CoachMessageCard(message, reportable = index > 0)
            }

            if (messages.size == 1) {
                item { CoachQuickActions(onQuestion = sendQuestion, enabled = !isLoading) }
            }

            if (failure != null && !isLoading) {
                item {
                    CoachFailureCard(
                        failure = failure,
                        onRetry = { onQuestion(failure.question) },
                        onDismiss = onDismissFailure
                    )
                }
            }

            if (isLoading) {
                item { CoachThinkingCard() }
            } else if (messages.size > 2 && !messages.last().isFromUser) {
                item { CoachFollowUpActions(onQuestion = sendQuestion) }
            }
        }

        CoachComposer(
            input = input,
            onInputChange = { input = it },
            onSend = { sendQuestion(input) },
            enabled = !isLoading
        )
    }
}

@Composable
private fun CoachFailureCard(failure: CoachFailure, onRetry: () -> Unit, onDismiss: () -> Unit) {
    ClayCard(modifier = Modifier.fillMaxWidth(), color = ClayRedSoft, borderColor = ClayRed.copy(alpha = 0.5f)) {
        Text("Sorun gönderilemedi", style = MaterialTheme.typography.titleMedium, color = Color(0xFF6B120B))
        Spacer(Modifier.height(4.dp))
        Text(
            "“${failure.question}”",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF2B2340),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Text(failure.message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B120B))
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClayButton("Tekrar dene", onClick = onRetry, height = 44.dp, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = onDismiss) { Text("Vazgeç", style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@Composable
private fun CoachHeader(targetCareer: String, onNewConversation: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(ClayVioletSoft),
                contentAlignment = Alignment.Center
            ) { ClayImage(ClayArt.mascot, 52.dp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Migo AI Koç", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Kariyer koçun",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onNewConversation) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Yeni sohbet", tint = ClayViolet)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ClayVioletSoft)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClayImage(ClayArt.xp, 26.dp)
            Spacer(Modifier.width(6.dp))
            Text("Aktif hedef", style = MaterialTheme.typography.labelMedium, color = Color(0xFF4A4263))
            Spacer(Modifier.width(8.dp))
            Text(
                targetCareer,
                style = MaterialTheme.typography.labelLarge,
                color = ClayVioletShade,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
    Box(Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.outline))
}

@Composable
private fun CoachMessageCard(message: CoachMessage, reportable: Boolean) {
    if (message.isFromUser) UserMessageBubble(message.text) else CoachAnswerCard(message.text, reportable = reportable)
}

@Composable
private fun UserMessageBubble(text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
        Box(Modifier.fillMaxWidth(0.82f), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = text,
                modifier = Modifier
                    .clip(shape)
                    .background(ClayViolet)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun CoachAvatar() {
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(ClayVioletSoft),
        contentAlignment = Alignment.Center
    ) { ClayImage(ClayArt.mascot, 38.dp) }
}

private val CoachBubbleShape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)

@Composable
private fun CoachAnswerCard(text: String, reportable: Boolean) {
    val content = remember(text) { parseCoachContent(text) }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        CoachAvatar()
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            if (content.intro.isNotBlank()) {
                Text(
                    content.intro,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CoachBubbleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(2.dp, MaterialTheme.colorScheme.outline, CoachBubbleShape)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (content.steps.isNotEmpty()) {
                if (content.intro.isNotBlank()) Spacer(Modifier.height(12.dp))
                content.steps.forEachIndexed { index, step ->
                    CoachTimelineStep(step = step, isLast = index == content.steps.lastIndex)
                }
                Text(
                    "Bugün sadece 1. adım.",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, start = 44.dp)
                )
            }

            if (reportable) ReportAiContentButton(aiText = text)
        }
    }
}

@Composable
private fun CoachTimelineStep(step: CoachStep, isLast: Boolean) {
    // Bağlayıcı çizgi kartın gerçek yüksekliğini izler (sabit yükseklik uzun AI metninde boşluk/taşma bırakıyordu).
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(ClayViolet),
                contentAlignment = Alignment.Center
            ) {
                Text(step.number.toString(), color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
            if (!isLast) {
                Box(Modifier.width(4.dp).weight(1f).clip(RoundedCornerShape(2.dp)).background(ClayVioletSoft))
            }
        }
        Spacer(Modifier.width(10.dp))
        ClayCard(
            modifier = Modifier.weight(1f).padding(bottom = if (isLast) 6.dp else 12.dp),
            contentPadding = PaddingValues(12.dp),
            corner = 16.dp
        ) {
            if (step.title.isNotBlank()) {
                Text(step.title, style = MaterialTheme.typography.titleMedium, color = ClayVioletShade)
            }
            if (step.detail.isNotBlank()) {
                if (step.title.isNotBlank()) Spacer(Modifier.height(3.dp))
                Text(
                    step.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (step.title.isBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CoachQuickActions(onQuestion: (String) -> Unit, enabled: Boolean) {
    val prompts = listOf(
        CoachPrompt(ClayArt.tabPlan, "Yol haritam", "Nereden başlayacağını netleştir", "Bana adım adım kariyer yol haritası çıkar."),
        CoachPrompt(ClayArt.streak, "Bugünün görevi", "Hemen yapabileceğin tek adım", "Bugün hedefim için ne yapmalıyım?"),
        CoachPrompt(ClayArt.tabTools, "CV güçlendir", "Profilini daha etkili yap", "CV'mi güçlendirmek için öneriler ver."),
        CoachPrompt(ClayArt.mic, "Mülakat provası", "Sorulara birlikte hazırlan", "Hedef rolüm için mülakat provası yapalım.")
    )

    Column {
        Text("Ne üzerinde çalışalım?", style = MaterialTheme.typography.titleLarge)
        Text(
            "Bir kart seç, Migo senin için planlasın.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        prompts.chunked(2).forEach { rowPrompts ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowPrompts.forEach { prompt ->
                    ClayCard(
                        modifier = Modifier.weight(1f).heightIn(min = 140.dp),
                        contentPadding = PaddingValues(14.dp),
                        onClick = if (enabled) ({ onQuestion(prompt.question) }) else null
                    ) {
                        ClayImage(prompt.art, 48.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(prompt.title, style = MaterialTheme.typography.titleMedium)
                        Text(prompt.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CoachThinkingCard() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(ClayVioletSoft),
            contentAlignment = Alignment.Center
        ) { ClayImage(ClayArt.mascotThink, 38.dp) }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(CoachBubbleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(2.dp, MaterialTheme.colorScheme.outline, CoachBubbleShape)
        ) {
            CoachTypingDots(Modifier.padding(horizontal = 18.dp, vertical = 16.dp))
        }
    }
}

@Composable
private fun CoachTypingDots(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "coach-typing")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { index ->
            val lift by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 420, delayMillis = index * 140, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )
            Box(
                Modifier
                    .padding(bottom = (6 * lift).dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(ClayViolet.copy(alpha = 0.4f + 0.6f * lift))
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CoachFollowUpActions(onQuestion: (String) -> Unit) {
    Column(Modifier.padding(start = 48.dp)) {
        Text("Devam etmek ister misin?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FollowUpChip("7 günlük plan") { onQuestion("Bu önerileri 7 günlük uygulanabilir bir plana çevir.") }
            FollowUpChip("İlk adımı aç") { onQuestion("İlk adımı daha detaylı anlat.") }
        }
    }
}

@Composable
private fun FollowUpChip(label: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = ClayVioletShade,
        modifier = Modifier
            .clip(shape)
            .background(ClayVioletSoft)
            .border(2.dp, ClayViolet.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    )
}

@Composable
private fun CoachComposer(
    input: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean
) {
    val canSend = input.isNotBlank() && enabled
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.outline))
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Hedefinle ilgili bir şey sor…") },
                shape = RoundedCornerShape(18.dp),
                maxLines = 4,
                enabled = enabled,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = ClaySky,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedContainerColor = MaterialTheme.colorScheme.background
                )
            )
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(54.dp)) {
                Box(
                    Modifier.matchParentSize().padding(top = 4.dp).clip(CircleShape)
                        .background(if (canSend) ClayVioletShade else MaterialTheme.colorScheme.outline)
                )
                IconButton(
                    onClick = onSend,
                    enabled = canSend,
                    modifier = Modifier
                        .size(50.dp)
                        .align(Alignment.TopCenter)
                        .clip(CircleShape)
                        .background(if (canSend) ClayViolet else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Gönder",
                        tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private data class CoachPrompt(
    @DrawableRes val art: Int,
    val title: String,
    val subtitle: String,
    val question: String
)

private data class CoachStep(
    val number: Int,
    val title: String,
    val detail: String
)

private data class ParsedCoachContent(
    val intro: String,
    val steps: List<CoachStep>
)

private fun parseCoachContent(text: String): ParsedCoachContent {
    val numberedItem = Regex("(?m)^\\s*(\\d+)[.)]\\s+")
    val matches = numberedItem.findAll(text).toList()
    if (matches.size < 2) {
        return ParsedCoachContent(intro = cleanCoachMarkdown(text), steps = emptyList())
    }

    val intro = cleanCoachMarkdown(text.substring(0, matches.first().range.first))
    val steps = matches.mapIndexed { index, match ->
        val contentStart = match.range.last + 1
        val contentEnd = matches.getOrNull(index + 1)?.range?.first ?: text.length
        val clean = cleanCoachMarkdown(text.substring(contentStart, contentEnd))
        val step = splitCoachStep(clean)
        CoachStep(
            number = match.groupValues[1].toIntOrNull() ?: index + 1,
            title = step.first,
            detail = step.second
        )
    }
    return ParsedCoachContent(intro = intro, steps = steps)
}

private val TR_LOCALE: java.util.Locale = java.util.Locale.forLanguageTag("tr")

/**
 * "Kısa başlık: açıklama" biçimindeki maddeyi ikiye ayırır. Başlık yalnızca kısa bir iki nokta öncesi
 * metinse ayrılır; aksi halde madde başlıksız tek cümle olarak kalır ("Adım N" gibi sahte başlık yok,
 * "2.5" veya "vb." içindeki nokta bölme noktası sayılmaz).
 */
internal fun splitCoachStep(text: String): Pair<String, String> {
    val colon = text.indexOf(':')
    val (title, detail) = if (colon in 1..48) {
        text.substring(0, colon).trim() to text.substring(colon + 1).trim()
    } else {
        "" to text.trim()
    }
    return title to detail.replaceFirstChar { if (it.isLowerCase()) it.titlecase(TR_LOCALE) else it.toString() }
}

private fun cleanCoachMarkdown(text: String): String = text
    .replace(Regex("\\[([^]]+)]\\(https?://[^)]+\\)")) { match -> match.groupValues[1] }
    .replace("**", "")
    .replace("__", "")
    .replace("`", "")
    .replace(Regex("(?m)^\\s*[-•]\\s+"), "")
    .replace("*", "")
    .replace(Regex("[ \\t]+"), " ")
    .replace(Regex("\\n{3,}"), "\n\n")
    .trim()

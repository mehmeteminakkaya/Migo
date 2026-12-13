package com.example.migo.ui.main

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

private const val AI_REPORT_EMAIL = "mehmeteminakkaya12@gmail.com"
private const val AI_REPORT_SUBJECT = "Migo – AI yanıtı bildirimi"
private const val AI_REPORT_MAX_CHARS = 2000

/**
 * Small "Yanıtı bildir" action for AI-generated content (Google Play AI-generated content policy).
 * Opens the user's mail app with only the reported AI text; no installation id or profile data is attached.
 */
@Composable
internal fun ReportAiContentButton(aiText: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    TextButton(
        onClick = { reportAiContent(context, aiText) },
        modifier = modifier.semantics { contentDescription = "Bu yapay zekâ yanıtını e-postayla bildir" },
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            Icons.Rounded.Flag,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            "Yanıtı bildir",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

internal fun buildAiReportBody(aiText: String): String {
    val trimmed = aiText.trim()
    val reported = if (trimmed.length > AI_REPORT_MAX_CHARS) {
        trimmed.take(AI_REPORT_MAX_CHARS).trimEnd() + "…"
    } else {
        trimmed
    }
    return buildString {
        append("Bildirilen yapay zekâ yanıtı:\n\n")
        append(reported)
        append("\n\n---\n")
        append("Bu yanıtı neden bildiriyorsun? (Açıklamanı buraya yaz):\n")
    }
}

private fun reportAiContent(context: Context, aiText: String) {
    val body = buildAiReportBody(aiText)
    val uri = "mailto:$AI_REPORT_EMAIL?subject=${Uri.encode(AI_REPORT_SUBJECT)}&body=${Uri.encode(body)}".toUri()
    val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(AI_REPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, AI_REPORT_SUBJECT)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "E-posta uygulaması bulunamadı. Bildirimini $AI_REPORT_EMAIL adresine gönderebilirsin.",
            Toast.LENGTH_LONG
        ).show()
    }
}

package com.example.migo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.migo.ui.analysis.AiDiscoveryScreen
import com.example.migo.ui.analysis.CareerAnalysisScreen
import com.example.migo.ui.legal.PrivacyConsentScreen
import com.example.migo.ui.main.MainShell
import com.example.migo.ui.profile.ProfileSetupScreen
import com.example.migo.ui.theme.MigoTheme
import com.example.migo.ui.theme.ClayOrange
import com.example.migo.ui.components.BobbingClayImage
import com.example.migo.ui.components.ClayArt
import com.example.migo.ui.components.ClayButton
import com.example.migo.ui.components.ClayCard
import com.example.migo.ui.components.ClayImage
import androidx.annotation.DrawableRes
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MigoTheme {
                MigoApp()
            }
        }
    }
}

@Composable
private fun MigoApp(viewModel: MigoViewModel = viewModel()) {
    val screen = viewModel.screen

    BackHandler(enabled = screen in SCREEN_CONSENT..SCREEN_ANALYSIS) {
        viewModel.onBack()
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            val forward = targetState > initialState
            if (forward) {
                (slideInVertically { it / 4 } + fadeIn(tween(320))) togetherWith
                        (slideOutVertically { -it / 8 } + fadeOut(tween(200)))
            } else {
                (slideInVertically { -it / 8 } + fadeIn(tween(280))) togetherWith
                        (slideOutVertically { it / 4 } + fadeOut(tween(200)))
            }
        },
        label = "screen_transition"
    ) { target ->
        when (target) {
            SCREEN_CONSENT -> PrivacyConsentScreen(
                onBack = { viewModel.navigate(SCREEN_WELCOME) },
                onAccept = viewModel::acceptPrivacy
            )
            SCREEN_PROFILE -> ProfileSetupScreen(
                initialProfile = viewModel.profile,
                onBackClick = { viewModel.navigate(SCREEN_WELCOME) },
                onContinueClick = viewModel::submitProfile
            )
            SCREEN_AI_DISCOVERY -> {
                val completedProfile = viewModel.profile
                if (completedProfile == null) {
                    viewModel.navigate(SCREEN_PROFILE)
                } else {
                    AiDiscoveryScreen(
                        profile = completedProfile,
                        onBackClick = { viewModel.navigate(SCREEN_PROFILE) },
                        onAnalysisReady = viewModel::onAnalysisReady
                    )
                }
            }
            SCREEN_ANALYSIS -> {
                val analysis = viewModel.careerAnalysis
                val completedProfile = viewModel.profile
                if (analysis == null || completedProfile == null) {
                    viewModel.navigate(SCREEN_PROFILE)
                } else {
                    CareerAnalysisScreen(
                        profile = completedProfile,
                        analysis = analysis,
                        onBackClick = { viewModel.navigate(SCREEN_PROFILE) },
                        onTargetSelected = viewModel::selectTarget
                    )
                }
            }
            SCREEN_MAIN -> {
                val session = viewModel.careerSession
                if (session == null) {
                    viewModel.navigate(SCREEN_WELCOME)
                } else {
                    MainShell(
                        session = session,
                        onSessionChange = viewModel::updateSession,
                        onReset = viewModel::reset
                    )
                }
            }
            else -> WelcomeScreen(onStartClick = viewModel::start)
        }
    }
}

// ─── Welcome Screen ────────────────────────────────────────────────────────────
@Composable
fun WelcomeScreen(onStartClick: () -> Unit, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(80); visible = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val landscapeLayout = maxWidth > maxHeight
            if (landscapeLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(horizontal = 32.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(36.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(0.9f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WelcomeBrand(visible)
                        Spacer(modifier = Modifier.height(22.dp))
                        WelcomePitch()
                    }
                    Column(
                        modifier = Modifier.weight(1.1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WelcomeFeatures()
                        Spacer(modifier = Modifier.height(22.dp))
                        WelcomeCta(onStartClick)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    WelcomeBrand(visible)
                    Spacer(modifier = Modifier.weight(1f))
                    WelcomePitch()
                    Spacer(modifier = Modifier.height(22.dp))
                    WelcomeFeatures()
                    Spacer(modifier = Modifier.weight(1f))
                    WelcomeCta(onStartClick)
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun WelcomeBrand(visible: Boolean) {
    val scaleAnim by animateFloatAsState(
        targetValue = if (visible) 1f else 0.6f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        label = "mascot_scale"
    )
    BobbingClayImage(
        ClayArt.mascotWave,
        size = 180.dp,
        modifier = Modifier.scale(scaleAnim),
        contentDescription = "Migo maskotu el sallıyor",
        amplitude = 8.dp
    )
    Text(
        stringResource(R.string.app_name),
        style = MaterialTheme.typography.displaySmall,
        color = ClayOrange
    )
    Text(
        "AI destekli kariyer rehberi",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun WelcomePitch() {
    Text(
        stringResource(R.string.welcome_title),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        stringResource(R.string.welcome_description),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun WelcomeFeatures() {
    WelcomeFeature(ClayArt.tabPlan, stringResource(R.string.feature_discover))
    Spacer(modifier = Modifier.height(10.dp))
    WelcomeFeature(ClayArt.xp, stringResource(R.string.feature_target))
    Spacer(modifier = Modifier.height(10.dp))
    WelcomeFeature(ClayArt.streak, stringResource(R.string.feature_progress))
}

@Composable
private fun WelcomeCta(onStartClick: () -> Unit) {
    ClayButton(
        text = stringResource(R.string.start_button),
        onClick = onStartClick,
        modifier = Modifier.fillMaxWidth(),
        height = 56.dp
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        stringResource(R.string.start_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun WelcomeFeature(@DrawableRes art: Int, text: String) {
    ClayCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ClayImage(art, 48.dp)
            Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        }
    }
}

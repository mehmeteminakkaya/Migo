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
import com.example.migo.ui.components.dropIn
import com.example.migo.ui.components.popIn
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Build
import android.view.View
import android.view.animation.AnticipateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * Açılış ekranı kalktı mı? Karşılama koreografisi bunu bekler; aksi hâlde animasyon
 * sistem açılış ekranının altında oynayıp kullanıcıya hiç görünmez.
 */
private val splashGone = mutableStateOf(false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashGone.value = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || savedInstanceState != null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) playSplashExit()
        setContent {
            MigoTheme {
                MigoApp()
            }
        }
    }
}

/** Android 12+ açılış ekranı: maskot ikonu önce hafifçe sıkışır, sonra büyüyüp ekranla birlikte kaybolur. */
@androidx.annotation.RequiresApi(Build.VERSION_CODES.S)
private fun ComponentActivity.playSplashExit() {
    splashScreen.setOnExitAnimationListener { splash ->
        val icon: View? = splash.iconView
        val fade = ObjectAnimator.ofFloat(splash, View.ALPHA, 1f, 0f).apply {
            startDelay = 140; duration = 260
        }
        val set = AnimatorSet()
        if (icon != null) {
            val squeeze = AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(icon, View.SCALE_X, 1f, 0.86f),
                    ObjectAnimator.ofFloat(icon, View.SCALE_Y, 1f, 0.86f)
                )
                duration = 130
                interpolator = AnticipateInterpolator()
            }
            val burst = AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(icon, View.SCALE_X, 0.86f, 1.6f),
                    ObjectAnimator.ofFloat(icon, View.SCALE_Y, 0.86f, 1.6f),
                    ObjectAnimator.ofFloat(icon, View.TRANSLATION_Y, 0f, -icon.height * 0.18f)
                )
                duration = 300
                interpolator = OvershootInterpolator(1.4f)
            }
            squeeze.doOnEndCompat { splashGone.value = true }
            set.play(squeeze).before(burst)
            set.play(fade).with(burst)
        } else {
            set.play(fade)
        }
        set.doOnEndCompat { splashGone.value = true; splash.remove() }
        set.start()
    }
}

private fun AnimatorSet.doOnEndCompat(action: () -> Unit) {
    addListener(object : android.animation.AnimatorListenerAdapter() {
        override fun onAnimationEnd(animation: android.animation.Animator) = action()
        override fun onAnimationCancel(animation: android.animation.Animator) = action()
    })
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
            else -> {
                // Açılış ekranı dinleyicisi hiç çağrılmazsa (ör. sistem açılış ekranını atladıysa) takılı kalma.
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(1200); splashGone.value = true }
                WelcomeScreen(onStartClick = viewModel::start, play = splashGone.value)
            }
        }
    }
}

// ─── Welcome Screen ────────────────────────────────────────────────────────────
@Composable
fun WelcomeScreen(onStartClick: () -> Unit, modifier: Modifier = Modifier, play: Boolean = true) {
    // Giriş koreografisi bir kez oynar; ekran döndürülünce tekrarlanmaz. `remember` ilk değeri tutar,
    // böylece bayrağın hemen true yapılması oynayan animasyonu iptal etmez.
    var introPlayed by rememberSaveable { mutableStateOf(false) }
    val animate = remember { !introPlayed }
    LaunchedEffect(play) { if (play) introPlayed = true }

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
                        WelcomeBrand(animate, play)
                        Spacer(modifier = Modifier.height(22.dp))
                        WelcomePitch(animate, play)
                    }
                    Column(
                        modifier = Modifier.weight(1.1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WelcomeFeatures(animate, play)
                        Spacer(modifier = Modifier.height(22.dp))
                        WelcomeCta(onStartClick, animate, play)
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
                    WelcomeBrand(animate, play)
                    Spacer(modifier = Modifier.weight(1f))
                    WelcomePitch(animate, play)
                    Spacer(modifier = Modifier.height(22.dp))
                    WelcomeFeatures(animate, play)
                    Spacer(modifier = Modifier.weight(1f))
                    WelcomeCta(onStartClick, animate, play)
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun WelcomeBrand(animate: Boolean, play: Boolean) {
    BobbingClayImage(
        ClayArt.mascotWave,
        size = 180.dp,
        modifier = Modifier.dropIn(delayMillis = 60, enabled = animate, play = play),
        contentDescription = "Migo, kil fener maskotu, el sallıyor",
        amplitude = 8.dp
    )
    Text(
        stringResource(R.string.app_name),
        style = MaterialTheme.typography.displaySmall,
        color = ClayOrange,
        modifier = Modifier.popIn(560, animate, play = play)
    )
    Text(
        "AI destekli kariyer rehberi",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.popIn(640, animate, play = play)
    )
}

@Composable
private fun WelcomePitch(animate: Boolean, play: Boolean) {
    Text(
        stringResource(R.string.welcome_title),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.popIn(720, animate, play = play)
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        stringResource(R.string.welcome_description),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.popIn(800, animate, play = play)
    )
}

@Composable
private fun WelcomeFeatures(animate: Boolean, play: Boolean) {
    WelcomeFeature(ClayArt.tabPlan, stringResource(R.string.feature_discover), Modifier.popIn(900, animate, play = play))
    Spacer(modifier = Modifier.height(10.dp))
    WelcomeFeature(ClayArt.xp, stringResource(R.string.feature_target), Modifier.popIn(990, animate, play = play))
    Spacer(modifier = Modifier.height(10.dp))
    WelcomeFeature(ClayArt.streak, stringResource(R.string.feature_progress), Modifier.popIn(1080, animate, play = play))
}

@Composable
private fun WelcomeCta(onStartClick: () -> Unit, animate: Boolean, play: Boolean) {
    ClayButton(
        text = stringResource(R.string.start_button),
        onClick = onStartClick,
        modifier = Modifier.fillMaxWidth().popIn(1220, animate, rise = 40.dp, play = play),
        height = 56.dp
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        stringResource(R.string.start_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.popIn(1300, animate, play = play)
    )
}

@Composable
private fun WelcomeFeature(@DrawableRes art: Int, text: String, modifier: Modifier = Modifier) {
    ClayCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ClayImage(art, 48.dp)
            Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        }
    }
}

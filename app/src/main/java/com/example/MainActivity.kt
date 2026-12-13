package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.core.i18n.LocalStrings
import com.example.ruhzena.core.i18n.stringsFor
import com.example.ruhzena.data.cloud.FirebaseAuthHelper
import com.example.ruhzena.ui.NotificationDeepLink
import com.example.ruhzena.ui.RuhZenaApp
import com.example.ruhzena.ui.RuhZenaViewModel
import com.example.ruhzena.ui.screens.GoogleAuthGateScreen
import com.example.ui.theme.RuhZenaTheme
import com.example.ui.theme.RuhZenaThemeMode
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "AppCheckInit"
private const val AUTH_PREFS_NAME = "ruhzena_auth_prefs"
private const val KEY_GUEST_MODE_ENABLED = "guest_mode_enabled"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainActivity : ComponentActivity() {
    private val deepLinkState = mutableStateOf<NotificationDeepLink?>(null)
    private var deepLinkNonce by mutableIntStateOf(0)

    private fun extractDeepLink(incoming: Intent?): NotificationDeepLink? {
        if (incoming == null) return null
        val cancelNotifId = incoming.getIntExtra("cancel_notification_id", -1)
        if (cancelNotifId > 0) {
            runCatching {
                androidx.core.app.NotificationManagerCompat.from(this).cancel(cancelNotifId)
            }
        }
        val reminderType = incoming.getStringExtra("reminder_type").orEmpty()
        val hikmahId = incoming.getIntExtra("hikmah_id", -1).takeIf { it > 0 }
        val openMute = incoming.getBooleanExtra("open_mute_picker", false)
        val openHydration = incoming.getBooleanExtra("open_hydration", false)
        val audioSource = incoming.getStringExtra("open_audio_source").orEmpty()
        if (reminderType.isBlank() && hikmahId == null && !openMute && !openHydration && audioSource.isBlank()) {
            return null
        }
        deepLinkNonce += 1
        return NotificationDeepLink(
            nonce = deepLinkNonce,
            reminderType = reminderType,
            hikmahId = hikmahId,
            openMutePicker = openMute,
            openHydration = openHydration,
            openAudioSource = audioSource
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLink(intent)?.let { deepLinkState.value = it }
    }

    private fun requestHighestRefreshRate() {
        runCatching {
            val activeDisplay = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val currentMode = activeDisplay.mode
            val bestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
            if (bestMode != null && bestMode.refreshRate > 61f) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                attrs.preferredRefreshRate = bestMode.refreshRate
                window.attributes = attrs
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        requestHighestRefreshRate()
        deepLinkState.value = extractDeepLink(intent)

        val authPrefs = getSharedPreferences(AUTH_PREFS_NAME, Context.MODE_PRIVATE)
        val openedFromDeepLink = deepLinkState.value != null
        val startedOffline = (application as? com.example.ruhzena.RuhZenaApplication)
            ?.connectivityMonitor?.isOnline?.value == false

        setContent {
            val authFlow = remember { FirebaseAuthHelper.authStateFlow() }
            val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
            val activityScope = rememberCoroutineScope()
            var guestModeEnabled by remember {
                mutableStateOf(authPrefs.getBoolean(KEY_GUEST_MODE_ENABLED, false) || startedOffline)
            }
            var suppressAutoSignIn by remember { mutableStateOf(false) }
            var showBrandSplash by remember { mutableStateOf(!openedFromDeepLink) }

            LaunchedEffect(Unit) {
                if (showBrandSplash) {
                    delay(1050L)
                    showBrandSplash = false
                }
            }

            val activeUser = currentUser
            val currentDeepLink by deepLinkState

            Box(modifier = Modifier.fillMaxSize()) {
                if (activeUser == null && !guestModeEnabled) {
                    RuhZenaTheme(
                        themeMode = RuhZenaThemeMode.DARK_GLASS,
                        isBangla = false,
                        fontScale = 1.0f,
                        reducedMotion = false
                    ) {
                        val hostView = LocalView.current
                        SideEffect {
                            val controller = WindowCompat.getInsetsController(window, hostView)
                            controller.isAppearanceLightStatusBars = false
                            controller.isAppearanceLightNavigationBars = false
                        }
                        GoogleAuthGateScreen(
                            autoAttemptSignIn = !suppressAutoSignIn && !showBrandSplash,
                            onContinueWithoutSignIn = {
                                authPrefs.edit().putBoolean(KEY_GUEST_MODE_ENABLED, true).apply()
                                guestModeEnabled = true
                            }
                        )
                    }
                } else {
                    val sessionKey = activeUser?.uid ?: "local_guest"
                    key(sessionKey) {
                        val viewModel: RuhZenaViewModel = viewModel(key = sessionKey)
                        val lifecycleOwner = LocalLifecycleOwner.current
                        DisposableEffect(lifecycleOwner, viewModel) {
                            val observer = LifecycleEventObserver { _, event ->
                                if (event == Lifecycle.Event.ON_STOP) {
                                    viewModel.stopNonQuranAudioOnBackground()
                                }
                            }
                            lifecycleOwner.lifecycle.addObserver(observer)
                            onDispose {
                                lifecycleOwner.lifecycle.removeObserver(observer)
                            }
                        }
                        remember(activeUser?.uid) {
                            viewModel.prepareCloudRestoreIfNeeded(activeUser?.uid)
                            activeUser?.uid
                        }
                        LaunchedEffect(activeUser?.uid) {
                            if (activeUser != null) {
                                suppressAutoSignIn = false
                                authPrefs.edit().putBoolean(KEY_GUEST_MODE_ENABLED, false).apply()
                                guestModeEnabled = false
                                viewModel.bindAuthenticatedUser(
                                    uid = activeUser.uid,
                                    displayName = activeUser.displayName,
                                    email = activeUser.email
                                )
                            } else {
                                viewModel.clearAuthenticatedUser()
                            }
                        }

                        val themeLocale by viewModel.themeLocaleState.collectAsStateWithLifecycle()
                        val activeLang = themeLocale.language
                        val localizedStrings = remember(activeLang) { stringsFor(activeLang) }
                        val themeMode = remember(themeLocale.themeMode) { RuhZenaThemeMode.fromId(themeLocale.themeMode) }
                        val layoutDirection = if (activeLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                        val hostView = LocalView.current
                        val useLightSystemBars = !showBrandSplash && themeMode == RuhZenaThemeMode.LIGHT_GLASS

                        SideEffect {
                            val controller = WindowCompat.getInsetsController(window, hostView)
                            controller.isAppearanceLightStatusBars = useLightSystemBars
                            controller.isAppearanceLightNavigationBars = useLightSystemBars
                        }

                        CompositionLocalProvider(
                            LocalAppLanguage provides activeLang,
                            LocalStrings provides localizedStrings,
                            LocalLayoutDirection provides layoutDirection
                        ) {
                            RuhZenaTheme(
                                themeMode = themeMode,
                                isBangla = activeLang == AppLanguage.BANGLA,
                                fontScale = themeLocale.uiFontScale,
                                reducedMotion = themeLocale.reducedMotion
                            ) {
                                RuhZenaApp(
                                    viewModel = viewModel,
                                    pendingDeepLink = currentDeepLink,
                                    onConsumedDeepLink = { deepLinkState.value = null },
                                    isSignedIn = activeUser != null,
                                    signedInUserName = activeUser?.displayName ?: themeLocale.userName,
                                    signedInUserEmail = activeUser?.email.orEmpty(),
                                    onSignOut = {
                                        activityScope.launch {
                                            suppressAutoSignIn = true
                                            authPrefs.edit().putBoolean(KEY_GUEST_MODE_ENABLED, false).apply()
                                            guestModeEnabled = false
                                            viewModel.prepareForSignOut()
                                            FirebaseAuthHelper.signOut(this@MainActivity)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Branded Open / Loading Splash Screen using the full RuhZena emblem + wordmark logo
                AnimatedVisibility(
                    visible = showBrandSplash,
                    exit = fadeOut(animationSpec = tween(360, easing = FastOutSlowInEasing))
                ) {
                    RuhZenaBrandSplashOverlay()
                }
            }
        }
    }
}

@Composable
private fun RuhZenaBrandSplashOverlay() {
    val logoAlpha = remember { Animatable(0.88f) }
    val logoScale = remember { Animatable(0.96f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
        launch { logoScale.animateTo(1f, tween(460, easing = FastOutSlowInEasing)) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0E1D1B),
                        Color(0xFF08100E),
                        Color(0xFF060B0A)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ruhzena_brand_splash),
                contentDescription = "RuhZena",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .widthIn(min = 180.dp, max = 260.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            )
        }
    }
}

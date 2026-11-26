package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.MutedSlate
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun AdMobBannerStrip(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    val isInspection = LocalInspectionMode.current
    if (isInspection) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .border(0.5.dp, DividerGray)
                .testTag("admob_bottom_banner_preview"),
            color = CardWhite
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(CardWhite),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Google AdMob Banner",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }
        }
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var adLoaded by remember(adUnitId) { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(0.5.dp, DividerGray)
            .testTag("admob_bottom_banner"),
        color = CardWhite,
        tonalElevation = 1.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            val adWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
            val adView = remember(adUnitId, adWidthDp) {
                runCatching {
                    AdView(context).apply {
                        this.adUnitId = adUnitId
                        val adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                            context,
                            adWidthDp
                        )
                        setAdSize(adaptiveSize)
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                adLoaded = true
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                adLoaded = false
                                Log.w("MimoDzAdMob", "Banner load failed (${error.code}): ${error.message}")
                            }
                        }
                        loadAd(AdRequest.Builder().build())
                    }
                }.onFailure { err ->
                    Log.w("MimoDzAdMob", "AdView creation skipped: ${err.message}")
                }.getOrNull()
            }

            if (adView != null) {
                DisposableEffect(lifecycleOwner, adView) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                            Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        runCatching { adView.destroy() }
                    }
                }

                AndroidView(
                    factory = { adView },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Stable
class AdMobInterstitialController(
    private val context: Context,
    private val adUnitId: String
) {
    private var loadedAd: InterstitialAd? = null
    private var isLoading: Boolean = false
    private var isShowing: Boolean = false
    private var enabled: Boolean = true

    fun updateEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        if (enabled && loadedAd == null && !isLoading) {
            preload()
        } else if (!enabled) {
            loadedAd = null
        }
    }

    fun preload() {
        if (!enabled || isLoading || loadedAd != null || adUnitId.isBlank()) return
        isLoading = true
        runCatching {
            InterstitialAd.load(
                context,
                adUnitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoading = false
                        loadedAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoading = false
                        loadedAd = null
                        Log.w("MimoDzAdMob", "Interstitial load failed (${error.code}): ${error.message}")
                    }
                }
            )
        }.onFailure { err ->
            isLoading = false
            loadedAd = null
            Log.w("MimoDzAdMob", "Interstitial preload skipped: ${err.message}")
        }
    }

    fun showIfReady(activity: Activity, onDismissed: () -> Unit = {}): Boolean {
        if (!enabled || isShowing) return false
        val ad = loadedAd ?: run {
            preload()
            return false
        }
        isShowing = true
        loadedAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                onDismissed()
                preload()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowing = false
                Log.w("MimoDzAdMob", "Interstitial show failed: ${error.message}")
                preload()
            }
        }
        return runCatching {
            ad.show(activity)
            true
        }.getOrElse { err ->
            isShowing = false
            Log.w("MimoDzAdMob", "Interstitial show exception: ${err.message}")
            preload()
            false
        }
    }
}

@Composable
fun rememberAdMobInterstitialController(
    enabled: Boolean,
    adUnitId: String
): AdMobInterstitialController {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val controller = remember(context, adUnitId) {
        AdMobInterstitialController(context.applicationContext, adUnitId)
    }
    LaunchedEffect(controller, enabled, isInspection) {
        if (!isInspection) {
            controller.updateEnabled(enabled)
        }
    }
    return controller
}

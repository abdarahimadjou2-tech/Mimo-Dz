package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.MutedSlate
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

object AdMobSdkCoordinator {
    private val started = AtomicBoolean(false)
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    fun initialize(appContext: Context) {
        if (!started.compareAndSet(false, true)) return
        runCatching {
            MobileAds.initialize(appContext) {
                _isReady.value = true
            }
        }.onFailure { err ->
            Log.w("MimoDzAdMob", "MobileAds init deferred/skipped: ${err.message}")
        }
    }
}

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

    val isSdkReady by AdMobSdkCoordinator.isReady.collectAsStateWithLifecycle()
    if (!isSdkReady) return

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
            val adView = remember(adUnitId) {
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

private object AdMobNativeAdCache {
    private val cache = LinkedHashMap<String, NativeAd>(4, 0.75f, true)

    @Synchronized
    fun get(adUnitId: String): NativeAd? = cache[adUnitId]

    @Synchronized
    fun put(adUnitId: String, ad: NativeAd) {
        val previous = cache.put(adUnitId, ad)
        if (previous != null && previous !== ad) {
            runCatching { previous.destroy() }
        }
        while (cache.size > 3) {
            val eldestKey = cache.entries.firstOrNull()?.key ?: break
            val removed = cache.remove(eldestKey)
            runCatching { removed?.destroy() }
        }
    }
}

@Composable
fun AdMobNativeAdCard(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    if (adUnitId.isBlank()) return
    val isInspection = LocalInspectionMode.current
    if (isInspection) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .testTag("admob_native_ad_preview"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "إعلان AdMob مدمج",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSlate
                )
            }
        }
        return
    }

    val isSdkReady by AdMobSdkCoordinator.isReady.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var nativeAd by remember(adUnitId) { mutableStateOf(AdMobNativeAdCache.get(adUnitId)) }

    DisposableEffect(context.applicationContext, adUnitId, isSdkReady) {
        var disposed = false
        val cached = AdMobNativeAdCache.get(adUnitId)
        if (cached != null) {
            nativeAd = cached
        } else if (isSdkReady) {
            runCatching {
                val appCtx = context.applicationContext
                val loader = AdLoader.Builder(appCtx, adUnitId)
                    .forNativeAd { loaded ->
                        if (disposed) {
                            AdMobNativeAdCache.put(adUnitId, loaded)
                        } else {
                            AdMobNativeAdCache.put(adUnitId, loaded)
                            nativeAd = loaded
                        }
                    }
                    .withAdListener(object : AdListener() {
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.w("MimoDzAdMob", "Native ad load failed (${error.code}): ${error.message}")
                        }
                    })
                    .withNativeAdOptions(
                        NativeAdOptions.Builder()
                            .setRequestCustomMuteThisAd(false)
                            .build()
                    )
                    .build()
                loader.loadAd(AdRequest.Builder().build())
            }.onFailure { err ->
                Log.w("MimoDzAdMob", "Native ad loader failed: ${err.message}")
            }
        }

        onDispose {
            disposed = true
        }
    }

    val loaded = nativeAd ?: return
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(0.8.dp, DividerGray, RoundedCornerShape(16.dp))
            .testTag("admob_native_ad_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            factory = { ctx ->
                val dp = { v: Int ->
                    TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP,
                        v.toFloat(),
                        ctx.resources.displayMetrics
                    ).toInt()
                }
                NativeAdView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    val root = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }

                    val header = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    val iconView = ImageView(ctx).apply {
                        layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply {
                            marginEnd = dp(10)
                        }
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                    val titleBox = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    }
                    val badgeView = TextView(ctx).apply {
                        text = "إعلان • Ad"
                        textSize = 10f
                        setTextColor(android.graphics.Color.parseColor("#1D4ED8"))
                    }
                    val headlineView = TextView(ctx).apply {
                        textSize = 15f
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                        setTextColor(android.graphics.Color.parseColor("#0F172A"))
                        maxLines = 2
                    }
                    val advertiserView = TextView(ctx).apply {
                        textSize = 11f
                        setTextColor(android.graphics.Color.parseColor("#64748B"))
                        maxLines = 1
                    }
                    titleBox.addView(badgeView)
                    titleBox.addView(headlineView)
                    titleBox.addView(advertiserView)
                    header.addView(iconView)
                    header.addView(titleBox)
                    root.addView(header)

                    val bodyView = TextView(ctx).apply {
                        textSize = 13f
                        setTextColor(android.graphics.Color.parseColor("#334155"))
                        maxLines = 3
                        setPadding(0, dp(8), 0, dp(8))
                    }
                    root.addView(bodyView)

                    val mediaView = MediaView(ctx).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(168)
                        ).apply {
                            bottomMargin = dp(8)
                        }
                    }
                    root.addView(mediaView)

                    val ctaView = Button(ctx).apply {
                        isAllCaps = false
                        setBackgroundColor(android.graphics.Color.parseColor("#1D4ED8"))
                        setTextColor(android.graphics.Color.WHITE)
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }
                    root.addView(ctaView)

                    addView(root)
                    this.iconView = iconView
                    this.headlineView = headlineView
                    this.advertiserView = advertiserView
                    this.bodyView = bodyView
                    this.mediaView = mediaView
                    this.callToActionView = ctaView
                }
            },
            update = { adView ->
                val iconImg = adView.iconView as? ImageView
                val headlineTxt = adView.headlineView as? TextView
                val advertiserTxt = adView.advertiserView as? TextView
                val bodyTxt = adView.bodyView as? TextView
                val media = adView.mediaView
                val ctaBtn = adView.callToActionView as? Button

                headlineTxt?.text = loaded.headline.orEmpty()
                if (!loaded.advertiser.isNullOrBlank()) {
                    advertiserTxt?.visibility = android.view.View.VISIBLE
                    advertiserTxt?.text = loaded.advertiser
                } else {
                    advertiserTxt?.visibility = android.view.View.GONE
                }
                if (!loaded.body.isNullOrBlank()) {
                    bodyTxt?.visibility = android.view.View.VISIBLE
                    bodyTxt?.text = loaded.body
                } else {
                    bodyTxt?.visibility = android.view.View.GONE
                }
                if (loaded.icon?.drawable != null) {
                    iconImg?.visibility = android.view.View.VISIBLE
                    iconImg?.setImageDrawable(loaded.icon?.drawable)
                } else {
                    iconImg?.visibility = android.view.View.GONE
                }
                val mc = loaded.mediaContent
                if (mc != null) {
                    media?.visibility = android.view.View.VISIBLE
                    media?.mediaContent = mc
                } else {
                    media?.visibility = android.view.View.GONE
                }
                if (!loaded.callToAction.isNullOrBlank()) {
                    ctaBtn?.visibility = android.view.View.VISIBLE
                    ctaBtn?.text = loaded.callToAction
                } else {
                    ctaBtn?.visibility = android.view.View.GONE
                }
                adView.setNativeAd(loaded)
            }
        )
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
    val isSdkReady by AdMobSdkCoordinator.isReady.collectAsStateWithLifecycle()
    val controller = remember(context, adUnitId) {
        AdMobInterstitialController(context.applicationContext, adUnitId)
    }
    LaunchedEffect(controller, enabled, isSdkReady, isInspection) {
        if (!isInspection) {
            controller.updateEnabled(enabled && isSdkReady)
        }
    }
    return controller
}

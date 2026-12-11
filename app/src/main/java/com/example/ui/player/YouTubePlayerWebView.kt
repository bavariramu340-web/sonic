package com.example.ui.player

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import java.io.File

/**
 * Custom WebView that keeps the Chromium media pipeline alive when the screen turns off
 * or the window temporarily goes non-visible while Background Audio Mode is enabled.
 */
@SuppressLint("ViewConstructor")
private class BackgroundAwareWebView(
    context: Context,
    private val shouldKeepAliveInBackground: () -> Boolean
) : WebView(context) {
    override fun onWindowVisibilityChanged(visibility: Int) {
        if (visibility != View.VISIBLE && shouldKeepAliveInBackground()) {
            super.onWindowVisibilityChanged(View.VISIBLE)
        } else {
            super.onWindowVisibilityChanged(visibility)
        }
    }

    override fun dispatchWindowVisibilityChanged(visibility: Int) {
        if (visibility != View.VISIBLE && shouldKeepAliveInBackground()) {
            super.dispatchWindowVisibilityChanged(View.VISIBLE)
        } else {
            super.dispatchWindowVisibilityChanged(visibility)
        }
    }
}

class YouTubePlayerBridge {
    private var webView: WebView? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    var isReady: Boolean = false
        internal set

    internal fun attach(view: WebView) {
        webView = view
    }

    internal fun detach() {
        webView = null
        isReady = false
    }

    fun play() = evalJs("if (window.sonicPlay) window.sonicPlay();")
    fun pause() = evalJs("if (window.sonicPause) window.sonicPause();")
    fun stop() = evalJs("if (window.sonicStop) window.sonicStop();")
    fun seekTo(seconds: Int) = evalJs("if (window.sonicSeek) window.sonicSeek($seconds);")
    fun setPlaybackRate(rate: Float) = evalJs("if (window.sonicSetSpeed) window.sonicSetSpeed($rate);")
    fun refreshVideoSurface() = evalJs("if (window.sonicRefreshSurface) window.sonicRefreshSurface();")

    fun loadVideo(videoId: String, autoPlay: Boolean) {
        val safeId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
        evalJs("if (window.sonicLoad) window.sonicLoad('$safeId', ${if (autoPlay) "true" else "false"});")
    }

    private fun evalJs(script: String) {
        mainHandler.post {
            webView?.evaluateJavascript(script, null)
        }
    }
}

/**
 * Single persistent WebView controller that survives LazyColumn scrolling, screen lock,
 * and NavHost transitions without tearing down audio/playback.
 */
class YouTubeWebViewController(
    private val bridge: YouTubePlayerBridge
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var webView: WebView? = null
    private val visibleHostStack = mutableListOf<Pair<String, FrameLayout>>()
    private var fallbackContainer: FrameLayout? = null
    private var loadedVideoId: String = ""
    private var backgroundAudioAllowed: Boolean = true
    private var desiredShouldPlay: Boolean = false
    private var suppressPauseUntilMs: Long = 0L

    private fun hostPriority(hostId: String): Int = when {
        hostId.startsWith("cinema") -> 3
        hostId.startsWith("now_playing") -> 2
        else -> 1
    }

    private fun currentTopVisibleContainer(): FrameLayout? {
        return visibleHostStack.asReversed().maxByOrNull { hostPriority(it.first) }?.second
    }

    var isPlayerReady by mutableStateOf(false)
        private set

    private var onReadyCb: () -> Unit = {}
    private var onStateCb: (Int) -> Unit = {}
    private var onProgressCb: (Int, Int) -> Unit = { _, _ -> }
    private var onAdStateCb: (Boolean) -> Unit = {}
    private var onErrorCb: (Int, String) -> Unit = { _, _ -> }
    private var onFullScreenRequestCb: (Boolean) -> Unit = {}

    fun updateBackgroundAudioAllowed(allowed: Boolean) {
        backgroundAudioAllowed = allowed
    }

    fun updateCallbacks(
        onPlayerReady: () -> Unit,
        onStateChanged: (Int) -> Unit,
        onProgress: (Int, Int) -> Unit,
        onAdStateChanged: (Boolean) -> Unit,
        onPlayerError: (Int, String) -> Unit,
        onFullScreenRequest: (Boolean) -> Unit = {}
    ) {
        onReadyCb = onPlayerReady
        onStateCb = onStateChanged
        onProgressCb = onProgress
        onAdStateCb = onAdStateChanged
        onErrorCb = onPlayerError
        onFullScreenRequestCb = onFullScreenRequest
    }

    fun syncPlayback(videoId: String, shouldPlay: Boolean) {
        desiredShouldPlay = shouldPlay
        if (!isPlayerReady || videoId.isBlank()) return
        if (loadedVideoId != videoId) {
            loadedVideoId = videoId
            if (shouldPlay) {
                suppressPauseUntilMs = SystemClock.elapsedRealtime() + 2400L
            }
            bridge.loadVideo(videoId, shouldPlay)
        } else if (shouldPlay) {
            suppressPauseUntilMs = SystemClock.elapsedRealtime() + 1800L
            bridge.play()
        } else {
            suppressPauseUntilMs = 0L
            bridge.pause()
        }
    }

    fun syncPlaybackSpeed(speed: Float) {
        if (!isPlayerReady) return
        bridge.setPlaybackRate(speed)
    }

    private fun prepareWebViewCacheDirs(appContext: Context) {
        runCatching {
            val baseCache = appContext.cacheDir
            val segments = listOf("WebView", "Default", "HTTP Cache", "Code Cache")
            var current = baseCache
            for (segment in segments) {
                current = File(current, segment)
                if (current.exists() && !current.isDirectory) {
                    current.delete()
                }
                if (!current.exists()) {
                    current.mkdirs()
                }
            }
            listOf("wasm", "js").forEach { sub ->
                val target = File(current, sub)
                if (target.exists() && !target.isDirectory) {
                    target.delete()
                }
                if (!target.exists()) {
                    target.mkdirs()
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun ensureWebView(
        context: Context,
        initialVideoId: String,
        initialAutoPlay: Boolean
    ): WebView {
        webView?.let { return it }

        val appContext = context.applicationContext
        prepareWebViewCacheDirs(appContext)
        val originUrl = "https://${appContext.packageName}.app"
        val created = BackgroundAwareWebView(appContext) {
            backgroundAudioAllowed
        }.apply {
            setBackgroundColor("#04091A".toColorInt())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
            }
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
                allowContentAccess = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            val webViewRef = this
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(webViewRef, true)
            }
            webChromeClient = object : WebChromeClient() {
                override fun getDefaultVideoPoster(): Bitmap {
                    return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    // Handled seamlessly inside AURASONIC's Cinema Full-Screen Player overlay
                    mainHandler.post {
                        onFullScreenRequestCb(true)
                        callback?.onCustomViewHidden()
                    }
                }

                override fun onHideCustomView() {
                    mainHandler.post {
                        onFullScreenRequestCb(false)
                    }
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        onErrorCb(
                            -1,
                            "Unable to load YouTube Player (${error?.description ?: "network error"}). Check internet or tap Open YouTube."
                        )
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    mainHandler.post {
                        val crashed = webView
                        if (crashed != null && (view == null || crashed === view)) {
                            bridge.detach()
                            (crashed.parent as? ViewGroup)?.removeView(crashed)
                            runCatching { crashed.destroy() }
                            webView = null
                            isPlayerReady = false
                            val activeVideo = loadedVideoId
                            val host = currentTopVisibleContainer() ?: fallbackContainer
                            if (host != null && activeVideo.isNotBlank()) {
                                val recreated = ensureWebView(host.context, activeVideo, desiredShouldPlay)
                                moveWebViewTo(recreated, host)
                            } else {
                                onErrorCb(-1, "Video renderer restarted. Tap Play or Open YouTube.")
                            }
                        }
                    }
                    return true
                }
            }

            addJavascriptInterface(
                object {
                    @JavascriptInterface
                    fun onReady() {
                        mainHandler.post {
                            isPlayerReady = true
                            bridge.isReady = true
                            loadedVideoId = initialVideoId
                            onReadyCb()
                        }
                    }

                    @JavascriptInterface
                    fun onStateChange(code: Int) {
                        mainHandler.post {
                            val withinGrace = SystemClock.elapsedRealtime() < suppressPauseUntilMs
                            if (code == 2 && desiredShouldPlay && withinGrace) {
                                // Ignore transient PAUSED fired during WebView reparenting or track switch
                                bridge.play()
                                return@post
                            }
                            if (code == 1 && !desiredShouldPlay) {
                                desiredShouldPlay = true
                            }
                            onStateCb(code)
                        }
                    }

                    @JavascriptInterface
                    fun onProgress(currentSec: Double, durationSec: Double) {
                        mainHandler.post {
                            onProgressCb(
                                currentSec.toInt().coerceAtLeast(0),
                                durationSec.toInt().coerceAtLeast(0)
                            )
                        }
                    }

                    @JavascriptInterface
                    fun onAdState(isAd: Boolean) {
                        mainHandler.post { onAdStateCb(isAd) }
                    }

                    @JavascriptInterface
                    fun onError(code: Int) {
                        val reason = when (code) {
                            2 -> "Invalid YouTube video ID."
                            5 -> "YouTube HTML5 player error."
                            100 -> "Video not found or removed."
                            101, 150 -> "Embedded playback restricted by video owner. Tap 'Open YouTube' or choose another track."
                            152, 153 -> "YouTube embed blocked by network/origin rules. Tap 'Open YouTube' to watch directly."
                            else -> "YouTube player error (code $code)."
                        }
                        mainHandler.post { onErrorCb(code, reason) }
                    }
                },
                "SonicBridge"
            )

            bridge.attach(this)
            loadedVideoId = initialVideoId
            loadDataWithBaseURL(
                "$originUrl/",
                buildYouTubeIFrameHtml(
                    initialVideoId = initialVideoId,
                    autoPlay = initialAutoPlay,
                    originUrl = originUrl
                ),
                "text/html",
                "UTF-8",
                null
            )
        }
        webView = created
        return created
    }

    fun attachToVisibleContainer(
        hostId: String,
        container: FrameLayout,
        videoId: String,
        shouldPlay: Boolean
    ) {
        visibleHostStack.removeAll { it.second === container || it.first == hostId }
        visibleHostStack.add(hostId to container)
        val wv = ensureWebView(container.context, videoId, shouldPlay)
        val target = currentTopVisibleContainer() ?: container
        moveWebViewTo(wv, target)
    }

    fun attachToFallbackContainer(
        container: FrameLayout,
        videoId: String,
        shouldPlay: Boolean
    ) {
        fallbackContainer = container
        if (visibleHostStack.isEmpty()) {
            val wv = ensureWebView(container.context, videoId, shouldPlay)
            moveWebViewTo(wv, container)
        }
    }

    fun releaseVisibleHost(hostId: String, container: FrameLayout? = null) {
        val removed = if (container != null) {
            visibleHostStack.removeAll { it.second === container }
        } else {
            visibleHostStack.removeAll { it.first == hostId }
        }
        if (!removed) return
        val wv = webView ?: return
        val nextTarget = currentTopVisibleContainer() ?: fallbackContainer ?: return
        moveWebViewTo(wv, nextTarget)
    }

    private fun moveWebViewTo(wv: WebView, target: FrameLayout) {
        if (wv.parent === target) {
            wv.visibility = View.VISIBLE
            wv.alpha = 1f
            wv.requestLayout()
            bridge.refreshVideoSurface()
            return
        }
        if (desiredShouldPlay) {
            suppressPauseUntilMs = SystemClock.elapsedRealtime() + 2000L
        }
        (wv.parent as? ViewGroup)?.removeView(wv)
        target.removeAllViews()
        target.addView(
            wv,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        wv.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        wv.visibility = View.VISIBLE
        wv.alpha = 1f
        wv.onResume()
        wv.resumeTimers()
        target.requestLayout()
        wv.requestLayout()
        wv.invalidate()
        bridge.refreshVideoSurface()
        mainHandler.postDelayed({
            target.requestLayout()
            wv.requestLayout()
            wv.invalidate()
            bridge.refreshVideoSurface()
            if (desiredShouldPlay && isPlayerReady) bridge.play()
        }, 120L)
        mainHandler.postDelayed({
            bridge.refreshVideoSurface()
            if (desiredShouldPlay && isPlayerReady) bridge.play()
        }, 420L)
    }

    fun destroy() {
        bridge.detach()
        fallbackContainer?.removeAllViews()
        fallbackContainer = null
        visibleHostStack.clear()
        webView?.let { wv ->
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.stopLoading()
            wv.destroy()
        }
        webView = null
        isPlayerReady = false
        loadedVideoId = ""
    }
}

@Composable
fun YouTubePlayerHost(
    hostId: String,
    isFallbackHost: Boolean,
    videoId: String,
    shouldPlay: Boolean,
    controller: YouTubeWebViewController,
    modifier: Modifier = Modifier
) {
    val latestVideoId by rememberUpdatedState(videoId)
    val latestShouldPlay by rememberUpdatedState(shouldPlay)
    var hostContainer by remember { mutableStateOf<FrameLayout?>(null) }

    DisposableEffect(hostId, isFallbackHost) {
        onDispose {
            if (!isFallbackHost) {
                controller.releaseVisibleHost(hostId, hostContainer)
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            FrameLayout(context).apply {
                hostContainer = this
                setBackgroundColor("#04091A".toColorInt())
                if (isFallbackHost) {
                    controller.attachToFallbackContainer(this, latestVideoId, latestShouldPlay)
                } else {
                    controller.attachToVisibleContainer(hostId, this, latestVideoId, latestShouldPlay)
                }
            }
        },
        update = { container ->
            hostContainer = container
            if (isFallbackHost) {
                controller.attachToFallbackContainer(container, latestVideoId, latestShouldPlay)
            } else {
                controller.attachToVisibleContainer(hostId, container, latestVideoId, latestShouldPlay)
            }
        }
    )
}

@Composable
fun YouTubeSyncEffect(
    videoId: String,
    shouldPlay: Boolean,
    playbackSpeed: Float = 1.0f,
    backgroundAudioAllowed: Boolean,
    controller: YouTubeWebViewController,
    onPlayerReady: () -> Unit,
    onStateChanged: (Int) -> Unit,
    onProgress: (Int, Int) -> Unit,
    onAdStateChanged: (Boolean) -> Unit,
    onPlayerError: (Int, String) -> Unit,
    onFullScreenRequest: (Boolean) -> Unit = {}
) {
    controller.updateBackgroundAudioAllowed(backgroundAudioAllowed)
    controller.updateCallbacks(
        onPlayerReady = onPlayerReady,
        onStateChanged = onStateChanged,
        onProgress = onProgress,
        onAdStateChanged = onAdStateChanged,
        onPlayerError = onPlayerError,
        onFullScreenRequest = onFullScreenRequest
    )

    LaunchedEffect(videoId, shouldPlay, controller.isPlayerReady) {
        controller.syncPlayback(videoId, shouldPlay)
    }

    LaunchedEffect(playbackSpeed, controller.isPlayerReady, videoId) {
        controller.syncPlaybackSpeed(playbackSpeed)
    }
}

private fun buildYouTubeIFrameHtml(
    initialVideoId: String,
    autoPlay: Boolean,
    originUrl: String
): String {
    val safeId = initialVideoId.replace(Regex("[^A-Za-z0-9_-]"), "")
    val autoFlag = if (autoPlay) 1 else 0
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <style>
            html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000000; overflow: hidden; }
            #player { position: fixed; inset: 0; width: 100%; height: 100%; border: 0; display: block; }
          </style>
        </head>
        <body>
          <iframe
            id="player"
            src="https://www.youtube.com/embed/$safeId?enablejsapi=1&autoplay=$autoFlag&controls=1&rel=0&playsinline=1&fs=1&origin=$originUrl"
            referrerpolicy="strict-origin-when-cross-origin"
            allow="autoplay; encrypted-media; picture-in-picture; fullscreen"
            allowfullscreen>
          </iframe>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var player = null;
            var progressTimer = null;
            var expectedVideoId = '$safeId';
            var lastAdState = false;
            var initialAutoPlay = ${if (autoPlay) "true" else "false"};

            function ensureUnmutedAndLoud() {
              if (!player) return;
              try {
                if (player.isMuted && player.isMuted()) player.unMute();
                if (player.setVolume) player.setVolume(100);
              } catch (e) {}
            }

            function checkAdStatus() {
              if (!player || !player.getVideoData) return;
              try {
                var data = player.getVideoData();
                var activeId = data && data.video_id ? data.video_id : '';
                var isAd = Boolean(activeId && expectedVideoId && activeId !== expectedVideoId);
                if (isAd !== lastAdState) {
                  lastAdState = isAd;
                  SonicBridge.onAdState(isAd);
                }
              } catch (e) {}
            }

            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                events: {
                  onReady: function() {
                    ensureUnmutedAndLoud();
                    SonicBridge.onReady();
                    if (initialAutoPlay && player.playVideo) {
                      try { player.playVideo(); } catch (e) {}
                    }
                    if (progressTimer) clearInterval(progressTimer);
                    var hiddenTicks = 0;
                    progressTimer = setInterval(function() {
                      if (player && player.getCurrentTime && player.getDuration) {
                        try {
                          if (document.hidden) {
                            hiddenTicks = (hiddenTicks + 1) % 3;
                            if (hiddenTicks !== 0) return;
                          } else {
                            hiddenTicks = 0;
                          }
                          checkAdStatus();
                          SonicBridge.onProgress(player.getCurrentTime() || 0, player.getDuration() || 0);
                        } catch (e) {}
                      }
                    }, 1000);
                  },
                  onStateChange: function(e) {
                    if (e.data === 1) ensureUnmutedAndLoud();
                    checkAdStatus();
                    SonicBridge.onStateChange(e.data);
                  },
                  onError: function(e) {
                    SonicBridge.onError(e.data);
                  }
                }
              });
            }

            window.sonicPlay = function() {
              ensureUnmutedAndLoud();
              if (!player) return;
              try {
                var st = player.getPlayerState ? player.getPlayerState() : -1;
                if (st === -1 && expectedVideoId && player.loadVideoById) {
                  player.loadVideoById(expectedVideoId);
                } else if (player.playVideo) {
                  player.playVideo();
                }
              } catch (e) {}
            };
            window.sonicPause = function() {
              if (player && player.pauseVideo) player.pauseVideo();
            };
            window.sonicStop = function() {
              if (!player) return;
              try {
                if (player.pauseVideo) player.pauseVideo();
                if (player.seekTo) player.seekTo(0, true);
              } catch (e) {}
            };
            window.sonicSeek = function(sec) {
              if (player && player.seekTo) player.seekTo(sec, true);
            };
            window.sonicSetSpeed = function(rate) {
              if (player && player.setPlaybackRate) {
                try { player.setPlaybackRate(rate); } catch (e) {}
              }
            };
            window.sonicRefreshSurface = function() {
              try {
                window.dispatchEvent(new Event('resize'));
                var w = window.innerWidth || document.documentElement.clientWidth;
                var h = window.innerHeight || document.documentElement.clientHeight;
                if (player && player.setSize && w > 0 && h > 0) {
                  player.setSize(w, h);
                }
              } catch (e) {}
            };
            window.sonicLoad = function(id, autoPlay) {
              expectedVideoId = id;
              initialAutoPlay = Boolean(autoPlay);
              if (lastAdState) {
                lastAdState = false;
                SonicBridge.onAdState(false);
              }
              if (!player) return;
              ensureUnmutedAndLoud();
              if (autoPlay && player.loadVideoById) {
                player.loadVideoById(id);
              } else if (player.cueVideoById) {
                player.cueVideoById(id);
              }
            };
          </script>
        </body>
        </html>
    """.trimIndent()
}

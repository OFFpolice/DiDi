package com.offpolice.didi.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.offpolice.didi.adblock.AdBlockEngine
import com.offpolice.didi.model.WebTab
import com.offpolice.didi.util.DownloadHelper

// Modern Chromium Mobile User Agents
const val CHROMIUM_MOBILE_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Mobile Safari/537.36 DiDi/1.0"
const val CHROMIUM_DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36 DiDi/1.0"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewContainer(
    tab: WebTab,
    isAdBlockerEnabled: Boolean,
    onUrlChanged: (String) -> Unit,
    onTitleChanged: (String) -> Unit,
    onProgressChanged: (Int, Boolean) -> Unit,
    onFaviconChanged: (Bitmap?) -> Unit,
    onNavigationStateChanged: (canGoBack: Boolean, canGoForward: Boolean, isSecure: Boolean) -> Unit,
    onAdBlocked: () -> Unit,
    onFindMatchesUpdated: (Int, Int) -> Unit,
    onShowImageContextMenu: (imageUrl: String, linkUrl: String?, title: String?, altText: String?) -> Unit,
    onShowLinkContextMenu: (linkUrl: String, title: String?, linkText: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // File Chooser Callback State for <input type="file">
    var fileChooserCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        fileChooserCallback?.onReceiveValue(uris.toTypedArray())
        fileChooserCallback = null
    }

    // Fullscreen Custom View state for HTML5/YouTube video
    var customVideoView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    // Start Safe Browsing if supported by Chromium Engine
    LaunchedEffect(Unit) {
        if (WebViewFeature.isFeatureSupported(WebViewFeature.START_SAFE_BROWSING)) {
            WebViewCompat.startSafeBrowsing(context.applicationContext) { _ -> }
        }
    }

    val webView = remember(tab.id) {
        tab.webView ?: WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            tab.webView = this

            // Hardware Acceleration for smooth rendering
            setLayerType(View.LAYER_TYPE_HARDWARE, null)

            // Configure modern Chromium WebSettings
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = false
                defaultTextEncodingName = "UTF-8"
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                // Chromium Mobile vs Desktop User Agent
                userAgentString = if (tab.isDesktopMode) {
                    CHROMIUM_DESKTOP_USER_AGENT
                } else {
                    CHROMIUM_MOBILE_USER_AGENT
                }

                // Cache & Incognito handling
                if (tab.isIncognito) {
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    setSaveFormData(false)
                } else {
                    cacheMode = WebSettings.LOAD_DEFAULT
                }

                // Dark mode support if available
                if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                    WebSettingsCompat.setAlgorithmicDarkeningAllowed(this, true)
                }
            }

            // Cookie isolation
            val cookieManager = CookieManager.getInstance()
            if (tab.isIncognito) {
                cookieManager.setAcceptThirdPartyCookies(this, false)
            } else {
                cookieManager.setAcceptCookie(true)
                cookieManager.setAcceptThirdPartyCookies(this, true)
            }

            // Download listener with DiDi DownloadHelper (saves to Download/DiDi/download and updates Gallery)
            setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
                DownloadHelper.downloadViaDownloadManager(
                    context = context,
                    url = url,
                    userAgent = userAgent,
                    contentDisposition = contentDisposition,
                    mimeType = mimetype
                )
            }

            // Long Click Listener for Images & Links context menus
            isLongClickable = true
            setOnLongClickListener {
                val result = hitTestResult
                when (result.type) {
                    WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                        val imageUrl = result.extra ?: ""
                        val handler = android.os.Handler(android.os.Looper.getMainLooper()) { msg ->
                            val linkUrl = msg.data.getString("url")
                            val title = msg.data.getString("title")
                            val src = msg.data.getString("src")?.takeIf { it.isNotBlank() } ?: imageUrl
                            onShowImageContextMenu(src, linkUrl, title, null)
                            true
                        }
                        val msg = handler.obtainMessage()
                        requestFocusNodeHref(msg)
                        performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                        true
                    }
                    WebView.HitTestResult.IMAGE_TYPE -> {
                        val imageUrl = result.extra ?: ""
                        if (imageUrl.isNotBlank()) {
                            val handler = android.os.Handler(android.os.Looper.getMainLooper()) { msg ->
                                val title = msg.data.getString("title")
                                val alt = msg.data.getString("alt")
                                onShowImageContextMenu(imageUrl, null, title, alt)
                                true
                            }
                            val msg = handler.obtainMessage()
                            requestFocusNodeHref(msg)
                            performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                            true
                        } else {
                            false
                        }
                    }
                    WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
                        val linkUrl = result.extra ?: ""
                        if (linkUrl.isNotBlank()) {
                            val handler = android.os.Handler(android.os.Looper.getMainLooper()) { msg ->
                                val title = msg.data.getString("title")
                                val url = msg.data.getString("url")?.takeIf { it.isNotBlank() } ?: linkUrl
                                onShowLinkContextMenu(url, title, title)
                                true
                            }
                            val msg = handler.obtainMessage()
                            requestFocusNodeHref(msg)
                            performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                            true
                        } else {
                            false
                        }
                    }
                    WebView.HitTestResult.EMAIL_TYPE,
                    WebView.HitTestResult.PHONE_TYPE,
                    WebView.HitTestResult.GEO_TYPE -> {
                        val linkUrl = result.extra ?: ""
                        if (linkUrl.isNotBlank()) {
                            onShowLinkContextMenu(linkUrl, null, null)
                            performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }

            setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
                onFindMatchesUpdated(activeMatchOrdinal, numberOfMatches)
            }
        }
    }

    // Apply active user agent dynamically
    LaunchedEffect(tab.isDesktopMode) {
        webView.settings.userAgentString = if (tab.isDesktopMode) {
            CHROMIUM_DESKTOP_USER_AGENT
        } else {
            CHROMIUM_MOBILE_USER_AGENT
        }
    }

    // WebViewClient configuration
    webView.webViewClient = object : WebViewClient() {
        override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?
        ): WebResourceResponse? {
            val reqUrl = request?.url?.toString() ?: return null
            if (isAdBlockerEnabled && AdBlockEngine.isAd(reqUrl)) {
                view?.post { onAdBlocked() }
                return AdBlockEngine.createEmptyResponse()
            }
            return super.shouldInterceptRequest(view, request)
        }

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            val url = request?.url?.toString() ?: return false
            if (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("file://") || url.startsWith("about:")) {
                return false
            }
            return try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
                true
            } catch (e: Exception) {
                true
            }
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            url?.let {
                onUrlChanged(it)
                val isSec = it.startsWith("https://")
                onNavigationStateChanged(view?.canGoBack() == true, view?.canGoForward() == true, isSec)
            }
            onProgressChanged(15, true)
            favicon?.let { onFaviconChanged(it) }
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            onProgressChanged(100, false)
            url?.let {
                val isSec = it.startsWith("https://")
                onNavigationStateChanged(view?.canGoBack() == true, view?.canGoForward() == true, isSec)
            }

            if (isAdBlockerEnabled) {
                view?.evaluateJavascript(AdBlockEngine.AD_BLOCK_CSS_INJECTION_JS, null)
            }
        }
    }

    // Full Chromium WebChromeClient configuration
    webView.webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            onProgressChanged(newProgress, newProgress < 100)
            if (newProgress > 60 && isAdBlockerEnabled) {
                view?.evaluateJavascript(AdBlockEngine.AD_BLOCK_CSS_INJECTION_JS, null)
            }
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
            super.onReceivedTitle(view, title)
            title?.let { onTitleChanged(it) }
        }

        override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
            super.onReceivedIcon(view, icon)
            icon?.let { onFaviconChanged(it) }
        }

        // Fullscreen video support (YouTube, HTML5 Video)
        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
            customVideoView = view
            customViewCallback = callback
        }

        override fun onHideCustomView() {
            customViewCallback?.onCustomViewHidden()
            customVideoView = null
            customViewCallback = null
        }

        // File upload chooser (<input type="file">)
        override fun onShowFileChooser(
            webView: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>?,
            fileChooserParams: FileChooserParams?
        ): Boolean {
            fileChooserCallback?.onReceiveValue(null)
            fileChooserCallback = filePathCallback
            val mimeTypes = fileChooserParams?.acceptTypes?.filter { it.isNotBlank() }?.toTypedArray()
            val inputTypes = if (mimeTypes.isNullOrEmpty()) arrayOf("*/*") else mimeTypes
            fileChooserLauncher.launch(inputTypes)
            return true
        }

        // WebRTC Camera/Microphone permissions
        override fun onPermissionRequest(request: PermissionRequest?) {
            request?.grant(request.resources)
        }

        // Geolocation permissions
        override fun onGeolocationPermissionsShowPrompt(
            origin: String?,
            callback: GeolocationPermissions.Callback?
        ) {
            callback?.invoke(origin, true, false)
        }

        // JavaScript Alerts & Prompts
        override fun onJsAlert(
            view: WebView?,
            url: String?,
            message: String?,
            result: JsResult?
        ): Boolean {
            AlertDialog.Builder(context)
                .setTitle(tab.domain)
                .setMessage(message ?: "")
                .setPositiveButton("OK") { _, _ -> result?.confirm() }
                .setOnCancelListener { result?.cancel() }
                .show()
            return true
        }

        override fun onJsConfirm(
            view: WebView?,
            url: String?,
            message: String?,
            result: JsResult?
        ): Boolean {
            AlertDialog.Builder(context)
                .setTitle(tab.domain)
                .setMessage(message ?: "")
                .setPositiveButton("OK") { _, _ -> result?.confirm() }
                .setNegativeButton("Отмена") { _, _ -> result?.cancel() }
                .setOnCancelListener { result?.cancel() }
                .show()
            return true
        }

        override fun onJsPrompt(
            view: WebView?,
            url: String?,
            message: String?,
            defaultValue: String?,
            result: JsPromptResult?
        ): Boolean {
            val input = EditText(context).apply {
                setText(defaultValue ?: "")
            }
            AlertDialog.Builder(context)
                .setTitle(tab.domain)
                .setMessage(message ?: "")
                .setView(input)
                .setPositiveButton("OK") { _, _ -> result?.confirm(input.text.toString()) }
                .setNegativeButton("Отмена") { _, _ -> result?.cancel() }
                .setOnCancelListener { result?.cancel() }
                .show()
            return true
        }

        // Popup link handling
        override fun onCreateWindow(
            view: WebView?,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: Message?
        ): Boolean {
            val href = view?.hitTestResult?.extra
            if (!href.isNullOrBlank()) {
                view.loadUrl(href)
                return true
            }
            return super.onCreateWindow(view, isDialog, isUserGesture, resultMsg)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { webView },
            update = { wv ->
                if (!tab.isBlank && (wv.url == null || wv.url == "about:blank")) {
                    wv.loadUrl(tab.url)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Fullscreen video overlay
        customVideoView?.let { videoView ->
            AndroidView(
                factory = {
                    FrameLayout(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        addView(videoView)
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
        }
    }
}

object URLUtil {
    fun guessFileName(url: String, contentDisposition: String?, mimeType: String?): String {
        return android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType)
    }
}

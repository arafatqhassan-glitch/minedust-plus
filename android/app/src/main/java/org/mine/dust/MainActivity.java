package org.mine.dust;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.ServiceWorkerController;

public final class MainActivity extends Activity {
    private WebView webView;
    private static final String GAME_URL = "https://arafatqhassan-glitch.github.io/minedust/";
    private static final String CONNECTION_ERROR_URL = "file:///android_asset/connection_error.html";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        // Ask WebView and service workers to fetch current website files rather than
        // reusing stale HTTP cache entries from an earlier client session.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ServiceWorkerController.getInstance()
                    .getServiceWorkerWebSettings()
                    .setCacheMode(WebSettings.LOAD_NO_CACHE);
        }

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadsImagesAutomatically(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webView.clearCache(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                // A service worker can serve stale app bundles even when WebView's
                // normal HTTP cache is disabled. On the first website load, remove
                // its registrations and CacheStorage, then reload once from network.
                if (url != null && url.startsWith(GAME_URL)
                        && !url.contains("client_cache_cleaned=1")) {
                    String cleanupAndReload =
                            "(async function() {" +
                            "try {" +
                            "if ('serviceWorker' in navigator) {" +
                            "const registrations = await navigator.serviceWorker.getRegistrations();" +
                            "await Promise.all(registrations.map(r => r.unregister()));" +
                            "}" +
                            "if (window.caches && caches.keys) {" +
                            "const keys = await caches.keys();" +
                            "await Promise.all(keys.map(k => caches.delete(k)));" +
                            "}" +
                            "} catch (e) {}" +
                            "const next = new URL(location.href);" +
                            "next.searchParams.set('client_cache_cleaned', '1');" +
                            "location.replace(next.toString());" +
                            "})();";
                    view.evaluateJavascript(cleanupAndReload, null);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    view.stopLoading();
                    view.loadUrl(CONNECTION_ERROR_URL);
                }
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        setContentView(webView);

        // Always open the live website afresh. The timestamp also prevents a cached
        // copy of the website's entry page from being reused by an intermediary.
        webView.loadUrl(GAME_URL + "?client_refresh=" + System.currentTimeMillis());
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        if (webView != null) webView.saveState(state);
        super.onSaveInstanceState(state);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}

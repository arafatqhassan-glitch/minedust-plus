package org.mine.dust;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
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
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import android.os.Build;

public final class MainActivity extends Activity {
    private WebView webView;
    private FrameLayout root;
    private TextView status;
    private static final String GAME_URL = "https://arafatqhassan-glitch.github.io/minedust/";
    private static final String CONNECTION_ERROR_URL = "file:///android_asset/connection_error.html";
    private static final String PREFS = "minedust_plus_settings";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        showLauncher();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button button(String label, int bg, int fg) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(fg);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(bg));
        return b;
    }

    private void showLauncher() {
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(32, 34, 37));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(20), dp(24), dp(20));
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("M  MineDust Plus", 20, Color.rgb(240, 241, 244), true);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        Button settings = button("⚙ Settings", Color.rgb(48, 50, 54), Color.rgb(230, 232, 236));
        header.addView(settings);
        page.addView(header);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(62, 64, 69));
        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(-1, dp(1));
        lineLp.topMargin = dp(16);
        page.addView(line, lineLp);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        page.addView(center, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView eyebrow = text("YOUR GAME. YOUR WORLD.", 12, Color.rgb(174, 178, 186), true);
        eyebrow.setLetterSpacing(0.16f);
        center.addView(eyebrow);

        TextView title = text("MineDust Plus", 38, Color.rgb(236, 238, 241), true);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(12);
        center.addView(title, titleLp);

        TextView desc = text("A simple game launcher. Press Play when you're ready to jump in.", 15,
                Color.rgb(174, 178, 186), false);
        desc.setGravity(Gravity.CENTER);
        desc.setMaxWidth(dp(480));
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(-1, -2);
        descLp.topMargin = dp(10);
        center.addView(desc, descLp);

        status = text("Ready to launch", 13, Color.rgb(145, 149, 157), false);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.topMargin = dp(20);
        center.addView(status, statusLp);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        Button test = button("Test MineDust Plus", Color.rgb(48, 50, 54), Color.rgb(229, 231, 235));
        Button play = button("▶   PLAY", Color.rgb(207, 211, 217), Color.rgb(31, 33, 36));
        actions.addView(test);
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(-2, -2);
        playLp.leftMargin = dp(10);
        actions.addView(play, playLp);
        page.addView(actions);

        settings.setOnClickListener(v -> showSettings());
        test.setOnClickListener(v -> testWebsite());
        play.setOnClickListener(v -> launchGame());
        setContentView(root);
    }

    private void showSettings() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(10), dp(22), dp(6));

        TextView zoomLabel = text("WebView zoom: " + getPrefs().getInt("zoom", 100) + "%", 15,
                Color.WHITE, true);
        content.addView(zoomLabel);
        SeekBar zoom = new SeekBar(this);
        zoom.setMax(45);
        zoom.setProgress(getPrefs().getInt("zoom", 100) - 80);
        content.addView(zoom);
        zoom.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                zoomLabel.setText("WebView zoom: " + (progress + 80) + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        CheckBox clear = new CheckBox(this);
        clear.setText("Clear website cache when Play is pressed");
        clear.setTextColor(Color.WHITE);
        clear.setChecked(getPrefs().getBoolean("clear_cache", true));
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(-1, -2);
        checkLp.topMargin = dp(12);
        content.addView(clear, checkLp);

        TextView note = text("Cache clearing can make the first load slower. Streaming speed depends on your internet connection and the game server.", 12,
                Color.rgb(174, 178, 186), false);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-1, -2);
        noteLp.topMargin = dp(8);
        content.addView(note, noteLp);

        new AlertDialog.Builder(this)
                .setTitle("MineDust Plus Settings")
                .setView(content)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    getPrefs().edit()
                            .putInt("zoom", zoom.getProgress() + 80)
                            .putBoolean("clear_cache", clear.isChecked())
                            .apply();
                    Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private android.content.SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private void testWebsite() {
        if (status != null) status.setText("Checking MineDust website…");
        new Thread(() -> {
            String message;
            try {
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection)
                        new java.net.URL(GAME_URL).openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestMethod("GET");
                int code = connection.getResponseCode();
                message = (code >= 200 && code < 400)
                        ? "MineDust website is reachable."
                        : "Website returned HTTP " + code;
                connection.disconnect();
            } catch (Exception e) {
                message = "Could not connect to MineDust.";
            }
            final String result = message;
            runOnUiThread(() -> {
                if (status != null) status.setText(result);
            });
        }).start();
    }

    private void launchGame() {
        if (root != null) root.removeAllViews();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ServiceWorkerController.getInstance().getServiceWorkerWebSettings()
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
        settings.setTextZoom(getPrefs().getInt("zoom", 100));
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        if (getPrefs().getBoolean("clear_cache", true)) webView.clearCache(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url != null && url.startsWith(GAME_URL) && !url.contains("client_cache_cleaned=1")) {
                    String cleanup = "(async function(){try{if('serviceWorker'in navigator){const rs=await navigator.serviceWorker.getRegistrations();await Promise.all(rs.map(r=>r.unregister()));}if(window.caches&&caches.keys){const ks=await caches.keys();await Promise.all(ks.map(k=>caches.delete(k)));}}catch(e){}const u=new URL(location.href);u.searchParams.set('client_cache_cleaned','1');location.replace(u.toString());})();";
                    view.evaluateJavascript(cleanup, null);
                }
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    view.stopLoading();
                    view.loadUrl(CONNECTION_ERROR_URL);
                }
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        setContentView(webView);
        webView.loadUrl(GAME_URL + "?client_refresh=" + System.currentTimeMillis());
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else if (webView != null) showLauncher();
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

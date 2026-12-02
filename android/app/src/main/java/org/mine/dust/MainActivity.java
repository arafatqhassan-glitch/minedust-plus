package org.mine.dust;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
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

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MainActivity extends Activity {
    private WebView webView;
    private FrameLayout root;
    private String importedHtml; // memory-only: cleared automatically when app process restarts
    private String importedBaseUrl;
    private static final int REQUEST_IMPORT_HTML = 4107;
    private static final String GAME_URL = "https://arafatqhassan-glitch.github.io/minedust/";
    private static final String CONNECTION_ERROR_URL = "file:///android_asset/connection_error.html";
    private static final String PREFS = "minedust_plus_settings";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        applyImmersiveMode();
        showLauncher();
    }

    private void applyImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private TextView iconButton(String glyph, String description, int size) {
        TextView v = new TextView(this);
        v.setText(glyph);
        v.setTextSize(size);
        v.setTextColor(Color.rgb(224, 226, 230));
        v.setGravity(Gravity.CENTER);
        v.setContentDescription(description);
        v.setFocusable(true);
        v.setBackground(rounded(Color.rgb(44, 46, 50), 18));
        return v;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void showLauncher() {
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(29, 30, 33));

        TextView brand = label("minedust-plus", 20, Color.rgb(230, 232, 235), true);
        brand.setLetterSpacing(-0.02f);
        FrameLayout.LayoutParams brandLp = new FrameLayout.LayoutParams(-2, dp(58), Gravity.TOP | Gravity.LEFT);
        brandLp.leftMargin = dp(28);
        brandLp.topMargin = dp(14);
        root.addView(brand, brandLp);

        TextView settings = iconButton("⚙", "Settings", 25);
        FrameLayout.LayoutParams settingsLp = new FrameLayout.LayoutParams(dp(54), dp(54), Gravity.TOP | Gravity.RIGHT);
        settingsLp.rightMargin = dp(24);
        settingsLp.topMargin = dp(18);
        root.addView(settings, settingsLp);
        settings.setOnClickListener(v -> showSettings());

        TextView play = iconButton("▶", "Play", 23);
        play.setTextColor(Color.rgb(31, 32, 35));
        play.setBackground(rounded(Color.rgb(205, 208, 213), 28));
        FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(dp(68), dp(68), Gravity.BOTTOM | Gravity.RIGHT);
        playLp.rightMargin = dp(28);
        playLp.bottomMargin = dp(28);
        root.addView(play, playLp);
        play.setOnClickListener(v -> launchGame());

        setContentView(root);
        applyImmersiveMode();
    }

    private void showSettings() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(8), dp(20), dp(8));

        TextView zoomLabel = label("WebView zoom: " + getPrefs().getInt("zoom", 100) + "%", 15,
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
        checkLp.topMargin = dp(10);
        content.addView(clear, checkLp);

        Button importButton = new Button(this);
        importButton.setText("+  Import index.html");
        importButton.setAllCaps(false);
        importButton.setTextColor(Color.rgb(235, 237, 240));
        importButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(53, 55, 60)));
        LinearLayout.LayoutParams importLp = new LinearLayout.LayoutParams(-1, -2);
        importLp.topMargin = dp(14);
        content.addView(importButton, importLp);
        importButton.setOnClickListener(v -> {
            // Save current settings before opening the document picker.
            getPrefs().edit().putInt("zoom", zoom.getProgress() + 80)
                    .putBoolean("clear_cache", clear.isChecked()).apply();
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("text/html");
            pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try {
                startActivityForResult(pick, REQUEST_IMPORT_HTML);
            } catch (Exception e) {
                Toast.makeText(this, "Unable to open HTML file picker", Toast.LENGTH_LONG).show();
            }
        });

        new AlertDialog.Builder(this)
                .setTitle("Settings")
                .setView(content)
                .setNegativeButton("Close", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    getPrefs().edit().putInt("zoom", zoom.getProgress() + 80)
                            .putBoolean("clear_cache", clear.isChecked()).apply();
                })
                .show();
    }

    private android.content.SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_IMPORT_HTML || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            String html = readHtml(uri);
            Matcher matcher = Pattern.compile("(?is)<title\\b[^>]*>(.*?)</title>").matcher(html);
            if (!matcher.find()) {
                Toast.makeText(this, "HTML needs a <title>minedust</title> tag.", Toast.LENGTH_LONG).show();
                return;
            }
            String title = matcher.group(1).replaceAll("(?is)<[^>]*>", "").replace("&nbsp;", " ").trim();
            title = title.replaceAll("\\s+", " ");
            if (!"minedust".equals(title)) {
                Toast.makeText(this, "Import rejected: the page title must be exactly minedust.", Toast.LENGTH_LONG).show();
                return;
            }
            importedHtml = html;
            importedBaseUrl = uri.toString();
            Toast.makeText(this, "Custom index.html imported for this session. Press Play to run it.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not read this HTML file.", Toast.LENGTH_LONG).show();
        }
    }

    private String readHtml(Uri uri) throws Exception {
        try (InputStream input = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) throw new IllegalStateException("No file stream");
            byte[] buffer = new byte[8192];
            int count;
            int total = 0;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > 10 * 1024 * 1024) throw new IllegalStateException("HTML file too large");
                output.write(buffer, 0, count);
            }
            return output.toString("UTF-8");
        }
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
                if (importedHtml == null && url != null && url.startsWith(GAME_URL)
                        && !url.contains("client_cache_cleaned=1")) {
                    String cleanup = "(async function(){try{if('serviceWorker'in navigator){const rs=await navigator.serviceWorker.getRegistrations();await Promise.all(rs.map(r=>r.unregister()));}if(window.caches&&caches.keys){const ks=await caches.keys();await Promise.all(ks.map(k=>caches.delete(k)));}}catch(e){}const u=new URL(location.href);u.searchParams.set('client_cache_cleaned','1');location.replace(u.toString());})();";
                    view.evaluateJavascript(cleanup, null);
                }
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame() && importedHtml == null) {
                    view.stopLoading();
                    view.loadUrl(CONNECTION_ERROR_URL);
                }
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        setContentView(webView);
        applyImmersiveMode();

        if (importedHtml != null) {
            webView.loadDataWithBaseURL(importedBaseUrl, importedHtml, "text/html", "UTF-8", null);
        } else {
            webView.loadUrl(GAME_URL + "?client_refresh=" + System.currentTimeMillis());
        }
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else if (webView != null) showLauncher();
        else super.onBackPressed();
    }

    @Override protected void onResume() {
        super.onResume();
        applyImmersiveMode();
        if (webView != null) webView.onResume();
    }

    @Override protected void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveMode();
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

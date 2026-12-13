package com.picoboom.party;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.webkit.WebViewAssetLoader;

/**
 * Single-WebView host for the offline Picoboom party game.
 *
 * The game lives at assets/web/game.html and is served through
 * WebViewAssetLoader over https://appassets.androidplatform.net/ so
 * localStorage and requestAnimationFrame behave as on a real origin (plain
 * file:// URLs are restricted on modern WebView versions).
 *
 * Layout is edge-to-edge only for the system bars' colour; if the page were
 * drawn underneath them the header would sit below the clock. The page's
 * available height is therefore reduced by the real system-bar insets and the
 * inset sizes are exposed both as CSS variables and as a viewport unit
 * (--vh), so every section is laid out inside one predictable box instead of
 * padding each section by hand.
 */
public class MainActivity extends AppCompatActivity {

    private static final String ASSET_ORIGIN = "https://appassets.androidplatform.net";
    private static final String GAME_URL = ASSET_ORIGIN + "/assets/web/game.html";

    private WebView webView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Bars stay transparent (dark page background shows through) but the
        // page content is never placed underneath them.
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(false);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#15140f"));
        setContentView(webView);
        applyInsetsToPage();

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        s.setTextZoom(100);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(false);
        s.setUseWideViewPort(false);
        s.setSupportMultipleWindows(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(@NonNull WebView view,
                                                    @NonNull WebResourceRequest request) {
                // Everything is local: never leave the app.
                String url = request.getUrl().toString();
                return !url.startsWith(ASSET_ORIGIN);
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(@NonNull WebView view,
                                                              @NonNull WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }
        });

        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(GAME_URL);
        }
    }

    /**
     * Reserve the status bar, navigation bar and cutout out of the WebView's
     * own height, and hand their exact sizes to the page.
     */
    private void applyInsetsToPage() {
        ViewCompat.setOnApplyWindowInsetsListener(webView, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());

            int bottom = Math.max(bars.bottom, ime.bottom);
            v.setPadding(bars.left, bars.top, bars.right, bottom);

            // Height of the padded area: recomputed on every dispatch because
            // the keyboard and the navigation mode can both change it.
            webView.post(() -> {
                int avail = webView.getHeight() - webView.getPaddingTop()
                        - webView.getPaddingBottom();
                String js = "javascript:(function(){"
                        + "var r=document.documentElement.style;"
                        + "r.setProperty('--inset-top','" + bars.top + "px');"
                        + "r.setProperty('--inset-right','" + bars.right + "px');"
                        + "r.setProperty('--inset-bottom','" + bottom + "px');"
                        + "r.setProperty('--inset-left','" + bars.left + "px');"
                        + "r.setProperty('--vh','" + avail + "px');"
                        + "window.dispatchEvent(new Event('appinsets'));"
                        + "})()";
                webView.evaluateJavascript(js, null);
            });

            // Consumed: the padding above already keeps content out of the
            // bars, so AppCompat must not add its own offset on top.
            return WindowInsetsCompat.CONSUMED;
        });
        webView.requestApplyInsets();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}

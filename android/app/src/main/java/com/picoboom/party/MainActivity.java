package com.picoboom.party;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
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
 * localStorage, requestAnimationFrame and CSP behave as on a real origin
 * (plain file:// URLs are restricted on modern WebView versions).
 *
 * Edge-to-edge is handled by feeding the real system-bar insets to the page as
 * CSS custom properties, so the HTML can keep its own safe-area padding instead
 * of being blindly offset (which pushed content under the status bar).
 */
public class MainActivity extends AppCompatActivity {

    private static final String ASSET_ORIGIN = "https://appassets.androidplatform.net";
    private static final String GAME_URL = ASSET_ORIGIN + "/assets/web/game.html";

    private WebView webView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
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
     * Push the real inset sizes into the page so its CSS can apply padding with
     * env() fallbacks overridden by these values. Also reports the display
     * cutout and the navigation bar, which differ between gesture and 3-button
     * navigation.
     */
    private void applyInsetsToPage() {
        ViewCompat.setOnApplyWindowInsetsListener(webView, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());

            int bottom = Math.max(bars.bottom, ime.bottom);

            String js = "javascript:(function(){"
                    + "var s=document.documentElement.style;"
                    + "s.setProperty('--inset-top','" + bars.top + "px');"
                    + "s.setProperty('--inset-right','" + bars.right + "px');"
                    + "s.setProperty('--inset-bottom','" + bottom + "px');"
                    + "s.setProperty('--inset-left','" + bars.left + "px');"
                    + "s.setProperty('--kb-open','" + (ime.bottom > 0 ? "1" : "0") + "');"
                    + "window.dispatchEvent(new Event('appinsets'));"
                    + "})()";
            v.post(() -> webView.evaluateJavascript(js, null));

            // Do not consume: the system bars stay transparent and the page
            // itself accounts for them through the custom properties.
            return windowInsets;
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

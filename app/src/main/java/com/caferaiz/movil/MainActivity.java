package com.caferaiz.movil;

import androidx.activity.ComponentActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.webkit.WebViewAssetLoader;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.util.Collections;

public final class MainActivity extends ComponentActivity {
    private static final String TAG = "CafeRaiz";
    private static final String LOCAL_HOST = "appassets.androidplatform.net";
    private static final String START = "https://" + LOCAL_HOST + "/assets/index.html";
    private static final int CREAM = Color.rgb(245,238,227);
    private FrameLayout root;
    private WebView web;
    private boolean ready;
    private boolean destroyed;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        root = new FrameLayout(this);
        root.setBackgroundColor(CREAM);
        showMessage("Iniciando Café Raíz…", false);
        setContentView(root);
        try {
            WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
            ViewCompat.setOnApplyWindowInsetsListener(root, (view, wi) -> {
                Insets bars = wi.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsetsCompat.CONSUMED;
            });
            WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), root);
            controller.setAppearanceLightStatusBars(true);
            controller.setAppearanceLightNavigationBars(true);
            ViewCompat.requestApplyInsets(root);
        } catch (RuntimeException | LinkageError ex) {
            Log.w(TAG, "Window styling unavailable; continuing startup", ex);
        }
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { handleBack(); }
        });
        root.post(() -> {
            if (!destroyed && !isFinishing()) startWebView();
        });
    }

    private void startWebView() {
        ready = false;
        try {
            Log.i(TAG, "START_WEBVIEW");
            web = new WebView(this);
            web.setBackgroundColor(CREAM);
            WebView.setWebContentsDebuggingEnabled(false);
            WebSettings settings = web.getSettings();
            settings.setJavaScriptEnabled(true); // trusted, bundled HTML only
            settings.setDomStorageEnabled(true);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
            settings.setSupportMultipleWindows(false);
            if (Build.VERSION.SDK_INT >= 26) settings.setSafeBrowsingEnabled(true);
            final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
            web.setWebViewClient(new WebViewClient() {
                @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                    if (START.equals(req.getUrl().toString()) && "GET".equals(req.getMethod())) {
                        WebResourceResponse response = loader.shouldInterceptRequest(req.getUrl());
                        if (response != null) return response;
                    }
                    return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
                }
                @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                    Uri uri = req.getUrl();
                    if (START.equals(uri.toString())) return false;
                    if (req.isForMainFrame() && req.hasGesture() && "https".equalsIgnoreCase(uri.getScheme())) {
                        String host = uri.getHost();
                        if (("wa.me".equalsIgnoreCase(host) || "www.google.com".equalsIgnoreCase(host)) && uri.getUserInfo() == null && uri.getPort() == -1) {
                            try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                            catch (ActivityNotFoundException ex) { Toast.makeText(MainActivity.this, "No hay una aplicación disponible para abrir el enlace.", Toast.LENGTH_LONG).show(); }
                        }
                    }
                    return true;
                }
                @Override public void onPageFinished(WebView view, String url) {
                    if (view != web || destroyed || !START.equals(url)) return;
                    view.postDelayed(() -> checkUi(view, 0), 300);
                }
                @Override public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError error) {
                    if (req.isForMainFrame() && view == web) {
                        Log.e(TAG, "LOCAL_LOAD_ERROR code=" + error.getErrorCode());
                        root.post(() -> {
                            if (view == web && !destroyed) startupFailed("No fue posible cargar el catálogo local.");
                        });
                    }
                }
                @Override public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    Log.e(TAG, "WEBVIEW_RENDERER_GONE");
                    if (view == web && !destroyed) startupFailed("El componente WebView se detuvo. Actualízalo desde Google Play e inténtalo de nuevo.");
                    return true;
                }
            });
            web.setWebChromeClient(new WebChromeClient());
            root.removeAllViews();
            root.addView(web, new FrameLayout.LayoutParams(-1, -1));
            web.loadUrl(START);
        } catch (RuntimeException | LinkageError ex) {
            Log.e(TAG, "WEBVIEW_STARTUP_FAILED", ex);
            startupFailed("No se pudo iniciar la vista de la aplicación. Comprueba que Android System WebView y Chrome estén actualizados.");
        }
    }

    private void checkUi(WebView view, int attempt) {
        if (view != web || destroyed || ready || isFinishing()) return;
        try {
            view.evaluateJavascript("(function(){var p=document.getElementById('page');return !!(p&&p.children.length&&typeof PRODUCTS!=='undefined'&&PRODUCTS.length===18);})()", result -> {
                if (view != web || destroyed || ready) return;
                if ("true".equals(result)) {
                    ready = true;
                    Log.i(TAG, "UI_READY");
                } else if (attempt < 12) {
                    view.postDelayed(() -> checkUi(view, attempt + 1), 500);
                } else {
                    Log.e(TAG, "UI_NOT_READY");
                    startupFailed("La interfaz del catálogo no terminó de cargar.");
                }
            });
        } catch (RuntimeException ex) {
            Log.e(TAG, "UI_CHECK_FAILED", ex);
            startupFailed("No se pudo completar el arranque del catálogo.");
        }
    }

    private void releaseWebView() {
        WebView old = web;
        web = null;
        ready = false;
        if (old == null) return;
        root.removeView(old);
        try { old.destroy(); }
        catch (RuntimeException ex) { Log.w(TAG, "WebView cleanup failed", ex); }
    }

    private void startupFailed(String message) {
        if (destroyed) return;
        releaseWebView();
        showMessage(message, true);
    }

    private void showMessage(String message, boolean retry) {
        root.removeAllViews();
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        int pad = Math.round(28 * getResources().getDisplayMetrics().density);
        panel.setPadding(pad, pad, pad, pad);
        TextView label = new TextView(this);
        label.setText(message);
        label.setTextColor(Color.rgb(42,29,21));
        label.setTextSize(18);
        label.setGravity(Gravity.CENTER);
        panel.addView(label, new LinearLayout.LayoutParams(-1, -2));
        if (retry) {
            Button button = new Button(this);
            button.setText("Reintentar");
            button.setOnClickListener(v -> recreate());
            panel.addView(button);
        }
        root.addView(panel, new FrameLayout.LayoutParams(-1, -1));
    }

    private void handleBack() {
        if (web == null || !ready) { finish(); return; }
        web.evaluateJavascript("(function(){if(!document.getElementById('overlay').hidden){closeSheet();return true;}if(route!=='home'){go('home');return true;}return false;})()", result -> {
            if (!destroyed && !"true".equals(result)) finish();
        });
    }

    @Override protected void onDestroy() {
        destroyed = true;
        releaseWebView();
        super.onDestroy();
    }
}

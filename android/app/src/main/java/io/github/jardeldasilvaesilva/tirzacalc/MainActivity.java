package io.github.jardeldasilvaesilva.tirzacalc;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/**
 * TirzaCalc: WebView em tela cheia carregando o site publicado.
 * Sem internet na primeira abertura, cai para a cópia local em assets/www,
 * onde a conversão e os registros funcionam offline.
 */
public class MainActivity extends Activity {
    private static final String SITE =
            "https://jardeldasilvaesilva-maker.github.io/tirzacalc/";
    private static final String LOCAL = "file:///android_asset/www/index.html";
    private WebView web;
    private boolean usandoLocal = false;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(237, 233, 254));
        setContentView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // histórico e nível salvos no aparelho
        s.setDatabaseEnabled(true);
                s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);     // offline depois da 1ª abertura
        s.setAllowFileAccess(true);

        web.addJavascriptInterface(new Object(){
            @JavascriptInterface public int apkVersionCode(){return ApkUpdater.versionCode(MainActivity.this);}
            @JavascriptInterface public void updateApk(String url){ApkUpdater.downloadAndInstall(MainActivity.this,url,(pct,st)->runOnUiThread(()->web.evaluateJavascript("window.__apkUpd&&__apkUpd("+pct+",'"+st+"')",null)));}
        },"AndroidBridge");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(
                    WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                String host = url.getHost() == null ? "" : url.getHost();
                // Site do app fica dentro do app.
                if (host.endsWith("github.io")
                        || "file".equals(url.getScheme())) {
                    return false;
                }
                // Qualquer outro link abre no navegador do celular.
                try {
                    startActivity(new android.content.Intent(
                            android.content.Intent.ACTION_VIEW, url));
                } catch (Exception ignored) { }
                return true;
            }

            @Override public void onReceivedError(WebView view,
                    WebResourceRequest request, WebResourceError error) {
                // Só a página principal derruba para a cópia local;
                // miniatura/vídeo que falhar é tratado dentro do app.
                if (request.isForMainFrame() && !usandoLocal) {
                    usandoLocal = true;
                    view.loadUrl(LOCAL);
                }
            }
        });

        if (saved != null) {
            web.restoreState(saved);
        } else {
            web.loadUrl(SITE);
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }
}

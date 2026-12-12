package store.kayron;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    // Adres ilk kez burada. Sunucuya ulaşılamazsa uygulama adres sorar ve hatırlar.
    static final String VARSAYILAN = "http://127.0.0.1:3000";
    static final String HATA = "<body style='background:#0d0d0d;color:#fff;font-family:sans-serif;padding:24px'>"
            + "<h2>KAYRON STORE</h2><p>Sunucuya bağlanılamadı.</p>"
            + "<p>Sunucu adresi (örn. https://xxxx.trycloudflare.com):</p>"
            + "<input id='u' style='width:100%;padding:12px;font-size:16px;box-sizing:border-box'>"
            + "<p><button style='padding:12px 22px;font-size:16px' "
            + "onclick=\"K.kaydet(document.getElementById('u').value)\">Bağlan</button></p></body>";

    WebView web;
    ValueCallback<Uri[]> secici;

    String adres() {
        return getSharedPreferences("kayron", MODE_PRIVATE).getString("url", VARSAYILAN);
    }

    class Kopru {
        @JavascriptInterface
        public void kaydet(String girdi) {
            String a = girdi == null ? "" : girdi.trim();
            if (a.isEmpty()) {
                return;
            }
            if (!a.startsWith("http")) {
                a = "https://" + a;
            }
            final String son = a.replaceAll("/+$", "");
            getSharedPreferences("kayron", MODE_PRIVATE).edit().putString("url", son).apply();
            runOnUiThread(() -> web.loadUrl(son));
        }
    }

    void hataGoster(WebView v) {
        v.loadDataWithBaseURL(null, HATA, "text/html", "utf-8", null);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(0xFF0D0D0D);
        setContentView(web);

        WebSettings ayar = web.getSettings();
        ayar.setJavaScriptEnabled(true);
        ayar.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Kopru(), "K");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) {
                    hataGoster(v);
                }
            }

            @Override
            public void onReceivedHttpError(WebView v, WebResourceRequest req, WebResourceResponse res) {
                if (req.isForMainFrame() && res.getStatusCode() >= 500) {
                    hataGoster(v);
                }
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (secici != null) {
                    secici.onReceiveValue(null);
                }
                secici = cb;
                try {
                    startActivityForResult(p.createIntent(), 1);
                } catch (Exception e) {
                    secici = null;
                    return false;
                }
                return true;
            }
        });

        web.setDownloadListener((url, ua, cd, mime, len) -> {
            DownloadManager.Request rq = new DownloadManager.Request(Uri.parse(url));
            String cerez = CookieManager.getInstance().getCookie(url);
            if (cerez != null) {
                rq.addRequestHeader("Cookie", cerez);
            }
            rq.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            rq.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                    URLUtil.guessFileName(url, cd, mime));
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            dm.enqueue(rq);
        });

        web.loadUrl(adres());
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == 1 && secici != null) {
            secici.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            secici = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

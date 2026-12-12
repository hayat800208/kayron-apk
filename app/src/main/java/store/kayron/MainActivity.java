package store.kayron;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    // Sunucu adresi: aynı telefondaki Termux. Başka sunucu kullanacaksanız burayı değiştirin.
    static final String URL = "http://127.0.0.1:3000";
    static final String HATA = "<body style='background:#0d0d0d;color:#fff;font-family:sans-serif;padding:24px'>"
            + "<h2>KAYRON STORE</h2><p>Sunucuya bağlanılamadı. Termux'ta <b>bash termux-baslat.sh</b> "
            + "çalıştırın, sonra uygulamayı yeniden açın.</p>";

    WebView web;
    ValueCallback<Uri[]> secici;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);

        WebSettings ayar = web.getSettings();
        ayar.setJavaScriptEnabled(true);
        ayar.setDomStorageEnabled(true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) {
                    v.loadData(HATA, "text/html; charset=utf-8", null);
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

        web.loadUrl(URL);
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

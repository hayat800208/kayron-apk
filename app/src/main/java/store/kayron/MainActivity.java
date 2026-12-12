package store.kayron;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.*;import android.webkit.*;
public class MainActivity extends Activity{
 // Sunucu adresi: aynı telefondaki Termux. Başka sunucu kullanacaksanız burayı değiştirin.
 static final String URL="http://127.0.0.1:3000";
 WebView w;ValueCallback<Uri[]> cb;
 protected void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
  w.setWebViewClient(new WebViewClient(){public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){
   if(r.isForMainFrame())v.loadData("<body style='background:#0d0d0d;color:#fff;font-family:sans-serif;padding:24px'><h2>KAYRON STORE</h2><p>Sunucuya bağlanılamadı. Termux'ta <b>bash termux-baslat.sh</b> çalıştırın, sonra uygulamayı yeniden açın.</p>","text/html; charset=utf-8",null)}});
  w.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){
   if(cb!=null)cb.onReceiveValue(null);cb=c;try{startActivityForResult(p.createIntent(),1)}catch(Exception e){cb=null;return false}return true}});
  w.setDownloadListener((u,ua,cd,mt,len)->{DownloadManager.Request r=new DownloadManager.Request(Uri.parse(u));
   r.addRequestHeader("Cookie",CookieManager.getInstance().getCookie(u));r.setNotificationVisibility(1);
   r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(u,cd,mt));
   ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(r)});
  w.loadUrl(URL)}
 protected void onActivityResult(int q,int c,Intent d){if(q==1&&cb!=null){cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));cb=null}}
 public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed()}
}

package cn.star.pair;
import android.webkit.*;
import android.app.Activity;
import android.os.Bundle;
public class Main extends Activity {
 WebView w; volatile Link link;
 java.util.concurrent.ExecutorService queue=java.util.concurrent.Executors.newSingleThreadExecutor();
 public void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);
 getWindow().setStatusBarColor(0xff554282);
 w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);w.getSettings().setBlockNetworkLoads(true);
 w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
 w.addJavascriptInterface(this,"Duo");w.loadUrl("file:///android_asset/index.html");
 updates=new Updates(this);updates.init();}
 Updates updates;
 @JavascriptInterface public void checkUpdate(){runOnUiThread(()->updates.check(true));}
 protected void onResume(){super.onResume();if(updates!=null)updates.resume();}
 protected void onNewIntent(android.content.Intent intent){super.onNewIntent(intent);updates.check(true);}
 @JavascriptInterface public void leave(){Link l=link;link=null;if(l!=null)l.closeLink();}
 @JavascriptInterface public void join(String code){leave();
 Link l=new Link(code,new Link.Sink(){public void event(String s){Thread t=Thread.currentThread();runOnUiThread(()->{if(link==t)w.evaluateJavascript("receive("+org.json.JSONObject.quote(s)+")",null);});}});
 link=l;l.start();}
 @JavascriptInterface public void send(String s){Link l=link;if(l!=null)queue.execute(()->l.send(s));}
 public void onBackPressed(){w.evaluateJavascript("backHome()",null);}
 public void onDestroy(){leave();queue.shutdownNow();w.destroy();super.onDestroy();}
}

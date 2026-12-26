package com.zaid.umrahguide;
import android.app.Activity;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.content.*;
import android.net.Uri;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import java.util.Locale;
import java.io.*;
public class Guide extends Activity {
 private WebView web;
 private TextToSpeech voice;
 private boolean ready;
 private static final String HOME="https://appassets.androidplatform.net/index.html";
 private void msg(String text){ Toast.makeText(this,text,Toast.LENGTH_SHORT).show(); }
 private class Reader {
  @JavascriptInterface public void stop(){runOnUiThread(()->{if(voice!=null) voice.stop();});}
  @JavascriptInterface public void say(String text){
   runOnUiThread(()->{
    if(!ready || voice==null){msg("تحقّق من تثبيت صوت عربي في إعدادات تحويل النص إلى كلام");return;}
    if(voice.isSpeaking())voice.stop();
    else if(voice.speak(text,TextToSpeech.QUEUE_FLUSH,null,"guide")==TextToSpeech.ERROR)msg("تعذر تشغيل الصوت العربي");
   });
  }
  @JavascriptInterface public void copy(String text){
   runOnUiThread(()->{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("دعاء",text));if(Build.VERSION.SDK_INT<33)msg("نُسخ الدعاء");});
  }
 }
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);
  web=new WebView(this);
  web.setBackgroundColor(0xfff7f9f6);
  android.widget.FrameLayout root=new android.widget.FrameLayout(this);root.addView(web);if(Build.VERSION.SDK_INT>=35){
   root.setOnApplyWindowInsetsListener((v,ins)->{
    android.graphics.Insets b=ins.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(b.left,b.top,b.right,b.bottom);return ins;});
   web.post(()->{if(web.getWindowInsetsController()!=null)web.getWindowInsetsController().setSystemBarsAppearance(24,24);});
  }
  setContentView(root);
  voice=new TextToSpeech(this,status->{
   if(status==TextToSpeech.SUCCESS&&voice!=null){ready=voice.setLanguage(new Locale("ar","SA"))>=0;voice.setSpeechRate(.9f);}
  });
  WebSettings settings=web.getSettings();
  settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);
  settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
  settings.setSupportMultipleWindows(false);
  web.addJavascriptInterface(new Reader(),"GuideReader");
  web.setWebChromeClient(new WebChromeClient());
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest req){
    try{if(HOME.equals(req.getUrl().toString()))return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(IOException ignored){}
    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
   }
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    Uri u=r.getUrl();String scheme=u.getScheme();
    if(r.isForMainFrame()&&("https".equals(scheme)||"tel".equals(scheme))){
     try{startActivity(new Intent("tel".equals(scheme)?Intent.ACTION_DIAL:Intent.ACTION_VIEW,u));}
     catch(ActivityNotFoundException ex){msg("لا يوجد تطبيق لفتح الرابط");}
    }return true;
   }
  });
  web.loadUrl(HOME);
 }
 @Override public void onBackPressed(){
  web.evaluateJavascript("typeof page!=='undefined' && page!==0 ? (go(0),true) : false",val->{if(!"true".equals(val))finish();});
 }
 @Override protected void onPause(){if(voice!=null)voice.stop();super.onPause();}
 @Override protected void onDestroy(){if(voice!=null){voice.shutdown();voice=null;}web.destroy();super.onDestroy();}
}

package site.misticore.clasharena;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public final class MainActivity extends Activity {
    private static final String START = "https://misticore.site/clash-arena/";
    private static final int BG = Color.rgb(13, 11, 22);
    private static final int GOLD = Color.rgb(243, 197, 118);
    private static final int PICK_IMAGE = 701;
    private WebView web;
    private ProgressBar progress;
    private LinearLayout offline;
    private ValueCallback<Uri[]> chooser;
    private boolean resumed = false, failed = false;
    private String retryUrl = START;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        if (Build.VERSION.SDK_INT >= 29) getWindow().setNavigationBarContrastEnforced(false);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        web = new WebView(this);
        web.setBackgroundColor(BG);
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(GOLD));
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(-1, dp(3), Gravity.TOP);
        root.addView(progress, pp);
        offline = offlinePanel();
        offline.setVisibility(View.GONE);
        root.addView(offline, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        configureWeb();
        if (saved == null || web.restoreState(saved) == null) web.loadUrl(START);
    }

    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private LinearLayout offlinePanel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(28),dp(28),dp(28),dp(28));
        box.setBackgroundColor(BG);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.app_mark);
        logo.setContentDescription(getString(R.string.app_name));
        box.addView(logo,new LinearLayout.LayoutParams(dp(88),dp(88)));
        TextView title = new TextView(this);
        title.setText("Unable to connect");
        title.setTextColor(Color.WHITE);
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        box.addView(title,new LinearLayout.LayoutParams(-1,-2));
        TextView subtitle = new TextView(this);
        subtitle.setText("Check your internet connection and try again.");
        subtitle.setTextColor(Color.rgb(190,179,206));
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2);
        sp.topMargin=dp(9); sp.bottomMargin=dp(18);
        box.addView(subtitle,sp);
        Button retry = new Button(this);
        retry.setText("Retry");
        retry.setTextColor(BG);
        retry.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GOLD));
        retry.setOnClickListener(v->{ failed=false;offline.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);web.loadUrl(isArena(retryUrl)?retryUrl:START); });
        box.addView(retry,new LinearLayout.LayoutParams(dp(170),dp(52)));
        return box;
    }

    private static boolean isArena(String url) {
        if (url == null) return false;
        Uri u=Uri.parse(url);
        String host=u.getHost(), path=u.getPath();
        return "https".equalsIgnoreCase(u.getScheme()) && (u.getPort()==-1 || u.getPort()==443)
            && ( "misticore.site".equalsIgnoreCase(host) || "www.misticore.site".equalsIgnoreCase(host) )
            && path!=null && (path.equals("/clash-arena") || path.startsWith("/clash-arena/"))
            && !path.contains("..") && !path.contains("\\");
    }
    private boolean route(String url) {
        if (isArena(url)) {
            if (Uri.parse(url).getPath().endsWith(".apk")) { openExternal(url); return true; }
            return false;
        }
        openExternal(url); return true;
    }
    private void openExternal(String url) {
        if(url==null) return;
        Uri uri=Uri.parse(url);
        String scheme=uri.getScheme();
        if (!("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme)||"whatsapp".equalsIgnoreCase(scheme)
              ||"mailto".equalsIgnoreCase(scheme)||"tel".equalsIgnoreCase(scheme)||"clashofclans".equalsIgnoreCase(scheme))) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this,"No app can open this link.",Toast.LENGTH_SHORT).show();
        }
    }

    private void configureWeb() {
        WebSettings s=web.getSettings();
        // JavaScript is necessary for matchmaking and chat; only our HTTPS arena
        // is allowed to render inside this WebView. No privileged JS bridge.
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true); // system picker returns a consented content URI
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(true);
        s.setUserAgentString(s.getUserAgentString()+" MisticoreClashArena/1.0");
        if(Build.VERSION.SDK_INT>=26) s.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        WebView.setWebContentsDebuggingEnabled(false);
        web.setDownloadListener((url,userAgent,disposition,type,length)->openExternal(url));
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request) {
                return request.isForMainFrame() && route(request.getUrl().toString());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view,String url) { return route(url); }
            @Override public void onPageStarted(WebView view,String url,android.graphics.Bitmap icon) {
                if(!isArena(url)){view.stopLoading();openExternal(url);return;}
                retryUrl=url;failed=false;offline.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);
            }
            @Override public void onPageFinished(WebView view,String url) {
                progress.setVisibility(View.GONE);
                if(!failed){offline.setVisibility(View.GONE);notifyVisibility(resumed);}
            }
            @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error) {
                if(request.isForMainFrame()) showFailure(request.getUrl().toString());
            }
            @Override public void onReceivedHttpError(WebView view,WebResourceRequest request,WebResourceResponse error) {
                if(request.isForMainFrame() && error.getStatusCode()>=400) showFailure(request.getUrl().toString());
            }
            @Override public void onReceivedSslError(WebView view,SslErrorHandler handler,SslError error) {
                // Never bypass a certificate error.
                handler.cancel();
                if (isArena(error.getUrl())) showFailure(error.getUrl());
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView view,int value) {
                progress.setProgress(value);progress.setVisibility(value<100&&!failed?View.VISIBLE:View.GONE);
            }
            @Override public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> callback,FileChooserParams params){
                if(!isArena(view.getUrl())){callback.onReceiveValue(null);return true;}
                if(chooser!=null)chooser.onReceiveValue(null);
                chooser=callback;
                Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
                try {startActivityForResult(intent,PICK_IMAGE);}
                catch(ActivityNotFoundException e){chooser.onReceiveValue(null);chooser=null;Toast.makeText(MainActivity.this,"Photo picker unavailable.",Toast.LENGTH_SHORT).show();}
                return true;
            }
            @Override public boolean onCreateWindow(WebView view,boolean dialog,boolean userGesture,Message resultMsg){
                if(!userGesture)return false;
                final WebView popup=new WebView(MainActivity.this);
                final boolean[] handled={false};
                popup.getSettings().setJavaScriptEnabled(false);
                popup.getSettings().setAllowFileAccess(false);
                popup.setWebViewClient(new WebViewClient(){
                    private boolean handle(String url){
                        if(handled[0])return true;
                        if(url==null||"about:blank".equals(url))return false;
                        handled[0]=true;
                        if(isArena(url)&&!Uri.parse(url).getPath().endsWith(".apk"))web.loadUrl(url);
                        else openExternal(url);
                        new Handler(Looper.getMainLooper()).post(()->{popup.stopLoading();popup.destroy();});return true;
                    }
                    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return handle(r.getUrl().toString());}
                    @Override public boolean shouldOverrideUrlLoading(WebView v,String url){return handle(url);}
                    @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){handle(url);}
                });
                WebView.WebViewTransport transport=(WebView.WebViewTransport)resultMsg.obj;
                transport.setWebView(popup);resultMsg.sendToTarget();
                new Handler(Looper.getMainLooper()).postDelayed(()->{if(!handled[0]){handled[0]=true;popup.destroy();}},3000);
                return true;
            }
        });
    }
    private void showFailure(String url){
        failed=true;retryUrl=isArena(url)?url:START;progress.setVisibility(View.GONE);offline.setVisibility(View.VISIBLE);
    }
    private void notifyVisibility(boolean active){
        if(web!=null&&isArena(web.getUrl()))
            web.evaluateJavascript("window.arenaNativeVisibility && window.arenaNativeVisibility("+(active?"true":"false")+")",null);
    }
    @Override protected void onResume(){super.onResume();resumed=true;if(web!=null){web.onResume();notifyVisibility(true);}}
    @Override protected void onPause(){resumed=false;notifyVisibility(false);if(web!=null)web.onPause();CookieManager.getInstance().flush();super.onPause();}
    @Override protected void onSaveInstanceState(Bundle out){if(web!=null)web.saveState(out);super.onSaveInstanceState(out);}
    @Override protected void onActivityResult(int request,int result,Intent intent){
        super.onActivityResult(request,result,intent);
        if(request!=PICK_IMAGE||chooser==null)return;
        ValueCallback<Uri[]> callback=chooser;chooser=null;
        ArrayList<Uri> selected=new ArrayList<>();
        if(result==RESULT_OK&&intent!=null){
            if(intent.getClipData()!=null)for(int i=0;i<intent.getClipData().getItemCount();i++){Uri u=intent.getClipData().getItemAt(i).getUri();if(u!=null&&"content".equals(u.getScheme()))selected.add(u);}
            else if(intent.getData()!=null&&"content".equals(intent.getData().getScheme()))selected.add(intent.getData());
        }
        callback.onReceiveValue(selected.isEmpty()?null:selected.toArray(new Uri[0]));
    }
    @Override public void onBackPressed(){
        if(offline.getVisibility()==View.VISIBLE){finish();return;}
        if(web!=null&&isArena(web.getUrl())){
            web.evaluateJavascript("Boolean(window.arenaNativeBack && window.arenaNativeBack())",result->{
                if("true".equals(result)||isFinishing())return;
                if(web.canGoBack())web.goBack();else finish();
            });
        }else super.onBackPressed();
    }
    @Override protected void onDestroy(){
        if(chooser!=null){chooser.onReceiveValue(null);chooser=null;}
        if(web!=null){notifyVisibility(false);web.stopLoading();((ViewGroup)web.getParent()).removeView(web);web.destroy();web=null;}
        super.onDestroy();
    }
}

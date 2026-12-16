package com.gatecompanion.study;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private boolean ttsReady;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingBackup;
    private static final int PICK_FILE = 101, SAVE_BACKUP = 102;
    private static final String APP = "file:///android_asset/index.html";

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setSupportMultipleWindows(false);
        s.setBlockNetworkLoads(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (!r.isForMainFrame()) return true;
                return route(r.getUrl().toString());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return route(url); }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                try { startActivityForResult(i, PICK_FILE); }
                catch(Exception e) { fileCallback.onReceiveValue(null); fileCallback = null; }
                return true;
            }
            @Override public boolean onJsAlert(WebView v,String url,String msg,JsResult r){
                new AlertDialog.Builder(MainActivity.this).setMessage(msg).setPositiveButton("OK",(d,w)->r.confirm()).setOnCancelListener(d->r.cancel()).show();return true;
            }
            @Override public boolean onJsConfirm(WebView v,String url,String msg,JsResult r){
                new AlertDialog.Builder(MainActivity.this).setMessage(msg).setPositiveButton("OK",(d,w)->r.confirm()).setNegativeButton("Cancel",(d,w)->r.cancel()).setOnCancelListener(d->r.cancel()).show();return true;
            }
        });
        // Only the bundled, trusted local HTML can run in this WebView.
        web.addJavascriptInterface(new Bridge(), "GateAndroid");
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                int result = tts.setLanguage(new Locale("en", "IN"));
                if (result < 0) result = tts.setLanguage(Locale.ENGLISH);
                ttsReady = result >= 0;
                tts.setSpeechRate(.92f);
            }
        });
        web.loadUrl(APP);
    }
    private boolean route(String url) {
        if (APP.equals(url)) return false;
        openPaper(url);
        return true;
    }
    private void openPaper(String url) {
        Uri u = Uri.parse(url);
        if (!"https".equals(u.getScheme()) || !"gate2026.iitg.ac.in".equals(u.getHost())) return;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); }
        catch (Exception e) { toast("No compatible browser or PDF app found."); }
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
    private class Bridge {
        @JavascriptInterface public void speak(String text) { runOnUiThread(()-> {
            if (!ttsReady) { toast("Install or enable an English Android text-to-speech voice."); return; }
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "gate-read");
        }); }
        @JavascriptInterface public void stop() { runOnUiThread(()-> { if(tts!=null)tts.stop(); }); }
        @JavascriptInterface public void paper(String url) { runOnUiThread(()->openPaper(url)); }
        @JavascriptInterface public void backup(String json) { runOnUiThread(()-> {
            pendingBackup = json;
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE,"gate-companion-progress.json");
            try { startActivityForResult(i,SAVE_BACKUP); } catch(Exception e) { pendingBackup=null; toast("Could not open the file picker."); }
        }); }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request,result,data);
        if(request==PICK_FILE && fileCallback!=null){
            fileCallback.onReceiveValue(result==RESULT_OK && data!=null && data.getData()!=null ? new Uri[]{data.getData()}:null);fileCallback=null;
        } else if(request==SAVE_BACKUP){
            if(result==RESULT_OK && data!=null && pendingBackup!=null){
                try(OutputStream out=getContentResolver().openOutputStream(data.getData())){
                    if(out==null)throw new Exception("No output stream");
                    out.write(pendingBackup.getBytes(StandardCharsets.UTF_8)); toast("Progress backup saved.");
                }catch(Exception e){toast("Backup could not be saved.");}
            } pendingBackup=null;
        }
    }
    @Override public void onBackPressed(){web.evaluateJavascript("go('home')",null);}
    @Override protected void onPause(){super.onPause();if(tts!=null)tts.stop();}
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();} if(web!=null){web.removeJavascriptInterface("GateAndroid");web.destroy();}super.onDestroy();}
}

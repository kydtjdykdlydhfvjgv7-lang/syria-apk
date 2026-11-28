package com.syria.revolution;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private static final int REQ_PERM = 1, REQ_FILE = 2;
    private WebView web;
    private ValueCallback<Uri[]> filePath;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (filePath != null) filePath.onReceiveValue(null);
                filePath = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("image/*");
                try {
                    startActivityForResult(Intent.createChooser(i, "اختر صورة"), REQ_FILE);
                } catch (Exception e) {
                    filePath = null;
                    return false;
                }
                return true;
            }
        });
        web.loadUrl("file:///android_asset/index.html");
        askPermissions();
    }

    // نافذة إذن النظام الحقيقية: الصور والفيديوهات
    private void askPermissions() {
        String[] p = Build.VERSION.SDK_INT >= 33
                ? new String[]{Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO}
                : new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
        boolean need = false;
        for (String x : p) if (checkSelfPermission(x) != PackageManager.PERMISSION_GRANTED) need = true;
        if (need) requestPermissions(p, REQ_PERM);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent d) {
        super.onActivityResult(req, res, d);
        if (req == REQ_FILE && filePath != null) {
            Uri[] r = null;
            if (res == RESULT_OK && d != null) {
                ClipData c = d.getClipData();
                if (c != null) {
                    r = new Uri[c.getItemCount()];
                    for (int k = 0; k < r.length; k++) r[k] = c.getItemAt(k).getUri();
                } else if (d.getData() != null) {
                    r = new Uri[]{d.getData()};
                }
            }
            filePath.onReceiveValue(r);
            filePath = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}

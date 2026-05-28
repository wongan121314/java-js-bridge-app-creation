package com.example.app;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView webView;
    private ApiManager apiManager;
    private boolean isPageLoaded = false;
    
    private int pendingPermissionCallbackId = -1; 
    private final int PERMISSION_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        apiManager = new ApiManager(this, webView);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                isPageLoaded = true;
                apiManager.injectJSCore();
                apiManager.emit("create");
                apiManager.emit("start");
                apiManager.emit("resume");
            }
        });

        webView.loadUrl("file:///android_asset/index.html");
    }

    public void requestPermissionFromJS(String permission, int callbackId) {
        this.pendingPermissionCallbackId = callbackId;
        requestPermissions(new String[]{permission}, PERMISSION_REQUEST_CODE);
    }

    public void invokeJSCallback(int callbackId, boolean result) {
        if (apiManager != null) {
            apiManager.invokeCallback(callbackId, result);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean granted = grantResults.length > 0 && 
                              grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (pendingPermissionCallbackId != -1) {
                invokeJSCallback(pendingPermissionCallbackId, granted);
                pendingPermissionCallbackId = -1;
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (isPageLoaded) apiManager.emit("start");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isPageLoaded) apiManager.emit("resume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isPageLoaded) apiManager.emit("pause");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isPageLoaded) apiManager.emit("destroy");
    }

    @Override
    public void onBackPressed() {
        if (isPageLoaded) apiManager.emit("back");
    }
}

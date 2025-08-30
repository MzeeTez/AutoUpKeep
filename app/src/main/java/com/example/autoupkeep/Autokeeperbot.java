package com.example.autoupkeep;

import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

public class Autokeeperbot extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_autokeeperbot);

        webView = findViewById(R.id.webview_chatbot);

        // Enable WebView settings
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);      // Enable JavaScript
        webSettings.setDomStorageEnabled(true);      // Enable DOM storage
        webSettings.setAllowFileAccess(true);        // Allow file access
        webSettings.setUseWideViewPort(true);        // Enable wide viewport
        webSettings.setLoadWithOverviewMode(true);   // Fit content to screen

        // Enable focus for input fields
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);

        // Set WebView clients
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        // Load ChatGPT URL
        webView.loadUrl("https://chat.openai.com/");

        // Handle hardware back button inside WebView
        webView.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
                webView.goBack();
                return true;
            }
            return false;
        });
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

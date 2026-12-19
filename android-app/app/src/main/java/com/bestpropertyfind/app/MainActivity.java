package com.bestpropertyfind.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.content.ActivityNotFoundException;
import android.webkit.WebSettings;
import android.view.ViewGroup;
import android.view.KeyEvent;

public class MainActivity extends Activity {
    private static final int FILE_CHOOSER_REQUEST = 4107;
    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private static final String CRM_URL = "https://badalwithproperty-ai.github.io/Best-Property-find/?app=team-work-crm-v1.2.13";

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        webView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        // Android's Storage Access Framework returns content:// URIs for user-selected images.
        settings.setAllowContentAccess(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleExternalUrl(url);
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleExternalUrl(request.getUrl().toString());
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                    filePathCallback = null;
                }
                filePathCallback = callback;
                try {
                    Intent picker = params.createIntent();
                    picker.setType("image/*");
                    picker.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                    startActivityForResult(Intent.createChooser(picker, "Select screenshots"), FILE_CHOOSER_REQUEST);
                    return true;
                } catch (Exception error) {
                    filePathCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
            }
        });
        setContentView(webView);
        if (savedInstanceState == null) webView.loadUrl(CRM_URL);
        else webView.restoreState(savedInstanceState);
    }

    private boolean handleExternalUrl(String rawUrl) {
        if (rawUrl == null) return false;
        try {
            Uri uri = Uri.parse(rawUrl);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
            Intent intent = null;
            if ("tel".equals(scheme)) {
                intent = new Intent(Intent.ACTION_DIAL, uri);
            } else if ("sms".equals(scheme) || "smsto".equals(scheme) || "mailto".equals(scheme)) {
                intent = new Intent(Intent.ACTION_SENDTO, uri);
            } else if ("whatsapp".equals(scheme)) {
                intent = new Intent(Intent.ACTION_VIEW, uri);
            } else if ("intent".equals(scheme)) {
                try { intent = Intent.parseUri(rawUrl, Intent.URI_INTENT_SCHEME); }
                catch (Exception ignored) { return true; }
            } else if ("https".equals(scheme) || "http".equals(scheme)) {
                String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
                if (host.equals("wa.me") || host.equals("whatsapp.com") || host.endsWith(".whatsapp.com")) {
                    intent = new Intent(Intent.ACTION_VIEW, uri);
                } else return false;
            } else return false;

            if (intent != null) {
                try { startActivity(intent); }
                catch (ActivityNotFoundException noHandler) {
                    if ("https".equals(scheme) || "http".equals(scheme))
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    else if ("tel".equals(scheme))
                        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + uri.getSchemeSpecificPart())));
                }
            }
            return true;
        } catch (Exception error) { return true; }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FILE_CHOOSER_REQUEST) return;
        if (filePathCallback == null) return;
        Uri[] results = null;
        if (resultCode == Activity.RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                int count = Math.min(data.getClipData().getItemCount(), 100);
                results = new Uri[count];
                for (int i = 0; i < count; i++) results[i] = data.getClipData().getItemAt(i).getUri();
            } else if (data.getData() != null) {
                results = new Uri[]{data.getData()};
            }
        }
        filePathCallback.onReceiveValue(results);
        filePathCallback = null;
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView != null && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onDestroy() {
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}

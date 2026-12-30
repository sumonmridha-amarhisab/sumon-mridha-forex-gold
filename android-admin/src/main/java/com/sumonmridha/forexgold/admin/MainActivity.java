package com.sumonmridha.forexgold.admin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.widget.FrameLayout;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

import org.json.JSONObject;

/**
 * BD Trade Pro admin app: a WebView wrapper around the live web app.
 * The live URL is loaded (not a bundled copy) so Google sign-in, chat and
 * live Dollar rates work — Firebase Auth needs an authorized https domain.
 * If the live page cannot load, the bundled copy is shown as a fallback
 * (market screens work; sign-in/chat need the live page).
 */
public class MainActivity extends Activity {

    private static final String LIVE_URL = "https://sumonmridha-amarhisab.github.io/sumon-mridha-forex-gold/admin.html";
    private static final String FALLBACK_URL = "file:///android_asset/www/index.html";
    private static final int FILE_CHOOSER_REQUEST = 1001;
    private static final int GOOGLE_SIGN_IN_REQUEST = 1002;
    // Firebase project's Web OAuth client ID: the ID token's audience, so
    // Firebase Auth (signInWithCredential) accepts the native token.
    private static final String WEB_CLIENT_ID =
            "905159116308-fs1742f2c9uvgi1abuk1he4g33pabsip.apps.googleusercontent.com";

    private WebView webView;
    private WebView popupWebView;
    private AlertDialog popupDialog;
    private ValueCallback<Uri[]> filePathCallback;
    private boolean fallbackTried = false;
    private GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#0b0f14"));
        window.setNavigationBarColor(Color.parseColor("#0b0f14"));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#0b0f14"));
        setContentView(webView);
        configure(webView);

        GoogleSignInOptions signInOptions =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(WEB_CLIENT_ID)
                        .requestEmail()
                        .build();
        googleSignInClient = GoogleSignIn.getClient(this, signInOptions);
        // Native Google sign-in bridge: window.AndroidGoogle.signIn() shows
        // the phone's Gmail account chooser instead of the web login form.
        webView.addJavascriptInterface(new GoogleBridge(), "AndroidGoogle");

        webView.setWebChromeClient(new AppChromeClient());
        webView.setWebViewClient(new AppViewClient());
        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) {
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(LIVE_URL);
        }
    }

    private void configure(WebView view) {
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        // Needed for Google sign-in popups.
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(view, true);
    }

    /** Hosts that must stay inside the app (app itself + Google sign-in). */
    private boolean isInternalHost(String host) {
        if (host == null) return false;
        return host.equals("sumonmridha-amarhisab.github.io")
                || host.equals("accounts.google.com")
                || host.endsWith(".firebaseapp.com")
                || host.endsWith(".google.com")
                || host.endsWith(".gstatic.com");
    }

    private class AppViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            String scheme = url.getScheme();
            if ("file".equals(scheme) || "about".equals(scheme) || "data".equals(scheme)) {
                return false;
            }
            if (!request.isForMainFrame()) return false;
            if (isInternalHost(url.getHost())) return false;
            // WhatsApp / Messenger / Facebook / update download etc. open outside.
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, url));
            } catch (Exception ignored) {
            }
            return true;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            super.onReceivedError(view, request, error);
            if (request.isForMainFrame() && !fallbackTried
                    && request.getUrl() != null
                    && LIVE_URL.equals(request.getUrl().toString())) {
                fallbackTried = true;
                view.loadUrl(FALLBACK_URL);
            }
        }
    }

    private class AppChromeClient extends WebChromeClient {
        // Chat / profile photo picker (camera or gallery via the system chooser).
        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                         FileChooserParams params) {
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(null);
            }
            filePathCallback = callback;
            Intent intent = params.createIntent();
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
            try {
                startActivityForResult(intent, FILE_CHOOSER_REQUEST);
            } catch (Exception e) {
                filePathCallback = null;
                return false;
            }
            return true;
        }

        // Google sign-in popup window.
        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture,
                                      android.os.Message resultMsg) {
            popupWebView = new WebView(MainActivity.this);
            popupWebView.setBackgroundColor(Color.parseColor("#0b0f14"));
            configure(popupWebView);
            popupWebView.setWebViewClient(new AppViewClient());
            popupWebView.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onCloseWindow(WebView window) {
                    closePopup();
                }
            });
            FrameLayout layout = new FrameLayout(MainActivity.this);
            layout.addView(popupWebView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            popupDialog = new AlertDialog.Builder(MainActivity.this)
                    .setView(layout)
                    .setOnDismissListener(d -> destroyPopup())
                    .create();
            popupDialog.show();
            if (popupDialog.getWindow() != null) {
                popupDialog.getWindow().setLayout(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
            WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
            transport.setWebView(popupWebView);
            resultMsg.sendToTarget();
            return true;
        }
    }

    private void closePopup() {
        if (popupDialog != null && popupDialog.isShowing()) popupDialog.dismiss();
        destroyPopup();
    }

    private void destroyPopup() {
        if (popupWebView != null) {
            popupWebView.destroy();
            popupWebView = null;
        }
        popupDialog = null;
    }

    /** JS bridge exposed to the page as window.AndroidGoogle. */
    public class GoogleBridge {
        @JavascriptInterface
        public void signIn() {
            runOnUiThread(MainActivity.this::startNativeGoogleSignIn);
        }

        @JavascriptInterface
        public void signOut() {
            runOnUiThread(() -> {
                if (googleSignInClient != null) googleSignInClient.signOut();
            });
        }
    }

    private void startNativeGoogleSignIn() {
        if (googleSignInClient == null) {
            deliverGoogleError("error:unavailable");
            return;
        }
        // Sign out first so the account chooser always lists the phone's
        // Gmail accounts (also lets the user switch accounts).
        googleSignInClient.signOut().addOnCompleteListener(task -> {
            try {
                startActivityForResult(googleSignInClient.getSignInIntent(),
                        GOOGLE_SIGN_IN_REQUEST);
            } catch (Exception e) {
                deliverGoogleError("error:unavailable");
            }
        });
    }

    private void deliverGoogleToken(String idToken) {
        if (webView == null) return;
        webView.evaluateJavascript(
                "window.onNativeGoogleToken && window.onNativeGoogleToken("
                        + JSONObject.quote(idToken) + ");", null);
    }

    private void deliverGoogleError(String message) {
        if (webView == null) return;
        webView.evaluateJavascript(
                "window.onNativeGoogleError && window.onNativeGoogleError("
                        + JSONObject.quote(message) + ");", null);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GOOGLE_SIGN_IN_REQUEST) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                String idToken = account != null ? account.getIdToken() : null;
                if (idToken != null && !idToken.isEmpty()) {
                    deliverGoogleToken(idToken);
                } else {
                    deliverGoogleError("error:no-token");
                }
            } catch (ApiException e) {
                // 12501 = user cancelled the account chooser.
                if (e.getStatusCode() == 12501) {
                    deliverGoogleError("cancelled");
                } else {
                    deliverGoogleError("error:" + e.getStatusCode());
                }
            }
            return;
        }
        if (requestCode == FILE_CHOOSER_REQUEST && filePathCallback != null) {
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                results = new Uri[]{data.getData()};
            }
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (popupDialog != null && popupDialog.isShowing()) {
            closePopup();
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        destroyPopup();
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}

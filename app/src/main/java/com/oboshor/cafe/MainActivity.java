package com.oboshor.cafe;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://oboshor.ct.ws";
    private static final String URL_HOME = BASE_URL + "/index.php?app=1";
    private static final String URL_MENU = BASE_URL + "/index.php?app=1#menu";
    private static final String URL_BOOKING = BASE_URL + "/index.php?app=1#booking";
    private static final String URL_REWARDS = BASE_URL + "/index.php?app=1#rewards";
    private static final String URL_ADMIN = BASE_URL + "/admin/login.php";

    private WebView webView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout offlineLayout;
    private LinearLayout splashOverlay;
    private BottomNavigationView bottomNav;
    private ValueCallback<Uri[]> fileUploadCallback;

    private final ActivityResultLauncher<Intent> fileChooserLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (fileUploadCallback == null) return;
                Uri[] results = null;
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String dataString = result.getData().getDataString();
                    if (dataString != null) {
                        results = new Uri[]{Uri.parse(dataString)};
                    }
                }
                fileUploadCallback.onReceiveValue(results);
                fileUploadCallback = null;
            });

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        offlineLayout = findViewById(R.id.offlineLayout);
        splashOverlay = findViewById(R.id.splashOverlay);
        bottomNav = findViewById(R.id.bottomNav);
        Button btnRetry = findViewById(R.id.btnRetry);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (splashOverlay.getVisibility() == View.VISIBLE) {
                splashOverlay.setVisibility(View.GONE);
            }
        }, 2500);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        webView.addJavascriptInterface(new PrintBridge(), "AndroidPrint");

        swipeRefresh.setColorSchemeResources(R.color.coffee_primary, R.color.coffee_accent);
        swipeRefresh.setOnRefreshListener(() -> webView.reload());

        btnRetry.setOnClickListener(v -> {
            offlineLayout.setVisibility(View.GONE);
            webView.reload();
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("whatsapp:") ||
                    url.contains("wa.me/") ||
                    url.contains("api.whatsapp.com") ||
                    url.contains("google.com/maps") ||
                    url.startsWith("tel:") ||
                    url.startsWith("mailto:")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Required app is not installed", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                swipeRefresh.setRefreshing(false);
                splashOverlay.setVisibility(View.GONE);

                String appModeJs =
                    "window.print = function() { AndroidPrint.printPage(); };" +
                    "if (!window.location.pathname.includes('/admin/')) {" +
                    "  var nav = document.querySelector('nav.navbar');" +
                    "  if (nav) { nav.style.display = 'none'; }" +
                    "}";
                view.evaluateJavascript(appModeJs, null);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    swipeRefresh.setRefreshing(false);
                    splashOverlay.setVisibility(View.GONE);
                    offlineLayout.setVisibility(View.VISIBLE);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (fileUploadCallback != null) {
                    fileUploadCallback.onReceiveValue(null);
                }
                fileUploadCallback = filePathCallback;
                try {
                    fileChooserLauncher.launch(fileChooserParams.createIntent());
                } catch (Exception e) {
                    fileUploadCallback = null;
                    Toast.makeText(MainActivity.this, "Cannot open file picker", Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }
        });

        bottomNav.setOnItemSelectedListener(item -> {
            offlineLayout.setVisibility(View.GONE);
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                navigateOrScroll(URL_HOME, "top");
                return true;
            } else if (id == R.id.nav_menu) {
                navigateOrScroll(URL_MENU, "menu");
                return true;
            } else if (id == R.id.nav_booking) {
                navigateOrScroll(URL_BOOKING, "booking");
                return true;
            } else if (id == R.id.nav_rewards) {
                navigateOrScroll(URL_REWARDS, "rewards");
                return true;
            } else if (id == R.id.nav_admin) {
                webView.loadUrl(URL_ADMIN);
                return true;
            }
            return false;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });

        webView.loadUrl(URL_HOME);
    }

    private void navigateOrScroll(String targetUrl, String sectionId) {
        String current = webView.getUrl();
        if (current != null && current.contains("/index.php") && !current.contains("/admin/")) {
            if ("top".equals(sectionId)) {
                webView.evaluateJavascript("window.scrollTo({top: 0, behavior: 'smooth'});", null);
            } else {
                webView.evaluateJavascript(
                    "var el = document.getElementById('" + sectionId + "');" +
                    "if (el) { el.scrollIntoView({behavior: 'smooth', block: 'start'}); }",
                    null
                );
            }
        } else {
            webView.loadUrl(targetUrl);
        }
    }

    private class PrintBridge {
        @JavascriptInterface
        public void printPage() {
            runOnUiThread(() -> {
                PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                if (printManager != null) {
                    PrintDocumentAdapter adapter = webView.createPrintDocumentAdapter("Oboshor_Cafe_Document");
                    printManager.print("Oboshor Cafe Print", adapter, new PrintAttributes.Builder().build());
                }
            });
        }
    }
}

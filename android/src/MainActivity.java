package dev.andersonalarcon.spotiweb;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.view.Gravity;

public final class MainActivity extends Activity {
    private static final String HOME = "https://open.spotify.com/";
    private WebView player;
    private boolean showingError;

    private static boolean spotify(Uri uri) {
        String host = uri.getHost();
        return "https".equals(uri.getScheme()) && host != null
            && ("spotify.com".equals(host) || host.endsWith(".spotify.com"))
            && (uri.getPort() == -1 || uri.getPort() == 443);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(18,18,18));
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets p = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(p.left,p.top,p.right,p.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        player = new WebView(this);
        player.setBackgroundColor(Color.rgb(18,18,18));
        root.addView(player, new FrameLayout.LayoutParams(-1,-1));
        ProgressBar loading = new ProgressBar(this);
        root.addView(loading, new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
        setContentView(root);

        WebSettings settings = player.getSettings();
        String engineVersion = WebView.getCurrentWebViewPackage().versionName;
        settings.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + engineVersion + " Safari/537.36");
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(false);
        CookieManager.getInstance().setAcceptCookie(true);
        player.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int progress) {
                if (progress == 100) loading.setVisibility(View.GONE);
            }

            @Override public void onPermissionRequest(PermissionRequest request) {
                if ("https".equals(request.getOrigin().getScheme())
                        && "open.spotify.com".equals(request.getOrigin().getHost())) {
                    for (String resource : request.getResources()) {
                        if (PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID.equals(resource)) {
                            request.grant(new String[]{resource});
                            return;
                        }
                    }
                }
                request.deny();
            }
        });
        player.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest r) {
                Uri url = r.getUrl();
                if (!r.isForMainFrame() || spotify(url)) return false;
                if ("https".equals(url.getScheme()) && r.hasGesture()) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, url));
                    } catch (ActivityNotFoundException e) {
                        Toast.makeText(MainActivity.this, "No se pudo abrir el enlace.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Para entrar aquí, usa el acceso por correo de Spotify.", Toast.LENGTH_LONG).show();
                }
                return true;
            }

            @Override public void onPageFinished(WebView view, String url) {
                loading.setVisibility(View.GONE);
                if ("open.spotify.com".equals(Uri.parse(url).getHost())) {
                    view.evaluateJavascript("(function(){if(document.getElementById('spotiweb-layout'))return;"
                        + "var s=document.createElement('style');s.id='spotiweb-layout';"
                        + "s.textContent='@media(orientation:portrait){"
                        + "aside[data-testid=now-playing-bar],aside[data-testid=now-playing-bar]>div:first-child{height:auto!important;flex-direction:column!important}"
                        + "aside[data-testid=now-playing-bar]>div:first-child>div{width:100%!important;max-width:none!important}"
                        + "[data-testid*=now-playing-widget]{justify-content:center!important}"
                        + "[data-testid=general-controls] button{min-height:40px!important;min-width:40px!important}"
                        + "}';document.head.appendChild(s)})()", null);
                }
                CookieManager.getInstance().flush();
            }

            @Override public void onReceivedError(WebView view, WebResourceRequest r, WebResourceError error) {
                if (!r.isForMainFrame() || showingError || isFinishing() || isDestroyed()) return;
                loading.setVisibility(View.GONE);
                showingError = true;
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("No se pudo cargar Spotify")
                    .setMessage("Comprueba tu conexión e inténtalo de nuevo.")
                    .setPositiveButton("Reintentar", (d,w) -> view.loadUrl(HOME))
                    .setNegativeButton("Cerrar", (d,w) -> finish())
                    .setOnDismissListener(d -> showingError = false).show();
            }
        });
        player.loadUrl(HOME);
    }

    @Override protected void onPause() {
        CookieManager.getInstance().flush();
        super.onPause();
    }

    @Override public void onBackPressed() {
        if (player.canGoBack()) player.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        ((FrameLayout)player.getParent()).removeView(player);
        player.destroy();
        super.onDestroy();
    }
}

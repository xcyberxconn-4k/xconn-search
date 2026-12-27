package com.xconn.search;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.GZIPInputStream;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.Map;

public class MainActivity extends Activity {
    private WebView webView;
    private SetupServer setupServer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        webView = new WebView(this);
        webView.setBackgroundColor(0xFF050508);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new NativeBridge(), "XconnNative");
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);
        setContentView(webView);
        webView.requestFocus();
        // #tv target makes the prototype use its TV layout.
        webView.loadUrl("file:///android_asset/index.html#hatch_target=tv");
    }

    /** Bridge for the page: playlist fetching (no CORS limits) + stream playback. */
    public class NativeBridge {
        @JavascriptInterface
        public void fetchText(final String url, final String callbackId) {
            new Thread(new Runnable() {
                @Override public void run() {
                    String result = null;
                    String error = null;
                    HttpURLConnection conn = null;
                    try {
                        String current = url;
                        for (int hop = 0; hop < 6; hop++) {
                            conn = (HttpURLConnection) new URL(current).openConnection();
                            conn.setConnectTimeout(20000);
                            conn.setReadTimeout(60000);
                            conn.setInstanceFollowRedirects(false);
                            conn.setRequestProperty("User-Agent", "XconnSearch/0.3.0 (Android TV)");
                            conn.setRequestProperty("Accept-Encoding", "gzip");
                            int code = conn.getResponseCode();
                            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                                String loc = conn.getHeaderField("Location");
                                conn.disconnect();
                                if (loc == null) { error = "HTTP " + code; break; }
                                current = new URL(new URL(current), loc).toString();
                                continue;
                            }
                            if (code < 200 || code >= 300) { error = "HTTP " + code; break; }
                            InputStream in = conn.getInputStream();
                            if ("gzip".equalsIgnoreCase(conn.getContentEncoding())) {
                                in = new GZIPInputStream(in);
                            }
                            BufferedReader reader = new BufferedReader(
                                    new InputStreamReader(in, "UTF-8"));
                            StringBuilder sb = new StringBuilder();
                            char[] buf = new char[16384];
                            int n;
                            while ((n = reader.read(buf)) != -1) {
                                sb.append(buf, 0, n);
                                if (sb.length() > 40 * 1024 * 1024) break;
                            }
                            reader.close();
                            result = sb.toString();
                            break;
                        }
                    } catch (Exception e) {
                        error = e.getClass().getSimpleName() + ": " + e.getMessage();
                    } finally {
                        if (conn != null) conn.disconnect();
                    }
                    final boolean ok = result != null;
                    final String payload = ok ? result : (error != null ? error : "unknown error");
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (webView == null) return;
                            String js = "window.__xconnFetchCb && window.__xconnFetchCb("
                                    + JSONObject.quote(callbackId) + "," + ok + ","
                                    + JSONObject.quote(payload) + ")";
                            webView.evaluateJavascript(js, null);
                        }
                    });
                }
            }).start();
        }

        @JavascriptInterface
        public void playStream(final String url, final String title) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(url), "video/*");
                        if (title != null) intent.putExtra("title", title);
                        startActivity(Intent.createChooser(intent, title));
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this,
                                "لا يوجد مشغّل فيديو على الجهاز", Toast.LENGTH_LONG).show();
                    }
                }
            });
        }

        /** Start the one-shot phone setup page; returns JSON {ip,port,pin} or {error}. */
        @JavascriptInterface
        public String startSetupServer() {
            try {
                if (setupServer != null) setupServer.stop();
                setupServer = new SetupServer(new SetupServer.Callback() {
                    @Override public void onSubscription(final Map<String, String> fields) {
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (webView == null) return;
                                JSONObject obj = new JSONObject(fields);
                                String js = "window.__xconnPhoneSub && window.__xconnPhoneSub("
                                        + JSONObject.quote(obj.toString()) + ")";
                                webView.evaluateJavascript(js, null);
                            }
                        });
                    }
                });
                if (!setupServer.start()) {
                    return new JSONObject().put("error", "port").toString();
                }
                JSONObject out = new JSONObject();
                out.put("ip", deviceIp());
                out.put("port", SetupServer.PORT);
                out.put("pin", setupServer.getPin());
                return out.toString();
            } catch (Exception e) {
                return "{\"error\":\"start\"}";
            }
        }

        @JavascriptInterface
        public void stopSetupServer() {
            if (setupServer != null) { setupServer.stop(); setupServer = null; }
        }
    }


    private String deviceIp() {
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) continue;
                for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
                    if (!addr.isLoopbackAddress() && addr.isSiteLocalAddress()
                            && addr.getHostAddress().indexOf(':') < 0) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (setupServer != null) { setupServer.stop(); setupServer = null; }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        // Let D-pad / remote keys reach the WebView page (it handles arrow navigation).
        if (webView != null && event.getAction() == KeyEvent.ACTION_DOWN) {
            int code = event.getKeyCode();
            if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN
                    || code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT
                    || code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                    || code == KeyEvent.KEYCODE_NUMPAD_ENTER) {
                return super.dispatchKeyEvent(event);
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (setupServer != null) { setupServer.stop(); setupServer = null; }
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}

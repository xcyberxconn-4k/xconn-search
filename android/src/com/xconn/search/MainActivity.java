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
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.List;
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
import android.provider.Settings;
import android.text.TextUtils;
import android.database.Cursor;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.media.tv.TvView;
import android.os.Handler;
import android.os.Looper;
import android.widget.FrameLayout;
import org.json.JSONArray;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import android.os.Build;

public class MainActivity extends Activity {
    private WebView webView;
    private SetupServer setupServer;
    /* true while a real text field is focused: DPAD/ENTER belong to the IME */
    private volatile boolean editingText = false;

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
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                view.requestFocus();
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new NativeBridge(), "XconnNative");
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);
        setContentView(webView);
        webView.requestFocusFromTouch();
        webView.requestFocus();
        // #tv target makes the prototype use its TV layout.
        webView.loadUrl("file:///android_asset/index.html#hatch_target=tv");
    }

    /** Bridge for the page: playlist fetching (no CORS limits) + stream playback. */
    public class NativeBridge {
        @JavascriptInterface
        public void setEditing(final boolean editing) { editingText = editing; }

        /* v0.5.5: page asks for the IME only after OK on a form field */
        @JavascriptInterface
        public void showKeyboard() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (webView == null) return;
                    webView.requestFocus();
                    android.view.inputmethod.InputMethodManager imm =
                        (android.view.inputmethod.InputMethodManager)
                            getSystemService(INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(webView,
                        android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                }
            });
        }

        @JavascriptInterface
        public void hideKeyboard() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    if (webView == null) return;
                    android.view.inputmethod.InputMethodManager imm =
                        (android.view.inputmethod.InputMethodManager)
                            getSystemService(INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(
                        webView.getWindowToken(), 0);
                }
            });
        }

        @JavascriptInterface
        public void fetchText(final String url, final String callbackId) {
            fetchTextUa(url, "", callbackId);
        }

        @JavascriptInterface
        public void fetchTextUa(final String url, final String userAgent, final String callbackId) {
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
                            conn.setRequestProperty("User-Agent",
                                    userAgent != null && !userAgent.isEmpty() ? userAgent
                                    : "Mozilla/5.0 (Linux; Android 9; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0 Safari/537.36");
                            conn.setRequestProperty("Accept", "*/*");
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



        /** Open a web/deep link in the app that handles it (platform search etc.). */
        @JavascriptInterface
        public void openUrl(final String url) {
            runOnUiThread(new Runnable() {
                @Override public void run() { openUrlInternal(url, null); }
            });
        }

        /** Open search inside YouTube/XconnTube or a streaming platform. */
        @JavascriptInterface
        public void openAppSearch(final String platform, final String query) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    String q = query == null ? "" : query.trim();
                    String enc = Uri.encode(q);
                    String url;
                    String pkg = null;
                    String p = platform == null ? "" : platform;
                    if ("youtube".equalsIgnoreCase(p) || "xconntube".equalsIgnoreCase(p)) {
                        url = "https://www.youtube.com/results?search_query=" + enc;
                        pkg = "io.gh.reisxd.tizentube.cobalt"; // XconnTube
                    } else if ("Netflix".equalsIgnoreCase(p)) {
                        url = "https://www.netflix.com/search?q=" + enc;
                    } else if ("Shahid".equalsIgnoreCase(p)) {
                        url = "https://shahid.mbc.net/ar/search?q=" + enc;
                    } else if ("StarzPlay".equalsIgnoreCase(p)) {
                        url = "https://starzplay.com/search?q=" + enc;
                    } else if ("TOD".equalsIgnoreCase(p)) {
                        url = "https://www.tod.tv/en/search?q=" + enc;
                    } else if ("Apple TV".equalsIgnoreCase(p)) {
                        url = "https://tv.apple.com/search?term=" + enc;
                    } else if ("Hulu".equalsIgnoreCase(p)) {
                        url = "https://www.hulu.com/search?q=" + enc;
                    } else if ("Disney+".equalsIgnoreCase(p)) {
                        url = "https://www.disneyplus.com/search?q=" + enc;
                    } else if ("Prime Video".equalsIgnoreCase(p)) {
                        url = "https://www.primevideo.com/search/ref=atv_nb_sug?phrase=" + enc;
                    } else if ("OSN+".equalsIgnoreCase(p)) {
                        url = "https://www.osnplus.com/en/search?q=" + enc;
                    } else {
                        url = "https://www.google.com/search?q=" + Uri.encode(p + " " + q);
                    }
                    openUrlInternal(url, pkg);
                }
            });
        }

        private void openUrlInternal(String url, String preferredPackage) {
            if (url == null || url.length() == 0) return;
            Uri uri = Uri.parse(url);
            // 1) Preferred app (XconnTube) if installed
            if (preferredPackage != null) {
                try {
                    getPackageManager().getPackageInfo(preferredPackage, 0);
                    Intent i = new Intent(Intent.ACTION_VIEW, uri);
                    i.setPackage(preferredPackage);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                    return;
                } catch (Exception ignored) { }
            }
            // 2) Any app that handles the link (platform app / YouTube / browser)
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, uri);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return;
            } catch (Exception ignored) { }
            // 3) Chooser as last resort
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(Intent.createChooser(i, "فتح الرابط"));
            } catch (Exception e) {
                Toast.makeText(MainActivity.this,
                        "ما فيه تطبيق على الجهاز يفتح هالرابط", Toast.LENGTH_LONG).show();
            }
        }

        /** Open the device DVB app (LiveTV / DVBPlay) on a satellite channel number. */
        @JavascriptInterface
        public void openSatelliteChannel(final int number, final String name) {
            runOnUiThread(new Runnable() {
                @Override public void run() { tuneSatellite(number, name); }
            });
        }

        @JavascriptInterface
        public boolean accessibilityEnabled() { return isTuneServiceEnabled(); }

        @JavascriptInterface
        public String lastTuneDiagnostic() { return KeyInjector.diagnostic(MainActivity.this); }

        @JavascriptInterface
        public void openAccessibilitySettings() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    try {
                        Intent i = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                        Toast.makeText(MainActivity.this,
                            "فعّل: خدمة تحويل قنوات Xconn Search", Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this,
                            "افتح الإعدادات > إمكانية الوصول وفعّل خدمة Xconn Search",
                            Toast.LENGTH_LONG).show();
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
        public String appVersion() { return currentVersionName(); }

        @JavascriptInterface
        public boolean canInstallPackages() {
            if (Build.VERSION.SDK_INT < 26) return true;
            try { return getPackageManager().canRequestPackageInstalls(); }
            catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public void openInstallSettings() {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    try {
                        Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + getPackageName()));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                        Toast.makeText(MainActivity.this,
                            "اسمح بتثبيت التطبيقات من Xconn Search مرة وحدة",
                            Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        try {
                            Intent i = new Intent(Settings.ACTION_SECURITY_SETTINGS);
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(i);
                        } catch (Exception ignored) {}
                    }
                }
            });
        }

        /** Check Hassan's GitHub latest release; result via window.__xconnUpdateCb(json). */
        @JavascriptInterface
        public void checkUpdate() {
            new Thread(new Runnable() {
                @Override public void run() {
                    JSONObject out = new JSONObject();
                    try {
                        String body = httpGetText(
                            "https://api.github.com/repos/xcyberxconn-4k/xconn-search/releases/latest");
                        JSONObject rel = new JSONObject(body);
                        String tag = rel.optString("tag_name", "");
                        String notes = rel.optString("body", "");
                        String url = "", name = "";
                        long size = 0;
                        JSONArray assets = rel.optJSONArray("assets");
                        if (assets != null) {
                            for (int i = 0; i < assets.length(); i++) {
                                JSONObject a = assets.getJSONObject(i);
                                if ("XconnSearch-arm.apk".equals(a.optString("name"))) {
                                    name = a.optString("name");
                                    url = a.optString("browser_download_url", "");
                                    size = a.optLong("size", 0);
                                    break;
                                }
                            }
                        }
                        String current = currentVersionName();
                        out.put("ok", true);
                        out.put("current", current);
                        out.put("latest", tag);
                        out.put("newer", Versions.isNewer(tag, current));
                        out.put("url", url);
                        out.put("name", name);
                        out.put("size", size);
                        out.put("notes", notes.length() > 600 ? notes.substring(0, 600) : notes);
                        out.put("canInstall", canInstallPackages());
                    } catch (Exception e) {
                        try {
                            out.put("ok", false);
                            out.put("current", currentVersionName());
                            out.put("error", String.valueOf(e.getMessage()));
                        } catch (Exception ignored) {}
                    }
                    final String payload = out.toString();
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (webView == null) return;
                            webView.evaluateJavascript(
                                "window.__xconnUpdateCb && window.__xconnUpdateCb("
                                + JSONObject.quote(payload) + ")", null);
                        }
                    });
                }
            }).start();
        }

        /** Download the update APK (hard-locked to Hassan's repo) and open installer. */
        @JavascriptInterface
        public void downloadAndInstall(final String url) {
            new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        if (url == null || !url.startsWith(
                                "https://github.com/xcyberxconn-4k/xconn-search/releases/download/")) {
                            updateProgress(-1, "رابط التحديث غير موثوق");
                            return;
                        }
                        if (!canInstallPackages()) {
                            updateProgress(-2, "اسمح بتثبيت التطبيقات من Xconn Search أول");
                            return;
                        }
                        File dir = new File(getExternalFilesDir(null), "updates");
                        if (!dir.exists()) dir.mkdirs();
                        File apk = new File(dir, "XconnSearch-arm.apk");
                        String current = url;
                        HttpURLConnection conn = null;
                        for (int hop = 0; hop < 8; hop++) {
                            conn = (HttpURLConnection) new URL(current).openConnection();
                            conn.setConnectTimeout(20000);
                            conn.setReadTimeout(60000);
                            conn.setInstanceFollowRedirects(false);
                            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 9; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0 Safari/537.36");
                            int code = conn.getResponseCode();
                            if (code == 301 || code == 302 || code == 303
                                    || code == 307 || code == 308) {
                                String loc = conn.getHeaderField("Location");
                                conn.disconnect();
                                if (loc == null) throw new Exception("HTTP " + code);
                                current = new URL(new URL(current), loc).toString();
                                continue;
                            }
                            if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
                            long total = conn.getContentLength();
                            InputStream in = conn.getInputStream();
                            OutputStream os = new FileOutputStream(apk);
                            byte[] buf = new byte[65536];
                            long done = 0; int n; int lastPct = -1;
                            while ((n = in.read(buf)) != -1) {
                                os.write(buf, 0, n);
                                done += n;
                                if (total > 0) {
                                    int pct = (int) (done * 100 / total);
                                    if (pct != lastPct) { lastPct = pct; updateProgress(pct, ""); }
                                }
                            }
                            os.flush(); os.close(); in.close();
                            break;
                        }
                        if (conn != null) conn.disconnect();
                        if (!apk.isFile() || apk.length() < 10000) {
                            throw new Exception("ملف التحديث ناقص");
                        }
                        updateProgress(100, "اكتمل التنزيل، يفتح المثبّت…");
                        final File finalApk = apk;
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                try {
                                    Uri uri = Uri.parse("content://" + ApkProvider.AUTHORITY
                                            + "/" + finalApk.getName());
                                    Intent i = new Intent(Intent.ACTION_VIEW);
                                    i.setDataAndType(uri,
                                            "application/vnd.android.package-archive");
                                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(i);
                                } catch (Exception e) {
                                    Toast.makeText(MainActivity.this,
                                        "تعذّر فتح مثبّت التحديث", Toast.LENGTH_LONG).show();
                                }
                            }
                        });
                    } catch (Exception e) {
                        updateProgress(-1, "فشل التحديث: " + e.getMessage());
                    }
                }
            }).start();
        }

        @JavascriptInterface
        public void stopSetupServer() {
            if (setupServer != null) { setupServer.stop(); setupServer = null; }
        }
    }




    private String currentVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) { return "0.4.0-prototype"; }
    }

    private String httpGetText(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(60000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 9; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/90.0 Safari/537.36");
        conn.setRequestProperty("Accept", "application/vnd.github+json");
        int code = conn.getResponseCode();
        if (code < 200 || code >= 300) { conn.disconnect(); throw new Exception("HTTP " + code); }
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[16384]; int n;
        while ((n = reader.read(buf)) != -1) sb.append(buf, 0, n);
        reader.close(); conn.disconnect();
        return sb.toString();
    }

    private void updateProgress(final int pct, final String msg) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (webView == null) return;
                webView.evaluateJavascript(
                    "window.__xconnUpdateProgress && window.__xconnUpdateProgress("
                    + pct + "," + JSONObject.quote(msg == null ? "" : msg) + ")", null);
            }
        });
    }

    private boolean isTuneServiceEnabled() {
        try {
            String enabled = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (enabled == null) return false;
            String mine = getPackageName() + "/" + TuneAccessibilityService.class.getName();
            String mineShort = getPackageName() + "/.TuneAccessibilityService";
            for (String part : enabled.split(":")) {
                if (part.equalsIgnoreCase(mine) || part.equalsIgnoreCase(mineShort)) return true;
            }
        } catch (Exception ignored) {}
        return TuneAccessibilityService.instance != null;
    }

    private TvView tvOverlay;
    private boolean tvTuneSettled;

    /**
     * Layer 1: official Android TV route — find a tuner TvInput, resolve the
     * channel by display number via TvContract, and tune inside our own TvView.
     * Only activates when input AND channel are actually resolvable (channel
     * listing usually needs a privileged permission, so on many boxes this
     * quietly returns false and the DVB-app layers take over).
     */
    private boolean tryTvViewTune(final int number, final String name) {
        try {
            TvInputManager tim = (TvInputManager) getSystemService(TV_INPUT_SERVICE);
            if (tim == null) return false;
            String tunerInput = null;
            for (TvInputInfo info : tim.getTvInputList()) {
                if (info.getType() == TvInputInfo.TYPE_TUNER) { tunerInput = info.getId(); break; }
            }
            if (tunerInput == null) return false;
            Uri channelUri = null;
            Cursor c = null;
            try {
                c = getContentResolver().query(TvContract.Channels.CONTENT_URI,
                        new String[]{TvContract.Channels._ID,
                                TvContract.Channels.COLUMN_DISPLAY_NUMBER,
                                TvContract.Channels.COLUMN_INPUT_ID},
                        null, null, null);
                if (c != null) {
                    while (c.moveToNext()) {
                        String disp = c.getString(1);
                        if (disp != null && disp.trim().equals(String.valueOf(number))) {
                            channelUri = TvContract.buildChannelUri(c.getLong(0));
                            if (c.getString(2) != null) tunerInput = c.getString(2);
                            break;
                        }
                    }
                }
            } finally { if (c != null) c.close(); }
            if (channelUri == null) return false;
            final String inputId = tunerInput;
            final Uri uri = channelUri;
            tvTuneSettled = false;
            tvOverlay = new TvView(this);
            tvOverlay.setCallback(new TvView.TvInputCallback() {
                @Override public void onVideoAvailable(String input) {
                    tvTuneSettled = true;
                    Toast.makeText(MainActivity.this,
                            "قناة " + number + (name != null ? " · " + name : "") + " — رجوع للإغلاق",
                            Toast.LENGTH_SHORT).show();
                }
                @Override public void onVideoUnavailable(String input, int reason) {
                    if (!tvTuneSettled) { tvTuneSettled = true; closeTvOverlay(); launchDvbLayers(number, name); }
                }
            });
            FrameLayout root = new FrameLayout(this);
            root.addView(webView);
            root.addView(tvOverlay, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            setContentView(root);
            tvOverlay.requestFocus();
            tvOverlay.tune(inputId, uri);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override public void run() {
                    if (!tvTuneSettled) { tvTuneSettled = true; closeTvOverlay(); launchDvbLayers(number, name); }
                }
            }, 6000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void closeTvOverlay() {
        try {
            if (tvOverlay != null) { tvOverlay.reset(); tvOverlay = null; }
            if (webView != null) {
                if (webView.getParent() instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) webView.getParent()).removeView(webView);
                }
                setContentView(webView);
                webView.requestFocus();
            }
        } catch (Exception ignored) {}
    }

    private void tuneSatellite(int number, String name) {
        if (tryTvViewTune(number, name)) return;
        launchDvbLayers(number, name);
    }

    /** Layers 2-3: launch LiveTV/DVBPlay, then digit-key sequence attempt. */
    private void launchDvbLayers(final int number, String name) {
        PackageManager pm = getPackageManager();
        List<String> candidates = new ArrayList<String>();
        SharedPreferences prefs = getSharedPreferences("xconn", MODE_PRIVATE);
        String winner = prefs.getString("dvbPackage", null);
        if (winner != null) candidates.add(winner);
        // Rank installed launcher/leanback apps by label (LiveTV, DVBPlay, ...)
        List<ResolveInfo> found = new ArrayList<ResolveInfo>();
        String[] cats = {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER};
        for (String cat : cats) {
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(cat);
            try { found.addAll(pm.queryIntentActivities(q, 0)); } catch (Exception ignored) {}
        }
        // sort by rank
        java.util.Collections.sort(found, new java.util.Comparator<ResolveInfo>() {
            @Override public int compare(ResolveInfo a, ResolveInfo b) {
                int ra = DvbApps.rank(String.valueOf(a.loadLabel(getPackageManager())));
                int rb = DvbApps.rank(String.valueOf(b.loadLabel(getPackageManager())));
                if (ra < 0) ra = 99; if (rb < 0) rb = 99;
                return ra - rb;
            }
        });
        for (ResolveInfo ri : found) {
            String label = String.valueOf(ri.loadLabel(pm));
            if (DvbApps.rank(label) < 0) continue;
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || candidates.contains(pkg)) continue;
            candidates.add(pkg);
        }
        for (String pkg : DvbApps.KNOWN_PACKAGES) {
            if (candidates.contains(pkg)) continue;
            try { pm.getPackageInfo(pkg, 0); candidates.add(pkg); }
            catch (Exception ignored) {}
        }
        for (String pkg : candidates) {
            if (tryLaunchDvb(pm, pkg, number, name)) {
                prefs.edit().putString("dvbPackage", pkg).apply();
                KeyInjector.armPending(number, pkg);
                if (!isTuneServiceEnabled()) {
                    // No accessibility timing: try keys after a fixed delay.
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override public void run() {
                            if (!KeyInjector.sequenceDone) {
                                KeyInjector.sendChannelKeys(MainActivity.this, number,
                                    new KeyInjector.Done() {
                                        @Override public void onDone(final boolean ok, String diag) {
                                            runOnUiThread(new Runnable() {
                                                @Override public void run() {
                                                    Toast.makeText(MainActivity.this,
                                                        ok ? "أرسلنا رقم القناة " + number + " بعدة طرق — إذا ما تغيّرت القناة فالسوفتوير ما قبل كتابة الرقم"
                                                           : "فتحنا LiveTV/DVBPlay بس السوفتوير ما قبل كتابة الرقم — يحتاج ربط رسمي من المصنع",
                                                        Toast.LENGTH_LONG).show();
                                                }
                                            });
                                        }
                                    });
                            }
                        }
                    }, 4000);
                    Toast.makeText(this,
                        "فعّل خدمة تحويل القنوات من زر «خدمة التحويل» لتحويل أدق",
                        Toast.LENGTH_LONG).show();
                }
                return;
            }
        }
        Toast.makeText(this, "ما لقيت تطبيق LiveTV أو DVBPlay على الجهاز",
                Toast.LENGTH_LONG).show();
    }

    private boolean tryLaunchDvb(PackageManager pm, String pkg, int number, String name) {
        // (a) TvContract channel URI
        try {
            Intent tv = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("content://android.media.tv/channel/" + number));
            tv.setPackage(pkg);
            tv.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (pm.resolveActivity(tv, 0) != null) { startActivity(tv); return true; }
        } catch (Exception ignored) {}
        Intent launch = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (launch == null) launch = pm.getLaunchIntentForPackage(pkg);
        if (launch == null) return false;
        // (b) launch + channel extras
        try {
            Intent i = new Intent(launch);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            for (String key : DvbApps.CHANNEL_EXTRA_KEYS) {
                i.putExtra(key, number);
                i.putExtra(key + "_str", String.valueOf(number));
            }
            if (name != null) i.putExtra("channelName", name);
            startActivity(i);
            return true;
        } catch (Exception ignored) {}
        // (c) plain launch
        try {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
            return true;
        } catch (Exception ignored) { return false; }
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

    /** Remote keys the page handles itself via window.__xconnKey(code). */
    static boolean isRemoteKey(int code) {
        return code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN
                || code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT
                || code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER
                || code == KeyEvent.KEYCODE_CHANNEL_UP || code == KeyEvent.KEYCODE_CHANNEL_DOWN;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        /* v0.5.2 decisive remote fix: intercept DPAD/ENTER natively and hand
           them to the page's spatial navigation. Previously keys were left
           to WebView focus delivery, which on this firmware often never
           reaches JS — forcing mouse mode. While a text field is being
           edited, keys pass through so the system keyboard keeps working.
           Media/volume keys always pass through. */
        if (webView != null && !editingText && tvOverlay == null
                && isRemoteKey(event.getKeyCode())) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                final int code = event.getKeyCode();
                webView.evaluateJavascript(
                        "window.__xconnKey && window.__xconnKey(" + code + ")",
                        null);
            }
            return true; /* consume DOWN and UP: no double handling */
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onBackPressed() {
        if (tvOverlay != null) { tvTuneSettled = true; closeTvOverlay(); return; }
        if (webView != null) {
            // Let the page close its topmost panel/banner first (remote Back).
            webView.evaluateJavascript(
                "(window.__xconnBack && window.__xconnBack()) ? 'handled' : 'exit'",
                new android.webkit.ValueCallback<String>() {
                    @Override public void onReceiveValue(String value) {
                        if (value == null || !value.contains("handled")) {
                            MainActivity.super.onBackPressed();
                        }
                    }
                });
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

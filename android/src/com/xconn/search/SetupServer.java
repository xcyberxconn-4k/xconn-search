package com.xconn.search;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

/**
 * One-shot local web setup page (Hassan's idea): while the subscription
 * panel is open, the user opens http://<device-ip>:8282 on their phone and
 * pastes the IPTV subscription instead of typing with the remote.
 * Pure Java (no Android deps) so it can be unit-tested on a desktop JVM.
 * Security: random 4-digit PIN shown on TV, auto-stop after a successful
 * submit or 10 minutes, nothing is logged.
 */
public class SetupServer {
    public interface Callback {
        void onSubscription(Map<String, String> fields);
    }

    public static final int PORT = 8282;
    private static final long TIMEOUT_MS = 10 * 60 * 1000L;
    private static final int MAX_HEADER = 16 * 1024;
    private static final int MAX_BODY = 64 * 1024;

    private final Callback callback;
    private final String pin;
    private ServerSocket serverSocket;
    private Thread thread;
    private volatile boolean running;
    private long deadline;

    public SetupServer(Callback callback) {
        this.callback = callback;
        this.pin = String.format("%04d", new SecureRandom().nextInt(10000));
    }

    // Visible for tests.
    SetupServer(Callback callback, String pin) {
        this.callback = callback;
        this.pin = pin;
    }

    public String getPin() { return pin; }
    public boolean isRunning() { return running; }

    public synchronized boolean start() {
        if (running) return true;
        try {
            serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new InetSocketAddress(PORT));
            serverSocket.setSoTimeout(1000);
        } catch (Exception e) {
            return false;
        }
        running = true;
        deadline = System.currentTimeMillis() + TIMEOUT_MS;
        thread = new Thread(new Runnable() {
            @Override public void run() { loop(); }
        }, "xconn-setup-server");
        thread.setDaemon(true);
        thread.start();
        return true;
    }

    public synchronized void stop() {
        running = false;
        if (serverSocket != null) {
            try { serverSocket.close(); } catch (Exception ignored) {}
            serverSocket = null;
        }
    }

    private void loop() {
        while (running) {
            if (System.currentTimeMillis() > deadline) break;
            Socket socket = null;
            try {
                socket = serverSocket.accept();
            } catch (java.net.SocketTimeoutException e) {
                continue;
            } catch (Exception e) {
                break;
            }
            final Socket s = socket;
            Thread t = new Thread(new Runnable() {
                @Override public void run() { handle(s); }
            });
            t.setDaemon(true);
            t.start();
        }
        stop();
    }

    private void handle(Socket socket) {
        try {
            socket.setSoTimeout(15000);
            InputStream in = socket.getInputStream();
            ByteArrayOutputStream head = new ByteArrayOutputStream();
            int matched = 0;
            int b;
            while ((b = in.read()) != -1 && head.size() < MAX_HEADER) {
                head.write(b);
                if ((matched == 0 || matched == 2) && b == '\r') matched++;
                else if ((matched == 1 || matched == 3) && b == '\n') {
                    matched++;
                    if (matched == 4) break;
                } else matched = 0;
            }
            String headers = new String(head.toByteArray(), "UTF-8");
            String[] lines = headers.split("\r\n");
            if (lines.length == 0) { socket.close(); return; }
            String[] req = lines[0].split(" ");
            String method = req.length > 0 ? req[0] : "";
            String path = req.length > 1 ? req[1] : "/";
            int contentLength = 0;
            boolean chunked = false;
            for (String line : lines) {
                int colon = line.indexOf(':');
                if (colon > 0 && line.substring(0, colon).trim()
                        .equalsIgnoreCase("Content-Length")) {
                    try { contentLength = Integer.parseInt(line.substring(colon + 1).trim()); }
                    catch (Exception ignored) {}
                }
                if (colon > 0 && line.substring(0, colon).trim()
                        .equalsIgnoreCase("Transfer-Encoding")
                        && line.toLowerCase().contains("chunked")) chunked = true;
            }
            if ("GET".equals(method)) {
                respond(socket, 200, formPage(null, null));
            } else if ("POST".equals(method) && path.startsWith("/submit")) {
                byte[] body;
                if (chunked) {
                    body = readChunked(in);
                } else {
                    if (contentLength <= 0 || contentLength > MAX_BODY) {
                        respond(socket, 400, messagePage("طلب غير صالح", "حاول مرة ثانية."));
                        return;
                    }
                    body = new byte[contentLength];
                    int read = 0;
                    while (read < contentLength) {
                        int n = in.read(body, read, contentLength - read);
                        if (n == -1) break;
                        read += n;
                    }
                    if (read < contentLength) {
                        byte[] part = new byte[read];
                        System.arraycopy(body, 0, part, 0, read);
                        body = part;
                    }
                }
                Map<String, String> fields = parseForm(new String(body, "UTF-8"));
                if (!pin.equals(fields.get("pin"))) {
                    respond(socket, 403, formPage(
                        "رمز PIN غير صحيح — تأكد من الرقم الظاهر على شاشة التلفزيون.", fields));
                    return;
                }
                String error = validate(fields);
                if (error != null) {
                    respond(socket, 400, formPage(error, fields));
                    return;
                }
                fields.remove("pin");
                if (callback != null) callback.onSubscription(fields);
                respond(socket, 200, messagePage("تمت الإضافة ✅",
                        "وصل الاشتراك إلى الجهاز وبدأ تحميله. تقدر تقفل هذي الصفحة."));
                stop(); // one-shot: close after successful submit
            } else {
                respond(socket, 404, messagePage("غير موجود", "ارجع للصفحة الرئيسية."));
            }
        } catch (Exception ignored) {
            // Never log request data: it may contain subscription credentials.
        } finally {
            try { socket.close(); } catch (Exception ignored) {}
        }
    }

    private static byte[] readChunked(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (out.size() <= MAX_BODY) {
            String sizeLine = readLine(in);
            if (sizeLine == null) break;
            int semi = sizeLine.indexOf(';');
            if (semi >= 0) sizeLine = sizeLine.substring(0, semi);
            int size;
            try { size = Integer.parseInt(sizeLine.trim(), 16); }
            catch (Exception e) { break; }
            if (size <= 0) { readLine(in); break; }
            byte[] buf = new byte[size];
            int read = 0;
            while (read < size) {
                int n = in.read(buf, read, size - read);
                if (n == -1) break;
                read += n;
            }
            out.write(buf, 0, read);
            readLine(in); // trailing CRLF
        }
        return out.toByteArray();
    }

    private static String readLine(InputStream in) throws Exception {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') line.write(b);
            if (line.size() > 8192) break;
        }
        return line.size() == 0 && b == -1 ? null : new String(line.toByteArray(), "UTF-8");
    }

    static Map<String, String> parseForm(String body) throws Exception {
        Map<String, String> out = new HashMap<String, String>();
        if (body == null || body.isEmpty()) return out;
        for (String pair : body.split("&")) {
            int eq = pair.indexOf('=');
            if (eq < 0) continue;
            String key = URLDecoder.decode(pair.substring(0, eq), "UTF-8");
            String value = URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
            out.put(key, value.trim());
        }
        return out;
    }

    static String validate(Map<String, String> f) {
        String mode = f.get("mode");
        if ("m3u".equals(mode)) {
            String m3u = clean(f.get("m3u"));
            // A full Xtream link pasted in the M3U box still works as Xtream.
            if (m3u != null && m3u.toLowerCase().contains("get.php")) {
                f.put("server", m3u); f.remove("m3u"); mode = "xtream";
            } else {
                if (isEmpty(m3u)) return "حط رابط قائمة M3U.";
                f.put("m3u", withScheme(m3u));
                return null;
            }
        }
        f.put("mode", "xtream");
        String server = clean(f.get("server"));
        String username = trim(f.get("username"));
        String password = f.get("password");
        if (isEmpty(server))
            return "عبّي رابط السيرفر — أو الصق رابط get.php الكامل اللي وصلك من مزوّد الاشتراك.";
        // .m3u link pasted in the server box -> treat as M3U subscription.
        String lower = server.toLowerCase();
        if ((lower.contains(".m3u") ) && !lower.contains("get.php")) {
            f.put("mode", "m3u"); f.put("m3u", withScheme(server));
            f.remove("server"); f.remove("username"); f.remove("password");
            return null;
        }
        if (isEmpty(username)) username = queryParam(server, "username");
        if (isEmpty(password)) password = queryParam(server, "password");
        String base = server;
        int q = base.indexOf('?'); if (q >= 0) base = base.substring(0, q);
        int h = base.indexOf('#'); if (h >= 0) base = base.substring(0, h);
        base = base.replaceAll("(?i)/(get|player_api|panel_api)\\.php$", "")
                   .replaceAll("/+$", "");
        if (isEmpty(username))
            return "ناقص اسم المستخدم — عبّيه، أو الصق رابط get.php الكامل في خانة السيرفر.";
        if (isEmpty(password))
            return "ناقصة كلمة المرور — عبّيها، أو الصق رابط get.php الكامل في خانة السيرفر.";
        f.put("server", withScheme(base));
        f.put("username", username);
        f.put("password", password);
        f.remove("m3u");
        return null;
    }

    private static String clean(String v) {
        return v == null ? null : v.replaceAll("[\\s\\u200e\\u200f]+", "").trim();
    }
    private static String trim(String v) { return v == null ? null : v.trim(); }
    private static String withScheme(String v) {
        return v.toLowerCase().startsWith("http://") || v.toLowerCase().startsWith("https://")
                ? v : "http://" + v;
    }
    private static String queryParam(String url, String key) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("[?&]" + key + "=([^&#]*)").matcher(url);
        if (!m.find()) return null;
        try { return URLDecoder.decode(m.group(1), "UTF-8"); }
        catch (Exception e) { return m.group(1); }
    }

    private static boolean isEmpty(String s) { return s == null || s.trim().isEmpty(); }

    private void respond(Socket socket, int code, String html) throws Exception {
        byte[] bytes = html.getBytes("UTF-8");
        String status = code == 200 ? "OK" : code == 403 ? "Forbidden"
                : code == 404 ? "Not Found" : "Bad Request";
        OutputStream out = socket.getOutputStream();
        String head = "HTTP/1.1 " + code + " " + status + "\r\n"
                + "Content-Type: text/html; charset=utf-8\r\n"
                + "Content-Length: " + bytes.length + "\r\n"
                + "Cache-Control: no-store\r\nConnection: close\r\n\r\n";
        out.write(head.getBytes("UTF-8"));
        out.write(bytes);
        out.flush();
    }

    private String formPage(String error, Map<String, String> keep) {
        String kPin = esc(keep == null ? "" : keep.get("pin"));
        String kName = esc(keep == null ? "" : keep.get("name"));
        String kServer = esc(keep == null ? "" : keep.get("server"));
        String kUser = esc(keep == null ? "" : keep.get("username"));
        String kM3u = esc(keep == null ? "" : keep.get("m3u"));
        boolean m3uMode = keep != null && "m3u".equals(keep.get("mode"));
        String err = error == null ? ""
                : "<p style=\"background:#3a1414;color:#ff8a80;padding:12px;border-radius:12px\">"
                + error + "</p>";
        return "<!DOCTYPE html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<title>Xconn Search — إضافة اشتراك</title><style>"
                + "body{font-family:system-ui,sans-serif;background:#050508;color:#f5f5f7;margin:0;padding:20px}"
                + "h1{font-size:22px}.card{max-width:520px;margin:auto;background:#141419;border:1px solid #2a2a33;"
                + "border-radius:20px;padding:20px}label{display:block;margin:14px 0 6px;color:#b9b9c4;font-weight:700}"
                + "input{width:100%;box-sizing:border-box;background:#101013;border:2px solid #2a2a33;border-radius:12px;"
                + "color:#fff;font-size:17px;padding:12px;direction:ltr;text-align:left}"
                + "input.rtl{direction:rtl;text-align:right}"
                + "button{width:100%;margin-top:20px;background:#ffc400;color:#171200;border:0;border-radius:14px;"
                + "font-size:18px;font-weight:800;padding:14px}.modes{display:flex;gap:8px}"
                + ".modes label{flex:1;text-align:center;background:#1d1d24;border-radius:12px;padding:10px;cursor:pointer}"
                + ".pin{font-size:26px;letter-spacing:8px;text-align:center}"
                + "</style></head><body><div class=\"card\">"
                + "<h1>إضافة اشتراك IPTV إلى Xconn Search</h1>"
                + "<p style=\"color:#b9b9c4\">الصق بيانات اشتراكك هنا، وبتوصل للجهاز مباشرة. "
                + "البيانات ما تطلع برا شبكتك المحلية.</p>" + err
                + "<form method=\"POST\" action=\"/submit\">"
                + "<label>رمز PIN الظاهر على التلفزيون</label>"
                + "<input class=\"pin\" name=\"pin\" inputmode=\"numeric\" autocomplete=\"off\" maxlength=\"4\" required value=\"" + kPin + "\">"
                + "<label>اسم الاشتراك (اختياري)</label>"
                + "<input class=\"rtl\" name=\"name\" autocomplete=\"off\" placeholder=\"اشتراكي\" value=\"" + kName + "\">"
                + "<label>نوع الاشتراك</label><div class=\"modes\">"
                + "<label><input type=\"radio\" name=\"mode\" value=\"xtream\"" + (m3uMode ? "" : " checked") + " onchange=\"toggle()\"> Xtream</label>"
                + "<label><input type=\"radio\" name=\"mode\" value=\"m3u\"" + (m3uMode ? " checked" : "") + " onchange=\"toggle()\"> M3U</label></div>"
                + "<div id=\"xtreamFields\"" + (m3uMode ? " style=\"display:none\"" : "") + ">"
                + "<label>رابط السيرفر</label><input name=\"server\" autocomplete=\"off\" autocapitalize=\"none\" placeholder=\"http://example.com:8080\" value=\"" + kServer + "\">"
                + "<p style=\"color:#b9b9c4;font-size:14px\">تقدر تلصق رابط get.php الكامل هنا وبيتعبّى اسم المستخدم وكلمة المرور منه تلقائيًا.</p>"
                + "<label>اسم المستخدم</label><input name=\"username\" autocomplete=\"off\" autocapitalize=\"none\" value=\"" + kUser + "\">"
                + "<label>كلمة المرور</label><input name=\"password\" type=\"password\" autocomplete=\"off\">"
                + "</div><div id=\"m3uFields\"" + (m3uMode ? "" : " style=\"display:none\"") + ">"
                + "<label>رابط قائمة M3U</label><input name=\"m3u\" autocomplete=\"off\" autocapitalize=\"none\" placeholder=\"http://example.com/playlist.m3u\" value=\"" + kM3u + "\">"
                + "</div>"
                + "<button type=\"submit\">إرسال إلى الجهاز</button></form>"
                + "<script>function toggle(){var m=document.querySelector('input[name=mode]:checked').value;"
                + "document.getElementById('xtreamFields').style.display=m==='xtream'?'block':'none';"
                + "document.getElementById('m3uFields').style.display=m==='m3u'?'block':'none';}</script>"
                + "</div></body></html>";
    }

    private static String esc(String v) {
        if (v == null) return "";
        return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String messagePage(String title, String body) {
        return "<!DOCTYPE html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<title>Xconn Search</title></head>"
                + "<body style=\"font-family:system-ui,sans-serif;background:#050508;color:#f5f5f7;"
                + "text-align:center;padding:60px 20px\"><h1>" + title + "</h1><p>" + body
                + "</p></body></html>";
    }
}

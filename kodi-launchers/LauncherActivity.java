package org.anderoid.launchers;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.widget.Toast;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.json.JSONArray;

public final class LauncherActivity extends Activity {
    private static final String KODI = "org.xbmc.kodi";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            String path = getPackageManager().getApplicationInfo(getPackageName(),
                PackageManager.GET_META_DATA).metaData.getString("anderoid.route");
            Intent intent = getPackageManager().getLaunchIntentForPackage(KODI);
            if (intent == null) intent = getPackageManager().getLeanbackLaunchIntentForPackage(KODI);
            if (intent == null) throw new IllegalStateException("Kodi is not installed");
            startActivity(intent);
            new Thread(() -> openRoute(path), "anderoid-kodi-launch").start();
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void openRoute(String path) {
        String error = "Kodi did not respond";
        long end = android.os.SystemClock.elapsedRealtime() + 45000;
        try {
            Thread.sleep(1200);
            while (android.os.SystemClock.elapsedRealtime() < end) {
                try {
                    JSONObject state = call("GUI.GetProperties", new JSONObject().put(
                        "properties", new JSONArray().put("currentwindow")));
                    if (state.optJSONObject("currentwindow") == null) throw new Exception("Kodi is loading");
                    int windowId = state.getJSONObject("currentwindow").optInt("id");
                    if (windowId <= 0 || windowId == 12999) throw new Exception("Kodi is loading");
                    JSONObject params = new JSONObject().put("window", "videos").put(
                        "parameters", new JSONArray().put(path).put("return"));
                    request("GUI.ActivateWindow", params);
                    runOnUiThread(this::finish);
                    return;
                } catch (Exception e) {
                    error = e.getMessage();
                    Thread.sleep(700);
                }
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        final String msg = error;
        runOnUiThread(() -> {
            Toast.makeText(this, "Kodi shortcut: " + msg + ". Enable local application control (TCP 9090).",
                Toast.LENGTH_LONG).show();
            finish();
        });
    }

    private JSONObject call(String method, JSONObject params) throws Exception {
        return request(method, params).getJSONObject("result");
    }

    private JSONObject request(String method, JSONObject params) throws Exception {
        JSONObject request = new JSONObject().put("jsonrpc", "2.0").put("id", 1)
            .put("method", method).put("params", params);
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", 9090), 1500);
            socket.setSoTimeout(2500);
            socket.getOutputStream().write(request.toString().getBytes(StandardCharsets.UTF_8));
            socket.getOutputStream().flush();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = socket.getInputStream().read(buf)) != -1) {
                out.write(buf, 0, n);
                if (out.size() > 65536) throw new Exception("Unexpected response");
                JSONObject response;
                try { response = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8)); }
                catch (org.json.JSONException incomplete) { continue; }
                if (response.has("error")) throw new Exception(response.getJSONObject("error").optString("message"));
                if (response.has("result")) return response;
            }
            throw new Exception("Kodi closed connection");
        }
    }
}

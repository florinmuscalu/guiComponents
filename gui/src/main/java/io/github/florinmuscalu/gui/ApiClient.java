package io.github.florinmuscalu.gui;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.GZIPInputStream;

import javax.net.ssl.HttpsURLConnection;

/**
 * HTTP/JSON client for the apps' backend.
 *
 * <p>Each request runs off the main thread on a single background executor, so
 * calls are naturally serialized one-at-a-time (the behaviour the old
 * {@code apiCallsLatch} hand-rolled).
 */
public final class ApiClient {

    private static final String TAG = "ApiClient";

    private final String baseUrl;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * POST {@code content} (or an empty body) to {@code baseUrl + api}; if a 200 is
     * returned, the JSON body is parsed and delivered to {@code callBack}.
     */
    public void call(String api, @Nullable JSONObject content, @Nullable ApiCallBack callBack) {
        executor.execute(() -> {
            int code = 0;
            JSONObject result = null;
            HttpsURLConnection connection = null;
            try {
                URL url = new URL(baseUrl + api);
                connection = (HttpsURLConnection) url.openConnection();
                connection.setConnectTimeout(15000);   // don't block the single executor thread forever
                connection.setReadTimeout(20000);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setRequestProperty("Accept-Encoding", "gzip");
                connection.setRequestProperty("Accept", "application/json");
                connection.setDoOutput(true);
                connection.setDoInput(true);
                connection.setUseCaches(false);
                connection.connect();
                try (DataOutputStream out = new DataOutputStream(connection.getOutputStream())) {
                    out.writeBytes(content == null ? "{}" : content.toString());
                    out.flush();
                }
                code = connection.getResponseCode();
                if (code == 200) {
                    result = parseBody(connection);
                }
            } catch (Exception e) {
                AppLog.e(TAG, "API call failed: " + api, e);
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
            if (callBack != null) {
                try {
                    callBack.callBack(code, result);
                } catch (Exception e) {
                    AppLog.e(TAG, "API callback failed: " + api, e);
                }
            }
        });
    }

    private JSONObject parseBody(HttpsURLConnection connection) throws IOException, JSONException {
        InputStream stream = "gzip".equals(connection.getContentEncoding())
                ? new GZIPInputStream(connection.getInputStream())
                : connection.getInputStream();
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        String raw = body.toString();
        try {
            return new JSONObject(normalize(raw));
        } catch (Exception ignored) {
            return new JSONObject(raw);
        }
    }

    /** Cleans up the backend's occasionally double-encoded JSON (kept verbatim from the original). */
    private static String normalize(String json) {
        return json.replaceAll("\\\\r\\\\n", "")
                .replace("\"{", "{")
                .replace("}\",", "},")
                .replace("}\"", "}")
                .replace("\\", "");
    }
}

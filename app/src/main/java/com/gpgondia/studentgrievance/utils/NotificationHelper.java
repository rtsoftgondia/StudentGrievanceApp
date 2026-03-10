package com.gpgondia.studentgrievance.utils;

import android.util.Base64;
import android.util.Log;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * FCM push via HTTP V1 API using Service Account JWT.
 * Compatible with Android API 24+.
 *
 * ── Fill in the three constants below ──────────────────────────────────────
 *  PROJECT_ID   → "project_id"    from your Service Account JSON
 *  CLIENT_EMAIL → "client_email"  from your Service Account JSON
 *  PRIVATE_KEY  → "private_key"   from your Service Account JSON
 *               Paste the full value exactly as-is from the JSON file.
 *               e.g. "-----BEGIN PRIVATE KEY-----\nMIIE...\n-----END PRIVATE KEY-----\n"
 * ───────────────────────────────────────────────────────────────────────────
 */
public class NotificationHelper {

    private static final String TAG = "NotificationHelper";

    // ── ✏️  Replace these three values ───────────────────────────────────────

    private static final String PROJECT_ID   = "studentgrienanceapp";
    private static final String CLIENT_EMAIL = "firebase-adminsdk-fbsvc@studentgrienanceapp.iam.gserviceaccount.com";
    private static final String PRIVATE_KEY  = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDRouQ7ttJfy3mVpdakwAbbTvUD1MeYDnQC9D/L55shbnAuQE0fXexxklR+E1B8otsJ3FNBPp6ORX9e4YSi2d4PXB9Dg8mJUrAiaO2beIZv4OHd9NLgNzybgmhvYcT8VRxl7fDxW5YJS+CYLikQp+vVcMIVRYWGfIMPpQNm1nHxPCV8DuvkuBBueeqCosprtmkcMvHp5g7ehDCpOAB+GmrA7mYtluNIDI8I90SL4o6huP4ST21wtk8Ai2d+XXFmUHPSufTcB3oJqc5vbKv3r1L39VWLRUHWPbJjIbqu5bQxNDeUe9VORdTllGPAoVearMJLH1LpkMA0p85HPymzDv3hAgMBAAECggEABp6IwQSaH+w3f+zR74x2AEwTRcuyLFrzJCS83vNb3Ue0wxZvWPjePmJ1yIVTmpvfJAXmRb50bd7ukVBi9RbBVuV8bI/8t8P59nGEZHmpxQk/bdgNJdyYoqW7e8jahMfV3bdlpDlVbiBh4cGTX7NC/w+lu9uLcR5Sr8Ebb7krCog3rCSpwCIhnldyNvRKaKf5D3v5mDo7IlUFGqvyZ/TmLWE7G2SO2lIxKnMQE0mv2/nJUTIUm0ZRf4KaCbLk5TBiYiyPjdW8l6B0/wbNLl5EOqS+qVB15h1gO9mOrgwVo9WFu7nrBSD0sSrTG+iGhgSW/TPVKMkQuoV/fwawDGqLAQKBgQDyyEBxXKn0I1dSF8mSN0kj8sZPOZQAJqToAvJIrT93G5xo3+RFbqA4+i5IGKGvknz9WDZ0RxtVnmukOR4WObtKtW3DQh4elnIl0I5I0DMBzConhzn5iqRc8YQVbQFejYq8lem2bCAQfJE2y3sgwtDg5EQvjD8JaGZkpeBYlA+CxwKBgQDdDKwZm7LXnc67lZcSUIDaAzFzUtD7WYCsUQdmLaRrckJskQnC77oXIg5IM12DTrNuNrVJUyPzYkbUORdIXBguvHBExM2s7k3ZgluOuIsrx7blBM//kHjg1qwtjcGRsMvs+/mIkX2f2+BWWfpd84PWn5Q/fodMyYF+Lx7ubYXSFwKBgGZlcVCerYursDOOltSVfsKrrVpSxYo+wkScoYVnlKHuwkw1SfjCzM7bLdP4l5EObqsHnofySaQV2f58nKTxGn5LAQ1egIeUGna6fJhXP3wdmRXs4dXO1L3imzvSKsavWflqHRV0ix2I/FIpBjhuEl0XyW5ob1nPb4g5seKKJ/SXAoGAH89OCNVeFCcyc84gElOhZz4kZJsbVcBYgvOaI/sXeRrVMjhg9jt3RRLyiTNTFq1Bpu+agPXE66ZN2QZqMlCGbltRsKO9kVAtxco7kLs/08oGqMhbgkRxELHzzw5iN6wAfJb6HswJDvMeQm7qV5DOfRkzxTtZDxTEXLs9MURziHsCgYAF6jtkCxG0D66HFde+24kad50SQGHYI1h9BpC2ybibEyfCSUr2FlQ75zpHfRwO2k0zRWnPF5RS6NoxhFkxtdpQPemLzSrqMpGHPnZnEdN+A1SK3zE2UCLQh9MCoHbw2AggpiZM6yhDGvak5qEKlc8EcSnramDtwkzMkttH8Ns9RQ==";

    // ─────────────────────────────────────────────────────────────────────────

    private static final String FCM_URL =
            "https://fcm.googleapis.com/v1/projects/" + PROJECT_ID + "/messages:send";
    private static final String OAUTH_URL = "https://oauth2.googleapis.com/token";
    private static final String FCM_SCOPE = "https://www.googleapis.com/auth/firebase.messaging";

    private static final ExecutorService pool = Executors.newCachedThreadPool();

    // ── Public API ────────────────────────────────────────────────────────────

    public static void sendToToken(String token, String title, String body) {
        if (token == null || token.isEmpty()) return;
        pool.execute(() -> {
            try {
                String accessToken = getAccessToken();
                if (accessToken == null) {
                    Log.e(TAG, "Could not get access token");
                    return;
                }

                JSONObject notification = new JSONObject();
                notification.put("title", title);
                notification.put("body",  body);

                JSONObject data = new JSONObject();
                data.put("title", title);
                data.put("body",  body);

                JSONObject androidConfig = new JSONObject();
                androidConfig.put("priority", "HIGH");

                JSONObject msg = new JSONObject();
                msg.put("token",        token);
                msg.put("notification", notification);
                msg.put("data",         data);
                msg.put("android",      androidConfig);

                JSONObject payload = new JSONObject();
                payload.put("message", msg);

                postToFCM(payload.toString(), accessToken);

            } catch (Exception e) {
                Log.e(TAG, "sendToToken error: " + e.getMessage());
            }
        });
    }

    public static void sendToAllAdmins(String title, String body) {
        FirebaseDatabase.getInstance().getReference("users")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        for (DataSnapshot s : snapshot.getChildren()) {
                            String role  = s.child("role").getValue(String.class);
                            String token = s.child("fcmToken").getValue(String.class);
                            if (("admin".equals(role) || "superadmin".equals(role))
                                    && token != null && !token.isEmpty()) {
                                sendToToken(token, title, body);
                            }
                        }
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    public static void sendToDeptHOD(String department, String title, String body) {
        FirebaseDatabase.getInstance().getReference("users")
                .orderByChild("department").equalTo(department)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        for (DataSnapshot s : snapshot.getChildren()) {
                            String role  = s.child("role").getValue(String.class);
                            String token = s.child("fcmToken").getValue(String.class);
                            if (("admin".equals(role) || "superadmin".equals(role))
                                    && token != null && !token.isEmpty()) {
                                sendToToken(token, title, body);
                            }
                        }
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    public static void sendToStudent(String studentUid, String title, String body) {
        if (studentUid == null || studentUid.isEmpty()) return;
        FirebaseDatabase.getInstance().getReference("users").child(studentUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String token = snapshot.child("fcmToken").getValue(String.class);
                        if (token != null && !token.isEmpty())
                            sendToToken(token, title, body);
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private static void postToFCM(String payload, String accessToken) {
        try {
            URL url = new URL(FCM_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            conn.setRequestProperty("Content-Type", "application/json; UTF-8");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            OutputStream os = conn.getOutputStream();
            os.write(payload.getBytes(StandardCharsets.UTF_8));
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            Log.d(TAG, "FCM V1 response: " + code);

            if (code != 200) {
                String errBody = readStream(conn.getErrorStream());
                Log.e(TAG, "FCM error body: " + errBody);

                // Auto-clean stale/unregistered tokens from Firebase
                if (errBody.contains("UNREGISTERED") || code == 404) {
                    try {
                        JSONObject p   = new JSONObject(payload);
                        String token   = p.getJSONObject("message").getString("token");
                        removeStaleToken(token);
                    } catch (Exception ignored) { }
                }
            }
            conn.disconnect();
        } catch (Exception e) {
            Log.e(TAG, "postToFCM error: " + e.getMessage());
        }
    }

    /** Finds and clears the stale FCM token from all users in Firebase. */
    private static void removeStaleToken(String staleToken) {
        FirebaseDatabase.getInstance().getReference("users")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        for (DataSnapshot s : snapshot.getChildren()) {
                            String stored = s.child("fcmToken").getValue(String.class);
                            if (staleToken.equals(stored)) {
                                s.getRef().child("fcmToken").setValue("");
                                Log.d(TAG, "Cleared stale FCM token for: " + s.getKey());
                            }
                        }
                    }
                    @Override public void onCancelled(DatabaseError e) { }
                });
    }

    private static String getAccessToken() {
        try {
            long now = System.currentTimeMillis() / 1000;

            // JWT header
            JSONObject header = new JSONObject();
            header.put("alg", "RS256");
            header.put("typ", "JWT");
            String encodedHeader = base64Url(
                    header.toString().getBytes(StandardCharsets.UTF_8));

            // JWT claims
            JSONObject claims = new JSONObject();
            claims.put("iss",   CLIENT_EMAIL);
            claims.put("scope", FCM_SCOPE);
            claims.put("aud",   OAUTH_URL);
            claims.put("iat",   now);
            claims.put("exp",   now + 3600);
            String encodedClaims = base64Url(
                    claims.toString().getBytes(StandardCharsets.UTF_8));

            // Sign
            String signingInput = encodedHeader + "." + encodedClaims;
            byte[] signature    = signRS256(signingInput.getBytes(StandardCharsets.UTF_8));
            String jwt          = signingInput + "." + base64Url(signature);

            // Exchange JWT for access token
            String postBody = "grant_type="
                    + java.net.URLEncoder.encode(
                    "urn:ietf:params:oauth:grant-type:jwt-bearer", "UTF-8")
                    + "&assertion="
                    + java.net.URLEncoder.encode(jwt, "UTF-8");

            URL url = new URL(OAUTH_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            OutputStream os = conn.getOutputStream();
            os.write(postBody.getBytes(StandardCharsets.UTF_8));
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            if (code == 200) {
                String response = readStream(conn.getInputStream());
                conn.disconnect();
                JSONObject json = new JSONObject(response);
                return json.getString("access_token");
            } else {
                String err = readStream(conn.getErrorStream());
                Log.e(TAG, "Token error " + code + ": " + err);
                conn.disconnect();
                return null;
            }
        } catch (Exception e) {
            Log.e(TAG, "getAccessToken error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Signs data with the RSA private key from the Service Account JSON.
     * Handles all common private key formats:
     *   - With or without PEM headers
     *   - Literal \n characters (from JSON paste)
     *   - Actual newlines
     *   - Extra spaces or whitespace
     */
    private static byte[] signRS256(byte[] data) throws Exception {
        String cleaned = cleanPrivateKey(PRIVATE_KEY);
        Log.d(TAG, "Private key length after clean: " + cleaned.length());

        byte[] keyBytes = Base64.decode(cleaned, Base64.DEFAULT);

        PKCS8EncodedKeySpec spec       = new PKCS8EncodedKeySpec(keyBytes);
        RSAPrivateKey       privateKey = (RSAPrivateKey)
                KeyFactory.getInstance("RSA").generatePrivate(spec);

        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(privateKey);
        sig.update(data);
        return sig.sign();
    }

    /**
     * Strips all PEM headers, literal \n text, real newlines,
     * and any whitespace from the private key string.
     */
    private static String cleanPrivateKey(String raw) {
        return raw
                // Remove PEM headers
                .replace("-----BEGIN PRIVATE KEY-----",     "")
                .replace("-----END PRIVATE KEY-----",       "")
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----",   "")
                // Remove literal backslash-n (common when copying from JSON)
                .replace("\\n", "")
                .replace("\\r", "")
                // Remove actual whitespace characters
                .replaceAll("\\s", "")
                .trim();
    }

    /** Reads an InputStream fully into a String — API 24 compatible. */
    private static String readStream(InputStream is) {
        if (is == null) return "";
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[1024];
            int    len;
            while ((len = is.read(chunk)) != -1) {
                buffer.write(chunk, 0, len);
            }
            return buffer.toString("UTF-8");
        } catch (Exception e) {
            Log.e(TAG, "readStream error: " + e.getMessage());
            return "";
        }
    }

    private static String base64Url(byte[] data) {
        return Base64.encodeToString(data,
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }
}
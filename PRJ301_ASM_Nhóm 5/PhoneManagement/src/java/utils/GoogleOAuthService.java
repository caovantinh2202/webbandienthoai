package utils;

import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.json.JSONObject;

public class GoogleOAuthService {

    private static final String AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_URL = "https://openidconnect.googleapis.com/v1/userinfo";
    private static final String SCOPE = "openid email profile";

    public boolean isConfigured() {
        return IntegrationConfig.has("google.clientId")
                && IntegrationConfig.has("google.clientSecret")
                && IntegrationConfig.has("google.redirectUri");
    }

    public String createState(HttpServletRequest request) {
        String state = UUID.randomUUID().toString();
        request.getSession(true).setAttribute("googleOAuthState", state);
        return state;
    }

    public boolean isValidState(HttpServletRequest request, String state) {
        Object expected = request.getSession(true).getAttribute("googleOAuthState");
        request.getSession(true).removeAttribute("googleOAuthState");
        return expected != null && expected.toString().equals(state);
    }

    public String buildAuthorizationUrl(String state) {
        StringBuilder url = new StringBuilder(AUTH_URL);
        url.append("?client_id=").append(encode(IntegrationConfig.get("google.clientId")));
        url.append("&redirect_uri=").append(encode(IntegrationConfig.get("google.redirectUri")));
        url.append("&response_type=code");
        url.append("&scope=").append(encode(SCOPE));
        url.append("&state=").append(encode(state));
        url.append("&prompt=select_account");
        return url.toString();
    }

    public GoogleProfile fetchProfile(String code) throws IOException {
        String tokenBody = "code=" + encode(code)
                + "&client_id=" + encode(IntegrationConfig.get("google.clientId"))
                + "&client_secret=" + encode(IntegrationConfig.get("google.clientSecret"))
                + "&redirect_uri=" + encode(IntegrationConfig.get("google.redirectUri"))
                + "&grant_type=authorization_code";
        JSONObject token = postForm(TOKEN_URL, tokenBody);
        String accessToken = token.optString("access_token", "");
        if (accessToken.isEmpty()) {
            throw new IOException("Google did not return access token");
        }
        JSONObject userInfo = getJson(USERINFO_URL, accessToken);
        GoogleProfile profile = new GoogleProfile();
        profile.googleID = userInfo.optString("sub", "");
        profile.email = userInfo.optString("email", "");
        profile.emailVerified = userInfo.optBoolean("email_verified", false);
        profile.fullName = userInfo.optString("name", profile.email);
        profile.avatarUrl = userInfo.optString("picture", "");
        return profile;
    }

    private JSONObject postForm(String url, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
        connection.setDoOutput(true);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(body.getBytes(StandardCharsets.UTF_8));
        }
        return readJson(connection);
    }

    private JSONObject getJson(String url, String bearerToken) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Authorization", "Bearer " + bearerToken);
        return readJson(connection);
    }

    private JSONObject readJson(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        InputStream inputStream = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }
        if (status < 200 || status >= 300) {
            throw new IOException("Google OAuth error: " + response);
        }
        return new JSONObject(response.toString());
    }

    private String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    public static class GoogleProfile {
        public String googleID;
        public String email;
        public String fullName;
        public String avatarUrl;
        public boolean emailVerified;
    }
}

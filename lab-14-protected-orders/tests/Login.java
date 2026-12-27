package lab14;

import static java.net.http.HttpResponse.BodyHandlers.ofString;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Signs in as a browser does: the authorization code flow with PKCE, step by step. */
final class Login {
    private static final String BACK = "http://localhost/back";

    static String token(String issuer, String client, String user, String password)
            throws Exception {
        var browser = HttpClient.newHttpClient();
        var random = new byte[32];
        new SecureRandom().nextBytes(random);
        String verifier = base64(random);              // A secret that only the application has
        var sha256 = MessageDigest.getInstance("SHA-256");
        String challenge = base64(sha256.digest(verifier.getBytes()));

        // 1. The application sends the browser to the login page, with the hash of the secret
        String address = issuer + "/protocol/openid-connect/auth?" + form(
            "response_type", "code", "client_id", client, "redirect_uri", BACK,
            "scope", "openid", "code_challenge", challenge, "code_challenge_method", "S256");
        var page = browser.send(HttpRequest.newBuilder(URI.create(address)).build(), ofString());

        // 2. The user types the password there. The application never sees it
        String login = find("action=\"([^\"]+)\"", page.body()).replace("&amp;", "&");
        String cookies = page.headers().allValues("Set-Cookie").stream()
            .map(cookie -> cookie.split(";")[0]).collect(Collectors.joining("; "));
        var back = browser.send(post(login, "username", user, "password", password)
            .header("Cookie", cookies).build(), ofString());

        // 3. The browser comes back with a code. It is useless without the secret
        String code = find("[?&]code=([^&]+)", back.headers().firstValue("Location").orElse(""));

        // 4. The application changes the code and the secret into a token
        var answer = browser.send(post(issuer + "/protocol/openid-connect/token",
            "grant_type", "authorization_code", "client_id", client, "redirect_uri", BACK,
            "code", code, "code_verifier", verifier).build(), ofString());
        return find("\"access_token\":\"([^\"]+)\"", answer.body());
    }

    private static HttpRequest.Builder post(String url, String... values) {
        return HttpRequest.newBuilder(URI.create(url))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form(values)));
    }

    private static String form(String... values) {
        var pairs = new ArrayList<String>();
        for (int i = 0; i < values.length; i += 2)
            pairs.add(values[i] + "=" + URLEncoder.encode(values[i + 1], StandardCharsets.UTF_8));
        return String.join("&", pairs);
    }

    private static String find(String pattern, String text) {
        var matcher = Pattern.compile(pattern).matcher(text);
        if (!matcher.find()) throw new IllegalStateException("no " + pattern + " in " + text);
        return matcher.group(1);
    }

    private static String base64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}

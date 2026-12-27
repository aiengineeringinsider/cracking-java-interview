// java @target/lab-14 examples/ch14/ReadableToken.java
import java.security.*;
import java.security.interfaces.*;
import java.time.Instant;
import org.springframework.security.oauth2.jwt.*;

static final Base64.Encoder TO = Base64.getUrlEncoder().withoutPadding();

void main() throws Exception {
    var keys = KeyPairGenerator.getInstance("RSA").generateKeyPair();
    var server = NimbusJwtEncoder.withKeyPair((RSAPublicKey) keys.getPublic(),
        (RSAPrivateKey) keys.getPrivate()).build();                    // Has the private key
    var api = NimbusJwtDecoder.withPublicKey((RSAPublicKey) keys.getPublic()).build();

    String token = token(server, Instant.now().plusSeconds(300));
    String[] parts = token.split("\\.");                           // Header, claims, signature
    String claims = new String(Base64.getUrlDecoder().decode(parts[1]));
    IO.println(claims.contains("\"role\":\"customer\""));              // => true

    IO.println(check(api, token));                                     // => customer
    String forged = TO.encodeToString(claims.replace("customer", "admin").getBytes());
    IO.println(check(api, parts[0] + "." + forged + "." + parts[2]));  // => refused
    IO.println(check(api, token(server, Instant.now().minusSeconds(300))));      // => refused
}

String token(JwtEncoder server, Instant end) {
    var claims = JwtClaimsSet.builder().subject("ana").claim("role", "customer")
        .issuedAt(end.minusSeconds(300)).expiresAt(end).build();
    return server.encode(JwtEncoderParameters.from(claims)).getTokenValue();
}

String check(JwtDecoder api, String token) {
    try { return api.decode(token).getClaimAsString("role"); }
    catch (JwtException e) { return "refused"; }
}

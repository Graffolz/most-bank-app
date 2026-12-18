package training.bank;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@ConditionalOnWebApplication
public class Users {
    private final JdbcTemplate db;
    private final BCryptPasswordEncoder passwords;
    private final JwtEncoder tokens;
    private final String fallback;

    public Users(JdbcTemplate db, BCryptPasswordEncoder passwords, JwtEncoder tokens) {
        this.db = db;
        this.passwords = passwords;
        this.tokens = tokens;
        fallback = passwords.encode(java.util.UUID.randomUUID().toString());
    }

    public record Signup(String username, String password) {
        @Override public String toString() { return "Signup[redacted]"; }
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@RequestBody Signup signup) {
        if (signup.username() == null || !signup.username().matches("[a-zA-Z0-9._-]{3,48}")
                || signup.password() == null || signup.password().length() < 8 || signup.password().isBlank()
                || signup.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Invalid username or password length");
        }
        try {
            db.update("INSERT INTO users(username,password) VALUES (?,?)",
                    signup.username(), passwords.encode(signup.password()));
        } catch (DuplicateKeyException ignored) {
            throw new IllegalStateException("Username taken");
        }
        return Map.of("message","User registered");
    }

    @PostMapping(value="/authenticate", produces=MediaType.TEXT_PLAIN_VALUE)
    @SecurityRequirement(name = "login")
    public ResponseEntity<String> authenticate(@Parameter(hidden = true)
            @RequestHeader(value="Authorization", required=false) String basic) {
        if (basic == null || !basic.startsWith("Basic ") || basic.length() > 512) throw denied();
        String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(basic.substring(6)), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) { throw denied(); }
        int p = decoded.indexOf(':');
        if (p <= 0) throw denied();
        String username = decoded.substring(0,p);
        String password = decoded.substring(p+1);
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) throw denied();
        var hashes = db.queryForList("SELECT password FROM users WHERE username=?", String.class, username);
        if (!passwords.matches(password, hashes.isEmpty() ? fallback : hashes.get(0)) || hashes.isEmpty()) throw denied();
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(ApiSecurity.ISSUER).subject(username)
                .issuedAt(now).expiresAt(now.plusSeconds(900)).claim("scope","USER").build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String jwt = tokens.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(jwt);
    }

    private ResponseStatusException denied() { return new ResponseStatusException(HttpStatus.UNAUTHORIZED); }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearer")
    public Map<String, String> me(java.security.Principal user) { return Map.of("username", user.getName()); }
}

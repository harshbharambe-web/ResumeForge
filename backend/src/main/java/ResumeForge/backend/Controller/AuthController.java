package ResumeForge.backend.Controller;

import ResumeForge.backend.Repository.UserRepository;
import ResumeForge.backend.entity.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

    @RestController
    @RequestMapping("/api/v1")
    public class AuthController {

        record RegisterRequest(@NotBlank @Size(max = 100) String name,
                               @NotBlank @Email @Size(max = 255) String email,
                               @NotBlank @Size(min = 8, max = 72) String password) {}
        record LoginRequest(@NotBlank String email, @NotBlank String password) {}
        record TokenResponse(String token) {}
        record ProfileResponse(Long id, String name, String email) {}

        private final UserRepository users;
        private final PasswordEncoder passwords;
        private final JwtEncoder jwt;

        public AuthController(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
            this.users = users;
            this.passwords = passwords;
            this.jwt = jwt;
        }

        @PostMapping("/auth/register")
        @ResponseStatus(HttpStatus.CREATED)
        TokenResponse register(@Valid @RequestBody RegisterRequest req) {
            String email = req.email().toLowerCase(Locale.ROOT);
            if (users.existsByEmail(email)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
            }
            User user = users.save(new User(req.name(), email, passwords.encode(req.password())));
            return token(user);
        }

        @PostMapping("/auth/login")
        TokenResponse login(@Valid @RequestBody LoginRequest req) {
            User user = users.findByEmail(req.email().toLowerCase(Locale.ROOT))
                    .filter(u -> passwords.matches(req.password(), u.getPasswordHash()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
            return token(user);
        }

        @GetMapping("/users/me")
        ProfileResponse me(@AuthenticationPrincipal Jwt principal) {
            User user = users.findById(Long.valueOf(principal.getSubject()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            return new ProfileResponse(user.getId(), user.getName(), user.getEmail());
        }

        private TokenResponse token(User user) {
            Instant now = Instant.now();
            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .subject(user.getId().toString())
                    .issuedAt(now)
                    .expiresAt(now.plus(2, ChronoUnit.HOURS))
                    .build();
            JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
            return new TokenResponse(jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
        }

}

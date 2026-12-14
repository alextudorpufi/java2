package com.example.demo.identity;

import com.example.demo.web.ApiConflictException;
import com.example.demo.identity.internal.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final JdbcTemplate jdbc;

    /** Returns a new account for the caller to persist through its profile's cascade. */
    public AppUser createProfileAccount(String username, String password, Role role) {
        if (users.existsByUsername(username)) throw new ApiConflictException("Username already exists");
        validatePassword(password);
        return new AppUser(username, encoder.encode(password), role, true);
    }

    /** Creates the disabled account required by the routing demo data. */
    public long createSeedAccount(Role role) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(
                    "insert into app_users(username, password_hash, enabled) values (?, ?, ?)", new String[]{"id"});
            statement.setString(1, "seed-" + UUID.randomUUID());
            statement.setString(2, "!");
            statement.setBoolean(3, false);
            return statement;
        }, keys);
        long id = Objects.requireNonNull(keys.getKey()).longValue();
        jdbc.update("insert into user_roles(user_id, role) values (?, ?)", id, role.name());
        return id;
    }

    public static void validatePassword(String password) {
        if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 12 characters and at most 72 UTF-8 bytes");
        }
    }

    @Transactional(readOnly = true)
    public UserResponse current(String username) {
        return users.findByUsername(username).map(UserResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}

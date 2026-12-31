package ma.stageflow.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class StageFlowPrincipal implements UserDetails {
    private final UUID userId;
    private final String login;
    private final String passwordHash;
    private final List<GrantedAuthority> authorities;

    public StageFlowPrincipal(UUID userId, String login, String passwordHash, String role) {
        this.userId = userId;
        this.login = login;
        this.passwordHash = passwordHash;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    public UUID getUserId() {
        return userId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return login;
    }
}

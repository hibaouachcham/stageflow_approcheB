package ma.stageflow.security;

import ma.stageflow.domain.user.User;
import ma.stageflow.persistence.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StageFlowUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public StageFlowUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = users.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants invalides."));
        return org.springframework.security.core.userdetails.User.withUsername(user.getLogin())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}

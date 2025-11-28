package hu.bme.fastfashion.service.auth;

import hu.bme.fastfashion.data.repository.UserRepository;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByUsername(username).orElseThrow();
        return UserPrincipal.builder()
                .uuid(user.getUuid())
                .username(user.getUsername())
                .passwordHash(user.getPasswordHash())
                .build();
    }
}

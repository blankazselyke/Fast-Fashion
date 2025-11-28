package hu.bme.fastfashion.service.auth.jwt;

import com.auth0.jwt.interfaces.DecodedJWT;
import hu.bme.fastfashion.service.auth.model.UserPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JwtToPrincipalConverter {
    public UserPrincipal convert(DecodedJWT jwt){
        return UserPrincipal.builder()
                .uuid(jwt.getSubject())
                .username(jwt.getClaim("username").asString())
                .build();
    }
    private List<SimpleGrantedAuthority> extractAuthoritiesFromClaim(DecodedJWT jwt){
        var claim = jwt.getClaim("authorities");
        if(claim.isNull() || claim.isMissing())
            return List.of();
        return claim.asList(SimpleGrantedAuthority.class);
    }
}

package com.example.erp.config;

import com.example.erp.entity.AppUser;
import com.example.erp.repository.AppUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import java.util.Set;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain chain(HttpSecurity http, OAuth2UserService<OidcUserRequest, OidcUser> oidcService) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/", "/login", "/error", "/denied").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")      // RBAC: admin edits any faculty
                .requestMatchers("/faculty/**").hasRole("USER")     // normal user views own profile
                .anyRequest().authenticated())
            .oauth2Login(o -> o
                .loginPage("/login")
                .userInfoEndpoint(u -> u.oidcUserService(oidcService))
                .defaultSuccessUrl("/home", true)
                .failureUrl("/login?error"))
            .logout(l -> l.logoutSuccessUrl("/login"))
            .exceptionHandling(e -> e.accessDeniedPage("/denied"));
        return http.build();
    }

    /** Google proves WHO the user is; our app_user table decides WHAT they may do. */
    @Bean
    OAuth2UserService<OidcUserRequest, OidcUser> oidcUserService(AppUserRepository repo) {
        OidcUserService delegate = new OidcUserService();
        return request -> {
            OidcUser google = delegate.loadUser(request);
            AppUser au = repo.findByEmail(google.getEmail().toLowerCase()).orElseThrow(() ->
                    new OAuth2AuthenticationException(new OAuth2Error("unauthorized"), "Email not registered"));
            Set<GrantedAuthority> roles = Set.of(new SimpleGrantedAuthority("ROLE_" + au.getRole().name()));
            return new DefaultOidcUser(roles, google.getIdToken(), google.getUserInfo());
        };
    }
}

package tn.esprit.spring.autolocnasriayari.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(auth -> auth
                        // Public pages and assets
                        .requestMatchers("/", "/index.html", "/login.html", "/compte.html",
                                "/css/**", "/js/**", "/assets/**", "/favicon.ico").permitAll()
                        // API docs
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Public auth helpers
                        .requestMatchers("/auth/csrf", "/auth/register").permitAll()
                        // Catalogue read-only endpoints
                        .requestMatchers(HttpMethod.GET,
                                "/Vehicule/list", "/Vehicule/list/**", "/Vehicule/search/**",
                                "/agence/list", "/agence/search/**",
                                "/eq/list", "/eq/search/**").permitAll()
                        // A logged-in client can book
                        .requestMatchers(HttpMethod.POST, "/reservation/add").authenticated()
                        // User management stays global-admin only
                        .requestMatchers("/admin/users", "/admin/users/**").hasRole("ADMIN")
                        // Admin area: global admin + agency admins
                        .requestMatchers("/admin.html", "/admin/**").hasAnyRole("ADMIN", "AGENCE_ADMIN")
                        // Agency admins manage vehicles & reservations (scoped server-side)
                        .requestMatchers("/Vehicule/**", "/reservation/**").hasAnyRole("ADMIN", "AGENCE_ADMIN")
                        // Remaining entity management is global-admin only
                        .requestMatchers("/agence/**", "/client/**", "/employe/**",
                                "/eq/**", "/main/**", "/paiement/**", "/contrat/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            boolean admin = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                                            || a.getAuthority().equals("ROLE_AGENCE_ADMIN"));
                            response.sendRedirect(request.getContextPath() + (admin ? "/admin.html" : "/compte.html"));
                        })
                        .failureUrl("/login.html?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/index.html")
                        .permitAll());
        return http.build();
    }
}

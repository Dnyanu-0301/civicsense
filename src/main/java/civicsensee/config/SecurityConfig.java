
package civicsensee.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public DaoAuthenticationProvider adminAuthenticationProvider(
            @Qualifier("customAdminDetailsService")
            UserDetailsService adminDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(adminDetailsService);

        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public DaoAuthenticationProvider citizenAuthenticationProvider(
            @Qualifier("customCitizenDetailsService")
            UserDetailsService citizenDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(citizenDetailsService);

        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean("adminAuthenticationManager")
    @Primary
    public AuthenticationManager adminAuthenticationManager(
            @Qualifier("adminAuthenticationProvider")
            DaoAuthenticationProvider provider) {

        return new ProviderManager(provider);
    }

    @Bean("citizenAuthenticationManager")
    public AuthenticationManager citizenAuthenticationManager(
            @Qualifier("citizenAuthenticationProvider")
            DaoAuthenticationProvider provider) {

        return new ProviderManager(provider);
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Qualifier("adminAuthenticationProvider")
            DaoAuthenticationProvider adminProvider,
            @Qualifier("citizenAuthenticationProvider")
            DaoAuthenticationProvider citizenProvider,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authenticationProvider(adminProvider)
            .authenticationProvider(citizenProvider)

            .securityContext(context -> context
                .securityContextRepository(securityContextRepository)
            )

            .authorizeHttpRequests(auth -> auth

                // Public pages and resources
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/login.html",
                    "/register.html",
                    "/admin-login.html",
                    "/css/**",
                    "/js/**"
                ).permitAll()

                // Login APIs
                .requestMatchers(
                    "/api/auth/login",
                    "/api/admin/auth/login"
                ).permitAll()

                // Citizen registration
                .requestMatchers(HttpMethod.POST, "/api/users")
                    .permitAll()

                // Citizen logout
                .requestMatchers("/api/auth/logout")
                    .hasRole("CITIZEN")

                // Admin logout
                .requestMatchers("/api/admin/auth/logout")
                    .hasRole("ADMIN")

                // Admin-only user APIs
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/users",
                    "/api/users/**"
                ).hasRole("ADMIN")

                // Citizen can view only their complaints
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/issues/my"
                ).hasRole("CITIZEN")

                // Citizen can submit complaints
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/issues"
                ).hasRole("CITIZEN")

                // Admin can view all complaints
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/issues",
                    "/api/issues/*"
                ).hasRole("ADMIN")

                // Admin can update or delete complaints
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/issues/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/issues/**"
                ).hasRole("ADMIN")

                // Admin-only pages and APIs
                .requestMatchers(
                    "/admin-dashboard.html",
                    "/admin-users.html",
                    "/admin-complaints.html",
                    "/api/admin/**"
                ).hasRole("ADMIN")

                // Citizen-only pages
                .requestMatchers(
                    "/dashboard.html",
                    "/complaint.html",
                    "/my-complaints.html"
                ).hasRole("CITIZEN")

                // Other requests require authentication
                .anyRequest().authenticated()
            );

        return http.build();
    }
}

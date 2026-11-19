package com.montasaf.Config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // SUPER_ADMIN can do everything a DEPARTMENT_ADMIN can, who can do everything a USER can.
    @Bean
    public RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withDefaultRolePrefix()
                .role("SUPER_ADMIN").implies("DEPARTMENT_ADMIN")
                .role("DEPARTMENT_ADMIN").implies("USER")
                .build();
    }

    // Users log in with their email (case-insensitive). The role comes from the users.role column.
    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);

        manager.setUsersByUsernameQuery(
                "SELECT email, password_hash, true FROM users WHERE LOWER(email) = ?");

        manager.setAuthoritiesByUsernameQuery(
                "SELECT email, 'ROLE_' || role FROM users WHERE LOWER(email) = ?");

        return (String email) -> {
            if (email == null || email.isBlank()) {
                throw new UsernameNotFoundException("Email cannot be empty");
            }
            return manager.loadUserByUsername(email.strip().toLowerCase());
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()

                        // Public pages
                        .requestMatchers("/", "/login", "/register/**", "/login-required", "/access-denied").permitAll()
                        .requestMatchers("/css/**", "/images/**", "/favicon.ico", "/.well-known/**").permitAll()

                        // Editing an account needs only a login; the controller checks it is your own account
                        // (or that you are a SUPER_ADMIN). This must stay above the /users/** rule below.
                        .requestMatchers("/users/update/**").authenticated()

                        // Applying, and seeing your own applications, needs only a login. Both must stay
                        // above the /applications rule below.
                        .requestMatchers(HttpMethod.POST, "/opportunities/*/apply").authenticated()
                        .requestMatchers("/applications/my").authenticated()

                        // The full list shows everyone's applications, so it is for admins only.
                        .requestMatchers(HttpMethod.GET, "/applications").hasRole("DEPARTMENT_ADMIN")

                        /* Reviewing is for admins too. The services also check that the application
                          belongs to the reviewer's own department. */
                        .requestMatchers(HttpMethod.POST, "/applications/*/accept", "/applications/*/reject")
                        .hasRole("DEPARTMENT_ADMIN")

                        // SUPER_ADMIN only
                        .requestMatchers("/users/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/universities/new", "/majors/new", "/departments/new").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/universities", "/majors", "/departments").hasRole("SUPER_ADMIN")

                        // DEPARTMENT_ADMIN (and SUPER_ADMIN, through the hierarchy)
                        .requestMatchers("/opportunities/new", "/opportunity-majors/**").hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/opportunities").hasRole("DEPARTMENT_ADMIN")

                        // Any logged-in user
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login-required"))
                        .accessDeniedPage("/access-denied")
                )
                .httpBasic(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
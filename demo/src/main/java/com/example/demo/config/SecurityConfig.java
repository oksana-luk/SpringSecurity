package com.example.demo.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.demo.jwt.AuthEntryPoint;
import com.example.demo.jwt.AuthTokenFilter;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    public DataSource dataSource;

    @Autowired
    private AuthEntryPoint authEntryPoint;

    @Bean
    public AuthTokenFilter getAuthTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
         http.authorizeHttpRequests((requests) -> {
            (requests
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/signin").permitAll()
                .anyRequest()).authenticated();
         });
         http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
         //http.formLogin(Customizer.withDefaults()); --for InMemoryUserDetailsManager
         //http.httpBasic(Customizer.withDefaults()); --basic Auth im Spring Security
         http.exceptionHandling(exception-> exception.authenticationEntryPoint(authEntryPoint));
         http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));
         http.csrf(csrf -> csrf.disable());
         http.addFilterBefore(getAuthTokenFilter(), UsernamePasswordAuthenticationFilter.class);

         return (SecurityFilterChain) http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new JdbcUserDetailsManager(dataSource);      
    }
    
    @Bean
    public CommandLineRunner initData(UserDetailsService userDetailsService) {
        return args -> {
                JdbcUserDetailsManager manager = (JdbcUserDetailsManager) userDetailsService;
                if (!manager.userExists("user1")) {
                UserDetails user1 = User.withUsername("user1")
                    .password(passwordEncoder().encode("password1"))
                    .roles("USER")
                    .build();
                    manager.createUser(user1);
                }
                if (!manager.userExists("admin")) {
                UserDetails admin = User.withUsername("admin")
                    .password(passwordEncoder().encode("password2"))
                    .roles("ADMIN")
                    .build();
                    manager.createUser(admin);
                }
        };      
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration builder) throws Exception {
        return builder.getAuthenticationManager();
    }

//    @Bean
    // public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    //     // http builder configurations for authorize requests and form login (see below)
//     http
//         // CSRF deaktivieren
//         .csrf(CsrfConfigurer::disable)
//         //.httpBasic(Customizer.withDefaults())
//        .headers(headers -> headers.frameOptions(frame -> frame.deny()))

//         // Zugriffskontrolle
//         .authorizeHttpRequests(auth -> auth
//             .requestMatchers("/admin/**").hasRole("ADMIN")
//             .requestMatchers("/anonymous*").anonymous()
//             .requestMatchers("/login*").permitAll()
//             .requestMatchers("/homepage").permitAll()
//             .anyRequest().authenticated()
//         )

//         // Login-Konfiguration
//         .formLogin(form -> form
//             .loginPage("/login.html")
//             .loginProcessingUrl("/perform_login")
//             .defaultSuccessUrl("/homepage", true)
//             .failureUrl("/login.html?error=true")
//             .failureHandler(authenticationFailureHandler())
//         )

//         // Logout-Konfiguration
//         .logout(logout -> logout
//             .logoutUrl("/perform_logout")
//             .deleteCookies("JSESSIONID")
//             .logoutSuccessHandler(logoutSuccessHandler())
//         );

//     return http.build();

//     }

//     @Bean
//     public InMemoryUserDetailsManager userDetailsService() {
//         UserDetails user1 = User.withUsername("user1")
//             .password(passwordEncoder().encode("user1Pass"))
//             .roles("USER")
//             .build();
//         UserDetails user2 = User.withUsername("user2")
//             .password(passwordEncoder().encode("user2Pass"))
//             .roles("USER")
//             .build();
//         UserDetails admin = User.withUsername("admin")
//             .password(passwordEncoder().encode("adminPass"))
//             .roles("ADMIN")
//             .build();
//         return new InMemoryUserDetailsManager(user1, user2, admin);
//     }

//     @Bean
// public AuthenticationFailureHandler authenticationFailureHandler() {
//     return (request, response, exception) -> {
//         response.sendRedirect("/login.html?error=true");
//     };
// }

// @Bean
// public LogoutSuccessHandler logoutSuccessHandler() {
//     return (request, response, authentication) -> {
//         response.sendRedirect("/login.html?logout=true");
//     };
// }


}
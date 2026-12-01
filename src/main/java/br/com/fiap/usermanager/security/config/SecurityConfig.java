package br.com.fiap.usermanager.security.config;

import br.com.fiap.usermanager.security.filter.TokenFilter;
import br.com.fiap.usermanager.security.handler.CustomAccessDeniedHandler;
import br.com.fiap.usermanager.security.handler.CustomAuthenticationHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final CustomAuthenticationHandler customAuthenticationHandler;

    public SecurityConfig(CustomAccessDeniedHandler customAccessDeniedHandler, CustomAuthenticationHandler customAuthenticationHandler) {
        this.customAccessDeniedHandler = customAccessDeniedHandler;
        this.customAuthenticationHandler = customAuthenticationHandler;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, TokenFilter tokenFilter) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(customAuthenticationHandler)
                        .accessDeniedHandler(customAccessDeniedHandler))
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                        //error
                        .requestMatchers("/error").permitAll()

                        //SWAGGER
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger.yaml",
                                "/swagger-ui.html"
                        ).permitAll()

                        //LOGIN
                        .requestMatchers(HttpMethod.POST,"/api/v1/auth/**").permitAll()

                        //CADASTRO PUBLICO USUARIO
                        .requestMatchers(HttpMethod.POST,"/api/v1/usuario").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/v1/usuario").hasAnyRole("CLIENTE", "DONO_RESTAURANTE")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/usuario/senha").hasAnyRole("CLIENTE", "DONO_RESTAURANTE")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/usuario").hasAnyRole("CLIENTE", "DONO_RESTAURANTE")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/usuario/").hasAnyRole("CLIENTE", "DONO_RESTAURANTE")

                        .anyRequest()
                        .authenticated())
                .addFilterBefore(tokenFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}

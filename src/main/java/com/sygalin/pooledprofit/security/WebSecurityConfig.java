package com.sygalin.pooledprofit.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sygalin.pooledprofit.security.filters.IdentificationFilter;
import com.sygalin.pooledprofit.security.filters.TokenVerificationTokenFilter;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@AllArgsConstructor
public class WebSecurityConfig {
    private TokenManager tokenManager;
    private Environment env;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf((csrf)->csrf.disable());
        http.authorizeHttpRequests((authz)->authz
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines", HttpMethod.POST.name())).hasAuthority("USER")
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines", HttpMethod.GET.name())).hasAuthority("USER")
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines/offices/propositions", HttpMethod.POST.name())).hasAuthority("POOL_USER_OFFICE_WRITER")
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines/offices/propositions", HttpMethod.DELETE.name())).hasAuthority("POOL_USER_OFFICE_WRITER")
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines/offices/propositions", HttpMethod.PUT.name())).hasAuthority("POOL_USER")
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines/offices/propositions", HttpMethod.GET.name())).hasAuthority("USER")
                .requestMatchers("/v1/api/manager/tontines/cycles").hasAuthority("POOL_USER_OFFICE_WRITER")
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines/joins",HttpMethod.POST.name())).hasAuthority("POOL_USER")
                .requestMatchers(new AntPathRequestMatcher("/v1/api/manager/tontines/joins",HttpMethod.GET.name())).hasAuthority("USER")
                .requestMatchers("/v1/api/manager/tontines/offices").hasAuthority("POOL_USER")
                .requestMatchers("/v1/api/manager/tontines/join").hasAuthority("USER")
                .anyRequest().permitAll()
        ).csrf(csrf->{
                    csrf.disable();
                })
                .requestCache(requestCache->{
                    requestCache.disable();
                });
        http.sessionManagement((session)->session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );
        http.cors(Customizer.withDefaults());
        ObjectMapper objectMapper = new ObjectMapper();
        http.addFilterBefore(new IdentificationFilter(), BasicAuthenticationFilter.class);
        http.addFilterAfter(new TokenVerificationTokenFilter(tokenManager,objectMapper,env),BasicAuthenticationFilter.class);
        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**",configuration);
        return source;
    }
}

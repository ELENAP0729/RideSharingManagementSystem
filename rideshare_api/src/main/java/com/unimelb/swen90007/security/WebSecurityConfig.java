package com.unimelb.swen90007.security;

import com.unimelb.swen90007.data_source.ConnectionProvider;
import com.unimelb.swen90007.data_source.UserRepository;
import com.unimelb.swen90007.domain.accounts.UserAccountService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

import com.unimelb.swen90007.api.AppContextListener;
import jakarta.servlet.ServletContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.context.ServletContextAware;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig implements ServletContextAware {
    private static final RequestMatcher PROTECTED_URLS = new OrRequestMatcher(
            new AntPathRequestMatcher("/driver/**"),
            new AntPathRequestMatcher("/rider/**")
    );
    private static final String PROPERTY_ADMIN_USERNAME = "admin.username";
    private static final String PROPERTY_ADMIN_PASSWORD = "admin.password";
    private static final String PROPERTY_CORS_ORIGINS_UI = "cors.origins.ui";

    private TokenService jwtTokenService;
    private ServletContext servletContext;
    private static final RequestMatcher LOGIN_URL = new AntPathRequestMatcher("/auth/token");

    @Bean
    public UserDetailsService userDetailsService() {
        /*UserDetailsService userDetailsService = new UserAccountService(
                                                new UserRepository(
                                                        (ConnectionProvider) servletContext
                                                                .getAttribute(AppContextListener.CONNECTION_PROVIDER)
                                                ),

        );
        servletContext.setAttribute(AppContextListener.USER_DETAILS_SERVICE, userDetailsService);
        */
        UserDetailsService userDetailsService = (UserDetailsService) servletContext.getAttribute("userDetailsService");
        return userDetailsService;

    }


    @Bean
    public TokenAuthenticationProvider tokenAuthenticationProvider() {
        System.out.println("getting userdetails provider");
        try {
            UserDetailsService userDetailsService = (UserDetailsService) servletContext.getAttribute(
                    AppContextListener.USER_DETAILS_SERVICE
            );
            return new TokenAuthenticationProvider(userDetailsService);
        } catch (Exception e){
            System.out.println(e.getMessage());
            throw e;
        }


    }

    @Bean
    AuthenticationEntryPoint unauthorizedEntryPoint() {
        return new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
    }

    @Bean
    AuthenticationManager authenticationManager(HttpSecurity http, UserDetailsService userDetailsService, TokenAuthenticationProvider authenticationProvider) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .userDetailsService(userDetailsService)
                .and()
                .authenticationProvider(authenticationProvider)
                .build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authenticationManager, TokenAuthenticationFilter tokenAuthenticationFilter, AuthenticationEntryPoint authenticationEntryPoint) throws Exception {

        return http
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .exceptionHandling()
                .defaultAuthenticationEntryPointFor(authenticationEntryPoint, PROTECTED_URLS)
                .and()
                .addFilterBefore(tokenAuthenticationFilter, AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/driver/**")
                        .hasRole("driver")
                        .requestMatchers("/rider/**")
                        .hasRole("rider")
                        .anyRequest()
                        .permitAll())
                .authenticationManager(authenticationManager)
                .cors(Customizer.withDefaults())
                .csrf().disable()
                .httpBasic().disable()
                .formLogin().disable()
                .logout().disable()
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Read comma-separated origins from system property
        String originsProperty = System.getProperty(PROPERTY_CORS_ORIGINS_UI, "");
        List<String> allowedOrigins = Arrays.stream(originsProperty.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowCredentials(true);

        System.out.println("WebSecurityConfig permitted cors origins: " + allowedOrigins);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    SimpleUrlAuthenticationSuccessHandler successHandler() {
        final SimpleUrlAuthenticationSuccessHandler successHandler = new SimpleUrlAuthenticationSuccessHandler();
        successHandler.setRedirectStrategy((request, response, url) -> {});
        return successHandler;
    }

    @Bean
    public TokenAuthenticationFilter tokenAuthenticationFilter(AuthenticationManager authenticationManager, SimpleUrlAuthenticationSuccessHandler simpleUrlAuthenticationSuccessHandler) {
        var filter = new TokenAuthenticationFilter(PROTECTED_URLS, jwtTokenService);
        filter.setAuthenticationManager(authenticationManager);
        filter.setAuthenticationSuccessHandler(simpleUrlAuthenticationSuccessHandler);
        return filter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        var passwordEncoder = new BCryptPasswordEncoder();
        servletContext.setAttribute(AppContextListener.PASSWORD_ENCODER, passwordEncoder);
        return passwordEncoder;
    }

    @Override
    public void setServletContext(ServletContext servletContext) {
        this.servletContext = servletContext;
        jwtTokenService = (TokenService) servletContext.getAttribute(AppContextListener.TOKEN_SERVICE);
    }
}

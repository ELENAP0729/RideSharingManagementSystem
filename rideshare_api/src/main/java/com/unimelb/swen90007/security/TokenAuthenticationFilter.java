package com.unimelb.swen90007.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.io.IOException;
import java.util.Optional;
import java.util.regex.Pattern;

public class TokenAuthenticationFilter extends AbstractAuthenticationProcessingFilter {
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final Pattern PATTERN_TOKEN = Pattern.compile("^" + TOKEN_TYPE_BEARER + " (.*)$");

    private final TokenService jwtTokenService;

    protected TokenAuthenticationFilter(RequestMatcher authenticationRequired, TokenService jwtTokenService) {
        super(authenticationRequired);
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException, ServletException {
        var authorizationHeader = Optional.ofNullable(request.getHeader(HEADER_AUTHORIZATION))
                .orElseThrow(() -> new BadCredentialsException(String.format("%s header is required", HEADER_AUTHORIZATION)));
        System.out.println("Authorization header: " + authorizationHeader);
        var matcher = PATTERN_TOKEN.matcher(authorizationHeader);
        if (matcher.find()) {
            var token = matcher.group(1);
            System.out.println("Token parsed: " + token);
            try {
                var result = getAuthenticationManager().authenticate(jwtTokenService.readToken(token));
                System.out.println("Authentication result: " + result);
                return result;
            } catch (Exception e) {
                System.out.println("TokenAuthenticationFilter.attemptAuthentication: " + e.getMessage());
                throw e;
            }

        }
        System.out.println("Nothing found");
        throw new BadCredentialsException(String.format("invalid %s header value", HEADER_AUTHORIZATION));
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        super.successfulAuthentication(request, response, chain, authResult);
        chain.doFilter(request, response);
    }
}
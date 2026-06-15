package com.unimelb.swen90007.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unimelb.swen90007.domain.common.ForbiddenException;
import com.unimelb.swen90007.domain.common.ValidationException;
import com.unimelb.swen90007.api.Token;
import com.unimelb.swen90007.security.RefreshToken;
import com.unimelb.swen90007.security.TokenAuthenticationFilter;
import com.unimelb.swen90007.security.TokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

@WebServlet(name = "token", urlPatterns = "/auth/token", loadOnStartup = 1)
public class TokenResource extends HttpServlet {
    public static final String PATH_AUTH_TOKEN = "/auth/token";
    private static final String COOKIE_NAME_REFRESH_TOKEN = "refreshToken";
    private static String CROSS_ORIGIN_URL;
    private static String BASE_PATH;
    private ObjectMapper mapper;
    private TokenService jwtTokenService;
    private UserDetailsService userDetailsService;
    private PasswordEncoder passwordEncoder;
    private boolean secureCookies;
    private String domain;
    private int cookieTimeToLiveSeconds;


    @Override
    public void init() throws ServletException {
        super.init();
        jwtTokenService = (TokenService) getServletContext().getAttribute(AppContextListener.TOKEN_SERVICE);
        userDetailsService = (UserDetailsService) getServletContext().getAttribute(AppContextListener.USER_DETAILS_SERVICE);
        passwordEncoder = (PasswordEncoder) getServletContext().getAttribute(AppContextListener.PASSWORD_ENCODER);
        mapper = (ObjectMapper) getServletContext().getAttribute(AppContextListener.MAPPER);
        domain = (String) getServletContext().getAttribute(AppContextListener.DOMAIN);
        secureCookies = (boolean) getServletContext().getAttribute(AppContextListener.SECURE_COOKIES);
        BASE_PATH = (String) getServletContext().getAttribute(AppContextListener.BASE_PATH);
        cookieTimeToLiveSeconds = (int) getServletContext().getAttribute(AppContextListener.COOKIE_TIME_TO_LIVE_SECONDS);
        CROSS_ORIGIN_URL = (String) getServletContext().getAttribute(AppContextListener.CROSS_ORIGIN_URL);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) {
        MarshallingRequestHandler.of(mapper, resp, ErrorHandler.of(() -> {
            try {
                var bodyBuffer = new StringWriter();
                req.getReader().transferTo(bodyBuffer);
                var login = mapper.readValue(bodyBuffer.toString(), LoginRequest.class);
                UserDetails userDetails = Optional.ofNullable(userDetailsService.loadUserByUsername(login.getUsername()))
                        .orElseThrow(ForbiddenException::new);
                System.out.println(userDetails.getPassword());
                System.out.println(login.getPassword());
                System.out.println("testing match");
                if (!passwordEncoder.matches(login.getPassword(), userDetails.getPassword())) {
                    throw new ForbiddenException();
                }
                var token = jwtTokenService.createToken(userDetails);
                Cookie cookie =  refreshCookie(token.getRefreshTokenId(), req.getContextPath());
                //resp.addHeader("SameSite", "None");
                resp.setHeader("Vary", "Origin");
                resp.setHeader("Access-Control-Allow-Origin", CROSS_ORIGIN_URL);
                resp.setHeader("Access-Control-Allow-Credentials", "true");
                resp.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
                resp.setHeader("Access-Control-Allow-Headers", "Content-Type,Authorization");
                resp.addHeader("Set-Cookie", String.format(
                        "%s=%s; Path=%s; Domain=%s; HttpOnly; Secure; SameSite=None",
                        cookie.getName(), cookie.getValue(), cookie.getPath(), cookie.getDomain()
                ));
                return tokenResponse(token.getAccessToken());
            } catch (IOException e) {
                System.out.println("TokenResource POST exception: " + e.getMessage());
                throw new ValidationException(String.format("invalid token body: %s", e.getMessage()));
            }
        })).handle();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) {

    }

    @Override
    public void doPut(HttpServletRequest req, HttpServletResponse resp) {
        MarshallingRequestHandler.of(mapper, resp, ErrorHandler.of(() -> {
            try {
                System.out.println("TokenResource refresh");
                var bodyBuffer = new StringWriter();
                req.getReader().transferTo(bodyBuffer);
                var refreshRequest = mapper.readValue(bodyBuffer.toString(), RefreshRequest.class);
                System.out.println("TokenResource get cookie " + refreshRequest.getAccessToken());
                var refreshToken = getRefreshCookie(req);
                System.out.println("TokenResource get new token");
                var token = jwtTokenService.refresh(refreshRequest.getAccessToken(), refreshToken);
                Cookie cookie = refreshCookie(token.getRefreshTokenId(), req.getContextPath());
                resp.addHeader("Set-Cookie", String.format(
                        "%s=%s; Path=%s; Domain=%s; HttpOnly; Secure; SameSite=None",
                        cookie.getName(), cookie.getValue(), cookie.getPath(), cookie.getDomain()
                ));
                System.out.println("TokenResource PUT return");
                return tokenResponse(token.getAccessToken());
            } catch (IOException e) {
                System.out.println("TokenResource PUT error: " + e.getMessage());
                throw new ValidationException(String.format("invalid token body: %s", e.getMessage()));
            }
        })).handle();
    }

    private ResponseEntity tokenResponse(String accessToken) {
        var token = new Token();
        token.setAccessToken(accessToken);
        token.setType(TokenAuthenticationFilter.TOKEN_TYPE_BEARER);
        return ResponseEntity.ok(token);
    }

    private Cookie refreshCookie(String refreshToken, String contextPath) {
        var cookie = new Cookie(COOKIE_NAME_REFRESH_TOKEN, refreshToken);
        cookie.setSecure(secureCookies);
        cookie.setMaxAge(cookieTimeToLiveSeconds);
        cookie.setHttpOnly(true);
        cookie.setPath(contextPath + PATH_AUTH_TOKEN);

        //cookie.setPath("/");
        cookie.setDomain(domain);
        //cookie.setSecure(true);
        return cookie;
    }

    private String getRefreshCookie(HttpServletRequest req) {
        return Arrays.stream(Optional.ofNullable(req.getCookies()).orElse(new Cookie[]{}))
                .filter(c -> c.getName().equals(COOKIE_NAME_REFRESH_TOKEN))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new BadCredentialsException("no refresh cookie set"));
    }
}

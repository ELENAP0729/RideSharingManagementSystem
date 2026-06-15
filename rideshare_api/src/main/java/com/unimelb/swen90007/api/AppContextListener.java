package com.unimelb.swen90007.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.unimelb.swen90007.data_source.*;
import com.unimelb.swen90007.domain.accounts.UserAccountService;
import com.unimelb.swen90007.domain.rides.RideService;
import com.unimelb.swen90007.domain.schedules.ScheduleService;
import com.unimelb.swen90007.domain.wallets.WalletService;
import com.unimelb.swen90007.security.JwtTokenServiceImpl;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import com.unimelb.swen90007.data_source.UserRepository;

@WebListener
public class AppContextListener implements ServletContextListener {

    public static final String SCHEDULE_SERVICE = "scheduleService";
    public static final String MAPPER = "mapper";
    public static final String TOKEN_SERVICE = "tokenService";
    public static final String USER_DETAILS_SERVICE = "userDetailsService";
    public static final String RIDE_SERVICE = "ridesService";
    public static final String PASSWORD_ENCODER = "passwordEncoder";
    public static final String DOMAIN = "domain";
    public static final String COOKIE_TIME_TO_LIVE_SECONDS = "cookieTimeToLiveSeconds";
    public static final String SECURE_COOKIES = "secureCookies";
    private static final String PROPERTY_JDBC_URI = "jdbc.uri";
    private static final String PROPERTY_JDBC_USERNAME = "jdbc.username";
    private static final String PROPERTY_JDBC_PASSWORD = "jdbc.password";
    private static final String PROPERTY_JWT_SECRET = "jwt.secret";
    private static final String PROPERTY_JWT_TIME_TO_LIVE_SECONDS = "jwt.timeToLive.seconds";
    private static final String PROPERTY_JWT_ISSUER = "jwt.issuer";
    private static final String PROPERTY_COOKIES_TIME_TO_LIVE_SECONDS = "cookies.timeToLive.seconds";
    private static final String PROPERTY_COOKIES_DOMAIN = "cookies.domain";
    private static final String PROPERTY_COOKIES_SECURE = "cookies.secure";
    public static final String CONNECTION_PROVIDER = "connectionProvider";
    public static final String WALLET_SERVICE = "walletService";
    private static final String TRANSACTION_MANAGER = "transactionManager";
    public static final String BASE_PATH = "basepath";
    public static final String CROSS_ORIGIN_URL = "cross_origin_url";
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("contextInitialized");
        System.out.println(System.getProperty("jdbc.uri"));
        var connectionProvider = new ConnectionProvider(System.getProperty("jdbc.uri"),
                System.getProperty("jdbc.username"),
                System.getProperty("jdbc.password"));
        connectionProvider.init();

        sce.getServletContext().setAttribute(
                CONNECTION_PROVIDER, connectionProvider
        );

        sce.getServletContext().setAttribute(
                                                SCHEDULE_SERVICE,
                                                new ScheduleService(new ScheduleMapper(connectionProvider))
        );
        System.out.println("SCHEDULE_SERVICE Initialized");

        sce.getServletContext().setAttribute(
                TRANSACTION_MANAGER,
                new TransactionManager(connectionProvider)
        );
        System.out.println("TransactionManager initialised");

        System.out.println("sce.getServletContext().setAttribute(WALLET_SERVICE");
        sce.getServletContext().setAttribute(
                WALLET_SERVICE,
                new WalletService(
                                    new  WalletMapper(connectionProvider),
                                    new PaymentMapper(connectionProvider),
                                    (TransactionManager)  sce.getServletContext().getAttribute(TRANSACTION_MANAGER)
                        )
        );
        System.out.println("WALLET_SERVICE initialised");


        sce.getServletContext().setAttribute(
                USER_DETAILS_SERVICE,
                new UserAccountService(new UserRepository(connectionProvider),
                                        (WalletService) sce.getServletContext().getAttribute(WALLET_SERVICE))
        );
        System.out.println("USER_DETAILS_SERVICE initialised");

        sce.getServletContext().setAttribute(
                RIDE_SERVICE,
                new RideService(
                        new RideMapper(connectionProvider),
                        (ScheduleService) sce.getServletContext().getAttribute(SCHEDULE_SERVICE),
                        (WalletService) sce.getServletContext().getAttribute(WALLET_SERVICE),
                        (TransactionManager) sce.getServletContext().getAttribute(TRANSACTION_MANAGER)
                )
        );
        System.out.println("RIDE_SERVICE initialised");


        var mapper = Jackson2ObjectMapperBuilder.json()
                .modules(new JavaTimeModule())
                .failOnUnknownProperties(false)
                .serializationInclusion(JsonInclude.Include.NON_EMPTY)
                .build();
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        sce.getServletContext().setAttribute(MAPPER, mapper);
        System.out.println("JSON MAPPER initialised");



        System.out.println("Initialising TOKEN SERVICE");
        System.out.println(System.getProperty(PROPERTY_JWT_TIME_TO_LIVE_SECONDS));
        JwtTokenServiceImpl jts = new JwtTokenServiceImpl(
                System.getProperty(PROPERTY_JWT_SECRET),
                Integer.parseInt(System.getProperty(PROPERTY_JWT_TIME_TO_LIVE_SECONDS)),
                System.getProperty(PROPERTY_JWT_ISSUER),
                new PostgresRefreshTokenRepository(connectionProvider)
        );
        sce.getServletContext().setAttribute(TOKEN_SERVICE, jts);
        System.out.println("TOKEN_SERVICE Initialized");
        sce.getServletContext().setAttribute(BASE_PATH, System.getProperty(BASE_PATH));
        sce.getServletContext().setAttribute(DOMAIN, System.getProperty(PROPERTY_COOKIES_DOMAIN));
        sce.getServletContext().setAttribute(COOKIE_TIME_TO_LIVE_SECONDS, Integer.parseInt(System.getProperty(PROPERTY_COOKIES_TIME_TO_LIVE_SECONDS)));
        sce.getServletContext().setAttribute(SECURE_COOKIES, Boolean.parseBoolean(System.getProperty(PROPERTY_COOKIES_SECURE)));
        System.out.println("before servetcontextlistner.super.contextinit");
        ServletContextListener.super.contextInitialized(sce);
        System.out.println("contextInitialized FINISHED");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContextListener.super.contextDestroyed(sce);
    }
}

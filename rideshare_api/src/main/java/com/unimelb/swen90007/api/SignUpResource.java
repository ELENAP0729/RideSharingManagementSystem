package com.unimelb.swen90007.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unimelb.swen90007.domain.accounts.UserAccountService;
import com.unimelb.swen90007.domain.schedules.ScheduleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;

@WebServlet(name = "register", urlPatterns = {"/register"})
public class SignUpResource extends HttpServlet {
    //private ObjectMapper mapper;
    private ObjectMapper mapper;
    private UserAccountService userAccountService;
    private PasswordEncoder passwordEncoder;


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("RegisterResource: POST received");

        var node = mapper.readTree(req.getInputStream());
        String firstName = node.get("firstName").asText();
        String lastName = node.get("lastName").asText();
        String email = node.get("email").asText();
        String password = this.passwordEncoder.encode(node.get("password").asText());
        String roleType = node.get("roleType").asText();

        this.userAccountService.RegisterUser(firstName, lastName, email, password, roleType);

        resp.setStatus(HttpServletResponse.SC_OK);
        mapper.writeValue(resp.getOutputStream(), "User account created successfully");
    }

    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("init called in schedule resource");
        this.userAccountService = (UserAccountService) getServletContext().getAttribute(
                                                                            AppContextListener.USER_DETAILS_SERVICE
        );
        this.mapper = (ObjectMapper) getServletContext().getAttribute(AppContextListener.MAPPER);
        this.passwordEncoder = (PasswordEncoder) getServletContext().getAttribute(
                                                                        AppContextListener.PASSWORD_ENCODER
        );
    }
}


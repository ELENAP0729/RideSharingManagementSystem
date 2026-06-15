package com.unimelb.swen90007.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unimelb.swen90007.domain.wallets.WalletService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import com.unimelb.swen90007.domain.accounts.User;
import com.unimelb.swen90007.domain.wallets.WalletViewResponse;

import java.io.IOException;

@WebServlet(name = "wallet", urlPatterns = {"/rider/wallet/view", "/driver/wallet/view", "/rider/wallet/update"})
public class WalletResource extends HttpServlet {
    //private ObjectMapper mapper;
    private WalletService walletService;
    private ObjectMapper mapper;



    protected void handleWalletViewRequest(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        /*
        *  this is for both rider and driver
        * */
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String username = user.getUsername();
        Double balance = this.walletService.getBalance(username);
        WalletViewResponse response = new WalletViewResponse(balance);
        resp.setContentType("application/json");
        mapper.writeValue(resp.getOutputStream(), response);
    }

    protected void handleWalletUpdateRequest(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        /*
        *  This is for admin use to update any user's wallet balance
        * */
        try {
            //String userEmail = req.getParameter("userEmail");
            Double depositAmount = Double.parseDouble(req.getParameter("deposit"));

            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String rtype;
            if (!(rtype = user.getRoleType()).equals("rider")){
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid: " + rtype
                        + " does not have permission to update wallet");
            }

            String userEmail = user.getUsername();
            // Update the wallet balance
            this.walletService.updateBalance(userEmail, depositAmount);

            resp.setContentType("application/json");
            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(
                                resp.getOutputStream(),
                            "Wallet balance updated successfully for user: " + userEmail
            );
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid balance value: " + req.getParameter("balance"));
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update wallet balance: " + e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("WalletResource: user requests wallet");

        String path = req.getServletPath(); // gives "/driver/ride/accept" or "/driver/ride/cancel"


        if (path.equals("/driver/wallet/view") || path.equals("/rider/wallet/view")) {
            this.handleWalletViewRequest(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "RiderRideResource: BAD REQUEST"+
                    "— no such url" + path);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("WalletResource: user updates wallet");

        String path = req.getServletPath();

        if (path.equals("/rider/wallet/update")) {
            this.handleWalletUpdateRequest(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "WalletResource: BAD REQUEST"+
                    "— no such url" + path);
        }
    }

    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("init called in wallet resource");

        walletService = (WalletService) getServletContext().getAttribute(AppContextListener.WALLET_SERVICE);
        mapper = (ObjectMapper) getServletContext().getAttribute(AppContextListener.MAPPER);
    }
}
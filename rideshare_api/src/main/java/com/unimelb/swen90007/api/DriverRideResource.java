package com.unimelb.swen90007.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unimelb.swen90007.domain.accounts.Driver;
import com.unimelb.swen90007.domain.accounts.UserAccountService;
import com.unimelb.swen90007.domain.rides.InsufficientFundsException;
import com.unimelb.swen90007.domain.rides.Ride;
import com.unimelb.swen90007.domain.rides.RideService;
import com.unimelb.swen90007.domain.rides.RideStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "driver_ride",
            urlPatterns = {
                            "/driver/ride/view/requested", "/driver/ride/view/accepted",
                    "/driver/ride/accept", "/driver/ride/begin", "/driver/ride/complete"
            }
)
public class DriverRideResource extends HttpServlet {
    private ObjectMapper mapper;
    private RideService rideService;



    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("GET recieved");
        System.out.println("RideService doGet");
        String path = req.getServletPath();
        switch (path) {
            case "/driver/ride/view/accepted":
                handleGetDriverRides(req, resp);
            case "/driver/ride/view/requested":
                handleGetRequestedRides(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "GET called on DriverRideResource: BAD REQUEST"+
                        "— no such url" + path);
        }
    }

    private void handleGetRequestedRides(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

            System.out.println("Handling get rides for driver with scheduled times");
            // can use identity map here as we already loaded this user during authentication
            Driver driver = (Driver) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            List<Ride> rides = rideService.getAcceptableRides(driver);

            if (rides == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "no rides for " + driver.getUsername());
                return;
            }
            resp.setContentType("application/json");
            System.out.println("Serving rides from resource " + rides.size());
            mapper.writeValue(resp.getOutputStream(), rides);
    }
    private void handleGetDriverRides(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
            System.out.println("Handling get drivers currently accepted ride");
            // can use identity map here as we already loaded this user during authentication
            Driver driver = (Driver) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            List<Ride> rides = rideService.getRides(driver.getUsername(), "driver");

            if (rides == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "no rides for " + driver.getUsername());
                return;
            }

            resp.setContentType("application/json");
            System.out.println("Serving rides from resource " + rides.size());
            mapper.writeValue(resp.getOutputStream(), rides);

    }

    // --------------------driver ride state updates-------------------------------
    private void handleRideAcceptance(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException, RuntimeException {

        try {
            int rideIDParam = Integer.parseInt(req.getParameter("rideID"));

            // can use identity map here as we already loaded this user during authentication
            Driver driver = (Driver) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            System.out.println("RideService driverParam: " + driver.getUsername());
            this.rideService.assignDriverToRide(driver, rideIDParam);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
            resp.sendError(HttpServletResponse.SC_CONFLICT, e.getMessage());

        }



    }

    private void handleRideBegin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        System.out.println("Handling ride begin");

        int rideIDParam = Integer.parseInt(req.getParameter("rideID"));

        try {
            this.rideService.beginRide(rideIDParam);
        } catch (InsufficientFundsException e){
            resp.sendError(HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private void handleRideComplete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        System.out.println("Handling ride complete");

        //Driver driver = (Driver) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        int rideIDParam = Integer.parseInt(req.getParameter("rideID"));
        try {
            this.rideService.completeRide(rideIDParam);
        } catch (InsufficientFundsException e){
            resp.sendError(HttpServletResponse.SC_CONFLICT, e.getMessage());
        }
        catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("DriverRideResource: Driver updates ride status POST recieved");

        String path = req.getServletPath(); // gives "/driver/ride/accept" or "/driver/ride/cancel"

        switch (path) {
            case "/driver/ride/accept":
                try {
                    this.handleRideAcceptance(req, resp);
                } catch (SQLException ex) {
                    System.out.println(ex.getMessage());
                }
                break;
            case "/driver/ride/begin":
                this.handleRideBegin(req, resp);
                break;
            case "/driver/ride/complete":
                this.handleRideComplete(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "DriverRideResource: BAD REQUEST"+
                        "— no such url" + path);
        }
    }

    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("init called in driver ride resource");
        rideService = (RideService) getServletContext().getAttribute(AppContextListener.RIDE_SERVICE);
        mapper = (ObjectMapper) getServletContext().getAttribute(AppContextListener.MAPPER);
        //userAccountService = (UserAccountService) getServletContext().getAttribute(AppContextListener.USER_DETAILS_SERVICE);**/
    }
}
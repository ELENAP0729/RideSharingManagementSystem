package com.unimelb.swen90007.api;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unimelb.swen90007.domain.accounts.Driver;
import com.unimelb.swen90007.domain.accounts.Rider;
import com.unimelb.swen90007.domain.rides.FareComputationResponse;
import com.unimelb.swen90007.domain.rides.InsufficientFundsException;
import com.unimelb.swen90007.domain.rides.Ride;
import com.unimelb.swen90007.domain.rides.RideService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet(
            name = "rider_ride",
            urlPatterns = {
                            "/rider/ride", "/rider/ride/fare",
                            "/rider/ride/request", "/rider/ride/cancel"
                }
            )
public class RiderRideResource extends HttpServlet {
    //private ObjectMapper mapper;
    private RideService rideService;
    private ObjectMapper mapper;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("GET recieved");
        System.out.println("RideService doGet");
        String path = req.getServletPath();

        switch (path) {
            case "/rider/ride":
                this.handleRideViewRequest(req, resp);
            case "/rider/ride/fare":
                this.handleFareRequest(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "RiderRideResource: BAD REQUEST"+
                        "— no such url" + path);
        }
    }

    private void handleRideViewRequest(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        System.out.println("GET rider get rides recieved");
        System.out.println("RideService doGet");
        try {
            // can use identity map here as we already loaded this user during authentication
            Rider rider = (Rider) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            List<Ride> rides = rideService.getRides(rider.getUsername(), rider.getRoleType());

            if (rides == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "no rides for " + rider.getUsername());
                return;
            }

            resp.setContentType("application/json");
            System.out.println("Rides found for " + rider.getUsername() + ": " + rides.size());
            mapper.writeValue(resp.getOutputStream(), rides);
        } catch (IOException e){
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }


    }

    private void handleFareRequest(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");

        // check authorization
        Rider rider = (Rider) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        int pickupLocation = Integer.parseInt(req.getParameter("pickupLocation"));
        int dropoffLocation = Integer.parseInt(req.getParameter("dropoffLocation"));
        Double fare = this.rideService.ComputeFare(pickupLocation, dropoffLocation);
        FareComputationResponse fareComputationResponse = new FareComputationResponse(fare);
        mapper.writeValue(resp.getOutputStream(), fareComputationResponse);
    }

    private void handleRideRequest(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        System.out.println("Handling ride request");

        Rider rider = (Rider) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        int pickupLocation = Integer.parseInt(req.getParameter("pickupLocation"));
        int dropoffLocation = Integer.parseInt(req.getParameter("dropoffLocation"));
        // parse time
        String requestedTimeString = req.getParameter("requestedTime");
        LocalDateTime ldt = LocalDateTime.parse(
                                                    requestedTimeString,
                                                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        );
        Timestamp requestedTime = Timestamp.valueOf(ldt);


        System.out.println("RideService userParam: " + rider.getUsername());
        try {
            this.rideService.riderRequestRide(rider.getUsername(), pickupLocation, dropoffLocation, requestedTime);
            resp.setContentType("application/json");
            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getOutputStream(), ResponseEntity.ok("Success"));
        } catch (InsufficientFundsException e){
            resp.sendError(HttpServletResponse.SC_CONFLICT, e.getMessage());
        }

    }

    private void handleRideCancel(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        System.out.println("Handling ride complete");

        //Rider rider = (Rider) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        int rideID = Integer.parseInt(req.getParameter("rideID"));
        try {
            this.rideService.cancelRide(rideID);
        } catch (InsufficientFundsException e){
            resp.sendError(HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("RiderRideResource: Driver updates ride status POST recieved");

        String path = req.getServletPath(); // gives "/driver/ride/accept" or "/driver/ride/cancel"

        switch (path) {
            case "/rider/ride/request":
                this.handleRideRequest(req, resp);
                break;
            case "/rider/ride/cancel":
                this.handleRideCancel(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "RiderRideResource: BAD REQUEST"+
                        "— no such url" + path);
        }

    }
    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("init called in schedule resource");
        rideService = (RideService) getServletContext().getAttribute(AppContextListener.RIDE_SERVICE);
        mapper = (ObjectMapper) getServletContext().getAttribute(AppContextListener.MAPPER);
    }
}

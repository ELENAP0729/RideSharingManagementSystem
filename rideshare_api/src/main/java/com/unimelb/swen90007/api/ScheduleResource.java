package com.unimelb.swen90007.api;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.unimelb.swen90007.domain.accounts.Driver;
import com.unimelb.swen90007.domain.schedules.ScheduleService;
import com.unimelb.swen90007.domain.schedules.TimeBlock;
import com.unimelb.swen90007.domain.schedules.Schedule;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.unimelb.swen90007.domain.schedules.SchedulePostRequest;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;

import java.util.stream.Collectors;


@WebServlet(name = "schedule", urlPatterns = "/driver/schedule")
public class ScheduleResource extends HttpServlet {

    private ScheduleService scheduleService;
    private ObjectMapper mapper;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("Inside ScheduleResource doPost NEW COMMENT");
        SchedulePostRequest payload = mapper.readValue(req.getInputStream(), SchedulePostRequest.class);

        ArrayList<TimeBlock> timeBlocks = (ArrayList<TimeBlock>) payload.getWindows().stream()
                .map(w -> new TimeBlock(
                        LocalTime.parse(w.getStart()),
                        LocalTime.parse(w.getEnd()),
                        DayOfWeek.valueOf(w.getDayOfWeek())
                ))
                .collect(Collectors.toList());


        Driver user = (Driver) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        int userID = user.getUserID();

        for (TimeBlock timeBlock : timeBlocks) {
            System.out.println(timeBlock.getDay() + " " + timeBlock.getStartTime() + " " +  timeBlock.getEndTime());
        }


        Schedule schedule = new Schedule(userID, timeBlocks);

        Schedule new_schedule = this.scheduleService.updateSchedule(schedule);
        resp.setStatus(HttpServletResponse.SC_OK);
        mapper.writeValue(resp.getOutputStream(), new_schedule);
    }



    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        System.out.println("GET recieved");
        System.out.println("Inside ScheduleResource doGet NEW COMMENT");
        //String userParam = req.getParameter("userID");
        /*if (userParam == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "no userID");
            return;
        }*/

        Driver  user = (Driver) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Schedule schedule = scheduleService.getSchedule(user.getUserID());

        if (schedule == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "no schedule" + user.getUserID());
            return;
        }
        resp.setContentType("application/json");
        mapper.writeValue(resp.getOutputStream(), schedule);
    }

    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("init called in schedule resource");
        scheduleService = (ScheduleService) getServletContext().getAttribute(AppContextListener.SCHEDULE_SERVICE);
        mapper = (ObjectMapper) getServletContext().getAttribute(AppContextListener.MAPPER);
    }
}

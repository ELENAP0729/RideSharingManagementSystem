package com.unimelb.swen90007.domain.schedules;

import com.unimelb.swen90007.data_source.ScheduleMapper;


public class ScheduleService {

    private final ScheduleMapper scheduleMapper;

    public ScheduleService(ScheduleMapper scheduleMapper) {
        this.scheduleMapper = scheduleMapper;
    }

    public Schedule updateSchedule(Schedule request) {
        // need to handle invalid user_id,
        Schedule old_schedule = scheduleMapper.findById(request.getUserID());
        scheduleMapper.delete(old_schedule);
        scheduleMapper.insert(request);
        return request;
    }

    public Schedule getSchedule(int userID) {
        return this.scheduleMapper.findById(userID);
    }
}

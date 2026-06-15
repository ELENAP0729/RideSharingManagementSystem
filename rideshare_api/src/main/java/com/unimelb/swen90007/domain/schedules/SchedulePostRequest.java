package com.unimelb.swen90007.domain.schedules;

import java.util.List;

public class SchedulePostRequest {
    private String timezone;
    private List<WindowDTO> windows;
    private String userID;
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public List<WindowDTO> getWindows() { return windows; }
    public void setWindows(List<WindowDTO> windows) { this.windows = windows; }

    public static class WindowDTO {
        private String dayOfWeek;
        private String start;
        private String end;

        public String getDayOfWeek() { return dayOfWeek; }
        public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

        public String getStart() { return start; }
        public void setStart(String start) { this.start = start; }

        public String getEnd() { return end; }
        public void setEnd(String end) { this.end = end; }
    }
}

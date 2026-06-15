package com.unimelb.swen90007.domain.schedules;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TimeBlock {
        private LocalTime startTime;
        private LocalTime endTime;
        private DayOfWeek day;

        @JsonCreator
        public TimeBlock(
                    @JsonProperty("start") String start,
                    @JsonProperty("end") String end,
                    @JsonProperty("dayOfWeek") String dayOfWeek
        ) {
            System.out.println("start: " + start);
            System.out.println("end: " + end);
            System.out.println("dayOfWeek: " + dayOfWeek);
            this.startTime = LocalTime.parse(start);
            this.endTime = LocalTime.parse(end);
            this.day = DayOfWeek.valueOf(dayOfWeek.toUpperCase());
        }

        public TimeBlock(int startHour, int startMin, int endHour, int endMin, DayOfWeek day) {
            this.startTime = LocalTime.of(startHour, startMin);
            this.endTime = LocalTime.of(endHour, endMin);
            this.day = day;
        }


     public TimeBlock(LocalTime startTime, LocalTime endTime, DayOfWeek day) {
                this.startTime = startTime;
                this.endTime = endTime;
                this.day = day;
        }

        public LocalTime getStartTime() {return startTime;}
        public LocalTime getEndTime() {return endTime;}
        public DayOfWeek getDay() {return day;}
        public void setStartTime(LocalTime startTime) {this.startTime = startTime;}
        public void setEndTime(LocalTime endTime) {this.endTime = endTime;}
        public void setDay(DayOfWeek day) {this.day = day;}


}

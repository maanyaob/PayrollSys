package com.payrollsys.model;

import com.payrollsys.enums.DayStatus;
import java.util.ArrayList;
import java.util.List;

public class AttendanceRecord {
    private static final int DEFAULT_WORKING_DAYS = 26;
    private List<DayStatus> dailyStatus;

    public AttendanceRecord() {
        this.dailyStatus = new ArrayList<>();
    }

    public void addDay(DayStatus status) {
        dailyStatus.add(status);
    }

    public double getDaysPresent() {
        double count = 0;
        for (DayStatus s : dailyStatus) {
            if (s == DayStatus.PRESENT)   count += 1.0;
            else if (s == DayStatus.HALF_DAY) count += 0.5;
        }
        return count;
    }

    public int getTotalDaysRecorded() {
        return dailyStatus.size();
    }

    public int getWorkingDays() {
        return DEFAULT_WORKING_DAYS;
    }
}

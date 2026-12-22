package com.payrollsys.exceptions;

public class LeaveException extends Exception {
    private final int exceededDays;

    public LeaveException(int days) {
        super("Leave entitlement exceeded by " + days + " day(s).");
        this.exceededDays = days;
    }

    public int getExceededDays() {
        return exceededDays;
    }
}

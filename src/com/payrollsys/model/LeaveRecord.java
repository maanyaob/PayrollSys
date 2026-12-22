package com.payrollsys.model;

import com.payrollsys.exceptions.LeaveException;

public class LeaveRecord {
    private int totalEntitlement;
    private int paidLeaveUsed;
    private int unpaidLeaveUsed;

    public LeaveRecord(int totalEntitlement) {
        this.totalEntitlement = totalEntitlement;
        this.paidLeaveUsed = 0;
        this.unpaidLeaveUsed = 0;
    }

    public void applyLeave(int days) throws LeaveException {
        int remaining = totalEntitlement - paidLeaveUsed;
        if (days > remaining) {
            int unpaid = days - remaining;
            paidLeaveUsed += remaining;
            unpaidLeaveUsed += unpaid;
            throw new LeaveException(unpaid);
        }
        paidLeaveUsed += days;
    }

    public int getUnpaidLeaveUsed() { return unpaidLeaveUsed; }
    public int getPaidLeaveUsed()   { return paidLeaveUsed; }
    public int getTotalEntitlement(){ return totalEntitlement; }
}

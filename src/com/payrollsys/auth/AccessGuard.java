package com.payrollsys.auth;

import com.payrollsys.enums.UserRole;
import com.payrollsys.exceptions.UnauthorizedAccessException;

public class AccessGuard {

    public static void checkPermission(UserRole required) throws UnauthorizedAccessException {
        UserSession session = UserSession.getInstance();
        if (!session.isLoggedIn()) {
            throw new UnauthorizedAccessException("No active session. Please log in first.");
        }
        UserRole current = session.getRole();
        // HR_ADMIN > MANAGER > EMPLOYEE (ordinal order)
        if (current.ordinal() > required.ordinal()) {
            throw new UnauthorizedAccessException(
                "Access denied. Required role: " + required + ", your role: " + current);
        }
    }

    public static boolean hasRole(UserRole required) {
        UserSession session = UserSession.getInstance();
        return session.isLoggedIn() && session.getRole().ordinal() <= required.ordinal();
    }
}

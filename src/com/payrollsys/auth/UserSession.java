package com.payrollsys.auth;

import com.payrollsys.enums.UserRole;

public class UserSession {
    private static UserSession instance;
    private String loggedInUser;
    private UserRole role;

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) instance = new UserSession();
        return instance;
    }

    public void login(String user, UserRole role) {
        this.loggedInUser = user;
        this.role = role;
    }

    public void logout() {
        this.loggedInUser = null;
        this.role = null;
    }

    public boolean isLoggedIn() {
        return loggedInUser != null;
    }

    public String getLoggedInUser() { return loggedInUser; }
    public UserRole getRole()       { return role; }

    // Package-private: for testing only
    static void resetInstance() { instance = null; }
}

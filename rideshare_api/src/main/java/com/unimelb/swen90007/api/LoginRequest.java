package com.unimelb.swen90007.api;

public class LoginRequest {
    private String username;
    // one of 'driver', 'rider'
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    private String password;
}

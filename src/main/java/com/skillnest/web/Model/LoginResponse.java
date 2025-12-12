package com.skillnest.web.Model;

public class LoginResponse {
    private String jwtToken;
    private String message; 


    public String getJwtToken() { return jwtToken; }
    public void setJwtToken(String jwtToken) { this.jwtToken = jwtToken; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

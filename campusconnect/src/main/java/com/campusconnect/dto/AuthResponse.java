
package com.campusconnect.dto;

public class AuthResponse {

    private String accessToken;
    private String tokenType;
    private Long id;
    private String name;
    private String email;
    private String role;

    public AuthResponse() {
    }

    public AuthResponse(String accessToken, String tokenType,
                        Long id, String name, String email, String role) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}

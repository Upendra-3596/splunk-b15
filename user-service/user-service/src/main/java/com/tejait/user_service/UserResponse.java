package com.tejait.user_service;

public class UserResponse {

    private Long userId;
    private String name;
    private String status;

    public UserResponse(Long userId, String name, String status) {
        this.userId = userId;
        this.name = name;
        this.status = status;
    }

    public Long getUserId() { return userId; }
    public String getName() { return name; }
    public String getStatus() { return status; }
}


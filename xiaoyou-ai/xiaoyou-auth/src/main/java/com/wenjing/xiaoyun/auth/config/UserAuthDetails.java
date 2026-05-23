package com.wenjing.xiaoyun.auth.config;

public class UserAuthDetails {
    private final Long userId;
    
    public UserAuthDetails(Long userId) {
        this.userId = userId;
    }
    
    public Long getUserId() {
        return userId;
    }
} 
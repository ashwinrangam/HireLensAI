package com.hirelens.auth.entity;

public enum Role {
    CANDIDATE,
    EMPLOYER_ADMIN,
    RECRUITER,
    ADMIN;

    public String authority() {
        return "ROLE_" + name();
    }
}

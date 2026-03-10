package com.gpgondia.studentgrievance.models;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class User {
    private String uid;
    private String name;
    private String email;
    private String enrollmentNo;
    private String department;
    private String role;        // "student" | "admin" (HOD) | "superadmin" (Principal)
    private String mobile;
    private String fcmToken;

    public User() { }

    public User(String uid, String name, String email,
                String enrollmentNo, String department,
                String role, String mobile, String fcmToken) {
        this.uid          = uid;
        this.name         = name;
        this.email        = email;
        this.enrollmentNo = enrollmentNo;
        this.department   = department;
        this.role         = role;
        this.mobile       = mobile;
        this.fcmToken     = fcmToken;
    }

    public String getUid()          { return uid; }
    public String getName()         { return name; }
    public String getEmail()        { return email; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public String getDepartment()   { return department; }
    public String getRole()         { return role; }
    public String getMobile()       { return mobile; }
    public String getFcmToken()     { return fcmToken; }

    public void setUid(String uid)               { this.uid = uid; }
    public void setName(String name)             { this.name = name; }
    public void setEmail(String email)           { this.email = email; }
    public void setDepartment(String d)          { this.department = d; }
    public void setRole(String role)             { this.role = role; }
    public void setMobile(String mobile)         { this.mobile = mobile; }
    public void setFcmToken(String t)            { this.fcmToken = t; }
    public void setEnrollmentNo(Object value)    { this.enrollmentNo = value != null ? String.valueOf(value) : ""; }
}
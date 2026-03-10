package com.gpgondia.studentgrievance.models;

public class Suggestion {
    private String id;
    private String studentUid;
    private String studentName;
    private String enrollmentNo;
    private String department;
    private String title;
    private String message;
    private String status;          // PENDING | REVIEWED | ACCEPTED | REJECTED
    private String adminReply;
    private long   timestamp;
    private long   updatedAt;

    public Suggestion() { }

    public Suggestion(String id, String studentUid, String studentName,
                      String enrollmentNo, String department,
                      String title, String message) {
        this.id           = id;
        this.studentUid   = studentUid;
        this.studentName  = studentName;
        this.enrollmentNo = enrollmentNo;
        this.department   = department;
        this.title        = title;
        this.message      = message;
        this.status       = "PENDING";
        this.adminReply   = "";
        this.timestamp    = System.currentTimeMillis();
        this.updatedAt    = System.currentTimeMillis();
    }

    // Getters
    public String getId()           { return id; }
    public String getStudentUid()   { return studentUid; }
    public String getStudentName()  { return studentName; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public String getDepartment()   { return department; }
    public String getTitle()        { return title; }
    public String getMessage()      { return message; }
    public String getStatus()       { return status; }
    public String getAdminReply()   { return adminReply; }
    public long   getTimestamp()    { return timestamp; }
    public long   getUpdatedAt()    { return updatedAt; }

    // Setters
    public void setId(String id)                    { this.id = id; }
    public void setStudentUid(String studentUid)    { this.studentUid = studentUid; }
    public void setStudentName(String studentName)  { this.studentName = studentName; }
    public void setEnrollmentNo(String n)           { this.enrollmentNo = n; }
    public void setDepartment(String department)    { this.department = department; }
    public void setTitle(String title)              { this.title = title; }
    public void setMessage(String message)          { this.message = message; }
    public void setStatus(String status)            { this.status = status; }
    public void setAdminReply(String adminReply)    { this.adminReply = adminReply; }
    public void setTimestamp(long timestamp)        { this.timestamp = timestamp; }
    public void setUpdatedAt(long updatedAt)        { this.updatedAt = updatedAt; }
}

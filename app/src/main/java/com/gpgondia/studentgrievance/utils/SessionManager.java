package com.gpgondia.studentgrievance.utils;

/**
 * Holds the currently logged-in user's details in memory for the session.
 * Populated once after login / splash role fetch.
 */
public class SessionManager {

    private static String uid        = "";
    private static String name       = "";
    private static String role       = "";   // student | admin | superadmin
    private static String department = "";

    public static void set(String uid, String name, String role, String department) {
        SessionManager.uid        = uid;
        SessionManager.name       = name;
        SessionManager.role       = role  != null ? role  : "student";
        SessionManager.department = department != null ? department : "";
    }

    public static void clear() {
        uid = ""; name = ""; role = ""; department = "";
    }

    public static String getUid()        { return uid; }
    public static String getName()       { return name; }
    public static String getRole()       { return role; }
    public static String getDepartment() { return department; }

    public static boolean isSuperAdmin() { return "superadmin".equals(role); }
    public static boolean isHOD()        { return "admin".equals(role); }
    public static boolean isStudent()    { return "student".equals(role); }

    /** HOD can manage only if suggestion dept matches their dept */
    public static boolean canManage(String suggestionDept) {
        if (isSuperAdmin()) return true;
        if (isHOD())        return department.equalsIgnoreCase(suggestionDept);
        return false;
    }
}
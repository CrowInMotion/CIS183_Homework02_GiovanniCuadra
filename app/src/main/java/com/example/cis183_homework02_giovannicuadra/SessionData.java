package com.example.cis183_homework02_giovannicuadra;

public class SessionData
{
    private static Student loggedInStudent;
    private static boolean admin;

    public static Student getLoggedInStudent()
    {
        return loggedInStudent;
    }

    public static void setLoggedInStudent(Student loggedInStudent)
    {
        SessionData.loggedInStudent = loggedInStudent;
        admin = false;
    }

    public static boolean isAdmin()
    {
        return admin;
    }

    public static void setAdmin(boolean admin)
    {
        SessionData.admin = admin;

        if (admin)
        {
            loggedInStudent = null;
        }
    }

    public static boolean isLoggedIn()
    {
        return admin || loggedInStudent != null;
    }

    public static void logout()
    {
        loggedInStudent = null;
        admin = false;
    }
}
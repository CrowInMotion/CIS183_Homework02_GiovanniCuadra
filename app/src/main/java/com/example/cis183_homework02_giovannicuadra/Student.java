package com.example.cis183_homework02_giovannicuadra;

import java.io.Serializable;
import java.util.ArrayList;

public class Student implements Serializable
{
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private Integer age;
    private Double gpa;
    private Major major;

    //Default constructor
    public Student()
    {

    }

    //Overloaded constructor
    public Student(String firstName, String lastName, String username, String email, Integer age, Double gpa, Major major)
    {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;
        this.age = age;
        this.gpa = gpa;
        this.major = major;
    }

    //Getters and Setters
    public String getFirstName()
    {
        return firstName;
    }

    public void setFirstName(String firstName)
    {
        this.firstName = firstName;
    }

    public String getLastName()
    {
        return lastName;
    }

    public void setLastName(String lastName)
    {
        this.lastName = lastName;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public Integer getAge()
    {
        return age;
    }

    public void setAge(Integer age)
    {
        this.age = age;
    }

    public Double getGpa()
    {
        return gpa;
    }

    public void setGpa(Double gpa)
    {
        this.gpa = gpa;
    }

    public Major getMajor()
    {
        return major;
    }

    public void setMajor(Major major)
    {
        this.major = major;
    }

    //Temp collection
    static class StudentList
    {
        static ArrayList<Student> listOfStudents = new ArrayList<>();

        public static Student getStudentAt(int i)
        {
            return listOfStudents.get(i);
        }

        public static ArrayList<Student> getAllStudents()
        {
            return listOfStudents;
        }

        public static void addStudent(Student s)
        {
            listOfStudents.add(s);
        }

        public static void deleteStudent(int i)
        {
            listOfStudents.remove(i);
        }
    }
}

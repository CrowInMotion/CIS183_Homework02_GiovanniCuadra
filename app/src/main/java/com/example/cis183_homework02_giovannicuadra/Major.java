package com.example.cis183_homework02_giovannicuadra;

import androidx.annotation.NonNull;

import java.io.Serializable;

public class Major implements Serializable
{
    private Integer id;
    private String name;
    private String prefix;

    public Major()
    {

    }

    public Major(Integer id, String name, String prefix)
    {
        this.id = id;
        this.name = name;
        this.prefix = prefix;
    }

    public Integer getId()
    {
        return id;
    }

    public void setId(Integer id)
    {
        this.id = id;
    }

    //Retrieves the major's name
    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getPrefix()
    {
        return prefix;
    }

    public void setPrefix(String prefix)
    {
        this.prefix = prefix;
    }

    //Defines the default text representation of the entire object
    @NonNull
    @Override
    public String toString()
    {
        if (name == null)
        {
            return "";
        }

        return name;
    }
}

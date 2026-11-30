//==========================================================
//Author: Giovanni Cuadra
//Date  : 11-29-2026
//Desc  : HW02 - Search List Adapter
//==========================================================

package com.example.cis183_homework02_giovannicuadra;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class SearchListAdapter extends BaseAdapter
{
    Context context;
    ArrayList<Student> listOfStudents;

    //Overloaded constructor
    public SearchListAdapter(Context c, ArrayList<Student> s)
    {
        context = c;
        listOfStudents = s;
    }

    @Override
    public int getCount()
    {
        return listOfStudents.size();
    }

    @Override
    public Object getItem(int i)
    {
        return listOfStudents.get(i);
    }

    @Override
    public long getItemId(int i)
    {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup)
    {
        if (view == null)
        {
            LayoutInflater mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

            view = mInflater.inflate(R.layout.searchlistviewcell, viewGroup, false);
        }

        //Find the GUI elements in the custom cell
        TextView studentFirstName = view.findViewById(R.id.tv_v_searchCell_firstName);
        TextView studentLastName = view.findViewById(R.id.tv_v_searchCell_lastName);
        TextView studentUsername = view.findViewById(R.id.tv_v_searchCell_username);
        TextView studentEmail = view.findViewById(R.id.tv_v_searchCell_email);
        TextView studentAge = view.findViewById(R.id.tv_v_searchCell_age);
        TextView studentGpa = view.findViewById(R.id.tv_v_searchCell_gpa);
        TextView studentMajor = view.findViewById(R.id.tv_v_searchCell_major);

        //Get data for this student from listOfStudents
        Student student = listOfStudents.get(i);

        //Set the GUI for the custom cell
        studentFirstName.setText(student.getFirstName());
        studentLastName.setText(student.getLastName());
        studentUsername.setText(student.getUsername());
        studentEmail.setText(student.getEmail());
        studentAge.setText(String.valueOf(student.getAge()));
        studentGpa.setText(String.valueOf(student.getGpa()));
        studentMajor.setText(student.getMajor().getName());

        return view;
    }
}
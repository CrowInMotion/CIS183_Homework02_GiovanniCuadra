package com.example.cis183_homework02_giovannicuadra;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;


public class StudentListAdapter extends BaseAdapter
{

    Context context;
    ArrayList<Student> listOfStudents;

    //overloaded constructor
    public StudentListAdapter(Context c, ArrayList<Student> s)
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
            LayoutInflater mInflater = (LayoutInflater) context.getSystemService(MainActivity.LAYOUT_INFLATER_SERVICE);
            view = mInflater.inflate(R.layout.studentlistviewcell, viewGroup, false);
        }

        //Find the GUI elements in the custom cell
        TextView studentFirstName = view.findViewById(R.id.tv_v_cell_firstName);
        TextView studentLastName = view.findViewById(R.id.tv_v_cell_lastName);
        TextView studentUsername = view.findViewById(R.id.tv_v_cell_username);

        //Get data for this student from listOfStudents
        Student student = listOfStudents.get(i);

        //Sets the GUI for the custom cell
        studentFirstName.setText("First Name: " + student.getFirstName());
        studentLastName.setText("Last Name: " + student.getLastName());
        studentUsername.setText("Username: " + student.getUsername());

        return view;
    }
}

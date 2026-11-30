package com.example.cis183_homework02_giovannicuadra;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class MajorListAdapter extends BaseAdapter
{
    Context context;
    ArrayList<Major> listOfMajors;

    //Overloaded constructor
    public MajorListAdapter(Context c, ArrayList<Major> m)
    {
        context = c;
        listOfMajors = m;
    }

    @Override
    public int getCount()
    {
        return listOfMajors.size();
    }

    @Override
    public Object getItem(int i)
    {
        return listOfMajors.get(i);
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
            LayoutInflater mInflater = (LayoutInflater)
                    context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

            view = mInflater.inflate(R.layout.majorlistviewcell,
                    viewGroup, false);
        }

        //Find the GUI elements in the custom cell
        TextView majorName = view.findViewById(R.id.tv_v_majorCell_name);
        TextView majorPrefix = view.findViewById(R.id.tv_v_majorCell_prefix);
        TextView majorId = view.findViewById(R.id.tv_v_majorCell_id);

        //Get data for this major from listOfMajors
        Major major = listOfMajors.get(i);

        //Sets the GUI for the custom cell
        majorName.setText("Major Name: " + major.getName());
        majorPrefix.setText("Major Prefix: " + major.getPrefix());
        majorId.setText("Major ID: " + major.getId());

        return view;
    }
}
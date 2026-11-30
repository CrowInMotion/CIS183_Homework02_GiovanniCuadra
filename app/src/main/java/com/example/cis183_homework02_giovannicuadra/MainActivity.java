//==========================================================
//Author: Giovanni Cuadra
//Date  : 11-29-2026
//Desc  : HW02 - CRUD App
//==========================================================

package com.example.cis183_homework02_giovannicuadra;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity
{
    Button btn_j_addStudent;
    Button btn_j_search;
    Button btn_j_addMajor;
    ListView lv_j_listOfStudents;
    Intent intent_addStudent;
    Intent intent_addMajor;
    Intent intent_search;

    private ArrayList<Student> listOfStudents;
    StudentListAdapter slAdapter;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        lv_j_listOfStudents = findViewById(R.id.lv_v_main_listOfStudents);
        btn_j_addStudent = findViewById(R.id.btn_v_main_addStudent);
        btn_j_search = findViewById(R.id.btn_v_main_search);
        btn_j_addMajor = findViewById(R.id.btn_v_main_addMajor);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Retrieve all students from the database
        listOfStudents = dbHelper.getAllStudents();

        //Make sure to add student class and add major code
        intent_addStudent = new Intent(MainActivity.this, AddStudent.class);
        intent_addMajor = new Intent(MainActivity.this, AddMajor.class);
        intent_search = new Intent(MainActivity.this, SearchMenu.class);

        setAllClickListeners();
        displayAllStudentData();

        slAdapter = new StudentListAdapter(this, listOfStudents);
        lv_j_listOfStudents.setAdapter(slAdapter);
    }

    private void setAllClickListeners()
    {
        btn_j_addStudent.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                startActivity(intent_addStudent);
            }
        });

        btn_j_search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                startActivity(intent_search);
            }
        });

        btn_j_addMajor.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                startActivity(intent_addMajor);
            }
        });

        lv_j_listOfStudents.setOnItemClickListener(new AdapterView.OnItemClickListener()
        {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id)
            {
                Student s = listOfStudents.get(position);

                Intent intent_studentDetails = new Intent(MainActivity.this, StudentDetails.class);

                intent_studentDetails.putExtra("StudentData", s);

                startActivity(intent_studentDetails);
            }
        });

        lv_j_listOfStudents.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener()
        {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id)
            {
                Student s = listOfStudents.get(position);

                new AlertDialog.Builder(MainActivity.this).setTitle("Delete Student")
                        .setMessage("Are you sure you want to delete " + s.getFirstName() + " " + s.getLastName() + "?")
                        .setPositiveButton("Delete", (dialog, which) ->
                        {
                            dbHelper.deleteStudent(s.getUsername());
                            refreshStudentList();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();

                return true;
            }
        });
    }

    private void refreshStudentList()
    {
        //Clear the current list of students
        listOfStudents.clear();

        //Retrieve updated student information from the database
        listOfStudents.addAll(dbHelper.getAllStudents());

        //Update the ListView
        slAdapter.notifyDataSetChanged();
    }

    //For debugging purposes
    private void displayAllStudentData()
    {
        for (int i = 0; i < listOfStudents.size(); i++)
        {
            Log.d("Student Info", listOfStudents.get(i).getFirstName());
        }
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        if (slAdapter != null)
        {
            refreshStudentList();
        }
    }
}
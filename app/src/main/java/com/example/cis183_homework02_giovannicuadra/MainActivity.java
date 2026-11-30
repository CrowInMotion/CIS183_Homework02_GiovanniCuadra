//==========================================================
//Author: Giovanni Cuadra
//Date  : 11-29-2026
//Desc  : HW02 - CRUD App
//==========================================================

package com.example.cis183_homework02_giovannicuadra;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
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
    Button btn_j_logout;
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

        if (!SessionData.isLoggedIn())
        {
            returnToLogin();
            return;
        }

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
        btn_j_logout = findViewById(R.id.btn_v_main_logout);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Initialize the student list
        listOfStudents = new ArrayList<>();

        //Initialize intents for navigation
        intent_addStudent = new Intent(MainActivity.this, AddStudent.class);
        intent_addMajor = new Intent(MainActivity.this, AddMajor.class);
        intent_search = new Intent(MainActivity.this, SearchMenu.class);

        setUserPermissions();
        setAllClickListeners();

        //Initialize the student list adapter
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
                if (SessionData.isAdmin())
                {
                    startActivity(intent_addStudent);
                }
            }
        });

        btn_j_search.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (SessionData.isAdmin())
                {
                    startActivity(intent_search);
                }
            }
        });

        btn_j_addMajor.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (SessionData.isAdmin())
                {
                    startActivity(intent_addMajor);
                }
            }
        });

        btn_j_logout.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Logout", (dialog, which) ->
                        {
                            SessionData.logout();
                            returnToLogin();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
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
                //Prevent regular users from deleting students
                if (!SessionData.isAdmin())
                {
                    return true;
                }

                Student s = listOfStudents.get(position);

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Student")
                        .setMessage("Are you sure you want to delete " +
                                s.getFirstName() + " " + s.getLastName() + "?")
                        .setPositiveButton("Delete", (dialog, which) ->
                        {
                            if (SessionData.isAdmin())
                            {
                                dbHelper.deleteStudent(s.getUsername());
                                refreshStudentList();
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();

                return true;
            }
        });
    }

    private void setUserPermissions()
    {
        if (SessionData.isAdmin())
        {
            btn_j_addStudent.setVisibility(View.VISIBLE);
            btn_j_addMajor.setVisibility(View.VISIBLE);
            btn_j_search.setVisibility(View.VISIBLE);
        }
        else
        {
            btn_j_addStudent.setVisibility(View.GONE);
            btn_j_addMajor.setVisibility(View.GONE);
            btn_j_search.setVisibility(View.GONE);
        }
    }

    private void returnToLogin()
    {
        Intent intent_login = new Intent(MainActivity.this, Login.class);

        //Clear previous Activities from the back stack
        intent_login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent_login);
        finish();
    }

    private void refreshStudentList()
    {
        //Clear the current list of students
        listOfStudents.clear();

        if (SessionData.isAdmin())
        {
            //Retrieve all students from the database
            listOfStudents.addAll(dbHelper.getAllStudents());
        }
        else
        {
            //Retrieve only the logged-in student's information
            Student s = dbHelper.getStudentGivenUsername(
                    SessionData.getLoggedInStudent().getUsername());

            if (s == null)
            {
                SessionData.logout();
                returnToLogin();
                return;
            }

            listOfStudents.add(s);
        }

        //Update the ListView
        slAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        if (isFinishing())
        {
            return;
        }

        //Check that the session is still active
        if (!SessionData.isLoggedIn())
        {
            returnToLogin();
            return;
        }

        //Refresh user permissions
        setUserPermissions();

        //Refresh student information
        if (slAdapter != null)
        {
            refreshStudentList();
        }
    }
}
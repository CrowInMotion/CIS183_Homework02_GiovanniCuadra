//==========================================================
//Author: Giovanni Cuadra
//Date  : 11-29-2026
//Desc  : HW02 - Add New Student
//==========================================================

package com.example.cis183_homework02_giovannicuadra;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class AddStudent extends AppCompatActivity
{
    EditText et_j_firstName;
    EditText et_j_lastName;
    EditText et_j_username;
    EditText et_j_email;
    EditText et_j_age;
    EditText et_j_gpa;

    Spinner sp_j_major;

    TextView tv_j_addMajor;
    TextView tv_j_error;

    Button btn_j_back;
    Button btn_j_addStudent;

    Intent intent_addMajor;

    ArrayAdapter<Major> adapter;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        //Check administrator permissions
        if (!SessionData.isAdmin())
        {
            denyAccess();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_student);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize GUI elements
        et_j_firstName = findViewById(R.id.et_v_addStudent_firstName);
        et_j_lastName = findViewById(R.id.et_v_addStudent_lastName);
        et_j_username = findViewById(R.id.et_v_addStudent_username);
        et_j_email = findViewById(R.id.ete_v_addStudent_email);
        et_j_age = findViewById(R.id.etn_v_addStudent_age);
        et_j_gpa = findViewById(R.id.etn_v_addStudent_gpa);

        sp_j_major = findViewById(R.id.sp_v_addStudent_major);

        tv_j_addMajor = findViewById(R.id.tv_v_addStudent_newMajor);
        tv_j_error = findViewById(R.id.tv_v_addStudent_error);

        btn_j_back = findViewById(R.id.btn_v_addStudent_back);
        btn_j_addStudent = findViewById(R.id.btn_v_addStudent_addStudent);

        tv_j_error.setVisibility(View.INVISIBLE);

        //Initialize intent
        intent_addMajor = new Intent(AddStudent.this, AddMajor.class);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        populateMajorSpinner();
        setAllClickListeners();
    }

    private void denyAccess()
    {
        //Return to login if no active session exists
        if (!SessionData.isLoggedIn())
        {
            Intent intent_login = new Intent(AddStudent.this, Login.class);

            intent_login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent_login);
        }
        else
        {
            Toast.makeText(AddStudent.this,
                    "Administrator access required",
                    Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void populateMajorSpinner()
    {
        ArrayList<Major> studentMajors = new ArrayList<>();

        //Add default placeholder
        studentMajors.add(new Major(-1, "*Major", ""));

        //Retrieve all existing majors from the database
        studentMajors.addAll(dbHelper.getAllMajors());

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, studentMajors);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        sp_j_major.setAdapter(adapter);
    }

    private void setAllClickListeners()
    {
        btn_j_back.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                finish();
            }
        });

        btn_j_addStudent.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                //Check administrator permissions
                if (!SessionData.isAdmin())
                {
                    denyAccess();
                    return;
                }

                //Only add the student if all input is valid
                if (checkUserInput())
                {
                    try
                    {
                        getStudentDataFromTextBoxes();
                        clearAllFields();

                        Toast.makeText(AddStudent.this,
                                "Student successfully added",
                                Toast.LENGTH_SHORT).show();
                    }
                    catch (SQLiteException e)
                    {
                        displayError("Error: Unable to save student");
                    }
                }
            }
        });
        tv_j_addMajor.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (SessionData.isAdmin())
                {
                    startActivity(intent_addMajor);
                }
                else
                {
                    denyAccess();
                }
            }
        });
    }

    private boolean checkUserInput()
    {
        tv_j_error.setVisibility(View.INVISIBLE);

        //Retrieve user input
        String firstName = et_j_firstName.getText().toString().trim();
        String lastName = et_j_lastName.getText().toString().trim();
        String username = et_j_username.getText().toString().trim();
        String email = et_j_email.getText().toString().trim();
        String ageInput = et_j_age.getText().toString().trim();
        String gpaInput = et_j_gpa.getText().toString().trim();

        //Check for missing required fields
        if (firstName.isEmpty() ||
                lastName.isEmpty() ||
                username.isEmpty() ||
                email.isEmpty() ||
                ageInput.isEmpty() ||
                gpaInput.isEmpty())
        {
            displayError("Error: All fields are required");
            return false;
        }

        //Prevent the use of the reserved administrator username
        if (username.equalsIgnoreCase("admin"))
        {
            displayError("Error: Username is reserved");
            return false;
        }

        //Check if username already exists in the database
        if (dbHelper.usernameExists(username))
        {
            displayError("Error: Username already exists");
            return false;
        }

        //Check email format
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
        {
            displayError("Error: Invalid email address");
            return false;
        }

        //Validate age and GPA
        try
        {
            int age = Integer.parseInt(ageInput);
            double gpa = Double.parseDouble(gpaInput);

            if (age <= 0)
            {
                displayError("Error: Invalid age");
                return false;
            }

            if (Double.isNaN(gpa) || gpa < 0.0 || gpa > 4.0)
            {
                displayError("Error: GPA must be between 0 and 4");
                return false;
            }
        }
        catch (NumberFormatException e)
        {
            displayError("Error: Invalid numerical input");
            return false;
        }

        //Check if a major is selected
        Major selectedMajor = (Major) sp_j_major.getSelectedItem();

        if (selectedMajor == null || selectedMajor.getId() == -1)
        {
            displayError("Error: Select a major");
            return false;
        }

        //All input is valid
        return true;
    }

    private void displayError(String errorMessage)
    {
        tv_j_error.setText(errorMessage);
        tv_j_error.setVisibility(View.VISIBLE);
    }

    private void getStudentDataFromTextBoxes()
    {
        //Create a new student using the entered information
        Student s = new Student();

        s.setFirstName(et_j_firstName.getText().toString().trim());
        s.setLastName(et_j_lastName.getText().toString().trim());
        s.setUsername(et_j_username.getText().toString().trim());
        s.setEmail(et_j_email.getText().toString().trim());

        s.setAge(Integer.parseInt(et_j_age.getText().toString().trim()));

        s.setGpa(Double.parseDouble(et_j_gpa.getText().toString().trim()));

        s.setMajor((Major) sp_j_major.getSelectedItem());

        //Add the student to the database
        dbHelper.addStudentToDB(s);
    }

    private void clearAllFields()
    {
        //Clear all fields after successfully adding a student
        et_j_firstName.setText("");
        et_j_lastName.setText("");
        et_j_username.setText("");
        et_j_email.setText("");
        et_j_age.setText("");
        et_j_gpa.setText("");

        sp_j_major.setSelection(0);

        tv_j_error.setVisibility(View.INVISIBLE);

        et_j_firstName.requestFocus();
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        if (isFinishing())
        {
            return;
        }

        //Check administrator permissions
        if (!SessionData.isAdmin())
        {
            denyAccess();
            return;
        }

        //Preserve the currently selected major
        Major selectedMajor = (Major) sp_j_major.getSelectedItem();

        int selectedMajorId = -1;

        if (selectedMajor != null)
        {
            selectedMajorId = selectedMajor.getId();
        }

        //Refresh the available majors from the database
        populateMajorSpinner();

        //Restore the previously selected major
        for (int i = 0; i < adapter.getCount(); i++)
        {
            if (adapter.getItem(i).getId() == selectedMajorId)
            {
                sp_j_major.setSelection(i);
                break;
            }
        }
    }
}
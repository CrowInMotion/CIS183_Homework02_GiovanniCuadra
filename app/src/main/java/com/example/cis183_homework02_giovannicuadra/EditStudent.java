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

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Toast;

public class EditStudent extends AppCompatActivity
{
    EditText et_j_firstName;
    EditText et_j_lastName;
    EditText et_j_email;
    EditText et_j_age;
    EditText et_j_gpa;

    Spinner sp_j_major;
    TextView tv_j_error;

    Button btn_j_back;
    Button btn_j_save;

    ArrayAdapter<Major> adapter;

    Student selectedStudent;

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
        setContentView(R.layout.activity_edit_student);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        et_j_firstName = findViewById(R.id.et_v_editStudent_firstName);
        et_j_lastName = findViewById(R.id.et_v_editStudent_lastName);
        et_j_email = findViewById(R.id.ete_v_editStudent_email);
        et_j_age = findViewById(R.id.etn_v_editStudent_age);
        et_j_gpa = findViewById(R.id.etn_v_editStudent_gpa);

        sp_j_major = findViewById(R.id.sp_v_editStudent_major);
        tv_j_error = findViewById(R.id.tv_v_editStudent_error);

        btn_j_back = findViewById(R.id.btn_v_editStudent_back);
        btn_j_save = findViewById(R.id.btn_v_editStudent_save);

        tv_j_error.setVisibility(View.INVISIBLE);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Retrieve the selected student
        Intent cameFrom = getIntent();

        selectedStudent = (Student) cameFrom.getSerializableExtra("StudentData");

        if (selectedStudent == null)
        {
            finish();
            return;
        }

        //Populate the major spinner using the database
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dbHelper.getAllMajors());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        sp_j_major.setAdapter(adapter);

        displayStudentData();
        setAllClickListeners();
    }

    private void denyAccess()
    {
        //Return to login if no active session exists
        if (!SessionData.isLoggedIn())
        {
            Intent intent_login = new Intent(EditStudent.this, Login.class);

            intent_login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent_login);
        }
        else
        {
            Toast.makeText(EditStudent.this,
                    "Administrator access required",
                    Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void displayStudentData()
    {
        et_j_firstName.setText(selectedStudent.getFirstName());
        et_j_lastName.setText(selectedStudent.getLastName());
        et_j_email.setText(selectedStudent.getEmail());
        et_j_age.setText(String.valueOf(selectedStudent.getAge()));
        et_j_gpa.setText(String.valueOf(selectedStudent.getGpa()));

        //Select the student's current major using its ID
        for (int i = 0; i < adapter.getCount(); i++)
        {
            Major m = adapter.getItem(i);

            if (m != null && m.getId().equals(selectedStudent.getMajor().getId()))
            {
                sp_j_major.setSelection(i);
                break;
            }
        }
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

        btn_j_save.setOnClickListener(new View.OnClickListener()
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

                if (checkUserInput())
                {
                    try
                    {
                        updateStudentData();
                        finish();
                    }
                    catch (SQLiteException e)
                    {
                        displayError("Error: Unable to save student changes");
                    }
                }
            }
        });
    }

    private boolean checkUserInput()
    {
        tv_j_error.setVisibility(View.INVISIBLE);

        //Check for empty fields
        if (et_j_firstName.getText().toString().trim().isEmpty() || et_j_lastName.getText().toString().trim().isEmpty() || et_j_email.getText().toString().trim().isEmpty() || et_j_age.getText().toString().trim().isEmpty() || et_j_gpa.getText().toString().trim().isEmpty())
        {
            displayError("Error: All fields are required");
            return false;
        }

        //Check email format
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(
                et_j_email.getText().toString().trim()).matches())
        {
            displayError("Error: Invalid email address");
            return false;
        }

        //Validate age and GPA
        try
        {
            int age = Integer.parseInt(et_j_age.getText().toString().trim());

            double gpa = Double.parseDouble(et_j_gpa.getText().toString().trim());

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

        if (sp_j_major.getSelectedItem() == null)
        {
            displayError("Error: Select a major");
            return false;
        }

        return true;
    }

    private void displayError(String errorMessage)
    {
        tv_j_error.setText(errorMessage);
        tv_j_error.setVisibility(View.VISIBLE);
    }

    private void updateStudentData()
    {
        //Update the selected student's information
        selectedStudent.setFirstName(et_j_firstName.getText().toString().trim());
        selectedStudent.setLastName(et_j_lastName.getText().toString().trim());
        selectedStudent.setEmail(et_j_email.getText().toString().trim());

        selectedStudent.setAge(Integer.parseInt(et_j_age.getText().toString().trim()));

        selectedStudent.setGpa(Double.parseDouble(et_j_gpa.getText().toString().trim()));

        selectedStudent.setMajor((Major) sp_j_major.getSelectedItem());

        //Save the updated student to the database
        dbHelper.updateStudent(selectedStudent);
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
        }
    }
}
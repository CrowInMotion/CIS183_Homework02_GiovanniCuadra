package com.example.cis183_homework02_giovannicuadra;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class StudentDetails extends AppCompatActivity
{
    TextView tv_j_firstName;
    TextView tv_j_lastName;
    TextView tv_j_username;
    TextView tv_j_email;
    TextView tv_j_age;
    TextView tv_j_gpa;
    TextView tv_j_major;

    Button btn_j_edit;
    Button btn_j_back;

    Intent intent_editStudent;

    Student selectedStudent;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tv_j_firstName = findViewById(R.id.tv_v_details_firstName);
        tv_j_lastName = findViewById(R.id.tv_v_details_lastName);
        tv_j_username = findViewById(R.id.tv_v_details_username);
        tv_j_email = findViewById(R.id.tv_v_details_email);
        tv_j_age = findViewById(R.id.tv_v_details_age);
        tv_j_gpa = findViewById(R.id.tv_v_details_gpa);
        tv_j_major = findViewById(R.id.tv_v_details_major);

        btn_j_edit = findViewById(R.id.btn_v_details_edit);
        btn_j_back = findViewById(R.id.btn_v_details_back);

        intent_editStudent = new Intent(StudentDetails.this, EditStudent.class);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Retrieve the selected student
        Intent cameFrom = getIntent();

        selectedStudent = (Student) cameFrom.getSerializableExtra("StudentData");

        //Return to the previous screen if no student was passed
        if (selectedStudent == null)
        {
            finish();
            return;
        }

        setAllClickListeners();
    }

    private void displayStudentData()
    {
        tv_j_firstName.setText("First Name: " + selectedStudent.getFirstName());
        tv_j_lastName.setText("Last Name: " + selectedStudent.getLastName());
        tv_j_username.setText("Username: " + selectedStudent.getUsername());
        tv_j_email.setText("Email: " + selectedStudent.getEmail());
        tv_j_age.setText("Age: " + selectedStudent.getAge());
        tv_j_gpa.setText("GPA: " + selectedStudent.getGpa());
        tv_j_major.setText("Major: " + selectedStudent.getMajor().getName());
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

        btn_j_edit.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                intent_editStudent.putExtra("StudentData", selectedStudent);
                startActivity(intent_editStudent);
            }
        });
    }

    private void refreshStudentData()
    {
        //Retrieve the latest student information from the database
        selectedStudent = dbHelper.getStudentGivenUsername(selectedStudent.getUsername());

        //Return to the previous screen if the student no longer exists
        if (selectedStudent == null)
        {
            finish();
            return;
        }

        //Display the updated student information
        displayStudentData();
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        if (selectedStudent != null)
        {
            //Retrieve the latest student information using the primary key
            refreshStudentData();
        }
    }
}
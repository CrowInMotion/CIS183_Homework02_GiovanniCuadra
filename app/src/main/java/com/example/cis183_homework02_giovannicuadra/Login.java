package com.example.cis183_homework02_giovannicuadra;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Login extends AppCompatActivity
{
    EditText et_j_username;
    EditText et_j_password;

    TextView tv_j_error;

    Button btn_j_login;

    Intent intent_main;

    DatabaseHelper dbHelper;

    //Default administrator credentials
    private static final String adminUsername = "admin";
    private static final String adminPassword = "admin";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize GUI elements
        et_j_username = findViewById(R.id.et_v_login_username);
        et_j_password = findViewById(R.id.etp_v_login_password);

        tv_j_error = findViewById(R.id.tv_v_login_error);

        btn_j_login = findViewById(R.id.btn_v_login_login);

        tv_j_error.setVisibility(View.INVISIBLE);

        //Initialize intent
        intent_main = new Intent(Login.this, MainActivity.class);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Clear any previous session
        SessionData.logout();

        setAllClickListeners();
    }

    private void setAllClickListeners()
    {
        btn_j_login.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (checkUserInput())
                {
                    openMainActivity();
                }
            }
        });
    }

    private boolean checkUserInput()
    {
        tv_j_error.setVisibility(View.INVISIBLE);

        //Retrieve user input
        String username = et_j_username.getText().toString().trim();
        String password = et_j_password.getText().toString();

        //Check for an empty username
        if (username.isEmpty())
        {
            displayError("Error: Username is required");
            return false;
        }

        //Check administrator credentials
        if (username.equalsIgnoreCase(adminUsername))
        {
            if (!password.equals(adminPassword))
            {
                displayError("Error: Invalid administrator password");
                return false;
            }

            //Initialize administrator session
            SessionData.setAdmin(true);

            return true;
        }

        //Check student credentials
        try
        {
            Student s = dbHelper.getStudentGivenUsername(username);

            if (s == null)
            {
                displayError("Error: Username does not exist");
                return false;
            }

            //Initialize student session
            SessionData.setLoggedInStudent(s);

            return true;
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to verify username");
            return false;
        }
    }

    private void displayError(String errorMessage)
    {
        tv_j_error.setText(errorMessage);
        tv_j_error.setVisibility(View.VISIBLE);
    }

    private void openMainActivity()
    {
        //Prevent returning to the login screen using the back button
        intent_main.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent_main);
        finish();
    }
}
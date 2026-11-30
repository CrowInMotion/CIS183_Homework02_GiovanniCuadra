package com.example.cis183_homework02_giovannicuadra;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class SearchMenu extends AppCompatActivity
{
    EditText et_j_firstName;
    EditText et_j_lastName;
    EditText et_j_username;
    EditText et_j_minGpa;
    EditText et_j_maxGpa;

    Spinner sp_j_major;
    ListView lv_j_listOfStudents;

    Button btn_j_back;
    Button btn_j_search;

    TextView tv_j_error;

    ArrayAdapter<Major> majorAdapter;
    SearchListAdapter slAdapter;

    ArrayList<Student> filteredStudents;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        //Restrict access to administrators
        if (!SessionData.isAdmin())
        {
            denyAccess();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        et_j_firstName = findViewById(R.id.et_v_search_firstName);
        et_j_lastName = findViewById(R.id.et_v_search_lastName);
        et_j_username = findViewById(R.id.et_v_search_username);
        et_j_minGpa = findViewById(R.id.et_v_search_minGpa);
        et_j_maxGpa = findViewById(R.id.et_v_search_maxGpa);

        tv_j_error = findViewById(R.id.tv_v_search_error);
        tv_j_error.setVisibility(View.INVISIBLE);

        sp_j_major = findViewById(R.id.sp_v_search_major);
        lv_j_listOfStudents = findViewById(R.id.lv_v_search_listOfStudents);

        btn_j_back = findViewById(R.id.btn_search_back);
        btn_j_search = findViewById(R.id.btn_v_search_search);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Initialize the search results
        filteredStudents = new ArrayList<>();

        //Populate the major spinner
        populateMajorSpinner();

        //Set up the search results ListView
        slAdapter = new SearchListAdapter(this, filteredStudents);
        lv_j_listOfStudents.setAdapter(slAdapter);

        setAllClickListeners();
    }

    private void returnToLogin()
    {
        Intent intent_login = new Intent(SearchMenu.this, Login.class);

        //Clear previous Activities from the back stack
        intent_login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent_login);
        finish();
    }

    private void denyAccess()
    {
        //Return to login if no active session exists
        if (!SessionData.isLoggedIn())
        {
            Intent intent_login = new Intent(SearchMenu.this, Login.class);

            intent_login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent_login);
        }
        else
        {
            Toast.makeText(SearchMenu.this, "Administrator access required", Toast.LENGTH_SHORT).show();
        }

        finish();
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

        btn_j_search.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                filterStudents();
            }
        });

        lv_j_listOfStudents.setOnItemClickListener(new AdapterView.OnItemClickListener()
        {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id)
            {
                //Restrict access to student details
                if (!SessionData.isAdmin())
                {
                    denyAccess();
                    return;
                }

                Student s = filteredStudents.get(position);

                Intent intent_studentDetails = new Intent(SearchMenu.this, StudentDetails.class);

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

                Student s = filteredStudents.get(position);

                //Confirm student deletion
                new AlertDialog.Builder(SearchMenu.this)
                        .setTitle("Delete Student")
                        .setMessage("Are you sure you want to delete " +
                                s.getFirstName() + " " + s.getLastName() + "?")
                        .setPositiveButton("Delete", (dialog, which) ->
                        {
                            if (SessionData.isAdmin())
                            {
                                try
                                {
                                    //Delete the student from the database
                                    dbHelper.deleteStudent(s.getUsername());

                                    //Refresh the search results
                                    filterStudents();
                                }
                                catch (SQLiteException e)
                                {
                                    displayError("Error: Unable to delete student");
                                }
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();

                return true;
            }
        });
    }

    private void populateMajorSpinner()
    {
        ArrayList<Major> searchMajors = new ArrayList<>();

        //Allow users to search across all majors
        searchMajors.add(new Major(-1, "All Majors", ""));

        //Retrieve all existing majors from the database
        searchMajors.addAll(dbHelper.getAllMajors());

        majorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, searchMajors);

        majorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        sp_j_major.setAdapter(majorAdapter);
    }

    private void displayError(String errorMessage)
    {
        tv_j_error.setText(errorMessage);
        tv_j_error.setVisibility(View.VISIBLE);
    }

    private void filterStudents()
    {
        //Prevent unauthorized access to student information
        if (!SessionData.isAdmin())
        {
            denyAccess();
            return;
        }

        tv_j_error.setVisibility(View.INVISIBLE);

        //Retrieve the search criteria
        String firstName = et_j_firstName.getText().toString().trim();
        String lastName = et_j_lastName.getText().toString().trim();
        String username = et_j_username.getText().toString().trim();

        String minGpaInput = et_j_minGpa.getText().toString().trim();
        String maxGpaInput = et_j_maxGpa.getText().toString().trim();

        Major selectedMajor = (Major) sp_j_major.getSelectedItem();

        //Default to searching across all majors
        int majorId = -1;

        if (selectedMajor != null)
        {
            majorId = selectedMajor.getId();
        }

        //Default GPA range
        double minGpa = 0.0;
        double maxGpa = 4.0;

        //Check GPA input
        try
        {
            if (!minGpaInput.isEmpty())
            {
                minGpa = Double.parseDouble(minGpaInput);
            }

            if (!maxGpaInput.isEmpty())
            {
                maxGpa = Double.parseDouble(maxGpaInput);
            }
        }
        catch (NumberFormatException e)
        {
            displayError("Error: Invalid GPA input");
            return;
        }

        //Check that the GPA range is valid
        if (Double.isNaN(minGpa) ||
                Double.isNaN(maxGpa) ||
                minGpa < 0.0 ||
                minGpa > 4.0 ||
                maxGpa < 0.0 ||
                maxGpa > 4.0 ||
                minGpa > maxGpa)
        {
            displayError("Error: Invalid GPA range");
            return;
        }

        try
        {
            //Retrieve students matching the search criteria
            ArrayList<Student> searchResults = dbHelper.findStudentsGivenCriteria(firstName, lastName, username, majorId, minGpa, maxGpa);

            //Replace the previous search results
            filteredStudents.clear();
            filteredStudents.addAll(searchResults);

            //Refresh the search results
            slAdapter.notifyDataSetChanged();

            //Notify the user if no students were found
            if (filteredStudents.isEmpty())
            {
                displayError("No matching students found");
            }
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to retrieve students");
        }
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        if (isFinishing())
        {
            return;
        }

        //Verify administrator permissions
        if (!SessionData.isAdmin())
        {
            denyAccess();
            return;
        }

        //Refresh the search results
        if (slAdapter != null)
        {
            filterStudents();
        }
    }
}
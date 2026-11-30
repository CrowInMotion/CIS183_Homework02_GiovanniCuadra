//==========================================================
//Author: Giovanni Cuadra
//Date  : 11-29-2026
//Desc  : HW02 - Add New Major
//==========================================================

package com.example.cis183_homework02_giovannicuadra;

import android.app.AlertDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;

public class AddMajor extends AppCompatActivity
{
    TextView tv_j_error;

    EditText et_j_id;
    EditText et_j_name;
    EditText et_j_prefix;

    Button btn_j_back;
    Button btn_j_addMajor;

    ListView lv_j_listOfMajors;

    ArrayList<Major> listOfMajors;
    MajorListAdapter mlAdapter;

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
        setContentView(R.layout.activity_add_major);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize GUI elements
        tv_j_error = findViewById(R.id.tv_v_addMajor_error);

        et_j_id = findViewById(R.id.etn_v_addMajor_id);
        et_j_name = findViewById(R.id.et_v_addMajor_name);
        et_j_prefix = findViewById(R.id.et_v_addMajor_prefix);

        btn_j_back = findViewById(R.id.btn_v_addMajor_back);
        btn_j_addMajor = findViewById(R.id.btn_v_addMajor_addMajor);

        lv_j_listOfMajors = findViewById(R.id.lv_v_addMajor_listOfMajors);

        tv_j_error.setVisibility(View.INVISIBLE);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Retrieve all existing majors from the database
        listOfMajors = dbHelper.getAllMajors();

        //Set up the major ListView
        mlAdapter = new MajorListAdapter(this, listOfMajors);
        lv_j_listOfMajors.setAdapter(mlAdapter);

        setAllClickListeners();
    }

    private void denyAccess()
    {
        //Return to login if no active session exists
        if (!SessionData.isLoggedIn())
        {
            Intent intent_login = new Intent(AddMajor.this, Login.class);

            intent_login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent_login);
        }
        else
        {
            Toast.makeText(AddMajor.this,
                    "Administrator access required",
                    Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void setAllClickListeners()
    {
        btn_j_addMajor.setOnClickListener(new View.OnClickListener()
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

                //Only add the major if all input is valid
                if (checkUserInput())
                {
                    try
                    {
                        addMajor();
                        clearAllFields();
                        refreshMajorList();

                        Toast.makeText(AddMajor.this, "Major successfully added", Toast.LENGTH_SHORT).show();
                    }
                    catch (SQLiteException e)
                    {
                        displayError("Error: Unable to save major");
                    }
                }
            }
        });

        btn_j_back.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                finish();
            }
        });

        lv_j_listOfMajors.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener()
        {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id)
            {
                //Check administrator permissions
                if (!SessionData.isAdmin())
                {
                    denyAccess();
                    return true;
                }

                Major m = listOfMajors.get(position);

                tv_j_error.setVisibility(View.INVISIBLE);

                try
                {
                    //Check if any students are assigned to this major
                    if (dbHelper.isMajorInUse(m.getId()))
                    {
                        new AlertDialog.Builder(AddMajor.this)
                                .setTitle("Unable to Delete Major")
                                .setMessage("This major cannot be deleted because " +
                                        "students are currently assigned to it.")
                                .setPositiveButton("OK", null)
                                .show();

                        return true;
                    }

                    //Confirm major deletion
                    new AlertDialog.Builder(AddMajor.this)
                            .setTitle("Delete Major")
                            .setMessage("Are you sure you want to delete " +
                                    m.getName() + "?")
                            .setPositiveButton("Delete", (dialog, which) ->
                            {
                                //Verify administrator permissions before deletion
                                if (!SessionData.isAdmin())
                                {
                                    denyAccess();
                                    return;
                                }

                                try
                                {
                                    //Delete the major from the database
                                    dbHelper.deleteMajor(m.getId());

                                    //Refresh the major ListView
                                    refreshMajorList();

                                    Toast.makeText(AddMajor.this, "Major successfully deleted", Toast.LENGTH_SHORT).show();
                                }
                                catch (SQLiteException e)
                                {
                                    displayError("Error: Unable to delete major");
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
                catch (SQLiteException e)
                {
                    displayError("Error: Unable to check major");
                }

                return true;
            }
        });
    }

    private boolean checkUserInput()
    {
        tv_j_error.setVisibility(View.INVISIBLE);

        //Retrieve user input
        String id = et_j_id.getText().toString().trim();
        String name = et_j_name.getText().toString().trim();
        String prefix = et_j_prefix.getText().toString().trim();

        //Check for missing required fields
        if (id.isEmpty() ||
                name.isEmpty() ||
                prefix.isEmpty())
        {
            displayError("Error: All fields are required");
            return false;
        }

        //Check for valid numerical input
        int majorId;

        try
        {
            majorId = Integer.parseInt(id);
        }
        catch (NumberFormatException e)
        {
            displayError("Error: Invalid major ID");
            return false;
        }

        //Check that the ID is greater than zero
        if (majorId <= 0)
        {
            displayError("Error: Major ID must be greater than zero");
            return false;
        }

        //Check for digits in the major name
        for (char c : name.toCharArray())
        {
            if (Character.isDigit(c))
            {
                displayError("Error: Major name cannot contain numbers");
                return false;
            }
        }

        //Check that the major name contains at least one letter
        boolean containsLetter = false;

        for (char c : name.toCharArray())
        {
            if (Character.isLetter(c))
            {
                containsLetter = true;
                break;
            }
        }

        if (!containsLetter)
        {
            displayError("Error: Invalid major name");
            return false;
        }

        //Check that the prefix contains only letters
        for (char c : prefix.toCharArray())
        {
            if (!Character.isLetter(c))
            {
                displayError("Error: Major prefix must contain only letters");
                return false;
            }
        }

        //Check for duplicate major ID
        if (dbHelper.majorIdExists(majorId))
        {
            displayError("Error: Major ID already exists");
            return false;
        }

        //Check for duplicate major name
        if (dbHelper.majorNameExists(name))
        {
            displayError("Error: Major name already exists");
            return false;
        }

        //Check for duplicate major prefix
        if (dbHelper.majorPrefixExists(prefix.toUpperCase(Locale.ROOT)))
        {
            displayError("Error: Major prefix already exists");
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

    private void addMajor()
    {
        //Create a new major using the entered information
        Major m = new Major();

        m.setId(Integer.parseInt(
                et_j_id.getText().toString().trim()));

        m.setName(et_j_name.getText().toString().trim());

        m.setPrefix(et_j_prefix.getText().toString().trim().toUpperCase(Locale.ROOT));

        //Add the major to the database
        dbHelper.addMajorToDB(m);
    }

    private void clearAllFields()
    {
        //Clear all fields after successfully adding a major
        et_j_name.setText("");
        et_j_prefix.setText("");
        et_j_id.setText("");

        tv_j_error.setVisibility(View.INVISIBLE);

        et_j_name.requestFocus();
    }

    private void refreshMajorList()
    {
        //Retrieve the latest majors from the database
        ArrayList<Major> updatedMajors = dbHelper.getAllMajors();

        //Replace the existing majors
        listOfMajors.clear();
        listOfMajors.addAll(updatedMajors);

        //Refresh the ListView
        mlAdapter.notifyDataSetChanged();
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
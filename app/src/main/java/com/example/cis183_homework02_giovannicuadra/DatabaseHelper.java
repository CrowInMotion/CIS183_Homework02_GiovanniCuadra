package com.example.cis183_homework02_giovannicuadra;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper
{
    private static final String database_name = "Database.db";
    private static final String students_table_name = "Students";
    private static final String majors_table_name = "Majors";

    public DatabaseHelper (Context c)
    {
        //Used to create the database
        super(c, database_name, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db)
    {
        //Create the majors table
        db.execSQL("CREATE TABLE " + majors_table_name + " (id integer primary key not null, " + "name varchar(50) not null unique collate nocase, " + "prefix varchar(50) not null unique collate nocase);");

        //Create the students table
        db.execSQL("CREATE TABLE " + students_table_name + " (username varchar(50) primary key not null collate nocase, " + "fname varchar(50) not null, " + "lname varchar(50) not null, " + "email varchar(50) not null, " + "age integer not null, " + "gpa real not null, " + "majorId integer not null, " + "foreign key (majorId) references " + majors_table_name + " (id));");

        initAllTables(db);
    }

    //Called when a new database version is created
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    {
        //Delete the tables in the db if they exist
        db.execSQL("DROP TABLE IF EXISTS " + students_table_name + ";");
        db.execSQL("DROP TABLE IF EXISTS " + majors_table_name + ";");

        //recreate the tables
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db)
    {
        super.onConfigure(db);

        db.setForeignKeyConstraintsEnabled(true);
    }

    private void initAllTables(SQLiteDatabase db)
    {
        initMajors(db);
        initStudents(db);
    }

    //Adds dummy data to the student table
    private void initStudents(SQLiteDatabase db)
    {
        //Insert dummy students
        String columns = " (username, fname, lname, email, age, gpa, majorId) VALUES ";

        db.execSQL("INSERT INTO " + students_table_name + columns + "('pphil', 'Philip', 'Philipson', 'pphil@school.edu', 21, 3.5, 1);");

        db.execSQL("INSERT INTO " + students_table_name + columns + "('fredf', 'Frederick', 'Frederickson', 'fredf@otherschool.edu', 23, 2.8, 2);");

        db.execSQL("INSERT INTO " + students_table_name + columns + "('robrob', 'Robert', 'Robertson', 'robrob@othermail.com', 19, 3.2, 3);");

        db.execSQL("INSERT INTO " + students_table_name + columns + "('petey', 'Peter', 'Peterson', 'petey@fastmail.com', 25, 3.9, 1);");

        db.execSQL("INSERT INTO " + students_table_name + columns + "('wwson', 'Wiliam', 'Williamson', 'w.w.son@webmail.net', 22, 2.5, 2);");

        db.execSQL("INSERT INTO " + students_table_name + columns + "('erman', 'Eric', 'Ericson', 'erman@coldmail.com', 20, 3.7, 3);");
    }

    //Adds dummy data to the majors table
    private void initMajors(SQLiteDatabase db)
    {
        //Insert dummy majors
        db.execSQL("INSERT INTO " + majors_table_name + " (id, name, prefix) VALUES " + "(1, 'Computer Science', 'CIS');");

        db.execSQL("INSERT INTO " + majors_table_name + " (id, name, prefix) VALUES " + "(2, 'English', 'ENG');");

        db.execSQL("INSERT INTO " + majors_table_name + " (id, name, prefix) VALUES " + "(3, 'Mathematics', 'MATH');");
    }

    public Student getStudentGivenUsername(String username)
    {
        Student s = null;

        String selectStatement = "SELECT Students.username, Students.fname, " + "Students.lname, Students.email, Students.age, " + "Students.gpa, Majors.id, Majors.name, Majors.prefix " + "FROM " + students_table_name + " INNER JOIN " + majors_table_name + " ON Students.majorId = Majors.id " + "WHERE Students.username = ?;";

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(selectStatement, new String[]{username});

        if (cursor.moveToFirst())
        {
            s = new Student();

            s.setUsername(cursor.getString(0));
            s.setFirstName(cursor.getString(1));
            s.setLastName(cursor.getString(2));
            s.setEmail(cursor.getString(3));
            s.setAge(cursor.getInt(4));
            s.setGpa(cursor.getDouble(5));

            //Create the major associated with the student
            Major m = new Major();

            m.setId(cursor.getInt(6));
            m.setName(cursor.getString(7));
            m.setPrefix(cursor.getString(8));

            s.setMajor(m);
        }

        cursor.close();
        db.close();

        return s;
    }

    public boolean usernameExists(String username)
    {
        SQLiteDatabase db = this.getReadableDatabase();

        String checkUsername = "SELECT count(username) FROM " + students_table_name + " WHERE username = ?;";

        Cursor cursor = db.rawQuery(checkUsername, new String[]{username});

        cursor.moveToFirst();

        int count = cursor.getInt(0);

        cursor.close();
        db.close();

        return count != 0;
    }

    //Called by AddStudent to add a new student
    public void addStudentToDB(Student s)
    {
        SQLiteDatabase db = this.getWritableDatabase();

        String insertStudent = "INSERT INTO " + students_table_name + " (username, fname, lname, email, age, gpa, majorId)" + " VALUES (?, ?, ?, ?, ?, ?, ?);";

        db.execSQL(insertStudent, new Object[]{
                s.getUsername(),
                s.getFirstName(),
                s.getLastName(),
                s.getEmail(),
                s.getAge(),
                s.getGpa(),
                s.getMajor().getId()
        });

        db.close();
    }

    //Called by SearchMenu to filter search results
    public ArrayList<Student> findStudentsGivenCriteria(String f, String l, String u, int majorId, double minGpa, double maxGpa)
    {
        ArrayList<Student> listStudents = new ArrayList<>();
        ArrayList<String> arguments = new ArrayList<>();

        String selectStatement = "SELECT Students.username, Students.fname, " + "Students.lname, Students.email, Students.age, " + "Students.gpa, Majors.id, Majors.name, Majors.prefix " + "FROM " + students_table_name + " INNER JOIN " + majors_table_name + " ON Students.majorId = Majors.id WHERE 1 = 1";

        //Check first name criteria
        if (!f.isEmpty())
        {
            selectStatement += " AND instr(lower(Students.fname), lower(?)) > 0";
            arguments.add(f);
        }

        //Check last name criteria
        if (!l.isEmpty())
        {
            selectStatement += " AND instr(lower(Students.lname), lower(?)) > 0";
            arguments.add(l);
        }

        //Check username criteria
        if (!u.isEmpty())
        {
            selectStatement += " AND instr(lower(Students.username), lower(?)) > 0";
            arguments.add(u);
        }

        //Check major criteria
        if (majorId != -1)
        {
            selectStatement += " AND Students.majorId = ?";
            arguments.add(String.valueOf(majorId));
        }

        //Check GPA criteria
        selectStatement += " AND Students.gpa >= ?";
        arguments.add(String.valueOf(minGpa));

        selectStatement += " AND Students.gpa <= ?";
        arguments.add(String.valueOf(maxGpa));

        selectStatement += ";";

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(selectStatement,
                arguments.toArray(new String[0]));

        if (cursor.moveToFirst())
        {
            do
            {
                Student s = new Student();

                s.setUsername(cursor.getString(0));
                s.setFirstName(cursor.getString(1));
                s.setLastName(cursor.getString(2));
                s.setEmail(cursor.getString(3));
                s.setAge(cursor.getInt(4));
                s.setGpa(cursor.getDouble(5));

                Major m = new Major();

                m.setId(cursor.getInt(6));
                m.setName(cursor.getString(7));
                m.setPrefix(cursor.getString(8));

                s.setMajor(m);

                listStudents.add(s);
            }
            while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return listStudents;
    }

    public void updateStudent(Student s)
    {
        SQLiteDatabase db = this.getWritableDatabase();

        String updateCommand = "UPDATE " + students_table_name +
                " SET fname = ?, lname = ?, email = ?, " +
                "age = ?, gpa = ?, majorId = ? " +
                "WHERE username = ?;";

        db.execSQL(updateCommand, new Object[]{
                s.getFirstName(),
                s.getLastName(),
                s.getEmail(),
                s.getAge(),
                s.getGpa(),
                s.getMajor().getId(),
                s.getUsername()
        });

        db.close();
    }

    public ArrayList<Major> getAllMajors()
    {
        ArrayList<Major> listMajors = new ArrayList<>();

        String selectStatement = "SELECT * FROM " +
                majors_table_name + " ORDER BY id;";

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(selectStatement, null);

        if (cursor.moveToFirst())
        {
            do
            {
                Major m = new Major();

                m.setId(cursor.getInt(0));
                m.setName(cursor.getString(1));
                m.setPrefix(cursor.getString(2));

                listMajors.add(m);
            }
            while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return listMajors;
    }

    public ArrayList<Student> getAllStudents()
    {
        ArrayList<Student> listStudents = new ArrayList<>();

        String selectStatement = "SELECT Students.username, Students.fname, " + "Students.lname, Students.email, Students.age, " + "Students.gpa, Majors.id, Majors.name, Majors.prefix " + "FROM " + students_table_name + " INNER JOIN " + majors_table_name + " ON Students.majorId = Majors.id;";

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(selectStatement, null);

        if (cursor.moveToFirst())
        {
            do
            {
                Student s = new Student();

                s.setUsername(cursor.getString(0));
                s.setFirstName(cursor.getString(1));
                s.setLastName(cursor.getString(2));
                s.setEmail(cursor.getString(3));
                s.setAge(cursor.getInt(4));
                s.setGpa(cursor.getDouble(5));

                Major m = new Major();

                m.setId(cursor.getInt(6));
                m.setName(cursor.getString(7));
                m.setPrefix(cursor.getString(8));

                s.setMajor(m);

                listStudents.add(s);
            }
            while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return listStudents;
    }

    public void addMajorToDB(Major m)
    {
        SQLiteDatabase db = this.getWritableDatabase();

        String insertMajor = "INSERT INTO " + majors_table_name + " (id, name, prefix) VALUES (?, ?, ?);";

        db.execSQL(insertMajor, new Object[]{
                m.getId(),
                m.getName(),
                m.getPrefix()
        });

        db.close();
    }

    public boolean majorIdExists(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();

        String checkId = "SELECT count(id) FROM " + majors_table_name + " WHERE id = ?;";

        Cursor cursor = db.rawQuery(checkId, new String[]{String.valueOf(id)});

        cursor.moveToFirst();

        int count = cursor.getInt(0);

        cursor.close();
        db.close();

        return count != 0;
    }

    public boolean majorNameExists(String name)
    {
        SQLiteDatabase db = this.getReadableDatabase();

        String checkName = "SELECT count(name) FROM " + majors_table_name + " WHERE name = ?;";

        Cursor cursor = db.rawQuery(checkName, new String[]{name});

        cursor.moveToFirst();

        int count = cursor.getInt(0);

        cursor.close();
        db.close();

        return count != 0;
    }

    public boolean majorPrefixExists(String prefix)
    {
        SQLiteDatabase db = this.getReadableDatabase();

        String checkPrefix = "SELECT count(prefix) FROM " + majors_table_name + " WHERE prefix = ?;";

        Cursor cursor = db.rawQuery(checkPrefix, new String[]{prefix});

        cursor.moveToFirst();

        int count = cursor.getInt(0);

        cursor.close();
        db.close();

        return count != 0;
    }

    public void deleteStudent(String username)
    {
        SQLiteDatabase db = this.getWritableDatabase();

        String deleteCommand = "DELETE FROM " + students_table_name + " WHERE username = ?;";

        db.execSQL(deleteCommand, new Object[]{username});

        db.close();
    }

    //Called by Add Manager when long clicking, used to delete an existing major in the list
    public void deleteMajor(int majorId)
    {
        SQLiteDatabase db = this.getWritableDatabase();

        String deleteCommand = "DELETE FROM " + majors_table_name + " WHERE id = ?;";

        try
        {
            db.execSQL(deleteCommand, new Object[]{majorId});
        }
        finally
        {
            db.close();
        }
    }

    public boolean isMajorInUse(int majorId)
    {
        SQLiteDatabase db = this.getReadableDatabase();

        String checkMajor = "SELECT count(username) FROM " + students_table_name + " WHERE majorId = ?;";

        Cursor cursor = db.rawQuery(checkMajor, new String[]{String.valueOf(majorId)});

        cursor.moveToFirst();

        int count = cursor.getInt(0);

        cursor.close();
        db.close();

        return count != 0;
    }
}

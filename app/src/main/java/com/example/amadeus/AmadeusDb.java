package com.example.amadeus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** SQLite storage: one "users" table and one "tasks" table (each task belongs to a user). */
final class AmadeusDb extends SQLiteOpenHelper {

    private static final String DB_NAME = "amadeus.db";
    private static final int DB_VERSION = 1;

    private static final String T_USERS = "users";
    private static final String T_TASKS = "tasks";

    private static AmadeusDb instance;

    static synchronized AmadeusDb get(Context context) {
        if (instance == null) instance = new AmadeusDb(context.getApplicationContext());
        return instance;
    }

    private AmadeusDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "first_name TEXT NOT NULL, "
                + "last_name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "password TEXT NOT NULL, "
                + "gender TEXT, "
                + "languages TEXT)");
        db.execSQL("CREATE TABLE " + T_TASKS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL REFERENCES " + T_USERS + "(id) ON DELETE CASCADE, "
                + "title TEXT NOT NULL, "
                + "done INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE INDEX idx_tasks_user ON " + T_TASKS + "(user_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + T_USERS);
        onCreate(db);
    }

    // ---------------------------------------------------------------- users

    static final class User {
        final long id;
        final String firstName;
        final String lastName;

        User(long id, String firstName, String lastName) {
            this.id = id;
            this.firstName = firstName;
            this.lastName = lastName;
        }
    }

    /** Returns the new user id, or -1 if the email is already registered. */
    long registerUser(String firstName, String lastName, String email, String password,
                      String gender, String languages) {
        ContentValues values = new ContentValues();
        values.put("first_name", firstName);
        values.put("last_name", lastName);
        values.put("email", email);
        values.put("password", password);
        values.put("gender", gender);
        values.put("languages", languages);
        return getWritableDatabase().insert(T_USERS, null, values);
    }

    boolean emailExists(String email) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM " + T_USERS + " WHERE email = ?", new String[]{email})) {
            return c.moveToFirst();
        }
    }

    /** Returns the user with this id, or null if it doesn't exist. */
    User getUser(long id) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, first_name, last_name FROM " + T_USERS + " WHERE id = ?",
                new String[]{String.valueOf(id)})) {
            if (!c.moveToFirst()) return null;
            return new User(c.getLong(0), c.getString(1), c.getString(2));
        }
    }

    /** Returns the matching user, or null if the email/password pair is wrong. */
    User login(String email, String password) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, first_name, last_name FROM " + T_USERS
                        + " WHERE email = ? AND password = ?",
                new String[]{email, password})) {
            if (!c.moveToFirst()) return null;
            return new User(c.getLong(0), c.getString(1), c.getString(2));
        }
    }

    // ---------------------------------------------------------------- tasks

    static final class Task {
        final long id;
        final String title;
        boolean done;

        Task(long id, String title, boolean done) {
            this.id = id;
            this.title = title;
            this.done = done;
        }
    }

    List<Task> getTasks(long userId) {
        List<Task> tasks = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, title, done FROM " + T_TASKS + " WHERE user_id = ? ORDER BY id",
                new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                tasks.add(new Task(c.getLong(0), c.getString(1), c.getInt(2) != 0));
            }
        }
        return tasks;
    }

    Task addTask(long userId, String title) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("title", title);
        values.put("done", 0);
        long id = getWritableDatabase().insert(T_TASKS, null, values);
        return id == -1 ? null : new Task(id, title, false);
    }

    void setTaskDone(long taskId, boolean done) {
        ContentValues values = new ContentValues();
        values.put("done", done ? 1 : 0);
        getWritableDatabase().update(T_TASKS, values, "id = ?",
                new String[]{String.valueOf(taskId)});
    }

    void deleteTask(long taskId) {
        getWritableDatabase().delete(T_TASKS, "id = ?", new String[]{String.valueOf(taskId)});
    }
}

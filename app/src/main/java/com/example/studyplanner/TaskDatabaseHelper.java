
package com.example.studyplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class TaskDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tasks.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TASKS = "tasks";

    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_SUBJECT = "subject";
    private static final String COL_DUE_DATE = "due_date";
    private static final String COL_COMPLETED = "completed";

    public TaskDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_TASKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_SUBJECT + " TEXT NOT NULL, " +
                COL_DUE_DATE + " TEXT NOT NULL, " +
                COL_COMPLETED + " INTEGER DEFAULT 0)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // Insert Task
    public boolean insertTask(Task task) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_TITLE, task.getTitle());
        values.put(COL_SUBJECT, task.getSubject());
        values.put(COL_DUE_DATE, task.getDueDate());
        values.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);

        long result = db.insert(TABLE_TASKS, null, values);

        return result != -1;
    }

    // Retrieve All Tasks
    public ArrayList<Task> getAllTasks() {

        ArrayList<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TASKS + " ORDER BY " + COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {

            do {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(COL_ID)
                );

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_TITLE)
                );

                String subject = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_SUBJECT)
                );

                String dueDate = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_DUE_DATE)
                );

                boolean completed = cursor.getInt(
                        cursor.getColumnIndexOrThrow(COL_COMPLETED)
                ) == 1;

                Task task = new Task(
                        id, title, subject, dueDate, completed
                );

                taskList.add(task);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return taskList;
    }

    // Update Task
    public boolean updateTask(Task task) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_TITLE, task.getTitle());
        values.put(COL_SUBJECT, task.getSubject());
        values.put(COL_DUE_DATE, task.getDueDate());
        values.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);

        int result = db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(task.getId())}
        );

        return result > 0;
    }

    // Delete Task
    public boolean deleteTask(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_TASKS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Update Task Status
    public boolean updateTaskStatus(int id, boolean completed) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_COMPLETED, completed ? 1 : 0);

        int result = db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}

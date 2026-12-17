
package com.example.studyplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class TaskDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tasks.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_TASKS = "tasks";

    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_SUBJECT = "subject";
    private static final String COL_DUE_DATE = "due_date";
    private static final String COL_COMPLETED = "completed";
    private static final String COL_REMOTE_ID = "remote_id";

    public TaskDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_TASKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_SUBJECT + " TEXT NOT NULL, " +
                COL_DUE_DATE + " TEXT NOT NULL, " +
                COL_COMPLETED + " INTEGER DEFAULT 0, " +
                COL_REMOTE_ID + " TEXT)";

        db.execSQL(query);

        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_tasks_remote " +
                "ON " + TABLE_TASKS + "(" + COL_REMOTE_ID + ") " +
                "WHERE " + COL_REMOTE_ID + " IS NOT NULL");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_TASKS +
                    " ADD COLUMN " + COL_REMOTE_ID + " TEXT");

            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_tasks_remote " +
                    "ON " + TABLE_TASKS + "(" + COL_REMOTE_ID + ") " +
                    "WHERE " + COL_REMOTE_ID + " IS NOT NULL");
        }
    }

    // Save a new local task
    public boolean insertTask(Task task) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_TITLE, task.getTitle());
        values.put(COL_SUBJECT, task.getSubject());
        values.put(COL_DUE_DATE, task.getDueDate());
        values.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);

        return db.insert(TABLE_TASKS, null, values) != -1;
    }

    // Retrieve all tasks
    public ArrayList<Task> getAllTasks() {

        ArrayList<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                taskList.add(readTask(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return taskList;
    }

    // Retrieve tasks that have not been uploaded
    public ArrayList<Task> getUnsyncedTasks() {

        ArrayList<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                COL_REMOTE_ID + " IS NULL OR " + COL_REMOTE_ID + " = ''",
                null,
                null,
                null,
                COL_ID + " ASC"
        );

        if (cursor.moveToFirst()) {
            do {
                taskList.add(readTask(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return taskList;
    }

    // Convert database record into Task object
    private Task readTask(Cursor cursor) {

        int id = cursor.getInt(
                cursor.getColumnIndexOrThrow(COL_ID));

        String title = cursor.getString(
                cursor.getColumnIndexOrThrow(COL_TITLE));

        String subject = cursor.getString(
                cursor.getColumnIndexOrThrow(COL_SUBJECT));

        String dueDate = cursor.getString(
                cursor.getColumnIndexOrThrow(COL_DUE_DATE));

        boolean completed = cursor.getInt(
                cursor.getColumnIndexOrThrow(COL_COMPLETED)) == 1;

        String remoteId = cursor.getString(
                cursor.getColumnIndexOrThrow(COL_REMOTE_ID));

        return new Task(
                id, title, subject, dueDate, completed, remoteId);
    }

    // Update an existing task
    public boolean updateTask(Task task) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_TITLE, task.getTitle());
        values.put(COL_SUBJECT, task.getSubject());
        values.put(COL_DUE_DATE, task.getDueDate());
        values.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);

        return db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(task.getId())}
        ) > 0;
    }

    // Delete a task
    public boolean deleteTask(int id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_TASKS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    // Update task status
    public boolean updateTaskStatus(int id, boolean completed) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_COMPLETED, completed ? 1 : 0);

        return db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    // Save remote ID after successful upload
    public boolean markTaskSynced(int localId, String remoteId) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_REMOTE_ID, remoteId);

        return db.update(
                TABLE_TASKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(localId)}
        ) > 0;
    }

    // Insert a task received from the cloud
    public boolean insertRemoteTask(Task task) {

        if (task.getRemoteId() == null ||
                task.getRemoteId().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_TITLE, task.getTitle());
        values.put(COL_SUBJECT, task.getSubject());
        values.put(COL_DUE_DATE, task.getDueDate());
        values.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(COL_REMOTE_ID, task.getRemoteId());

        return db.insertWithOnConflict(
                TABLE_TASKS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        ) != -1;
    }
}


package com.example.studyplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class ScheduleDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "schedule.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "study_sessions";

    public ScheduleDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "subject TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "time TEXT NOT NULL)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME +
                    " (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "subject TEXT NOT NULL, " +
                    "date TEXT NOT NULL, " +
                    "time TEXT NOT NULL)");
        }
    }

    public boolean insertSession(StudySession session) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", session.getTitle());
        values.put("subject", session.getSubject());
        values.put("date", session.getDate());
        values.put("time", session.getTime());

        return db.insert(TABLE_NAME, null, values) != -1;
    }

    public ArrayList<StudySession> getAllSessions() {

        ArrayList<StudySession> sessions = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " ORDER BY date ASC, time ASC",
                null
        );

        if (cursor.moveToFirst()) {

            do {

                sessions.add(new StudySession(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("subject")),
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("time"))
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();

        return sessions;
    }

    public boolean updateSession(StudySession session) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", session.getTitle());
        values.put("subject", session.getSubject());
        values.put("date", session.getDate());
        values.put("time", session.getTime());

        return db.update(
                TABLE_NAME,
                values,
                "id=?",
                new String[]{String.valueOf(session.getId())}
        ) > 0;
    }

    public boolean deleteSession(int id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_NAME,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }
}

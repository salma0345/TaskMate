package com.example.taskmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class TaskDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "taskmate.db";

    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TASKS = "tasks";

    public TaskDatabase(Context context) {

        super(
                context.getApplicationContext(),
                DATABASE_NAME,
                null,
                DATABASE_VERSION
        );
    }

    // Création de la table

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_TASKS + " ("

                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "

                + "title TEXT NOT NULL, "

                + "description TEXT, "

                + "subject TEXT, "

                + "deadline_date TEXT, "

                + "deadline_time TEXT, "

                + "priority TEXT, "

                + "completed INTEGER NOT NULL DEFAULT 0"

                + ")";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Les futures migrations seront ajoutées ici
        // sans supprimer les données existantes.

        throw new IllegalStateException(
                "Migration non définie."
        );
    }

    // Conversion d'une tâche en données SQLite

    private ContentValues getTaskValues(Task task) {

        ContentValues values = new ContentValues();

        values.put("title", task.getTitle());

        values.put("description", task.getDescription());

        values.put("subject", task.getSubject());

        values.put("deadline_date", task.getDate());

        values.put("deadline_time", task.getTime());

        values.put("priority", task.getPriority());

        values.put(
                "completed",
                task.isCompleted() ? 1 : 0
        );

        return values;
    }

    // CREATE : Ajouter une tâche

    public long addTask(Task task) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = getTaskValues(task);

        long id = db.insertOrThrow(
                TABLE_TASKS,
                null,
                values
        );

        task.setId(id);

        return id;
    }

    // READ : Récupérer toutes les tâches

    public ArrayList<Task> getAllTasks() {

        ArrayList<Task> taskList = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {

                long id = cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")
                );

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                );

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                );

                String subject = cursor.getString(
                        cursor.getColumnIndexOrThrow("subject")
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("deadline_date")
                );

                String time = cursor.getString(
                        cursor.getColumnIndexOrThrow("deadline_time")
                );

                String priority = cursor.getString(
                        cursor.getColumnIndexOrThrow("priority")
                );

                boolean completed = cursor.getInt(
                        cursor.getColumnIndexOrThrow("completed")
                ) == 1;

                Task task = new Task(
                        title,
                        description,
                        subject,
                        date,
                        time,
                        priority
                );

                task.setId(id);

                task.setCompleted(completed);

                taskList.add(task);
            }
        }

        return taskList;
    }

    // UPDATE : Modifier une tâche

    public boolean updateTask(Task task) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = getTaskValues(task);

        int rowsUpdated = db.update(
                TABLE_TASKS,
                values,
                "id = ?",
                new String[]{
                        String.valueOf(task.getId())
                }
        );

        return rowsUpdated > 0;
    }

    // DELETE : Supprimer une tâche

    public boolean deleteTask(long id) {

        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_TASKS,
                "id = ?",
                new String[]{
                        String.valueOf(id)
                }
        );

        return rowsDeleted > 0;
    }
}
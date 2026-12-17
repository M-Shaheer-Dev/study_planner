
package com.example.studyplanner;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CloudApiService {

    // Replace this URL with your actual MockAPI endpoint
    public static final String BASE_URL =
            "https://6b2386de3f297a0c91523d2b.mockapi.io/tasks";

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface SyncCallback {
        void onSuccess(int uploaded, int downloaded);
        void onError(String message);
    }

    public static void syncTasks(
            Context context,
            SyncCallback callback) {

        Context appContext = context.getApplicationContext();

        if (BASE_URL.contains("YOUR_PROJECT_ID")) {
            callback.onError("Please configure your MockAPI URL first.");
            return;
        }

        executor.execute(() -> {

            TaskDatabaseHelper database =
                    new TaskDatabaseHelper(appContext);

            try {

                int uploaded = 0;
                int downloaded = 0;

                // STEP 1: Upload unsynced local tasks
                ArrayList<Task> localTasks =
                        database.getUnsyncedTasks();

                for (Task task : localTasks) {

                    JSONObject json = new JSONObject();

                    json.put("title", task.getTitle());
                    json.put("subject", task.getSubject());
                    json.put("dueDate", task.getDueDate());
                    json.put("completed", task.isCompleted());

                    JSONObject response = request(
                            "POST",
                            BASE_URL,
                            json
                    );

                    String remoteId = response.optString("id", "");

                    if (remoteId.isEmpty()) {
                        throw new Exception(
                                "Cloud did not return a task ID.");
                    }

                    if (!database.markTaskSynced(
                            task.getId(), remoteId)) {

                        throw new Exception(
                                "Unable to save the cloud task ID locally.");
                    }

                    uploaded++;
                }

                // STEP 2: Download cloud tasks
                JSONArray cloudTasks = requestArray(
                        "GET",
                        BASE_URL
                );

                // STEP 3: Save new cloud tasks into SQLite
                for (int i = 0; i < cloudTasks.length(); i++) {

                    JSONObject json = cloudTasks.getJSONObject(i);

                    String remoteId = json.optString("id", "");

                    if (remoteId.isEmpty()) {
                        continue;
                    }

                    Task task = new Task(
                            0,
                            json.optString("title", ""),
                            json.optString("subject", ""),
                            json.optString("dueDate", ""),
                            json.optBoolean("completed", false),
                            remoteId
                    );

                    if (database.insertRemoteTask(task)) {
                        downloaded++;
                    }
                }

                int finalUploaded = uploaded;
                int finalDownloaded = downloaded;

                mainHandler.post(() -> callback.onSuccess(
                        finalUploaded,
                        finalDownloaded
                ));

            } catch (Exception e) {

                String error = e.getMessage();

                mainHandler.post(() ->
                        callback.onError(
                                error == null
                                        ? "Synchronization failed."
                                        : error
                        )
                );

            } finally {
                database.close();
            }
        });
    }

    // Send POST or other HTTP request
    private static JSONObject request(
            String method,
            String urlString,
            JSONObject body) throws Exception {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(urlString);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(method);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );
            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            if (body != null) {

                connection.setDoOutput(true);

                try (OutputStream output =
                             connection.getOutputStream()) {

                    output.write(
                            body.toString().getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );
                }
            }

            int responseCode = connection.getResponseCode();

            String response = readResponse(
                    connection,
                    responseCode
            );

            if (responseCode < 200 || responseCode >= 300) {
                throw new Exception(
                        "HTTP " + responseCode + ": " + response
                );
            }

            return new JSONObject(response);

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // Retrieve cloud task list
    private static JSONArray requestArray(
            String method,
            String urlString) throws Exception {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(urlString);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(method);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            int responseCode = connection.getResponseCode();

            String response = readResponse(
                    connection,
                    responseCode
            );

            if (responseCode < 200 || responseCode >= 300) {
                throw new Exception(
                        "HTTP " + responseCode + ": " + response
                );
            }

            return new JSONArray(response);

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // Read server response
    private static String readResponse(
            HttpURLConnection connection,
            int responseCode) throws Exception {

        InputStream stream;

        if (responseCode >= 200 && responseCode < 400) {
            stream = connection.getInputStream();
        } else {
            stream = connection.getErrorStream();
        }

        if (stream == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        stream,
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }

        return result.toString();
    }
}

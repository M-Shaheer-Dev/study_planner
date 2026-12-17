
package com.example.studyplanner;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class CloudSyncActivity extends AppCompatActivity {

    private TextView tvSyncStatus;
    private Button btnSync;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cloud_sync);

        Toolbar toolbar = findViewById(R.id.toolbarCloudSync);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        tvSyncStatus = findViewById(R.id.tvSyncStatus);
        btnSync = findViewById(R.id.btnSync);

        btnSync.setOnClickListener(v -> startSynchronization());
    }

    private void startSynchronization() {

        btnSync.setEnabled(false);

        tvSyncStatus.setText(
                "Synchronizing your tasks with the cloud..."
        );

        CloudApiService.syncTasks(
                this,
                new CloudApiService.SyncCallback() {

                    @Override
                    public void onSuccess(
                            int uploaded,
                            int downloaded) {

                        btnSync.setEnabled(true);

                        tvSyncStatus.setText(
                                "Synchronization completed!\n\n" +
                                        "Tasks uploaded: " + uploaded +
                                        "\nTasks downloaded: " + downloaded
                        );
                    }

                    @Override
                    public void onError(String message) {

                        btnSync.setEnabled(true);

                        tvSyncStatus.setText(
                                "Synchronization failed:\n" + message
                        );
                    }
                }
        );
    }
}

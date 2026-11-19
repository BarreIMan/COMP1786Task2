package com.example.eventmanager.Scheduler;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.eventmanager.Worker.EventSyncWorker;

import java.util.concurrent.TimeUnit;

public class SyncScheduler {
    private static final String PERIODIC_SYNC = "EventPeriodicSync";

    // Require an internet connection before running the worker.
    private static Constraints getConstraints() {
        return new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
    }
    public static void schedulePeriodicSync(Context context) {

        PeriodicWorkRequest syncRequest =
                new PeriodicWorkRequest.Builder(
                        EventSyncWorker.class,
                        10,
                        TimeUnit.SECONDS
                )
                        .setConstraints(getConstraints())
                        .build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_SYNC,
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
        );
    }
}

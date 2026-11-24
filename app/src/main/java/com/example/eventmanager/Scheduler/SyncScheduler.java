package com.example.eventmanager.Scheduler;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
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
    public static void runSyncNow(Context context) {

        OneTimeWorkRequest syncRequest =
                new OneTimeWorkRequest.Builder(EventSyncWorker.class)
                        .setConstraints(getConstraints())
                        .build();

        WorkManager.getInstance(context)
                .enqueue(syncRequest);
    }
    public static void schedulePeriodicSync(Context context) {

        PeriodicWorkRequest syncRequest =
                new PeriodicWorkRequest.Builder(
                        EventSyncWorker.class,
                        15,
                        TimeUnit.MINUTES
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

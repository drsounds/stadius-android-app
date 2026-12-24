package se.stadius.app.tv.tif

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Keeps the TV guide's channels and programmes in step with Spacify's schedules ([EpgSync]): every
 * hour while the TV is online, which is well inside the two days of programmes each sync writes
 * and keeps up with channels' automatic schedules (topped up on the server every 15 minutes).
 * Scheduled once the user has added the channels in the live channels app's setup
 * ([TvInputSetupActivity]); persisted, so it survives reboots and updates.
 */
class EpgSyncJobService : JobService() {
    companion object {
        private const val TAG = "SpacePlayEpg"
        private const val JOB_PERIODIC = 0x5ace_7001
        private const val JOB_NOW = 0x5ace_7002

        fun schedule(context: Context) {
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            val component = ComponentName(context, EpgSyncJobService::class.java)
            if (scheduler.getPendingJob(JOB_PERIODIC) == null) {
                scheduler.schedule(
                    JobInfo.Builder(JOB_PERIODIC, component)
                        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                        .setPeriodic(TimeUnit.HOURS.toMillis(1), TimeUnit.MINUTES.toMillis(15))
                        .setPersisted(true)
                        .build()
                )
            }
        }

        /** A sync as soon as the network allows (after a tune finds the guide out of date, say). */
        fun syncSoon(context: Context) {
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            scheduler.schedule(
                JobInfo.Builder(JOB_NOW, ComponentName(context, EpgSyncJobService::class.java))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .build()
            )
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val running = mutableMapOf<Int, Job>()

    override fun onStartJob(params: JobParameters): Boolean {
        running[params.jobId] = scope.launch {
            val ok = try {
                EpgSync.sync(this@EpgSyncJobService)
                true
            } catch (e: Exception) {
                Log.w(TAG, "Guide sync failed", e)
                false
            }
            running.remove(params.jobId)
            // A one-off sync that failed tries again with backoff; the hourly one just waits.
            jobFinished(params, !ok && params.jobId == JOB_NOW)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running.remove(params.jobId)?.cancel()
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}

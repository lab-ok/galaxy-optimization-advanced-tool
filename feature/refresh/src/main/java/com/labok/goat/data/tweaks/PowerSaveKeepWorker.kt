package com.labok.goat.data.tweaks

import android.content.Context
import android.provider.Settings
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.Duration

/**
 * 절전 모드 다듬기 유지. 삼성 설정에서 「CPU 속도를 70%로 제한」을 껐다 켜거나 업데이트하면 60Hz 묶음이 다시 걸린다(디시 정보글 설명).
 * 두 설정값이 바뀌면 WorkManager 콘텐츠 URI 트리거로 깨어나 [PowerSaveRefresh.restoreIfReset]을 한 번 부르고 다음 변경을 기다린다
 * ([AnimationKeepWorker]와 같은 방식, 상주 프로세스·주기 확인 없음).
 */
class PowerSaveKeepWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        runCatching { PowerSaveRefresh.restoreIfReset(applicationContext) }
        rearm(applicationContext)
        return Result.success()
    }

    companion object {
        private const val UNIQUE_NAME = "power_save_keep"

        private fun request() = OneTimeWorkRequestBuilder<PowerSaveKeepWorker>()
            .setConstraints(
                Constraints.Builder()
                    .addContentUriTrigger(Settings.Global.getUriFor(PowerSaveRefresh.PERF), false)
                    .addContentUriTrigger(Settings.Global.getUriFor(PowerSaveRefresh.BG), false)
                    .setTriggerContentUpdateDelay(Duration.ofSeconds(2))
                    .setTriggerContentMaxDelay(Duration.ofSeconds(10))
                    .build()
            )
            .build()

        /** 켜 둔 항목이 있으면 감지를 걸고(이미 있으면 그대로), 없으면 해제한다. */
        fun sync(context: Context) {
            val wm = WorkManager.getInstance(context)
            if (PowerSaveRefresh.keepNeeded(context)) {
                wm.enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.KEEP, request())
            } else {
                wm.cancelUniqueWork(UNIQUE_NAME)
            }
        }

        private fun rearm(context: Context) {
            if (!PowerSaveRefresh.keepNeeded(context)) return
            WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, request())
        }
    }
}

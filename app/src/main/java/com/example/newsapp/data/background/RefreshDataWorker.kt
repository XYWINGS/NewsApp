package com.example.newsapp.data.background

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.newsapp.domain.usecase.article.UpdateArticlesForAllSubscriptionsUseCase
import com.example.newsapp.domain.usecase.settings.GetSettingsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class RefreshDataWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val updateSubscribedArticlesUseCase: UpdateArticlesForAllSubscriptionsUseCase,
    private val notificationsHelper: NotificationsHelper,
    private val getSettingsUseCase: GetSettingsUseCase
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        Log.d("RefreshDataWorker", "doWork: WORKER CALLED")

        val updatedTopics = updateSubscribedArticlesUseCase()
        val settings = getSettingsUseCase().first()

        if (updatedTopics.isNotEmpty() && settings.notificationsEnabled) {
            notificationsHelper.showNewArticleNotification(updatedTopics)
        }

        Log.d("RefreshDataWorker", "doWork: WORKER FINISHED")
        return Result.success()
    }

}

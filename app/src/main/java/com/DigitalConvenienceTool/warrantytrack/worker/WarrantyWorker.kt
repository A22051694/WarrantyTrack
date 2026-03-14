package com.DigitalConvenienceTool.warrantytrack.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.DigitalConvenienceTool.warrantytrack.data.AppDatabase
import com.DigitalConvenienceTool.warrantytrack.data.ProductRepository
import kotlinx.coroutines.flow.first

class WarrantyWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = ProductRepository(db.productDao())
        val products = repo.getAll().first()

        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        for (p in products) {
            val days = ((p.expiryDate - now) / oneDay).toInt()
            if (days in 0..6) {
                // send notification for this product (0 = expires today)
                com.DigitalConvenienceTool.warrantytrack.util.NotificationUtils.sendProductNotification(
                    applicationContext,
                    p,
                    days
                )
            }
        }

        return Result.success()
    }
}

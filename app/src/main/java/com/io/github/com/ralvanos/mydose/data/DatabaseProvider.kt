package com.io.github.com.ralvanos.mydose.data

import android.content.Context

object DatabaseProvider {
    @Volatile
    private var instance: AppDatabase? = null

    fun get(context: Context): AppDatabase {
        val app = context.applicationContext
        return instance ?: synchronized(this) {
            instance ?: AppDatabase.build(app).also { instance = it }
        }
    }
}

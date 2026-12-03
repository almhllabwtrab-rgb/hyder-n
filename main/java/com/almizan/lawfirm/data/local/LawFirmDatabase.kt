package com.almizan.lawfirm.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.almizan.lawfirm.data.local.dao.LawFirmDao
import com.almizan.lawfirm.data.local.entity.*

@Database(
    entities = [
        LegalCaseEntity::class,
        SessionEntity::class,
        PaymentEntity::class,
        DocumentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LawFirmDatabase : RoomDatabase() {
    abstract fun dao(): LawFirmDao

    companion object {
        @Volatile
        private var INSTANCE: LawFirmDatabase? = null

        fun getInstance(context: Context): LawFirmDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LawFirmDatabase::class.java,
                    "almizan_lawfirm.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

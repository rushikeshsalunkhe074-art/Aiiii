package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        Employee::class,
        SecurityCamera::class,
        VisitorEvent::class,
        SecurityAlert::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SecurityDatabase : RoomDatabase() {
    abstract fun employeeDao(): EmployeeDao
    abstract fun securityCameraDao(): SecurityCameraDao
    abstract fun visitorEventDao(): VisitorEventDao
    abstract fun securityAlertDao(): SecurityAlertDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: SecurityDatabase? = null

        fun getDatabase(context: Context): SecurityDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SecurityDatabase::class.java,
                    "ai_safetycam_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

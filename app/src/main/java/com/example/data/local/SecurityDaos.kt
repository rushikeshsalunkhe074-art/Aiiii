package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY id DESC")
    fun getAllEmployees(): Flow<List<Employee>>

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getEmployeeById(id: Long): Employee?

    @Query("SELECT * FROM employees WHERE employeeId = :empId LIMIT 1")
    suspend fun getEmployeeByEmpId(empId: String): Employee?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(employees: List<Employee>)

    @Update
    suspend fun updateEmployee(employee: Employee)

    @Delete
    suspend fun deleteEmployee(employee: Employee)

    @Query("SELECT COUNT(*) FROM employees WHERE status = 'ACTIVE'")
    fun getActiveEmployeeCount(): Flow<Int>
}

@Dao
interface SecurityCameraDao {
    @Query("SELECT * FROM security_cameras ORDER BY id ASC")
    fun getAllCameras(): Flow<List<SecurityCamera>>

    @Query("SELECT * FROM security_cameras WHERE id = :id")
    suspend fun getCameraById(id: Long): SecurityCamera?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCamera(camera: SecurityCamera): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cameras: List<SecurityCamera>)

    @Update
    suspend fun updateCamera(camera: SecurityCamera)

    @Delete
    suspend fun deleteCamera(camera: SecurityCamera)

    @Query("UPDATE security_cameras SET isMonitoringEnabled = :enabled WHERE id = :id")
    suspend fun setMonitoringEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE security_cameras SET status = :status, latencyMs = :latency WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, latency: Int)
}

@Dao
interface VisitorEventDao {
    @Query("SELECT * FROM visitor_events ORDER BY timestamp DESC")
    fun getAllVisitorEvents(): Flow<List<VisitorEvent>>

    @Query("SELECT * FROM visitor_events WHERE id = :id")
    suspend fun getEventById(id: Long): VisitorEvent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: VisitorEvent): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<VisitorEvent>)

    @Update
    suspend fun updateEvent(event: VisitorEvent)

    @Delete
    suspend fun deleteEvent(event: VisitorEvent)

    @Query("DELETE FROM visitor_events WHERE timestamp < :cutoffTimestamp")
    suspend fun purgeOlderThan(cutoffTimestamp: Long): Int

    @Query("SELECT COUNT(*) FROM visitor_events WHERE verificationStatus != 'VERIFIED_EMPLOYEE'")
    fun getUnknownVisitorCount(): Flow<Int>
}

@Dao
interface SecurityAlertDao {
    @Query("SELECT * FROM security_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<SecurityAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: SecurityAlert): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(alerts: List<SecurityAlert>)

    @Update
    suspend fun updateAlert(alert: SecurityAlert)

    @Delete
    suspend fun deleteAlert(alert: SecurityAlert)

    @Query("UPDATE security_alerts SET reviewStatus = :status WHERE id = :id")
    suspend fun updateAlertStatus(id: Long, status: String)

    @Query("SELECT COUNT(*) FROM security_alerts WHERE reviewStatus = 'UNRESOLVED'")
    fun getActiveAlertCount(): Flow<Int>
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<AuditLog>)

    @Query("DELETE FROM audit_logs")
    suspend fun clearAll()
}

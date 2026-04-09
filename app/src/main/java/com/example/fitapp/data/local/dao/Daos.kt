package com.example.fitapp.data.local.dao

import androidx.room.*
import com.example.fitapp.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUserOnce(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE primaryMuscle = :muscle")
    fun getExercisesByMuscle(muscle: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE level = :level")
    fun getExercisesByLevel(level: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE nameEn LIKE '%' || :query || '%' OR nameVi LIKE '%' || :query || '%'")
    fun searchExercises(query: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE isBookmarked = 1")
    fun getBookmarkedExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getExerciseById(id: Int): ExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Query("UPDATE exercises SET isBookmarked = 1 WHERE id IN (:exerciseIds)")
    suspend fun setBookmarks(exerciseIds: List<Int>)

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExercisesCount(): Int

    @Query("UPDATE exercises SET isBookmarked = 0")
    suspend fun resetBookmarks()
}

@Dao
interface BodyMetricsDao {
    @Query("SELECT * FROM body_metrics ORDER BY date DESC")
    fun getAllMetrics(): Flow<List<BodyMetricsEntity>>

    @Query("SELECT * FROM body_metrics ORDER BY date DESC LIMIT :count")
    fun getRecentMetrics(count: Int): Flow<List<BodyMetricsEntity>>

    @Query("SELECT * FROM body_metrics WHERE date >= :startDate ORDER BY date ASC")
    fun getMetricsSince(startDate: Long): Flow<List<BodyMetricsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetrics(metrics: BodyMetricsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(metrics: List<BodyMetricsEntity>)

    @Query("SELECT * FROM body_metrics WHERE isSynced = 0 ORDER BY date ASC")
    suspend fun getUnsynced(): List<BodyMetricsEntity>

    @Query("UPDATE body_metrics SET isSynced = 1, firebaseKey = :firebaseKey WHERE id = :id")
    suspend fun markAsSynced(id: Int, firebaseKey: String?)

    @Query("DELETE FROM body_metrics WHERE id = :id")
    suspend fun deleteMetrics(id: Int)

    @Query("DELETE FROM body_metrics")
    suspend fun deleteAll()
}

@Dao
interface WorkoutPlanDao {
    @Query("SELECT * FROM workout_plans ORDER BY createdAt DESC")
    fun getAllPlans(): Flow<List<WorkoutPlanEntity>>

    @Query("SELECT * FROM workout_plans WHERE id = :id")
    suspend fun getPlanById(id: Int): WorkoutPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: WorkoutPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(plans: List<WorkoutPlanEntity>)

    @Update
    suspend fun updatePlan(plan: WorkoutPlanEntity)

    @Query("DELETE FROM workout_plans WHERE id = :id")
    suspend fun deletePlan(id: Int)

    @Query("DELETE FROM workout_plans")
    suspend fun deleteAll()
}

@Dao
interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE date >= :startDate ORDER BY date DESC")
    fun getSessionsSince(startDate: Long): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT COUNT(*) FROM workout_sessions")
    fun getTotalSessionCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<WorkoutSessionEntity>)

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAll()
}

@Dao
interface PersonalRecordDao {
    @Query("SELECT * FROM personal_records ORDER BY date DESC")
    fun getAllPRs(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId ORDER BY (weightKg * reps) DESC LIMIT 1")
    suspend fun getBestPR(exerciseId: Int): PersonalRecordEntity?

    @Query("SELECT COUNT(*) FROM personal_records")
    fun getTotalPrCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPR(pr: PersonalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(prs: List<PersonalRecordEntity>)

    @Query("DELETE FROM personal_records")
    suspend fun deleteAll()
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<ChatMessageEntity>)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAllMessages()
}

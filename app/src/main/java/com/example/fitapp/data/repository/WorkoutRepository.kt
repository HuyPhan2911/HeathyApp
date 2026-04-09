package com.example.fitapp.data.repository

import com.example.fitapp.data.local.dao.*
import com.example.fitapp.data.local.entity.*
import com.example.fitapp.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepository @Inject constructor(
    private val exerciseDao: ExerciseDao,
    private val workoutPlanDao: WorkoutPlanDao,
    private val workoutSessionDao: WorkoutSessionDao,
    private val personalRecordDao: PersonalRecordDao,
    private val bodyMetricsDao: BodyMetricsDao
) {
    private val gson = Gson()

    // Exercise methods
    fun getAllExercises(): Flow<List<Exercise>> =
        exerciseDao.getAllExercises().map { list -> list.map { it.toModel() } }

    fun searchExercises(query: String): Flow<List<Exercise>> =
        exerciseDao.searchExercises(query).map { list -> list.map { it.toModel() } }

    fun getExercisesByMuscle(muscle: String): Flow<List<Exercise>> =
        exerciseDao.getExercisesByMuscle(muscle).map { list -> list.map { it.toModel() } }

    fun getExercisesByLevel(level: String): Flow<List<Exercise>> =
        exerciseDao.getExercisesByLevel(level).map { list -> list.map { it.toModel() } }

    fun getBookmarkedExercises(): Flow<List<Exercise>> =
        exerciseDao.getBookmarkedExercises().map { list -> list.map { it.toModel() } }

    suspend fun getExerciseById(id: Int): Exercise? = exerciseDao.getExerciseById(id)?.toModel()

    suspend fun updateExercise(exercise: Exercise) = exerciseDao.updateExercise(exercise.toEntity())

    suspend fun seedExercisesIfEmpty() {
        if (exerciseDao.getExercisesCount() == 0) {
            exerciseDao.insertExercises(getSeedExercises())
        }
    }

    // Workout Plan methods
    fun getAllPlans(): Flow<List<WorkoutPlan>> =
        workoutPlanDao.getAllPlans().map { list -> list.map { it.toModel() } }

    suspend fun savePlan(plan: WorkoutPlan): Long {
        return workoutPlanDao.insertPlan(plan.toEntity())
    }

    suspend fun updatePlan(plan: WorkoutPlan) {
        workoutPlanDao.updatePlan(plan.toEntity())
    }

    suspend fun getPlanById(id: Int): WorkoutPlan? = workoutPlanDao.getPlanById(id)?.toModel()

    suspend fun deletePlan(id: Int) = workoutPlanDao.deletePlan(id)

    suspend fun getOrCreateDefaultPlan(): WorkoutPlan {
        val existing = getAllPlans().first().firstOrNull()
        if (existing != null) return existing

        val defaultPlan = WorkoutPlan(
            name = "Lich tap cua toi",
            goal = "build_habit",
            level = "beginner",
            daysPerWeek = 4,
            days = defaultWorkoutDays()
        )
        val id = savePlan(defaultPlan).toInt()
        return defaultPlan.copy(id = id)
    }

    suspend fun updatePlanDayFocus(
        planId: Int,
        dayNumber: Int,
        focusArea: String
    ): WorkoutPlan? {
        val plan = getPlanById(planId) ?: return null
        val updatedPlan = plan.copy(
            days = plan.days.map { day ->
                if (day.dayNumber == dayNumber) {
                    day.copy(focusArea = focusArea.trim())
                } else {
                    day
                }
            }
        )
        updatePlan(updatedPlan)
        return updatedPlan
    }

    suspend fun addExerciseToPlanDay(
        planId: Int,
        exercise: Exercise,
        dayNumber: Int,
        notes: String = "",
        sets: Int = 3,
        reps: String = "10-12",
        restSeconds: Int = 60
    ): WorkoutPlan {
        val plan = getPlanById(planId) ?: getOrCreateDefaultPlan()
        val updatedDays = plan.days.map { day ->
            if (day.dayNumber != dayNumber) {
                day
            } else {
                val existing = day.exercises.firstOrNull { it.exerciseId == exercise.id }
                val updatedExercise = WorkoutExercise(
                    exerciseId = exercise.id,
                    exerciseName = exercise.nameVi.ifBlank { exercise.nameEn },
                    sets = existing?.sets ?: sets,
                    reps = existing?.reps ?: reps,
                    restSeconds = existing?.restSeconds ?: restSeconds,
                    notes = notes.ifBlank { existing?.notes.orEmpty() }
                )
                day.copy(
                    exercises = day.exercises
                        .filterNot { it.exerciseId == exercise.id } + updatedExercise
                )
            }
        }
        val updatedPlan = plan.copy(days = updatedDays)
        updatePlan(updatedPlan)
        return updatedPlan
    }

    suspend fun removeExerciseFromPlanDay(
        planId: Int,
        dayNumber: Int,
        exerciseId: Int
    ): WorkoutPlan? {
        val plan = getPlanById(planId) ?: return null
        val updatedPlan = plan.copy(
            days = plan.days.map { day ->
                if (day.dayNumber != dayNumber) {
                    day
                } else {
                    day.copy(exercises = day.exercises.filterNot { it.exerciseId == exerciseId })
                }
            }
        )
        updatePlan(updatedPlan)
        return updatedPlan
    }

    suspend fun moveExerciseInPlanDay(
        planId: Int,
        dayNumber: Int,
        exerciseId: Int,
        direction: Int
    ): WorkoutPlan? {
        val plan = getPlanById(planId) ?: return null
        val updatedDays = plan.days.map { day ->
            if (day.dayNumber != dayNumber) {
                day
            } else {
                val currentIndex = day.exercises.indexOfFirst { it.exerciseId == exerciseId }
                if (currentIndex == -1) {
                    day
                } else {
                    val newIndex = (currentIndex + direction).coerceIn(0, day.exercises.lastIndex)
                    if (newIndex == currentIndex) {
                        day
                    } else {
                        val reordered = day.exercises.toMutableList().apply {
                            add(newIndex, removeAt(currentIndex))
                        }
                        day.copy(exercises = reordered)
                    }
                }
            }
        }
        val updatedPlan = plan.copy(days = updatedDays)
        updatePlan(updatedPlan)
        return updatedPlan
    }

    // Session methods
    fun getAllSessions(): Flow<List<WorkoutSession>> =
        workoutSessionDao.getAllSessions().map { list -> list.map { it.toModel() } }

    fun getSessionsSince(startDate: Long): Flow<List<WorkoutSession>> =
        workoutSessionDao.getSessionsSince(startDate).map { list -> list.map { it.toModel() } }

    fun getTotalSessionCount(): Flow<Int> = workoutSessionDao.getTotalSessionCount()

    suspend fun saveSession(session: WorkoutSession) =
        workoutSessionDao.insertSession(session.toEntity())

    // Personal Records
    fun getAllPRs(): Flow<List<PersonalRecord>> =
        personalRecordDao.getAllPRs().map { list -> list.map { it.toModel() } }

    suspend fun savePR(pr: PersonalRecord) = personalRecordDao.insertPR(pr.toEntity())

    // Body Metrics
    fun getAllMetrics(): Flow<List<BodyMetrics>> =
        bodyMetricsDao.getAllMetrics().map { list -> list.map { it.toModel() } }

    fun getRecentMetrics(count: Int): Flow<List<BodyMetrics>> =
        bodyMetricsDao.getRecentMetrics(count).map { list -> list.map { it.toModel() } }

    fun getMetricsSince(startDate: Long): Flow<List<BodyMetrics>> =
        bodyMetricsDao.getMetricsSince(startDate).map { list -> list.map { it.toModel() } }

    suspend fun saveMetrics(metrics: BodyMetrics) = bodyMetricsDao.insertMetrics(metrics.toEntity())

    // Entity/Model mappers
    private fun ExerciseEntity.toModel() = Exercise(
        id = id, nameEn = nameEn, nameVi = nameVi, primaryMuscle = primaryMuscle,
        secondaryMuscles = secondaryMuscles, level = level, equipment = equipment,
        gifUrl = gifUrl, description = description, commonMistakes = commonMistakes,
        tips = tips, isBookmarked = isBookmarked
    )

    private fun Exercise.toEntity() = ExerciseEntity(
        id = id, nameEn = nameEn, nameVi = nameVi, primaryMuscle = primaryMuscle,
        secondaryMuscles = secondaryMuscles, level = level, equipment = equipment,
        gifUrl = gifUrl, description = description, commonMistakes = commonMistakes,
        tips = tips, isBookmarked = isBookmarked
    )

    private fun WorkoutPlanEntity.toModel(): WorkoutPlan {
        val type = object : TypeToken<List<WorkoutDay>>() {}.type
        val days: List<WorkoutDay> = try {
            gson.fromJson(planJson, type) ?: emptyList()
        } catch (e: Exception) { emptyList() }
        return WorkoutPlan(id = id, name = name, goal = goal, level = level,
            daysPerWeek = daysPerWeek, createdAt = createdAt, days = days)
    }

    private fun WorkoutPlan.toEntity() = WorkoutPlanEntity(
        id = id, name = name, goal = goal, level = level,
        daysPerWeek = daysPerWeek, createdAt = createdAt,
        planJson = gson.toJson(days)
    )

    private fun WorkoutSessionEntity.toModel() = WorkoutSession(
        id = id, date = date, planName = planName, durationMinutes = durationMinutes,
        totalVolumeKg = totalVolumeKg, caloriesBurned = caloriesBurned, exercises = exercises
    )

    private fun WorkoutSession.toEntity() = WorkoutSessionEntity(
        id = id, date = date, planName = planName, durationMinutes = durationMinutes,
        totalVolumeKg = totalVolumeKg, caloriesBurned = caloriesBurned, exercises = exercises
    )

    private fun PersonalRecordEntity.toModel() = PersonalRecord(
        id = id, exerciseId = exerciseId, exerciseName = exerciseName,
        weightKg = weightKg, reps = reps, date = date
    )

    private fun PersonalRecord.toEntity() = PersonalRecordEntity(
        id = id, exerciseId = exerciseId, exerciseName = exerciseName,
        weightKg = weightKg, reps = reps, date = date
    )

    private fun BodyMetricsEntity.toModel() = BodyMetrics(
        id = id, date = date, weightKg = weightKg, chestCm = chestCm, waistCm = waistCm,
        hipCm = hipCm, armCm = armCm, thighCm = thighCm, bmi = bmi, bodyFatPercent = bodyFatPercent
    )

    private fun BodyMetrics.toEntity() = BodyMetricsEntity(
        id = id, date = date, weightKg = weightKg, chestCm = chestCm, waistCm = waistCm,
        hipCm = hipCm, armCm = armCm, thighCm = thighCm, bmi = bmi, bodyFatPercent = bodyFatPercent
    )

    private fun defaultWorkoutDays(): List<WorkoutDay> {
        val dayNames = listOf(
            "Thu 2",
            "Thu 3",
            "Thu 4",
            "Thu 5",
            "Thu 6",
            "Thu 7",
            "Chu nhat"
        )
        return dayNames.mapIndexed { index, dayName ->
            WorkoutDay(
                dayNumber = index + 1,
                dayName = dayName,
                focusArea = ""
            )
        }
    }

    private fun getSeedExercises(): List<ExerciseEntity> = listOf(
        ExerciseEntity(nameEn = "Barbell Bench Press", nameVi = "Đẩy Tạ Đòn Nằm", primaryMuscle = "chest",
            secondaryMuscles = listOf("triceps", "shoulders"), level = "beginner", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Barbell-Bench-Press.gif",
            description = "Bài tập cơ ngực cơ bản nhất với tạ đòn.", tips = "Giữ lưng thẳng, chân đặt phẳng xuống sàn."),
        ExerciseEntity(nameEn = "Push Up", nameVi = "Chống Đẩy", primaryMuscle = "chest",
            secondaryMuscles = listOf("triceps", "core"), level = "beginner", equipment = "none",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Push-Up.gif",
            description = "Bài tập chống đẩy cơ bản, không cần dụng cụ.", tips = "Giữ người thẳng từ đầu đến chân."),
        ExerciseEntity(nameEn = "Dumbbell Flyes", nameVi = "Dang Tay Tạ Đơn", primaryMuscle = "chest",
            secondaryMuscles = listOf("shoulders"), level = "intermediate", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Fly.gif",
            description = "Kéo dang tay để căng cơ ngực.", tips = "Hơi cong khuỷu tay, đừng để tay thẳng hoàn toàn."),
        ExerciseEntity(nameEn = "Deadlift", nameVi = "Kéo Đất", primaryMuscle = "back",
            secondaryMuscles = listOf("glutes", "hamstrings", "core"), level = "intermediate", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Deadlift.gif",
            description = "Bài tập compound toàn thân, tập trung lưng và chân.", tips = "Giữ lưng thẳng, không cong."),
        ExerciseEntity(nameEn = "Pull Up", nameVi = "Kéo Xà", primaryMuscle = "back",
            secondaryMuscles = listOf("biceps", "shoulders"), level = "intermediate", equipment = "pull_up_bar",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Pull-up.gif",
            description = "Kéo xà cố định, tập cơ lưng rộng và tay trước.", tips = "Kéo bằng lưng, không dùng tay."),
        ExerciseEntity(nameEn = "Bent Over Row", nameVi = "Kéo Tạ Cúi", primaryMuscle = "back",
            secondaryMuscles = listOf("biceps", "rear_delts"), level = "intermediate", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Bent-Over-Barbell-Row.gif",
            description = "Kéo tạ đòn theo tư thế cúi, tập lưng giữa.", tips = "Giữ cột sống trung lập."),
        ExerciseEntity(nameEn = "Overhead Press", nameVi = "Đẩy Vai", primaryMuscle = "shoulders",
            secondaryMuscles = listOf("triceps", "upper_chest"), level = "intermediate", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Barbell-Standing-Shoulder-Press.gif",
            description = "Đẩy tạ đòn lên trên đầu, tập cơ vai.", tips = "Không cong lưng ra sau."),
        ExerciseEntity(nameEn = "Lateral Raise", nameVi = "Nâng Tay Ngang", primaryMuscle = "shoulders",
            secondaryMuscles = listOf("traps"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Lateral-Raise.gif",
            description = "Nâng tạ đơn sang hai bên, tập vai giữa.", tips = "Giữ cổ tay thẳng."),
        ExerciseEntity(nameEn = "Bicep Curl", nameVi = "Co Tay Trước", primaryMuscle = "biceps",
            secondaryMuscles = listOf("forearms"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Curl.gif",
            description = "Bài tập co duỗi tay trước với tạ đơn.", tips = "Không đung đưa người."),
        ExerciseEntity(nameEn = "Tricep Pushdown", nameVi = "Đẩy Tay Sau Cáp", primaryMuscle = "triceps",
            secondaryMuscles = listOf("forearms"), level = "beginner", equipment = "cable",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Triceps-Pushdown.gif",
            description = "Đẩy cáp xuống, tập cơ tay sau.", tips = "Giữ khuỷu tay sát người."),
        ExerciseEntity(nameEn = "Squat", nameVi = "Squat Ngồi Xổm", primaryMuscle = "legs",
            secondaryMuscles = listOf("glutes", "core"), level = "beginner", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Barbell-Squat.gif",
            description = "Bài tập chân cơ bản nhất, tập toàn bộ phần dưới.", tips = "Gối không vượt quá mũi chân."),
        ExerciseEntity(nameEn = "Leg Press", nameVi = "Đẩy Chân Máy", primaryMuscle = "legs",
            secondaryMuscles = listOf("glutes", "calves"), level = "beginner", equipment = "machine",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Leg-Press.gif",
            description = "Đẩy máy leg press, tập cơ đùi và mông.", tips = "Không khóa gối ở vị trí cuối."),
        ExerciseEntity(nameEn = "Romanian Deadlift", nameVi = "Kéo Đất Romania", primaryMuscle = "legs",
            secondaryMuscles = listOf("glutes", "back"), level = "intermediate", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Romanian-Deadlift.gif",
            description = "Kéo đất biến thể Romania, tập cơ đùi sau và mông.", tips = "Cảm nhận độ căng ở hamstring."),
        ExerciseEntity(nameEn = "Plank", nameVi = "Plank Bụng", primaryMuscle = "core",
            secondaryMuscles = listOf("shoulders", "back"), level = "beginner", equipment = "none",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Plank.gif",
            description = "Giữ tư thế plank để tập cơ bụng toàn diện.", tips = "Không để hông quá cao hoặc quá thấp."),
        ExerciseEntity(nameEn = "Crunches", nameVi = "Gập Bụng", primaryMuscle = "core",
            secondaryMuscles = listOf("hip_flexors"), level = "beginner", equipment = "none",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Crunch.gif",
            description = "Gập bụng cơ bản, tập cơ bụng trên.", tips = "Đừng kéo cổ, tập trung vào bụng."),
        ExerciseEntity(nameEn = "Cable Row", nameVi = "Kéo Cáp Ngang", primaryMuscle = "back",
            secondaryMuscles = listOf("biceps", "rear_delts"), level = "beginner", equipment = "cable",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Low-Cable-Row.gif",
            description = "Kéo cáp ngang, tập lưng giữa và tay trước.", tips = "Giữ ngực thẳng khi kéo."),
        ExerciseEntity(nameEn = "Incline Dumbbell Press", nameVi = "Đẩy Tạ Đơn Nghiêng", primaryMuscle = "chest",
            secondaryMuscles = listOf("shoulders", "triceps"), level = "intermediate", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Incline-Dumbbell-Bench-Press.gif",
            description = "Đẩy tạ đơn trên ghế nghiêng, tập ngực trên.", tips = "Góc nghiêng 30-45 độ là tốt nhất."),
        ExerciseEntity(nameEn = "Dumbbell Row", nameVi = "Kéo Tạ Đơn", primaryMuscle = "back",
            secondaryMuscles = listOf("biceps"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Row.gif",
            description = "Kéo tạ đơn một tay, tập lưng.", tips = "Giữ lưng thẳng song song với sàn."),
        ExerciseEntity(nameEn = "Leg Curl", nameVi = "Cuộn Chân Nằm", primaryMuscle = "legs",
            secondaryMuscles = listOf("glutes"), level = "beginner", equipment = "machine",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Lying-Leg-Curl.gif",
            description = "Cuộn chân nằm trên máy, tập cơ đùi sau.", tips = "Không đưa hông lên trong quá trình tập."),
        ExerciseEntity(nameEn = "Leg Extension", nameVi = "Duỗi Chân Máy", primaryMuscle = "legs",
            secondaryMuscles = listOf(), level = "beginner", equipment = "machine",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Leg-extension.gif",
            description = "Duỗi chân trên máy, tập cơ tứ đầu.", tips = "Kiểm soát chuyển động chậm khi hạ xuống."),
        ExerciseEntity(nameEn = "Arnold Press", nameVi = "Arnold Press", primaryMuscle = "shoulders",
            secondaryMuscles = listOf("triceps"), level = "intermediate", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Arnold-Press.gif",
            description = "Biến thể đẩy vai của Arnold Schwarzenegger.", tips = "Xoay cổ tay trong suốt động tác."),
        ExerciseEntity(nameEn = "Face Pull", nameVi = "Kéo Mặt Cáp", primaryMuscle = "shoulders",
            secondaryMuscles = listOf("rear_delts", "traps"), level = "beginner", equipment = "cable",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Face-Pull.gif",
            description = "Kéo cáp về phía mặt, tập vai sau.", tips = "Kéo đến ngang tai, không chỉ ngang cổ."),
        ExerciseEntity(nameEn = "Concentration Curl", nameVi = "Co Tay Tập Trung", primaryMuscle = "biceps",
            secondaryMuscles = listOf(), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Concentration-Bicep-Curl.gif",
            description = "Co tay trước một bên, tập trung lực.", tips = "Tựa khuỷu tay vào đùi trong."),
        ExerciseEntity(nameEn = "Skull Crushers", nameVi = "Đập Đầu Tạ", primaryMuscle = "triceps",
            secondaryMuscles = listOf(), level = "intermediate", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Skull-Crushers.gif",
            description = "Hạ tạ xuống đầu, tập tay sau.", tips = "Chỉ di chuyển cẳng tay, cánh tay cố định."),
        ExerciseEntity(nameEn = "Calf Raise", nameVi = "Nhón Chân", primaryMuscle = "legs",
            secondaryMuscles = listOf(), level = "beginner", equipment = "none",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Standing-Calf-Raise.gif",
            description = "Nhón gót chân để tập cơ bắp chân.", tips = "Giữ ở vị trí cao nhất 1-2 giây."),
        ExerciseEntity(nameEn = "Hip Thrust", nameVi = "Đẩy Hông", primaryMuscle = "legs",
            secondaryMuscles = listOf("hamstrings", "core"), level = "beginner", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Barbell-Hip-Thrust.gif",
            description = "Đẩy hông lên với tạ, tập cơ mông và hamstring.", tips = "Siết chặt mông ở đỉnh."),
        ExerciseEntity(nameEn = "Lat Pulldown", nameVi = "Kéo Xà Máy", primaryMuscle = "back",
            secondaryMuscles = listOf("biceps"), level = "beginner", equipment = "cable",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Lat-Pulldown.gif",
            description = "Kéo xà máy xuống, tập lưng rộng.", tips = "Kéo về phía ngực, không về phía sau đầu."),
        ExerciseEntity(nameEn = "Chest Dips", nameVi = "Chống Đẩy Ngực", primaryMuscle = "chest",
            secondaryMuscles = listOf("triceps", "shoulders"), level = "intermediate", equipment = "parallel_bars",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Chest-Dips.gif",
            description = "Chống đẩy trên thanh song song, tập ngực và tay sau.", tips = "Nghiêng người về phía trước."),
        ExerciseEntity(nameEn = "Russian Twist", nameVi = "Xoắn Bụng Nga", primaryMuscle = "core",
            secondaryMuscles = listOf("obliques"), level = "beginner", equipment = "none",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Russian-Twist.gif",
            description = "Xoay người để tập cơ bụng chéo.", tips = "Giữ chân không chạm sàn."),
        ExerciseEntity(nameEn = "Mountain Climber", nameVi = "Leo Núi", primaryMuscle = "core",
            secondaryMuscles = listOf("shoulders", "legs"), level = "beginner", equipment = "none",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Mountain-Climbers.gif",
            description = "Bài tập cardio và core, mô phỏng leo núi.", tips = "Giữ hông bằng, không nhô lên xuống."),
        ExerciseEntity(nameEn = "Box Jump", nameVi = "Nhảy Hộp", primaryMuscle = "legs",
            secondaryMuscles = listOf("glutes", "core"), level = "advanced", equipment = "box",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/06/Box-Jump.gif",
            description = "Nhảy lên hộp, tập sức mạnh và bùng nổ chân.", tips = "Tiếp đất nhẹ nhàng, gối hơi cong."),
        ExerciseEntity(nameEn = "Burpee", nameVi = "Burpee", primaryMuscle = "core",
            secondaryMuscles = listOf("chest", "legs", "shoulders"), level = "advanced", equipment = "none",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Burpee-Exercise.gif",
            description = "Bài tập cardio toàn thân cường độ cao.", tips = "Duy trì nhịp thở đều."),
        ExerciseEntity(nameEn = "Sumo Squat", nameVi = "Squat Sumo", primaryMuscle = "legs",
            secondaryMuscles = listOf("inner_thighs", "glutes"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Sumo-Squat.gif",
            description = "Squat với chân rộng, tập đùi trong và mông.", tips = "Gối hướng ra ngoài theo hướng bàn chân."),
        ExerciseEntity(nameEn = "Close Grip Bench Press", nameVi = "Đẩy Tạ Chặt Tay", primaryMuscle = "triceps",
            secondaryMuscles = listOf("chest", "shoulders"), level = "intermediate", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Close-Grip-Bench-Press.gif",
            description = "Đẩy tạ đòn với tay chặt, tập tay sau.", tips = "Khoảng cách tay bằng vai hoặc hẹp hơn."),
        ExerciseEntity(nameEn = "Hammer Curl", nameVi = "Co Tay Búa", primaryMuscle = "biceps",
            secondaryMuscles = listOf("forearms"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Hammer-Curl.gif",
            description = "Co tay giữ tạ theo chiều dọc, tập brachialis.", tips = "Cổ tay thẳng suốt động tác."),
        ExerciseEntity(nameEn = "Reverse Fly", nameVi = "Dang Tay Sau", primaryMuscle = "shoulders",
            secondaryMuscles = listOf("back"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Bent-Over-Dumbbell-Rear-Delt-Row.gif",
            description = "Dang tay ra sau, tập vai sau.", tips = "Cúi người nhẹ về phía trước."),
        ExerciseEntity(nameEn = "T-Bar Row", nameVi = "Kéo T-Bar", primaryMuscle = "back",
            secondaryMuscles = listOf("biceps"), level = "intermediate", equipment = "t_bar",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/T-Bar-Row.gif",
            description = "Kéo T-bar, tập lưng giữa và dày.", tips = "Ngực tựa vào tấm đệm."),
        ExerciseEntity(nameEn = "Front Squat", nameVi = "Squat Trước", primaryMuscle = "legs",
            secondaryMuscles = listOf("core", "shoulders"), level = "advanced", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Front-Squat.gif",
            description = "Squat với tạ đặt trước cổ, tập tứ đầu và core.", tips = "Giữ khuỷu tay cao."),
        ExerciseEntity(nameEn = "Cable Crossover", nameVi = "Đan Tay Cáp", primaryMuscle = "chest",
            secondaryMuscles = listOf("shoulders"), level = "intermediate", equipment = "cable",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Cable-Crossover.gif",
            description = "Đan cáp qua nhau, tập ngực giữa và dưới.", tips = "Bắt chéo tay ở điểm cuối."),
        ExerciseEntity(nameEn = "Hanging Leg Raise", nameVi = "Treo Gác Chân", primaryMuscle = "core",
            secondaryMuscles = listOf("hip_flexors"), level = "intermediate", equipment = "pull_up_bar",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Hanging-Leg-Raise.gif",
            description = "Treo xà gác chân, tập bụng dưới.", tips = "Không đung đưa người."),
        ExerciseEntity(nameEn = "Good Morning", nameVi = "Cúi Chào Buổi Sáng", primaryMuscle = "back",
            secondaryMuscles = listOf("hamstrings", "glutes"), level = "intermediate", equipment = "barbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Good-Morning-Exercise.gif",
            description = "Cúi người với tạ trên vai, tập lưng dưới và hamstring.", tips = "Giữ gối hơi cong, lưng thẳng."),
        ExerciseEntity(nameEn = "Bulgarian Split Squat", nameVi = "Squat Tách Chân", primaryMuscle = "legs",
            secondaryMuscles = listOf("glutes", "core"), level = "intermediate", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Bulgarian-Split-Squat.gif",
            description = "Squat một chân, chân kia đặt sau trên ghế.", tips = "Gối trước không vượt quá mũi chân."),
        ExerciseEntity(nameEn = "Dumbbell Shrug", nameVi = "Nhún Vai Tạ Đơn", primaryMuscle = "shoulders",
            secondaryMuscles = listOf("traps"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Shrug.gif",
            description = "Nhún vai với tạ đơn, tập cơ thang.", tips = "Nhún thẳng lên, không xoay vai."),
        ExerciseEntity(nameEn = "Step Up", nameVi = "Bước Lên Bục", primaryMuscle = "legs",
            secondaryMuscles = listOf("glutes"), level = "beginner", equipment = "box",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Step-Up.gif",
            description = "Bước lên bậc thang hoặc hộp tập, tập chân và mông.", tips = "Siết mông khi bước lên."),
        ExerciseEntity(nameEn = "Wrist Curl", nameVi = "Cuộn Cổ Tay", primaryMuscle = "biceps",
            secondaryMuscles = listOf("forearms"), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Wrist-Curl.gif",
            description = "Cuộn cổ tay với tạ, tập cơ cẳng tay.", tips = "Tựa cẳng tay lên đùi khi tập."),
        ExerciseEntity(nameEn = "Seated Row Machine", nameVi = "Kéo Lưng Máy", primaryMuscle = "back",
            secondaryMuscles = listOf("biceps"), level = "beginner", equipment = "machine",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Seated-Cable-Row.gif",
            description = "Kéo tay trên máy row, tập lưng.", tips = "Siết xương bả vai lại khi kéo."),
        ExerciseEntity(nameEn = "Incline Curl", nameVi = "Co Tay Ghế Nghiêng", primaryMuscle = "biceps",
            secondaryMuscles = listOf(), level = "intermediate", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Incline-Dumbbell-Bicep-Curl.gif",
            description = "Co tay trên ghế nghiêng, tập biceps đầy đủ biên độ.", tips = "Để tay buông thẳng hoàn toàn."),
        ExerciseEntity(nameEn = "Overhead Tricep Extension", nameVi = "Duỗi Tay Sau Đầu", primaryMuscle = "triceps",
            secondaryMuscles = listOf(), level = "beginner", equipment = "dumbbell",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Dumbbell-Overhead-Triceps-Extension.gif",
            description = "Duỗi tạ từ sau đầu lên trên, tập tay sau.", tips = "Giữ khuỷu tay cố định gần đầu."),
        ExerciseEntity(nameEn = "Rowing Machine", nameVi = "Máy Chèo Thuyền", primaryMuscle = "back",
            secondaryMuscles = listOf("legs", "core", "shoulders"), level = "beginner", equipment = "machine",
            gifUrl = "https://fitnessprogramer.com/wp-content/uploads/2021/02/Rowing-Machine.gif",
            description = "Chèo máy cardio, tập toàn thân và tim mạch.", tips = "Đẩy bằng chân trước, sau đó kéo tay.")
    )
}

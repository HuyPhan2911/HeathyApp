package com.example.fitapp.data.repository

import com.example.fitapp.data.local.dao.UserDao
import com.example.fitapp.data.local.entity.UserEntity
import com.example.fitapp.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao
) {
    fun getUser(): Flow<User?> = userDao.getUser().map { it?.toModel() }

    suspend fun getUserOnce(): User? = userDao.getUserOnce()?.toModel()

    suspend fun saveUser(user: User) {
        val stableId = userDao.getUserOnce()?.id ?: user.id.takeIf { it != 0 } ?: 1
        userDao.deleteAllUsers()
        userDao.insertUser(user.copy(id = stableId).toEntity())
    }

    suspend fun updateUser(user: User) {
        val existing = userDao.getUserOnce()
        if (existing == null) {
            saveUser(user)
        } else {
            userDao.updateUser(user.copy(id = existing.id).toEntity())
        }
    }

    suspend fun updateHealthMetrics(
        weightKg: Float? = null,
        bmi: Float? = null,
        bodyFatPercent: Float? = null,
        tdee: Float? = null,
        heightCm: Float? = null,
        age: Int? = null,
        gender: String? = null
    ): User {
        val current = getUserOnce() ?: User(isOnboardingCompleted = false)
        val updated = current.copy(
            weightKg = weightKg ?: current.weightKg,
            bmi = bmi ?: current.bmi,
            bodyFatPercent = bodyFatPercent ?: current.bodyFatPercent,
            tdee = tdee ?: current.tdee,
            heightCm = heightCm ?: current.heightCm,
            age = age ?: current.age,
            gender = gender ?: current.gender
        )
        saveUser(updated)
        return updated
    }

    private fun UserEntity.toModel() = User(
        id = id, name = name, gender = gender, age = age,
        heightCm = heightCm, weightKg = weightKg, targetWeightKg = targetWeightKg,
        goal = goal, fitnessLevel = fitnessLevel, workoutDaysPerWeek = workoutDaysPerWeek,
        bmi = bmi, bodyFatPercent = bodyFatPercent, tdee = tdee,
        isOnboardingCompleted = isOnboardingCompleted
    )

    private fun User.toEntity() = UserEntity(
        id = id, name = name, gender = gender, age = age,
        heightCm = heightCm, weightKg = weightKg, targetWeightKg = targetWeightKg,
        goal = goal, fitnessLevel = fitnessLevel, workoutDaysPerWeek = workoutDaysPerWeek,
        bmi = bmi, bodyFatPercent = bodyFatPercent, tdee = tdee,
        isOnboardingCompleted = isOnboardingCompleted
    )
}

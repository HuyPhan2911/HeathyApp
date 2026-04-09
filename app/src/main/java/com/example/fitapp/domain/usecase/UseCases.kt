package com.example.fitapp.domain.usecase

import javax.inject.Inject
import kotlin.math.log10
import kotlin.math.pow
import com.example.fitapp.data.repository.AIRepository

class CalculateBMIUseCase @Inject constructor() {
    /**
     * BMI = weight(kg) / height(m)²
     */
    operator fun invoke(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0 || weightKg <= 0) return 0f
        val heightM = heightCm / 100f
        return weightKg / (heightM * heightM)
    }

    fun getBMICategory(bmi: Float): String {
        return when {
            bmi < 18.5f -> "Gầy (Thiếu cân)"
            bmi < 25f -> "Bình thường"
            bmi < 30f -> "Thừa cân"
            else -> "Béo phì"
        }
    }

    fun getBMICategoryEn(bmi: Float): String {
        return when {
            bmi < 18.5f -> "underweight"
            bmi < 25f -> "normal"
            bmi < 30f -> "overweight"
            else -> "obese"
        }
    }
}

class CalculateBodyFatUseCase @Inject constructor() {
    /**
     * Navy Method
     * Male: 86.01*log10(belly-neck) - 70.041*log10(height) + 36.76
     * Female: 163.205*log10(waist+hip-neck) - 97.684*log10(height) - 78.387
     */
    fun forMale(neckCm: Float, bellyWaistCm: Float, heightCm: Float): Float {
        if (bellyWaistCm <= neckCm || heightCm <= 0) return 0f
        return (86.01f * log10((bellyWaistCm - neckCm).toDouble()) -
                70.041f * log10(heightCm.toDouble()) + 36.76f).toFloat()
            .coerceIn(3f, 50f)
    }

    fun forFemale(neckCm: Float, waistCm: Float, hipCm: Float, heightCm: Float): Float {
        val sum = waistCm + hipCm - neckCm
        if (sum <= 0 || heightCm <= 0) return 0f
        return (163.205f * log10(sum.toDouble()) -
                97.684f * log10(heightCm.toDouble()) - 78.387f).toFloat()
            .coerceIn(3f, 60f)
    }

    fun getBodyFatCategory(bodyFat: Float, isMale: Boolean): String {
        return if (isMale) {
            when {
                bodyFat < 6f -> "Thiết yếu"
                bodyFat < 14f -> "Vận động viên"
                bodyFat < 18f -> "Thể thao"
                bodyFat < 25f -> "Chấp nhận được"
                else -> "Béo phì"
            }
        } else {
            when {
                bodyFat < 14f -> "Thiết yếu"
                bodyFat < 21f -> "Vận động viên"
                bodyFat < 25f -> "Thể thao"
                bodyFat < 32f -> "Chấp nhận được"
                else -> "Béo phì"
            }
        }
    }
}

class CalculateTDEEUseCase @Inject constructor() {
    /**
     * Mifflin-St Jeor formula
     * Male BMR = 10*kg + 6.25*cm - 5*age + 5
     * Female BMR = 10*kg + 6.25*cm - 5*age - 161
     */
    fun calculateBMR(weightKg: Float, heightCm: Float, age: Int, isMale: Boolean): Float {
        val base = 10f * weightKg + 6.25f * heightCm - 5f * age
        return if (isMale) base + 5f else base - 161f
    }

    fun calculateTDEE(bmr: Float, activityLevel: ActivityLevel): Float {
        return bmr * activityLevel.multiplier
    }

    enum class ActivityLevel(val multiplier: Float, val label: String, val description: String) {
        SEDENTARY(1.2f, "Ít vận động", "Không tập hoặc rất ít tập"),
        LIGHTLY_ACTIVE(1.375f, "Vận động nhẹ", "Tập 1-3 ngày/tuần"),
        MODERATELY_ACTIVE(1.55f, "Vận động trung bình", "Tập 3-5 ngày/tuần"),
        VERY_ACTIVE(1.725f, "Vận động nhiều", "Tập nặng 6-7 ngày/tuần"),
        SUPER_ACTIVE(1.9f, "Cực kỳ năng động", "Tập 2 lần/ngày, công việc nặng")
    }
}

class GenerateWorkoutPlanUseCase @Inject constructor(
    private val aiRepository: AIRepository
) {
    suspend fun generatePlan(
        goal: String,
        fitnessLevel: String,
        daysPerWeek: Int,
        equipment: String,
        injuries: String = ""
    ): Result<String> {
        val prompt = buildPrompt(goal, fitnessLevel, daysPerWeek, equipment, injuries)
        val messages = listOf(
            com.example.fitapp.data.model.ChatMessage(
                content = prompt,
                isFromUser = true
            )
        )
        return when (val aiResult = aiRepository.sendMessageToAI(messages)) {
            is com.example.fitapp.data.model.AIResult.Success -> Result.success(aiResult.data)
            is com.example.fitapp.data.model.AIResult.Error -> Result.failure(Exception(aiResult.msg))
        }
    }

    private fun buildPrompt(
        goal: String,
        fitnessLevel: String,
        daysPerWeek: Int,
        equipment: String,
        injuries: String
    ): String {
        return """Tạo lịch tập gym chi tiết cho tôi với thông tin sau:
- Mục tiêu: $goal
- Trình độ: $fitnessLevel
- Số ngày tập/tuần: $daysPerWeek ngày
- Thiết bị/Nơi tập: $equipment
${if (injuries.isNotBlank()) "- Chấn thương/Hạn chế: $injuries" else ""}

Hãy tạo lịch tập chi tiết với:
1. Tên từng bài tập (tiếng Việt)
2. Số sets và reps cụ thể
3. Thời gian nghỉ giữa sets
4. Tips kỹ thuật ngắn gọn
5. Chia theo từng ngày trong tuần

Định dạng rõ ràng, dễ đọc."""
    }
}

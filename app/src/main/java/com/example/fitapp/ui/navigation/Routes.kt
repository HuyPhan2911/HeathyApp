package com.example.fitapp.ui.navigation

object IronFitRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val ONBOARDING = "onboarding"
    const val PROFILE_SETUP = "profile_setup"
    const val HOME = "home"
    const val CALCULATOR = "calculator"
    const val WORKOUT = "workout"
    const val WORKOUT_SESSION = "workout_session/{planName}"
    const val WORKOUT_PLANNER = "workout_planner?exerciseId={exerciseId}"
    const val EXERCISE_LIBRARY = "exercise_library"
    const val EXERCISE_DETAIL = "exercise_detail/{exerciseId}"
    const val PROGRESS = "progress"
    const val AI_CHAT = "ai_chat?context={context}"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val SETTINGS = "settings"

    fun exerciseDetail(exerciseId: Int) = "exercise_detail/$exerciseId"
    fun workoutSession(planName: String) = "workout_session/$planName"
    fun workoutPlanner(exerciseId: Int? = null) =
        if (exerciseId != null && exerciseId > 0) "workout_planner?exerciseId=$exerciseId" else "workout_planner"
    fun aiChat(context: String? = null) = if (context != null) "ai_chat?context=$context" else "ai_chat"
}

package com.example.fitapp.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fitapp.presentation.ai_chat.AIChatScreen
import com.example.fitapp.presentation.calculator.CalculatorScreen
import com.example.fitapp.presentation.exercise.ExerciseDetailScreen
import com.example.fitapp.presentation.exercise.ExerciseScreen
import com.example.fitapp.presentation.home.HomeScreen
import com.example.fitapp.presentation.onboarding.OnboardingScreen
import com.example.fitapp.presentation.profile.EditProfileScreen
import com.example.fitapp.presentation.profile.ProfileScreen
import com.example.fitapp.presentation.progress.ProgressScreen
import com.example.fitapp.presentation.splash.SplashScreen
import com.example.fitapp.presentation.workout_planner.WorkoutPlannerScreen
import com.example.fitapp.presentation.workout.WorkoutSessionScreen
import com.example.fitapp.ui.components.BottomNavItem
import com.example.fitapp.ui.components.IronFitBottomNavBar

@Composable
fun IronFitNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: IronFitRoutes.SPLASH

    val bottomNavItems = listOf(
        BottomNavItem("Home", Icons.Default.Home, Icons.Default.Home, IronFitRoutes.HOME),
        BottomNavItem("Library", Icons.Default.FitnessCenter, Icons.Default.FitnessCenter, IronFitRoutes.EXERCISE_LIBRARY),
        BottomNavItem("Progress", Icons.Default.BarChart, Icons.Default.BarChart, IronFitRoutes.PROGRESS),
        BottomNavItem("AI", Icons.Default.SmartToy, Icons.Default.SmartToy, IronFitRoutes.AI_CHAT),
        BottomNavItem("Profile", Icons.Default.Person, Icons.Default.Person, IronFitRoutes.PROFILE)
    )

    val bottomRoutes = bottomNavItems.map { it.route }
    val showBottomNav = currentRoute in bottomRoutes

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                IronFitBottomNavBar(
                    items = bottomNavItems,
                    selectedRoute = currentRoute,
                    onItemSelected = { route ->
                        navController.navigate(route) {
                            popUpTo(IronFitRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = IronFitRoutes.SPLASH,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(IronFitRoutes.SPLASH) {
                SplashScreen(onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(IronFitRoutes.SPLASH) { inclusive = true }
                    }
                })
            }

            composable(IronFitRoutes.LOGIN) {
                com.example.fitapp.presentation.auth.LoginScreen(
                    onNavigateToRegister = { navController.navigate(IronFitRoutes.REGISTER) },
                    onNavigateToHome = {
                        navController.navigate(IronFitRoutes.HOME) {
                            popUpTo(IronFitRoutes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToForgotPass = { navController.navigate(IronFitRoutes.FORGOT_PASSWORD) }
                )
            }

            composable(IronFitRoutes.REGISTER) {
                com.example.fitapp.presentation.auth.RegisterScreen(
                    onNavigateToLogin = {
                        navController.navigate(IronFitRoutes.LOGIN) {
                            popUpTo(IronFitRoutes.REGISTER) { inclusive = true }
                        }
                    }
                )
            }

            composable(IronFitRoutes.FORGOT_PASSWORD) {
                com.example.fitapp.presentation.auth.ForgotPasswordScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(IronFitRoutes.ONBOARDING) {
                OnboardingScreen(onComplete = {
                    navController.navigate(IronFitRoutes.HOME) {
                        popUpTo(IronFitRoutes.ONBOARDING) { inclusive = true }
                    }
                })
            }

            composable(IronFitRoutes.HOME) {
                HomeScreen(
                    onNavigateToWorkoutSession = { planName ->
                        navController.navigate(IronFitRoutes.workoutSession(planName)) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToWorkout = {
                        navController.navigate(IronFitRoutes.workoutPlanner()) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToCalculator = { navController.navigate(IronFitRoutes.CALCULATOR) },
                    onNavigateToProgress = {
                        navController.navigate(IronFitRoutes.PROGRESS) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToAIChat = {
                        navController.navigate(IronFitRoutes.aiChat()) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(IronFitRoutes.CALCULATOR) {
                CalculatorScreen(onBack = { navController.popBackStack() })
            }

            composable(IronFitRoutes.EXERCISE_LIBRARY) {
                ExerciseScreen(
                    onExerciseClick = { id ->
                        navController.navigate(IronFitRoutes.exerciseDetail(id))
                    },
                    onOpenPlanner = {
                        navController.navigate(IronFitRoutes.workoutPlanner()) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = IronFitRoutes.WORKOUT_PLANNER,
                arguments = listOf(
                    navArgument("exerciseId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) {
                WorkoutPlannerScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = IronFitRoutes.WORKOUT_SESSION,
                arguments = listOf(navArgument("planName") { type = NavType.StringType })
            ) { backStackEntry ->
                val planName = backStackEntry.arguments?.getString("planName") ?: "Buoi tap nhanh"
                WorkoutSessionScreen(
                    planName = planName,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = IronFitRoutes.EXERCISE_DETAIL,
                arguments = listOf(navArgument("exerciseId") { type = NavType.IntType })
            ) { backStackEntry ->
                val exerciseId = backStackEntry.arguments?.getInt("exerciseId") ?: 0
                ExerciseDetailScreen(
                    exerciseId = exerciseId,
                    onBack = { navController.popBackStack() },
                    onAddToWorkoutPlan = { selectedExerciseId ->
                        navController.navigate(IronFitRoutes.workoutPlanner(selectedExerciseId)) {
                            launchSingleTop = true
                        }
                    },
                    onAskAI = { exerciseName ->
                        navController.navigate(IronFitRoutes.aiChat(exerciseName)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(IronFitRoutes.PROGRESS) {
                ProgressScreen()
            }

            composable(
                route = IronFitRoutes.AI_CHAT,
                arguments = listOf(
                    navArgument("context") {
                        type = NavType.StringType
                        nullable = true
                    }
                )
            ) { backStackEntry ->
                val context = backStackEntry.arguments?.getString("context")
                AIChatScreen(
                    context = context,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToExerciseLibrary = {
                        navController.navigate(IronFitRoutes.EXERCISE_LIBRARY) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(IronFitRoutes.PROFILE) {
                ProfileScreen(
                    onEditProfile = { navController.navigate(IronFitRoutes.EDIT_PROFILE) },
                    onLoggedOut = {
                        navController.navigate(IronFitRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(IronFitRoutes.EDIT_PROFILE) {
                EditProfileScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

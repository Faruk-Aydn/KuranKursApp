package com.example.kurankursapp.ui.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kurankursapp.di.ServiceLocator
import com.example.kurankursapp.ui.screens.DashboardScreen
import com.example.kurankursapp.ui.screens.LoginScreen
import com.example.kurankursapp.ui.screens.RegisterScreen
import com.example.kurankursapp.ui.screens.StudentDetailScreen
import com.example.kurankursapp.ui.screens.StudentListScreen
import com.example.kurankursapp.ui.viewmodel.*
import android.widget.Toast
import com.example.kurankursapp.ui.screens.AddStudentScreen
import com.example.kurankursapp.ui.screens.AttendanceScreen
import com.example.kurankursapp.ui.screens.AttendanceHistoryScreen
import com.example.kurankursapp.ui.screens.StatisticsScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val app = context.applicationContext as Application

    val authVm: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(app, ServiceLocator.provideAuthRepository(context))
    )
    val studentVm: StudentViewModel = viewModel(
        factory = StudentViewModelFactory(app, ServiceLocator.provideStudentRepository(context))
    )
    val trackerVm: TrackerViewModel = viewModel(
        factory = TrackerViewModelFactory(app, ServiceLocator.provideProgressRepository(context), ServiceLocator.provideAttendanceRepository(context))
    )

    val loggedIn by authVm.loggedIn.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (loggedIn) NavRoutes.Dashboard else NavRoutes.Login
    ) {
        composable(NavRoutes.Login) {
            LoginScreen(
                onLogin = { email, pass ->
                    authVm.login(email, pass) { ok ->
                        if (ok) navController.navigate(NavRoutes.Dashboard) {
                            popUpTo(NavRoutes.Login) { inclusive = true }
                        }
                    }
                },
                onNavigateRegister = { navController.navigate(NavRoutes.Register) }
            )
        }
        composable(NavRoutes.Register) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegister = { firstName, lastName, email, pass ->
                    authVm.register(email, pass, firstName, lastName) { ok ->
                        if (ok) {
                            Toast.makeText(context, "Kayıt başarılı. Lütfen giriş yapın.", Toast.LENGTH_LONG).show()
                            navController.popBackStack() // Login ekranına dön
                        } else {
                            Toast.makeText(context, "Kayıt başarısız. Lütfen bilgilerinizi kontrol edin.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            )
        }
        composable(NavRoutes.Dashboard) {
            val user = FirebaseAuth.getInstance().currentUser
            val displayName = user?.displayName ?: user?.email?.substringBefore('@')
            DashboardScreen(
                displayName = displayName,
                onAddStudentClick = { navController.navigate(NavRoutes.AddStudent) },
                onStudentsClick = { navController.navigate(NavRoutes.StudentList) },
                onAttendanceClick = { navController.navigate(NavRoutes.Attendance) },
                onStatsClick = { navController.navigate(NavRoutes.Statistics) },
                onLogout = { authVm.logout(); navController.navigate(NavRoutes.Login) { popUpTo(0) } }
            )
        }
        composable(NavRoutes.AddStudent) {
            AddStudentScreen(
                onBack = { navController.popBackStack() },
                onSave = { firstName, lastName, clazz, guardianName, guardianPhone ->
                    val name = listOf(firstName.trim(), lastName.trim()).filter { it.isNotEmpty() }.joinToString(" ")
                    val contact = guardianName.trim().ifBlank { null }
                    studentVm.addStudent(name, clazz.trim(), contact, guardianPhone.trim())
                    navController.navigate(NavRoutes.StudentList) { popUpTo(NavRoutes.Dashboard) }
                }
            )
        }
        composable(NavRoutes.StudentList) {
            StudentListScreen(
                students = studentVm.students.collectAsState().value,
                onClick = { id -> navController.navigate("student_detail/$id") }
            )
        }
        composable(NavRoutes.StudentDetail) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(NavRoutes.StudentDetailArg)?.toLongOrNull() ?: -1
            StudentDetailScreen(
                studentId = id,
                trackerVm = trackerVm,
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.Attendance) {
            AttendanceScreen(
                trackerVm = trackerVm,
                students = studentVm.students.collectAsState().value,
                onBack = { navController.popBackStack() },
                onHistoryClick = { navController.navigate(NavRoutes.AttendanceHistory) }
            )
        }
        composable(NavRoutes.AttendanceHistory) {
            AttendanceHistoryScreen(
                trackerVm = trackerVm,
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.Statistics) {
            StatisticsScreen(
                students = studentVm.students.collectAsState().value,
                trackerVm = trackerVm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

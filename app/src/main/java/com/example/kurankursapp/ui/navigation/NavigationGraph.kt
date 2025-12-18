package com.example.kurankursapp.ui.navigation

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.di.ServiceLocator
import com.example.kurankursapp.ui.screens.DashboardScreen
import com.example.kurankursapp.ui.screens.StudentListScreen
import com.example.kurankursapp.ui.screens.StudentDetailScreen
import com.example.kurankursapp.ui.screens.AddStudentScreen
import com.example.kurankursapp.ui.screens.AttendanceScreen
import com.example.kurankursapp.ui.screens.AttendanceHistoryScreen
import com.example.kurankursapp.ui.screens.StatisticsScreen
import com.example.kurankursapp.ui.screens.DocumentsScreen
import com.example.kurankursapp.ui.viewmodel.StudentViewModel
import com.example.kurankursapp.ui.viewmodel.StudentViewModelFactory
import com.example.kurankursapp.ui.viewmodel.TrackerViewModel
import com.example.kurankursapp.ui.viewmodel.TrackerViewModelFactory
import com.example.kurankursapp.ui.viewmodel.DocumentViewModel
import com.example.kurankursapp.ui.viewmodel.DocumentViewModelFactory
import com.example.kurankursapp.ui.viewmodel.DashboardViewModel
import com.example.kurankursapp.ui.viewmodel.DashboardViewModelFactory
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as Application

    val studentVm: StudentViewModel = viewModel(
        factory = StudentViewModelFactory(app, ServiceLocator.provideStudentRepository(context))
    )
    val documentVm: DocumentViewModel = viewModel(
        factory = DocumentViewModelFactory(app, ServiceLocator.provideDocumentRepository(context))
    )
    val trackerVm: TrackerViewModel = viewModel(
        factory = TrackerViewModelFactory(
            app,
            ServiceLocator.provideProgressRepository(context),
            ServiceLocator.provideAttendanceRepository(context)
        )
    )




    val dashboardVm: DashboardViewModel = viewModel(
        factory = DashboardViewModelFactory(
            ServiceLocator.provideStudentRepository(context),
            ServiceLocator.provideDocumentRepository(context),
            ServiceLocator.provideAttendanceRepository(context)
        )
    )

    NavHost(
        navController = navController,
        startDestination = NavRoutes.Dashboard.route
    ) {
        composable(NavRoutes.Dashboard.route) {
            val studentCount by dashboardVm.studentCount.collectAsState()
            val docCount by dashboardVm.documentCount.collectAsState()
            val attendanceCount by dashboardVm.todayAttendanceCount.collectAsState()

            DashboardScreen(
                displayName = null,
                studentCount = studentCount,
                docCount = docCount,
                attendanceCount = attendanceCount,
                onAddStudentClick = { navController.navigate(NavRoutes.AddStudent.route) },
                onStudentsClick = { navController.navigate(NavRoutes.StudentList.route) },
                onAttendanceClick = { navController.navigate(NavRoutes.Attendance.route) },
                onStatsClick = { navController.navigate(NavRoutes.Statistics.route) },
                onDocumentsClick = { navController.navigate(NavRoutes.Documents.route) },
                onLogout = { /* offline modda işlem yok */ }
            )
        }
        composable(NavRoutes.Documents.route) {
            DocumentsScreen(
                docVm = documentVm,
                onBack = { navController.navigateUp() }
            )
        }
        composable(NavRoutes.StudentList.route) {
            val students by studentVm.students.collectAsState(initial = emptyList())
            StudentListScreen(
                students = students,
                onClick = { studentId ->
                    navController.navigate(NavRoutes.StudentDetail.createRoute(studentId))
                },
                onBack = { navController.navigateUp() }
            )
        }
        composable(
            NavRoutes.StudentDetail.route,
            arguments = listOf(navArgument("studentId") { type = NavType.LongType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getLong("studentId")
            val students by studentVm.students.collectAsState(initial = emptyList())

            if (studentId != null) {
                val student = students.find { it.id == studentId }
                if (student != null) {
                    StudentDetailScreen(
                        studentId = studentId,
                        student = student,
                        trackerVm = trackerVm,
                        onBack = { navController.navigateUp() },
                        onUpdatePhoto = { photoBase64 ->
                            studentVm.updateStudent(student.copy(photoBase64 = photoBase64))
                        },
                        onDelete = { studentToDelete ->
                            studentVm.deleteStudent(studentToDelete)
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
        composable(NavRoutes.AddStudent.route) {
            AddStudentScreen(
                onBack = { navController.popBackStack() },
                onSave = { student ->
                    studentVm.addStudent(
                        student.name,
                        student.clazz,
                        student.contactInfo ?: "",
                        student.parentPhone ?: "",
                        student.photoBase64,
                        student.tcKimlikNo
                    )
                }
            )
        }
        composable(NavRoutes.Attendance.route) {
            val students by studentVm.students.collectAsState(initial = emptyList())
            AttendanceScreen(
                trackerVm = trackerVm,
                students = students,
                onBack = { navController.navigateUp() },
                onHistoryClick = { navController.navigate(NavRoutes.AttendanceHistory.route) }
            )
        }
        composable(NavRoutes.AttendanceHistory.route) {
            val students by studentVm.students.collectAsState(initial = emptyList())
            AttendanceHistoryScreen(
                trackerVm = trackerVm,
                students = students,
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.Statistics.route) {
            val students by studentVm.students.collectAsState(initial = emptyList())
            StatisticsScreen(
                students = students,
                trackerVm = trackerVm,
                onBack = { navController.navigateUp() }
            )
        }
    }
}

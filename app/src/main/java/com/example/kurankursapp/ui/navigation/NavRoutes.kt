package com.example.kurankursapp.ui.navigation

sealed class NavRoutes(val route: String) {
    object Dashboard : NavRoutes("dashboard")
    object AddStudent : NavRoutes("add_student")
    object StudentList : NavRoutes("student_list")
    object StudentDetail : NavRoutes("student_detail/{${Args.StudentId}}") {
        fun createRoute(studentId: Long) = "student_detail/$studentId"
    }
    object Attendance : NavRoutes("attendance")
    object AttendanceHistory : NavRoutes("attendance_history")
    object Statistics : NavRoutes("statistics")
    object Documents : NavRoutes("documents")

    private object Args {
        const val StudentId = "studentId"
    }
}

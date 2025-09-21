package com.example.kurankursapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurankursapp.data.entity.Attendance
import com.example.kurankursapp.data.entity.DuaProgress
import com.example.kurankursapp.data.entity.JuzProgress
import com.example.kurankursapp.data.entity.ReadingProgress
import com.example.kurankursapp.data.repository.AttendanceRepository
import com.example.kurankursapp.data.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrackerViewModel(
    app: Application,
    private val progressRepo: ProgressRepository,
    private val attendanceRepo: AttendanceRepository
) : AndroidViewModel(app) {

    fun duaList(studentId: Long): StateFlow<List<DuaProgress>> =
        progressRepo.duas(studentId).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun juzList(studentId: Long): StateFlow<List<JuzProgress>> =
        progressRepo.juzList(studentId).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun readingList(studentId: Long): StateFlow<List<ReadingProgress>> =
        progressRepo.readings(studentId).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun attendanceList(studentId: Long): StateFlow<List<Attendance>> =
        attendanceRepo.list(studentId).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun allAttendance(): StateFlow<List<Attendance>> =
        attendanceRepo.all().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addDua(studentId: Long, name: String) {
        viewModelScope.launch { progressRepo.addDua(DuaProgress(studentId = studentId, duaName = name)) }
    }

    fun toggleDua(item: DuaProgress) {
        viewModelScope.launch { progressRepo.updateDua(item.copy(learned = !item.learned)) }
    }

    fun setDuaLearned(item: DuaProgress, learned: Boolean) {
        if (item.learned == learned) return
        viewModelScope.launch { progressRepo.updateDua(item.copy(learned = learned)) }
    }

    fun addDuaWithStatus(studentId: Long, name: String, learned: Boolean) {
        viewModelScope.launch { progressRepo.addDua(DuaProgress(studentId = studentId, duaName = name, learned = learned)) }
    }

    fun addJuz(studentId: Long, number: Int) {
        viewModelScope.launch { progressRepo.addJuz(JuzProgress(studentId = studentId, juzNumber = number)) }
    }

    fun toggleJuz(item: JuzProgress) {
        viewModelScope.launch { progressRepo.updateJuz(item.copy(completed = !item.completed)) }
    }

    fun setJuzCompleted(item: JuzProgress, completed: Boolean) {
        if (item.completed == completed) return
        viewModelScope.launch { progressRepo.updateJuz(item.copy(completed = completed)) }
    }

    fun addJuzWithStatus(studentId: Long, number: Int, completed: Boolean) {
        viewModelScope.launch { progressRepo.addJuz(JuzProgress(studentId = studentId, juzNumber = number, completed = completed)) }
    }

    fun addReading(studentId: Long, type: String, targetPages: Int) {
        viewModelScope.launch { progressRepo.addReading(ReadingProgress(studentId = studentId, targetType = type, targetPages = targetPages)) }
    }

    fun addAttendance(studentId: Long, dateMillis: Long, present: Boolean) {
        viewModelScope.launch { attendanceRepo.add(Attendance(studentId = studentId, date = dateMillis, present = present)) }
    }
}

package com.example.kurankursapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurankursapp.data.entity.Attendance
import com.example.kurankursapp.data.entity.DuaProgress
import com.example.kurankursapp.data.entity.JuzProgress
import com.example.kurankursapp.data.entity.ReadingProgress
import com.example.kurankursapp.data.entity.CustomCategory
import com.example.kurankursapp.data.entity.CustomItem
import com.example.kurankursapp.data.entity.StudentItemStatus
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

    fun deleteDua(item: DuaProgress) {
        viewModelScope.launch { progressRepo.deleteDua(item) }
    }

    fun updateDuaName(item: DuaProgress, newName: String) {
        if (newName.isBlank() || item.duaName == newName) return
        viewModelScope.launch { progressRepo.updateDua(item.copy(duaName = newName)) }
    }

    fun deleteAllDuas(studentId: Long) {
        viewModelScope.launch { progressRepo.deleteAllDuasByStudent(studentId) }
    }

    fun seedDuasIfEmpty(studentId: Long, names: List<String>) {
        viewModelScope.launch { progressRepo.seedDuasIfEmpty(studentId, names) }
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

    // Custom kazanımlar (tüm öğrenciler için ortak tanımlar, öğrenciye özel durum)
    val customItems: StateFlow<List<CustomItem>> =
        progressRepo.allItems().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun studentStatuses(studentId: Long) = progressRepo.studentStatuses(studentId)

    fun addCustomItem(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch { progressRepo.addGlobalItem(title.trim()) }
    }

    fun setItemCompleted(studentId: Long, itemId: Long, completed: Boolean) {
        viewModelScope.launch { progressRepo.setItemCompleted(studentId, itemId, completed) }
    }

    fun deleteItem(item: CustomItem) {
        viewModelScope.launch { progressRepo.deleteItem(item) }
    }
}

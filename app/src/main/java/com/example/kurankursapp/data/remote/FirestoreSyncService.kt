package com.example.kurankursapp.data.remote

import com.example.kurankursapp.data.entity.Student
import com.example.kurankursapp.data.entity.Attendance
import com.example.kurankursapp.di.ServiceLocator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import android.util.Log
import java.util.Calendar
import com.example.kurankursapp.data.entity.DuaProgress
import com.example.kurankursapp.data.entity.JuzProgress
import com.example.kurankursapp.data.entity.ReadingProgress

object FirestoreSyncService {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    @Volatile private var started = false

    fun reset() {
        started = false
        Log.d("FS_SYNC", "reset: started=false")
    }

    private fun userPath(uid: String) = db.collection("users").document(uid)
    private fun studentsCol(uid: String) = userPath(uid).collection("students")
    private fun attendanceCol(uid: String) = userPath(uid).collection("attendance")
    private fun duaCol(uid: String) = userPath(uid).collection("dua_progress")
    private fun juzCol(uid: String) = userPath(uid).collection("juz_progress")
    private fun readingCol(uid: String) = userPath(uid).collection("reading_progress")

    fun pushStudent(student: Student) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val data = hashMapOf(
            "id" to student.id,
            "name" to student.name,
            "clazz" to student.clazz,
            "contactInfo" to (student.contactInfo ?: ""),
            "parentPhone" to student.parentPhone,
            "photoBase64" to (student.photoBase64 ?: ""),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        studentsCol(uid).document(student.id.toString()).set(data, SetOptions.merge())
            .addOnSuccessListener { Log.d("FS_SYNC", "Student push OK id=${student.id}") }
            .addOnFailureListener { e -> Log.e("FS_SYNC", "Student push FAIL id=${student.id}", e) }
    }

    fun pushAttendance(item: Attendance) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val data = hashMapOf(
            "id" to item.id,
            "studentId" to item.studentId,
            "date" to item.date,
            "present" to item.present,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        // Firestore doküman ID: studentId + '_' + dayStart (sabit anahtar, cihazdan bağımsız)
        val docId = "${item.studentId}_${item.date}"
        attendanceCol(uid).document(docId).set(data, SetOptions.merge())
            .addOnSuccessListener { Log.d("FS_SYNC", "Attendance push OK id=${item.id}, student=${item.studentId}") }
            .addOnFailureListener { e -> Log.e("FS_SYNC", "Attendance push FAIL id=${item.id}, student=${item.studentId}", e) }
    }

    fun startListening(context: android.content.Context) {
        if (started) {
            Log.d("FS_SYNC", "startListening: already started, skipping")
            return
        }
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            Log.w("FS_SYNC", "startListening: no user, skip")
            return
        }
        try {
            val db = ServiceLocator.provideDatabase(context)
            val studentDao = db.studentDao()
            val attendanceDao = db.attendanceDao()
            val duaDao = db.duaProgressDao()
            val juzDao = db.juzProgressDao()
            val readingDao = db.readingProgressDao()

        // Students listener
        studentsCol(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot == null) return@addSnapshotListener
            for (doc in snapshot.documents) {
                val id = (doc.getLong("id") ?: continue).toLong()
                val name = doc.getString("name") ?: continue
                val clazz = doc.getString("clazz") ?: ""
                val contactInfo = doc.getString("contactInfo")
                val parentPhone = doc.getString("parentPhone") ?: ""
                val photoBase64 = doc.getString("photoBase64")?.ifBlank { null }
                val entity = Student(id = id, name = name, clazz = clazz, contactInfo = contactInfo, parentPhone = parentPhone, photoBase64 = photoBase64)
                // Upsert
                GlobalScope.launch { studentDao.insert(entity) }
            }
        }

        // Attendance listener
        attendanceCol(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot == null) return@addSnapshotListener
            for (doc in snapshot.documents) {
                val studentId = (doc.getLong("studentId") ?: continue).toLong()
                val date = (doc.getLong("date") ?: continue)
                val present = doc.getBoolean("present") ?: false
                // Gün bazlı upsert:
                val cal = Calendar.getInstance().apply { timeInMillis = date; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
                val dayStart = cal.timeInMillis
                val dayEnd = dayStart + 24L * 60 * 60 * 1000 - 1
                GlobalScope.launch {
                    val existing = attendanceDao.findByStudentOnDay(studentId, dayStart, dayEnd)
                    if (existing != null) {
                        attendanceDao.update(existing.copy(present = present, date = dayStart))
                    } else {
                        attendanceDao.insert(Attendance(studentId = studentId, date = dayStart, present = present))
                    }
                }
            }
        }

        // Dua listener
        duaCol(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot == null) return@addSnapshotListener
            for (doc in snapshot.documents) {
                val id = (doc.getLong("id") ?: continue).toLong()
                val studentId = (doc.getLong("studentId") ?: continue).toLong()
                val name = doc.getString("duaName") ?: continue
                val learned = doc.getBoolean("learned") ?: false
                val repeat = (doc.getLong("repeatCount") ?: 0L).toInt()
                val entity = DuaProgress(id = id, studentId = studentId, duaName = name, learned = learned, repeatCount = repeat)
                GlobalScope.launch { duaDao.insert(entity) }
            }
        }

        // Juz listener
        juzCol(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot == null) return@addSnapshotListener
            for (doc in snapshot.documents) {
                val id = (doc.getLong("id") ?: continue).toLong()
                val studentId = (doc.getLong("studentId") ?: continue).toLong()
                val number = (doc.getLong("juzNumber") ?: continue).toInt()
                val completed = doc.getBoolean("completed") ?: false
                val notes = doc.getString("notes")
                val entity = JuzProgress(id = id, studentId = studentId, juzNumber = number, completed = completed, notes = notes)
                GlobalScope.launch { juzDao.insert(entity) }
            }
        }

        // Reading listener
        readingCol(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot == null) return@addSnapshotListener
            for (doc in snapshot.documents) {
                val id = (doc.getLong("id") ?: continue).toLong()
                val studentId = (doc.getLong("studentId") ?: continue).toLong()
                val targetType = doc.getString("targetType") ?: continue
                val pages = (doc.getLong("targetPages") ?: continue).toInt()
                val entity = ReadingProgress(id = id, studentId = studentId, targetType = targetType, targetPages = pages)
                GlobalScope.launch { readingDao.insert(entity) }
            }
        }
            started = true
            Log.d("FS_SYNC", "startListening: listeners attached")
        } catch (e: Exception) {
            Log.e("FS_SYNC", "startListening error", e)
        }
    }

    // Push helpers for progress
    fun pushDua(item: DuaProgress) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val data = hashMapOf(
            "id" to item.id,
            "studentId" to item.studentId,
            "duaName" to item.duaName,
            "learned" to item.learned,
            "repeatCount" to item.repeatCount,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        duaCol(uid).document(item.id.toString()).set(data, SetOptions.merge())
            .addOnSuccessListener { Log.d("FS_SYNC", "Dua push OK id=${item.id}") }
            .addOnFailureListener { e -> Log.e("FS_SYNC", "Dua push FAIL id=${item.id}", e) }
    }

    fun pushJuz(item: JuzProgress) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val data = hashMapOf(
            "id" to item.id,
            "studentId" to item.studentId,
            "juzNumber" to item.juzNumber,
            "completed" to item.completed,
            "notes" to (item.notes ?: ""),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        juzCol(uid).document(item.id.toString()).set(data, SetOptions.merge())
            .addOnSuccessListener { Log.d("FS_SYNC", "Juz push OK id=${item.id}") }
            .addOnFailureListener { e -> Log.e("FS_SYNC", "Juz push FAIL id=${item.id}", e) }
    }

    fun pushReading(item: ReadingProgress) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val data = hashMapOf(
            "id" to item.id,
            "studentId" to item.studentId,
            "targetType" to item.targetType,
            "targetPages" to item.targetPages,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        readingCol(uid).document(item.id.toString()).set(data, SetOptions.merge())
            .addOnSuccessListener { Log.d("FS_SYNC", "Reading push OK id=${item.id}") }
            .addOnFailureListener { e -> Log.e("FS_SYNC", "Reading push FAIL id=${item.id}", e) }
    }
}

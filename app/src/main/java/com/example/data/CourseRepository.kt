package com.example.data

import com.example.model.Course
import com.example.model.CourseEnrollment
import com.example.model.CourseEnrollmentStatus
import com.example.model.UserProfile
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CourseRepository(
    private val db: FirebaseFirestore
) {
    private val coursesCol get() = db.collection("courses")

    fun observeCourses(): Flow<Result<List<Course>>> = callbackFlow {
        val registration = coursesCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "courses")
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .orEmpty()
                trySend(Result.success(list))
            }
        awaitClose { registration.remove() }
    }

    fun observeMyEnrolledCourseIds(uid: String): Flow<Set<String>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptySet())
            awaitClose {}
            return@callbackFlow
        }
        val registration = db.collection("users")
            .document(uid)
            .collection("course_enrollments")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "users/$uid/course_enrollments")
                    trySend(emptySet())
                    return@addSnapshotListener
                }
                val ids = snapshot?.documents
                    ?.map { it.id }
                    ?.toSet()
                    .orEmpty()
                trySend(ids)
            }
        awaitClose { registration.remove() }
    }

    fun observeCourseEnrollments(courseId: String): Flow<Result<List<CourseEnrollment>>> = callbackFlow {
        if (courseId.isBlank()) {
            trySend(Result.success(emptyList()))
            awaitClose {}
            return@callbackFlow
        }
        val registration = coursesCol
            .document(courseId)
            .collection("enrollments")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "courses/$courseId/enrollments")
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(CourseEnrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .orEmpty()
                trySend(Result.success(list))
            }
        awaitClose { registration.remove() }
    }

    suspend fun createCourse(course: Course, creatorUid: String): Result<String> {
        return try {
            val docRef = coursesCol.document()
            val payload = hashMapOf(
                "title" to course.title.trim().take(120),
                "subject" to course.subject.trim().take(60),
                "cohortKey" to course.cohortKey.trim().ifBlank { "ALL" }.take(80),
                "instructorName" to course.instructorName.trim().take(90),
                "description" to course.description.trim().take(1500),
                "scheduleText" to course.scheduleText.trim().take(120),
                "durationText" to course.durationText.trim().take(80),
                "mode" to course.modeEnum().name,
                "priceLabel" to course.priceLabel.trim().ifBlank { "مجانية" }.take(40),
                "accentTheme" to course.accentEnum().name,
                "coverImageBase64" to course.coverImageBase64.trim().take(220_000),
                "maxSeats" to course.maxSeats.coerceIn(0L, 5000L),
                "enrolledCount" to 0L,
                "openForRegistration" to course.openForRegistration,
                "createdBy" to creatorUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "courses")
            Result.failure(e)
        }
    }

    suspend fun updateCourse(course: Course): Result<Unit> {
        if (course.id.isBlank()) return Result.failure(IllegalArgumentException("Missing course id"))
        return try {
            val updates = hashMapOf<String, Any>(
                "title" to course.title.trim().take(120),
                "subject" to course.subject.trim().take(60),
                "cohortKey" to course.cohortKey.trim().ifBlank { "ALL" }.take(80),
                "instructorName" to course.instructorName.trim().take(90),
                "description" to course.description.trim().take(1500),
                "scheduleText" to course.scheduleText.trim().take(120),
                "durationText" to course.durationText.trim().take(80),
                "mode" to course.modeEnum().name,
                "priceLabel" to course.priceLabel.trim().ifBlank { "مجانية" }.take(40),
                "accentTheme" to course.accentEnum().name,
                "coverImageBase64" to course.coverImageBase64.trim().take(220_000),
                "maxSeats" to course.maxSeats.coerceIn(0L, 5000L),
                "openForRegistration" to course.openForRegistration,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            coursesCol.document(course.id).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "courses/${course.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleCourseOpen(courseId: String, open: Boolean): Result<Unit> {
        return try {
            coursesCol.document(courseId).update(
                mapOf(
                    "openForRegistration" to open,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "courses/$courseId")
            Result.failure(e)
        }
    }

    suspend fun deleteCourse(courseId: String): Result<Unit> {
        return try {
            val enrollmentsSnap = coursesCol.document(courseId).collection("enrollments").get().await()
            val batch = db.batch()
            enrollmentsSnap.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.delete(coursesCol.document(courseId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "courses/$courseId")
            Result.failure(e)
        }
    }

    suspend fun updateEnrollmentStatus(
        courseId: String,
        studentUid: String,
        status: CourseEnrollmentStatus
    ): Result<Unit> {
        return try {
            coursesCol.document(courseId)
                .collection("enrollments")
                .document(studentUid)
                .update("status", status.name)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "courses/$courseId/enrollments/$studentUid")
            Result.failure(e)
        }
    }

    suspend fun enrollInCourse(
        course: Course,
        user: UserProfile,
        phoneNumber: String,
        note: String
    ): Result<Unit> {
        if (course.id.isBlank() || user.uid.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid course or user"))
        }
        return try {
            val courseRef = coursesCol.document(course.id)
            val enrollmentRef = courseRef.collection("enrollments").document(user.uid)
            val userMirrorRef = db.collection("users")
                .document(user.uid)
                .collection("course_enrollments")
                .document(course.id)

            val enrollmentPayload = hashMapOf(
                "courseId" to course.id,
                "userId" to user.uid,
                "studentName" to user.fullName.ifBlank { "تلميذ MIMO DZ" }.take(90),
                "studentShortId" to user.shortId.ifBlank { "DZ-0000" }.take(16),
                "wilayaName" to user.wilayaName.take(60),
                "cohortKey" to user.cohortKey.take(80),
                "phoneNumber" to phoneNumber.trim().take(30),
                "note" to note.trim().take(300),
                "status" to CourseEnrollmentStatus.REGISTERED.name,
                "createdAt" to FieldValue.serverTimestamp()
            )
            val mirrorPayload = hashMapOf(
                "courseId" to course.id,
                "userId" to user.uid,
                "createdAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(enrollmentRef, enrollmentPayload)
            batch.set(userMirrorRef, mirrorPayload)
            batch.update(
                courseRef,
                mapOf(
                    "enrolledCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "courses/${course.id}/enrollments/${user.uid}")
            Result.failure(e)
        }
    }

    suspend fun cancelEnrollment(courseId: String, uid: String): Result<Unit> {
        if (courseId.isBlank() || uid.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid course or user"))
        }
        return try {
            val courseRef = coursesCol.document(courseId)
            val enrollmentRef = courseRef.collection("enrollments").document(uid)
            val userMirrorRef = db.collection("users")
                .document(uid)
                .collection("course_enrollments")
                .document(courseId)

            val batch = db.batch()
            batch.delete(enrollmentRef)
            batch.delete(userMirrorRef)
            batch.update(
                courseRef,
                mapOf(
                    "enrolledCount" to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "courses/$courseId/enrollments/$uid")
            Result.failure(e)
        }
    }
}

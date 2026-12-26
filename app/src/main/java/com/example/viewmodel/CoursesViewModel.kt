package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CourseRepository
import com.example.data.formatFirestoreUserMessage
import com.example.model.Course
import com.example.model.CourseEnrollment
import com.example.model.CourseEnrollmentStatus
import com.example.model.UiState
import com.example.model.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CoursesViewModel(
    private val repository: CourseRepository
) : ViewModel() {

    private val _coursesState = MutableStateFlow<UiState<List<Course>>>(UiState.Loading)
    val coursesState: StateFlow<UiState<List<Course>>> = _coursesState.asStateFlow()

    private val _enrolledCourseIds = MutableStateFlow<Set<String>>(emptySet())
    val enrolledCourseIds: StateFlow<Set<String>> = _enrolledCourseIds.asStateFlow()

    private val _enrollmentsState = MutableStateFlow<UiState<List<CourseEnrollment>>>(UiState.Success(emptyList()))
    val enrollmentsState: StateFlow<UiState<List<CourseEnrollment>>> = _enrollmentsState.asStateFlow()

    private val _selectedCohortFilter = MutableStateFlow("ALL")
    val selectedCohortFilter: StateFlow<String> = _selectedCohortFilter.asStateFlow()

    private val _selectedSubjectFilter = MutableStateFlow<String?>(null)
    val selectedSubjectFilter: StateFlow<String?> = _selectedSubjectFilter.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var coursesJob: Job? = null
    private var myEnrollmentsJob: Job? = null
    private var activeCourseEnrollmentsJob: Job? = null
    private var initializedForUid: String? = null

    fun start(user: UserProfile, isAdmin: Boolean) {
        if (initializedForUid == user.uid && coursesJob?.isActive == true) return
        initializedForUid = user.uid
        // Default students to their own cohort so courses are immediately organized for them
        _selectedCohortFilter.value = if (!user.isTeacherRole && !isAdmin && user.cohortKey.isNotBlank()) {
            user.cohortKey
        } else {
            "ALL"
        }

        coursesJob?.cancel()
        coursesJob = viewModelScope.launch {
            _coursesState.value = UiState.Loading
            repository.observeCourses().collect { result ->
                result.onSuccess { courses ->
                    _coursesState.value = UiState.Success(courses)
                }.onFailure { err ->
                    _coursesState.value = UiState.Error(
                        formatFirestoreUserMessage(err, "تعذّر تحميل الدورات حالياً")
                    )
                }
            }
        }

        myEnrollmentsJob?.cancel()
        myEnrollmentsJob = viewModelScope.launch {
            repository.observeMyEnrolledCourseIds(user.uid).collect { ids ->
                _enrolledCourseIds.value = ids
            }
        }
    }

    fun selectCohortFilter(cohortKey: String) {
        _selectedCohortFilter.value = cohortKey.ifBlank { "ALL" }
    }

    fun selectSubjectFilter(subject: String?) {
        _selectedSubjectFilter.value = subject?.takeIf { it.isNotBlank() }
    }

    fun watchCourseEnrollments(courseId: String) {
        activeCourseEnrollmentsJob?.cancel()
        if (courseId.isBlank()) {
            _enrollmentsState.value = UiState.Success(emptyList())
            return
        }
        activeCourseEnrollmentsJob = viewModelScope.launch {
            _enrollmentsState.value = UiState.Loading
            repository.observeCourseEnrollments(courseId).collect { result ->
                result.onSuccess { list ->
                    _enrollmentsState.value = UiState.Success(list)
                }.onFailure { err ->
                    _enrollmentsState.value = UiState.Error(
                        formatFirestoreUserMessage(err, "تعذّر جلب قائمة المسجّلين")
                    )
                }
            }
        }
    }

    fun stopWatchingEnrollments() {
        activeCourseEnrollmentsJob?.cancel()
        activeCourseEnrollmentsJob = null
    }

    fun clearMessage() {
        _message.value = null
    }

    fun enrollInCourse(
        course: Course,
        user: UserProfile,
        phoneNumber: String,
        note: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_busy.value) return
        if (!course.openForRegistration) {
            _message.value = "التسجيل في هذه الدورة مغلق حالياً."
            return
        }
        if (course.isFull()) {
            _message.value = "عذراً، اكتمل عدد المقاعد المتاحة في هذه الدورة."
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val res = repository.enrollInCourse(course, user, phoneNumber, note)
            _busy.value = false
            res.onSuccess {
                _message.value = "تم تسجيلك بنجاح في دورة «${course.title}»"
                onSuccess()
            }.onFailure { err ->
                _message.value = formatFirestoreUserMessage(err, "تعذّر إتمام التسجيل، حاول مجدداً")
            }
        }
    }

    fun cancelEnrollment(course: Course, uid: String, onSuccess: () -> Unit = {}) {
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            val res = repository.cancelEnrollment(course.id, uid)
            _busy.value = false
            res.onSuccess {
                _message.value = "تم إلغاء تسجيلك من دورة «${course.title}»"
                onSuccess()
            }.onFailure { err ->
                _message.value = formatFirestoreUserMessage(err, "تعذّر إلغاء التسجيل")
            }
        }
    }

    fun createCourse(course: Course, creatorUid: String, onSuccess: () -> Unit = {}) {
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            val res = repository.createCourse(course, creatorUid)
            _busy.value = false
            res.onSuccess {
                _message.value = "تمت إضافة الدورة بنجاح وأصبحت متاحة للتلاميذ"
                onSuccess()
            }.onFailure { err ->
                _message.value = formatFirestoreUserMessage(err, "تعذّر إضافة الدورة")
            }
        }
    }

    fun updateCourse(course: Course, onSuccess: () -> Unit = {}) {
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            val res = repository.updateCourse(course)
            _busy.value = false
            res.onSuccess {
                _message.value = "تم تحديث بيانات الدورة بنجاح"
                onSuccess()
            }.onFailure { err ->
                _message.value = formatFirestoreUserMessage(err, "تعذّر تحديث الدورة")
            }
        }
    }

    fun toggleCourseOpen(course: Course) {
        if (_busy.value) return
        val next = !course.openForRegistration
        viewModelScope.launch {
            _busy.value = true
            val res = repository.toggleCourseOpen(course.id, next)
            _busy.value = false
            res.onSuccess {
                _message.value = if (next) "تم فتح التسجيل في الدورة" else "تم إغلاق التسجيل في الدورة"
            }.onFailure { err ->
                _message.value = formatFirestoreUserMessage(err, "تعذّر تغيير حالة التسجيل")
            }
        }
    }

    fun deleteCourse(courseId: String) {
        if (_busy.value) return
        viewModelScope.launch {
            _busy.value = true
            val res = repository.deleteCourse(courseId)
            _busy.value = false
            res.onSuccess {
                _message.value = "تم حذف الدورة"
            }.onFailure { err ->
                _message.value = formatFirestoreUserMessage(err, "تعذّر حذف الدورة")
            }
        }
    }

    fun updateEnrollmentStatus(courseId: String, studentUid: String, status: CourseEnrollmentStatus) {
        viewModelScope.launch {
            val res = repository.updateEnrollmentStatus(courseId, studentUid, status)
            res.onSuccess {
                _message.value = "تم تحديث حالة الطالب إلى: ${status.labelAr}"
            }.onFailure { err ->
                _message.value = formatFirestoreUserMessage(err, "تعذّر تحديث حالة الطالب")
            }
        }
    }
}

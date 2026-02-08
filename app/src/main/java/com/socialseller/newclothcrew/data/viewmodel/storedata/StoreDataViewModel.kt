package com.socialseller.newclothcrew.data.viewmodel.storedata

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.newclothcrew.data.networkstate.Resource
import com.socialseller.newclothcrew.data.repository.storedata.StoreDataRepositories
import com.socialseller.newclothcrew.model.appointments.AppointmentRequest
import com.socialseller.newclothcrew.model.appointments.AppointmentResponse
import com.socialseller.newclothcrew.model.globalbrand.StoreDataResponse
import com.socialseller.newclothcrew.model.notitfication.NotificationData
import com.socialseller.newclothcrew.model.notitfication.NotificationResponse
import com.socialseller.newclothcrew.model.notitfication.NotificationsUI
import com.socialseller.newclothcrew.model.review.CreateReviewRequest
import com.socialseller.newclothcrew.model.review.CreateReviewResponse
import com.socialseller.newclothcrew.utility.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

@HiltViewModel
class StoreDataViewModel @Inject constructor(
    private val dataStoreRepository: StoreDataRepositories
) : ViewModel() {
    private val _storeData = MutableLiveData<Resource<StoreDataResponse>>()
    val storeData: LiveData<Resource<StoreDataResponse>> = _storeData

    fun storeData() {
        viewModelScope.launch {
            _storeData.postValue(Resource.Loading)
            val result = dataStoreRepository.getStoreGlobal()
            _storeData.postValue(
                result.fold(
                    onSuccess = { Resource.Success(it) },
                    onFailure = { Resource.Error(it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _appointment = MutableLiveData<Event<Resource<AppointmentResponse>>>()
    val appointment: LiveData<Event<Resource<AppointmentResponse>>> = _appointment

    fun appointment(appointmentRequest: AppointmentRequest) {//btnBookAppointment
        viewModelScope.launch {
            _appointment.postValue(Event(Resource.Loading))
            val result = dataStoreRepository.appointment(appointmentRequest)
            _appointment.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }

    private val _createReview = MutableLiveData<Event<Resource<CreateReviewResponse>>>()
    val createReview: LiveData<Event<Resource<CreateReviewResponse>>> = _createReview

    fun createReview(createReviewRequest: CreateReviewRequest) {//btnBookAppointment
        viewModelScope.launch {
            _createReview.postValue(Event(Resource.Loading))
            val result = dataStoreRepository.createReview(createReviewRequest)
            _createReview.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }

    private val _getNotification = MutableLiveData<Event<Resource<NotificationResponse>>>()
    val getNotification: LiveData<Event<Resource<NotificationResponse>>> = _getNotification

    fun getNotification() {//btnBookAppointment
        viewModelScope.launch {
            _getNotification.postValue(Event(Resource.Loading))
            val result = dataStoreRepository.getNotification()
            _getNotification.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }
private val _myAppNotification = MutableLiveData<Event<Resource<NotificationResponse>>>()
    val myAppNotification: LiveData<Event<Resource<NotificationResponse>>> = _myAppNotification

    fun myAppNotification() {//btnBookAppointment
        viewModelScope.launch {
            _myAppNotification.postValue(Event(Resource.Loading))
            val result = dataStoreRepository.myAppNotification()
            _myAppNotification.postValue(
                Event(
                    result.fold(
                        onSuccess = { Resource.Success(it) },
                        onFailure = { Resource.Error(it.message ?: "Unknown error") }
                    )
                )
            )
        }
    }

    private val _mergedNotifications = MutableLiveData<List<NotificationsUI>>()
    val mergedNotifications: LiveData<List<NotificationsUI>> = _mergedNotifications

    fun loadAllNotifications() {
        viewModelScope.launch {

            var userNotifications: List<NotificationData>? = null
            var appNotifications: List<NotificationData>? = null

            // 1. Call user notifications
            getNotification()
            getNotification.observeForever { event ->
                event.getContentIfNotHandled()?.let { resource ->
                    if (resource is Resource.Success) {
                        userNotifications = resource.data.data
                        mergeIfReady(userNotifications, appNotifications)
                    }
                }
            }

            // 2. Call app notifications
            myAppNotification()
            myAppNotification.observeForever { event ->
                event.getContentIfNotHandled()?.let { resource ->
                    if (resource is Resource.Success) {
                        appNotifications = resource.data.data
                        mergeIfReady(userNotifications, appNotifications)
                    }
                }
            }
        }
    }

    private fun mergeIfReady(
        user: List<NotificationData>?,
        app: List<NotificationData>?
    ) {
        if (user == null || app == null) return  // Wait until both finish

        val merged = (user + app)
            .map { item ->
                val formatted = formatDate(item.createdAt)
                NotificationsUI(
                    title = item.title,
                    body = item.description,
                    createdAt = formatted,
                    originalDate = item.createdAt,
                    isNew = isNewNotification(item.createdAt)  // 🔥 highlight based on time
                )
            }
            .sortedByDescending { parseDate(it.originalDate ) }

        _mergedNotifications.postValue(merged)
    }

    private fun parseDate(date: String): Long {
        return try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                .parse(date)?.time ?: 0
        } catch (e: Exception) {
            0
        }
    }
    private fun formatDate(input: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val date = inputFormat.parse(input)

            val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            outputFormat.timeZone = TimeZone.getDefault()

            outputFormat.format(date!!)
        } catch (e: Exception) {
            input // fallback if parsing fails
        }
    }

    private fun isNewNotification(originalDate: String): Boolean {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val date = inputFormat.parse(originalDate) ?: return false
            val now = System.currentTimeMillis()

            val diff = now - date.time

            // New if within last 24 hours
            diff < 24 * 60 * 60 * 1000

        } catch (e: Exception) {
            false
        }
    }


}
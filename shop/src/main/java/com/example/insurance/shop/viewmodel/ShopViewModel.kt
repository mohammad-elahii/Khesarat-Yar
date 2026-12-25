package com.example.insurance.shop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insurance.shop.data.model.IncomingRequest
import com.example.insurance.shop.data.model.IncomingRequestFilter
import com.example.insurance.shop.data.model.IncomingRequestStatus
import com.example.insurance.shop.data.model.ReserveFilter
import com.example.insurance.shop.data.model.ShopNotification
import com.example.insurance.shop.data.model.ShopProfile
import com.example.insurance.shop.data.model.ShopReserve
import com.example.insurance.shop.data.repository.InMemoryShopRepository
import com.example.insurance.shop.data.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ShopViewModel(
    private val repository: ShopRepository = InMemoryShopRepository()
) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _requestFilter = MutableStateFlow(IncomingRequestFilter.ALL)
    val requestFilter: StateFlow<IncomingRequestFilter> = _requestFilter.asStateFlow()

    private val _reserveFilter = MutableStateFlow(ReserveFilter.ALL)
    val reserveFilter: StateFlow<ReserveFilter> = _reserveFilter.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val profile: StateFlow<ShopProfile> = repository.profile
    val allRequests: StateFlow<List<IncomingRequest>> = repository.requests
    val allReserves: StateFlow<List<ShopReserve>> = repository.reserves
    val notifications: StateFlow<List<ShopNotification>> = repository.notifications

    val filteredRequests: StateFlow<List<IncomingRequest>> = combine(
        repository.requests,
        _searchQuery,
        _requestFilter
    ) { requests, query, filter ->
        val normalizedQuery = query.trim().lowercase()
        requests.filter { req ->
            val matchesFilter = when (filter) {
                IncomingRequestFilter.ALL -> req.status != IncomingRequestStatus.DECLINED
                IncomingRequestFilter.NEW -> req.status == IncomingRequestStatus.NEW
                IncomingRequestFilter.OFFER_SENT -> req.status == IncomingRequestStatus.OFFER_SENT
                IncomingRequestFilter.EMERGENCY -> req.isEmergency && req.status != IncomingRequestStatus.DECLINED
            }
            val matchesSearch = normalizedQuery.isEmpty() ||
                req.title.lowercase().contains(normalizedQuery) ||
                req.carType.lowercase().contains(normalizedQuery) ||
                req.customerName.lowercase().contains(normalizedQuery) ||
                req.city.lowercase().contains(normalizedQuery)
            matchesFilter && matchesSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = repository.requests.value
    )

    val filteredReserves: StateFlow<List<ShopReserve>> = combine(
        repository.reserves,
        _reserveFilter
    ) { reserves, filter ->
        when (filter) {
            ReserveFilter.ALL -> reserves
            ReserveFilter.UNPAID -> reserves.filter { !it.isPaid }
            ReserveFilter.PAID -> reserves.filter { it.isPaid }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = repository.reserves.value
    )

    val unreadNotificationCount: StateFlow<Int> = repository.notifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.notifications.value.count { !it.isRead }
        )

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onRequestFilterSelected(filter: IncomingRequestFilter) {
        _requestFilter.value = filter
    }

    fun onReserveFilterSelected(filter: ReserveFilter) {
        _reserveFilter.value = filter
    }

    fun sendOffer(requestId: String, priceToman: Long, estimatedDays: Int, note: String) {
        repository.sendOffer(requestId, priceToman, estimatedDays, note)
        _snackbarMessage.value = "پیشنهاد قیمت با موفقیت ارسال شد"
    }

    fun declineRequest(requestId: String) {
        repository.declineRequest(requestId)
        _snackbarMessage.value = "درخواست رد شد"
    }

    fun markReservePaid(reserveId: String) {
        repository.markReservePaid(reserveId)
        _snackbarMessage.value = "تسویه حساب رزرو ثبت شد"
    }

    fun markReserveCompleted(reserveId: String) {
        repository.markReserveCompleted(reserveId)
        _snackbarMessage.value = "سفارش به عنوان تکمیل‌شده ثبت شد"
    }

    fun markNotificationRead(notificationId: String) {
        repository.markNotificationAsRead(notificationId)
    }

    fun markAllNotificationsRead() {
        repository.markAllNotificationsAsRead()
        _snackbarMessage.value = "همه اعلان‌ها خوانده شدند"
    }

    fun updateProfile(updated: ShopProfile) {
        repository.updateProfile(updated)
        _snackbarMessage.value = "اطلاعات کلینیک به‌روزرسانی شد"
    }

    fun consumeSnackbarMessage() {
        _snackbarMessage.value = null
    }
}

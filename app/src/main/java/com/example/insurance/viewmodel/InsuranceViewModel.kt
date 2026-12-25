package com.example.insurance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insurance.data.model.AccountDetail
import com.example.insurance.data.model.NotificationItem
import com.example.insurance.data.model.RepairRequest
import com.example.insurance.data.model.RequestFilter
import com.example.insurance.data.model.Shop
import com.example.insurance.data.model.SortOption
import com.example.insurance.data.model.Tag
import com.example.insurance.data.repository.InMemoryInsuranceRepository
import com.example.insurance.data.repository.InsuranceRepository
import com.example.insurance.util.PersianDateUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

class InsuranceViewModel(
    private val repository: InsuranceRepository = InMemoryInsuranceRepository()
) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTag = MutableStateFlow<Tag?>(null)
    val selectedTag: StateFlow<Tag?> = _selectedTag.asStateFlow()

    private val _selectedSortOption = MutableStateFlow(SortOption.CLOSEST)
    val selectedSortOption: StateFlow<SortOption> = _selectedSortOption.asStateFlow()

    private val _requestFilter = MutableStateFlow(RequestFilter.ALL)
    val requestFilter: StateFlow<RequestFilter> = _requestFilter.asStateFlow()

    private val _draftShopName = MutableStateFlow<String?>(null)
    val draftShopName: StateFlow<String?> = _draftShopName.asStateFlow()

    private val _draftLocation = MutableStateFlow<String?>(null)
    val draftLocation: StateFlow<String?> = _draftLocation.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _highlightedRequestId = MutableStateFlow<String?>(null)
    val highlightedRequestId: StateFlow<String?> = _highlightedRequestId.asStateFlow()

    val filteredShops: StateFlow<List<Shop>> = combine(
        repository.shops,
        _searchQuery,
        _selectedTag,
        _selectedSortOption
    ) { shops, query, tag, sortOption ->
        val normalizedQuery = query.trim().lowercase()
        val filtered = shops.filter { shop ->
            val matchesTag = tag == null || tag in shop.tags
            val matchesSearch = normalizedQuery.isEmpty() ||
                shop.name.lowercase().contains(normalizedQuery) ||
                shop.location.lowercase().contains(normalizedQuery) ||
                shop.tags.any { it.displayName.lowercase().contains(normalizedQuery) }
            matchesTag && matchesSearch
        }
        when (sortOption) {
            SortOption.SUGGESTION -> filtered.sortedWith(
                compareByDescending<Shop> { it.validated }
                    .thenByDescending { it.rating }
                    .thenBy { it.distance }
            )
            SortOption.CLOSEST -> filtered.sortedBy { it.distance }
            SortOption.RATING -> filtered.sortedByDescending { it.rating }
            SortOption.MOST_JOBS -> filtered.sortedByDescending { it.jobs }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = repository.shops.value.sortedBy { it.distance }
    )

    val allRequests: StateFlow<List<RepairRequest>> = repository.requests

    val filteredRequests: StateFlow<List<RepairRequest>> = combine(
        repository.requests,
        _requestFilter
    ) { requests, filter ->
        when (filter) {
            RequestFilter.ALL -> requests
            RequestFilter.PENDING -> requests.filter { !it.isCompleted }
            RequestFilter.DONE -> requests.filter { it.isCompleted }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = repository.requests.value
    )

    val notifications: StateFlow<List<NotificationItem>> = repository.notifications

    val unreadNotificationCount: StateFlow<Int> = repository.notifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.notifications.value.count { !it.isRead }
        )

    val account: StateFlow<AccountDetail> = repository.account

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onTagSelected(tag: Tag?) {
        _selectedTag.value = if (_selectedTag.value == tag) null else tag
    }

    fun onSortOptionSelected(option: SortOption) {
        _selectedSortOption.value = option
    }

    fun onRequestFilterSelected(filter: RequestFilter) {
        _requestFilter.value = filter
    }

    fun getShopById(shopId: Int): Shop? = repository.getShopById(shopId)

    fun prefillRequestForShop(shop: Shop) {
        _draftShopName.value = shop.name
        _draftLocation.value = shop.location
    }

    fun clearRequestDraft() {
        _draftShopName.value = null
        _draftLocation.value = null
    }

    fun submitRequest(
        info: String,
        carType: String,
        color: String,
        location: String,
        description: String,
        isEmergency: Boolean,
        imageUris: List<String> = emptyList()
    ) {
        val newId = UUID.randomUUID().toString()
        val newRequest = RepairRequest(
            id = newId,
            info = info.trim(),
            carType = carType.trim(),
            color = color.trim(),
            location = location.trim(),
            date = PersianDateUtil.todayJalali(),
            description = description.trim().ifBlank { "بدون توضیحات" },
            isCompleted = false,
            isEmergency = isEmergency,
            offersCount = 0,
            targetShopName = _draftShopName.value,
            imageUris = imageUris
        )
        repository.addRequest(newRequest)
        _highlightedRequestId.value = newId
        _requestFilter.value = RequestFilter.ALL
        clearRequestDraft()
        _snackbarMessage.value = "درخواست شما با موفقیت ثبت شد"
    }

    fun markNotificationRead(notificationId: String) {
        repository.markNotificationAsRead(notificationId)
    }

    fun markAllNotificationsRead() {
        repository.markAllNotificationsAsRead()
        _snackbarMessage.value = "همه اعلان‌ها خوانده شدند"
    }

    fun updateAccount(updatedAccount: AccountDetail) {
        repository.updateAccount(updatedAccount)
        _snackbarMessage.value = "اطلاعات حساب کاربری به‌روزرسانی شد"
    }

    fun consumeSnackbarMessage() {
        _snackbarMessage.value = null
    }

    fun clearHighlightedRequest() {
        _highlightedRequestId.value = null
    }
}

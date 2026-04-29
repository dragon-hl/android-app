package com.bitalong.ui.password

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bitalong.data.local.entity.CategoryEntity
import com.bitalong.data.repo.CategoryRepository
import com.bitalong.data.repo.PasswordItem
import com.bitalong.data.repo.PasswordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PasswordViewModel(
    private val repository: PasswordRepository,
    categoryRepository: CategoryRepository
) : ViewModel() {
    private val queryState = MutableStateFlow("")
    private val categoryState = MutableStateFlow<Long?>(null)

    var searchQuery by mutableStateOf("")
        private set
    var selectedCategoryId by mutableStateOf<Long?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    val categories: StateFlow<List<CategoryEntity>> = categoryRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val items: StateFlow<List<PasswordItem>> = combine(queryState, categoryState) { q, c -> q to c }
        .flatMapLatest { (query, categoryId) -> repository.observeItems(query, categoryId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchChange(value: String) {
        searchQuery = value
        queryState.value = value
    }

    fun onCategorySelected(categoryId: Long?) {
        selectedCategoryId = categoryId
        categoryState.value = categoryId
    }

    suspend fun loadForEdit(id: Long): PasswordItem? = repository.getById(id)

    fun save(
        id: Long,
        categoryId: Long?,
        account: String,
        password: String,
        website: String = "",
        hint: String = "",
        note: String = "",
        createdAt: Long = System.currentTimeMillis()
    ): Boolean {
        if (categoryId == null) {
            error = "请选择分类"
            return false
        }
        if (account.trim().isEmpty()) {
            error = "账号为必填"
            return false
        }
        if (password.isEmpty()) {
            error = "密码为必填"
            return false
        }
        error = null
        viewModelScope.launch {
            repository.insertOrUpdate(
                PasswordItem(
                    id = id,
                    categoryId = categoryId,
                    account = account,
                    password = password,
                    website = website.trim(),
                    hint = hint.trim(),
                    note = note.trim(),
                    createdAt = createdAt,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        return true
    }

    fun delete(item: PasswordItem) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }
}

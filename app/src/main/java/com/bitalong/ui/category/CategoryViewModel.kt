package com.bitalong.ui.category

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bitalong.data.local.entity.CategoryEntity
import com.bitalong.data.repo.CategoryRepository
import com.bitalong.data.repo.PasswordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val categoryRepository: CategoryRepository,
    private val passwordRepository: PasswordRepository
) : ViewModel() {
    var inputName by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
        private set

    val categories: StateFlow<List<CategoryEntity>> = categoryRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            categoryRepository.seedDefaultsIfNeeded()
        }
    }

    fun onInputNameChanged(value: String) {
        inputName = value
        error = null
    }

    fun addCategory() {
        val name = inputName.trim()
        if (name.isEmpty()) {
            error = "分类名称不能为空"
            return
        }
        viewModelScope.launch {
            categoryRepository.addCategory(name)
            inputName = ""
        }
    }

    fun renameCategory(category: CategoryEntity, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) {
            error = "分类名称不能为空"
            return
        }
        viewModelScope.launch {
            categoryRepository.updateCategory(category.copy(name = clean))
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        if (category.isDefault) {
            error = "默认分类不能删除"
            return
        }
        viewModelScope.launch {
            val target = categories.value.firstOrNull { it.isDefault } ?: return@launch
            passwordRepository.reassignCategory(category.id, target.id)
            categoryRepository.deleteCategory(category)
        }
    }
}

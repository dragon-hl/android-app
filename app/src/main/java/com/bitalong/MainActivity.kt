package com.bitalong

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bitalong.data.local.entity.CategoryEntity
import com.bitalong.data.repo.PasswordItem
import com.bitalong.ui.AppContainer
import com.bitalong.ui.category.CategoryScreen
import com.bitalong.ui.category.CategoryViewModel
import com.bitalong.ui.detail.PasswordDetailScreen
import com.bitalong.ui.lock.LockViewModel
import com.bitalong.ui.lock.SetupPinScreen
import com.bitalong.ui.lock.VerifyPinScreen
import com.bitalong.ui.password.PasswordEditScreen
import com.bitalong.ui.password.PasswordListScreen
import com.bitalong.ui.password.PasswordViewModel
import com.bitalong.ui.security.SecurityCenterScreen
import com.bitalong.ui.theme.BitalongTheme

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer

    private val lockViewModel by viewModels<LockViewModel> {
        vmFactory { LockViewModel(appContainer.pinManager) }
    }
    private val categoryViewModel by viewModels<CategoryViewModel> {
        vmFactory { CategoryViewModel(appContainer.categoryRepository, appContainer.passwordRepository) }
    }
    private val passwordViewModel by viewModels<PasswordViewModel> {
        vmFactory { PasswordViewModel(appContainer.passwordRepository, appContainer.categoryRepository) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContainer = AppContainer(applicationContext)
        enableEdgeToEdge()

        // FLAG_SECURE 全局禁止截图/录屏
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        setContent {
            BitalongTheme {
                AppRoot(lockViewModel, categoryViewModel, passwordViewModel)
            }
        }
    }
}

// ── 剪贴板工具（含自动清除） ──
fun Context.copyToClipboard(label: String, text: String) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(this, "已复制 $label", Toast.LENGTH_SHORT).show()

    // 安全规范：复制后30s自动清除剪贴板
    Handler(Looper.getMainLooper()).postDelayed({
        val current = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (current.hasPrimaryClip()) {
            val currentLabel = current.primaryClipDescription?.label ?: ""
            if (currentLabel == label) {
                current.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        }
    }, 30_000L)
}

fun PasswordItem.toSummary(): String = buildString {
    appendLine("账号: $account")
    appendLine("密码: $password")
    if (website.isNotBlank()) appendLine("网站: $website")
    if (hint.isNotBlank()) appendLine("提示: $hint")
    if (note.isNotBlank()) appendLine("备注: $note")
}

fun categoryName(categories: List<CategoryEntity>, categoryId: Long?): String =
    categories.firstOrNull { it.id == categoryId }?.name ?: ""

@Composable
private fun AppRoot(
    lockVm: LockViewModel,
    categoryVm: CategoryViewModel,
    passwordVm: PasswordViewModel
) {
    val navController = rememberNavController()
    val categories by categoryVm.categories.collectAsState()
    val passwordItems by passwordVm.items.collectAsState()
    var isUnlocked by remember { mutableStateOf(lockVm.isSessionActive()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    // 监听生命周期
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    // 规范要求：离开App即锁定/后台遮蔽
                    if (lockVm.hasPin()) {
                        isUnlocked = false
                    }
                    lockVm.onAppPaused()
                }
                Lifecycle.Event.ON_RESUME -> {
                    // 检查是否需要自动锁定
                    isUnlocked = lockVm.onAppResumed()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 锁屏界面
    if (lockVm.hasPin() && !isUnlocked) {
        VerifyPinScreen(
            pin = lockVm.pinInput,
            error = lockVm.errorMessage,
            onPinChange = lockVm::onPinInputChanged
        ) {
            if (lockVm.verifyPin()) {
                isUnlocked = true
                lockVm.markUnlocked()
            }
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = if (lockVm.hasPin()) "passwords" else "setupPin"
    ) {
        composable("setupPin") {
            SetupPinScreen(
                pin = lockVm.pinInput,
                confirmPin = lockVm.pinConfirmInput,
                error = lockVm.errorMessage,
                onPinChange = lockVm::onPinInputChanged,
                onConfirmPinChange = lockVm::onPinConfirmChanged
            ) {
                if (lockVm.setupPin()) {
                    isUnlocked = true
                    navController.navigate("passwords") {
                        popUpTo("setupPin") { inclusive = true }
                    }
                }
            }
        }

        composable("passwords") {
            PasswordListScreen(
                items = passwordItems,
                categories = categories,
                searchQuery = passwordVm.searchQuery,
                selectedCategoryId = passwordVm.selectedCategoryId,
                onSearchChange = passwordVm::onSearchChange,
                onCategorySelected = passwordVm::onCategorySelected,
                onDelete = passwordVm::delete,
                onEdit = { id -> navController.navigate("detail/$id") },
                onCreate = { navController.navigate("edit/0") },
                onManageCategories = { navController.navigate("categories") },
                onCopyAccount = { item ->
                    context.copyToClipboard("账号", item.account)
                },
                onCopyPassword = { item ->
                    context.copyToClipboard("密码", item.password)
                },
                onCopyAll = { item ->
                    context.copyToClipboard("完整信息", item.toSummary())
                }
            )
        }

        // ── 新增：密码详情页 ──
        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            var detailItem by remember { mutableStateOf<PasswordItem?>(null) }
            LaunchedEffect(id) {
                detailItem = passwordVm.loadForEdit(id)
            }
            PasswordDetailScreen(
                item = detailItem,
                categoryName = categoryName(categories, detailItem?.categoryId),
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate("edit/$id") },
                onCopy = { label, text -> context.copyToClipboard(label, text) }
            )
        }

        // ── 新增/编辑页 ──
        composable(
            route = "edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            PasswordEditRoute(
                id = id,
                categories = categories,
                vm = passwordVm,
                onSaved = { navController.popBackStack() }
            )
        }

        // ── 分类管理 ──
        composable("categories") {
            CategoryScreen(
                categories = categories,
                inputName = categoryVm.inputName,
                error = categoryVm.error,
                onInputNameChange = categoryVm::onInputNameChanged,
                onAddCategory = categoryVm::addCategory,
                onRenameCategory = categoryVm::renameCategory,
                onDeleteCategory = categoryVm::deleteCategory,
                onBack = { navController.popBackStack() }
            )
        }

        // ── 新增：安全中心 ──
        composable("security") {
            SecurityCenterScreen(
                items = passwordItems,
                onBack = { navController.popBackStack() },
                onRefresh = { /* 重新分析 */ },
                onItemClick = { id -> navController.navigate("detail/$id") }
            )
        }
    }
}

@Composable
private fun PasswordEditRoute(
    id: Long,
    categories: List<CategoryEntity>,
    vm: PasswordViewModel,
    onSaved: () -> Unit
) {
    var categoryId by remember { mutableStateOf<Long?>(categories.firstOrNull()?.id) }
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var createdAt by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(id, categories) {
        if (id != 0L) {
            val item = vm.loadForEdit(id)
            if (item != null) {
                categoryId = item.categoryId
                account = item.account
                password = item.password
                website = item.website
                hint = item.hint
                note = item.note
                createdAt = item.createdAt
            }
        } else if (categoryId == null) {
            categoryId = categories.firstOrNull()?.id
        }
    }

    PasswordEditScreen(
        title = if (id == 0L) "新增密码" else "编辑密码",
        categories = categories,
        selectedCategoryId = categoryId,
        account = account,
        password = password,
        website = website,
        hint = hint,
        note = note,
        error = vm.error,
        onCategoryChanged = { categoryId = it },
        onAccountChanged = { account = it },
        onPasswordChanged = { password = it },
        onWebsiteChanged = { website = it },
        onHintChanged = { hint = it },
        onNoteChanged = { note = it }
    ) {
        val saved = vm.save(
            id = id,
            categoryId = categoryId,
            account = account,
            password = password,
            website = website,
            hint = hint,
            note = note,
            createdAt = createdAt
        )
        if (saved) onSaved()
    }
}

private fun <T : ViewModel> ComponentActivity.vmFactory(create: () -> T): ViewModelProvider.Factory {
    return object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
            @Suppress("UNCHECKED_CAST")
            return create() as VM
        }
    }
}

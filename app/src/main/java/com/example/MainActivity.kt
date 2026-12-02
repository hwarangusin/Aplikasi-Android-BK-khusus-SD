package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.BkAiRepository
import com.example.firebase.BkFirestoreRepository
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOut
import com.example.ui.components.IronManAssistantHost
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InputStudentScreen
import com.example.ui.screens.StudentArchiveScreen
import com.example.ui.theme.BkColors
import com.example.ui.theme.BkPintarSdTheme
import com.example.viewmodel.BkViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

const val ROUTE_INPUT = "input_student"
const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_ARCHIVE = "student_archive"

private data class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // STEP 1: Configure App Check with launch intent before setContent, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        // STEP 2: Render Compose UI gated behind Google Sign-In authentication
        setContent {
            BkPintarSdTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val user = currentUser!!
        key(user.uid) {
            AuthenticatedAppContent(user = user)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppContent(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BkViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                BkViewModel(
                    repository = BkFirestoreRepository(context.applicationContext),
                    aiRepository = BkAiRepository(),
                    currentUserId = user.uid
                )
            }
        }
    )

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_DASHBOARD

    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val savedStudents by viewModel.savedStudents.collectAsStateWithLifecycle()
    val activeSavedStudent by viewModel.activeSavedStudent.collectAsStateWithLifecycle()
    val activeStudent by viewModel.activeStudent.collectAsStateWithLifecycle()
    val livePreviewStudent by viewModel.livePreviewStudent.collectAsStateWithLifecycle()
    val isShowingLivePreview by viewModel.isShowingLivePreview.collectAsStateWithLifecycle()
    val journalsState by viewModel.journalsState.collectAsStateWithLifecycle()

    val formValues by viewModel.formValues.collectAsStateWithLifecycle()
    val formError by viewModel.formError.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSavingStudent.collectAsStateWithLifecycle()
    val autoLivePreview by viewModel.autoLivePreview.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedMatrixNode by viewModel.selectedMatrixNode.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterClass by viewModel.filterClass.collectAsStateWithLifecycle()
    val filterType by viewModel.filterType.collectAsStateWithLifecycle()
    val assistantState by viewModel.assistantState.collectAsStateWithLifecycle()
    val profileSyncError by viewModel.profileSyncError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var ethicsDialogOpen by remember { mutableStateOf(false) }
    var accountMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.snackbarEvent) {
        viewModel.snackbarEvent.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val destinations = listOf(
        NavDestination(ROUTE_INPUT, stringResource(R.string.nav_input), Icons.Filled.PersonAddAlt1),
        NavDestination(ROUTE_DASHBOARD, stringResource(R.string.nav_dashboard), Icons.Filled.Dashboard),
        NavDestination(ROUTE_ARCHIVE, stringResource(R.string.nav_archive), Icons.Filled.FolderShared)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BkColors.DeepSpace)
    ) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = BkColors.DeepSpace,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BkColors.HeaderBg,
                        titleContentColor = BkColors.TextPrimary
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.bk_pintar_icon_1796191185631),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.app_subtitle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BkColors.CyanAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        Surface(
                            onClick = {
                                viewModel.resetFormForNewStudent()
                                navigateTopLevel(ROUTE_INPUT)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = BkColors.CyanAccent,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("topbar_new_student_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = BkColors.DeepSpace,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Baru",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = BkColors.DeepSpace
                                )
                            }
                        }

                        IconButton(
                            onClick = { ethicsDialogOpen = true },
                            modifier = Modifier.testTag("ethics_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = stringResource(R.string.cd_ethics_info),
                                tint = BkColors.AmberAccent
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { accountMenuOpen = true },
                                modifier = Modifier.testTag("account_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = stringResource(R.string.cd_account_menu),
                                    tint = BkColors.CyanAccent
                                )
                            }
                            DropdownMenu(
                                expanded = accountMenuOpen,
                                onDismissRequest = { accountMenuOpen = false }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Text(
                                        text = user.displayName ?: "Guru BK SD",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BkColors.TextPrimary
                                    )
                                    Text(
                                        text = user.email ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BkColors.TextSecondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Cloud Firestore Aktif",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BkColors.EmeraldLight
                                    )
                                }
                                HorizontalDivider(color = BkColors.BorderSubtle)
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_sign_out)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = null,
                                            tint = BkColors.RoseAccent
                                        )
                                    },
                                    onClick = {
                                        accountMenuOpen = false
                                        signOut(credentialManager, scope)
                                    },
                                    modifier = Modifier.testTag("sign_out_menu_item")
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = BkColors.HeaderBg,
                        contentColor = BkColors.TextPrimary
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == ROUTE_ARCHIVE && savedStudents.isNotEmpty()) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = BkColors.CyanAccent) {
                                                    Text(
                                                        savedStudents.size.toString(),
                                                        color = BkColors.DeepSpace
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(dest.icon, contentDescription = dest.label)
                                        }
                                    } else {
                                        Icon(dest.icon, contentDescription = dest.label)
                                    }
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BkColors.CyanAccent,
                                    selectedTextColor = BkColors.CyanAccent,
                                    indicatorColor = BkColors.CyanAccent.copy(alpha = 0.16f),
                                    unselectedIconColor = BkColors.TextSecondary,
                                    unselectedTextColor = BkColors.TextSecondary
                                ),
                                modifier = Modifier.testTag("bottom_nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = BkColors.HeaderBg,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.height(12.dp))
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = BkColors.CyanAccent,
                                        selectedTextColor = BkColors.CyanAccent,
                                        indicatorColor = BkColors.CyanAccent.copy(alpha = 0.16f),
                                        unselectedIconColor = BkColors.TextSecondary,
                                        unselectedTextColor = BkColors.TextSecondary
                                    ),
                                    modifier = Modifier.testTag("rail_nav_${dest.route}")
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (!profileSyncError.isNullOrBlank()) {
                            Surface(
                                color = BkColors.RoseBg,
                                border = BorderStroke(1.dp, BkColors.RoseAccent.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = profileSyncError!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { viewModel.retryProfileSync() }) {
                                        Text("Coba Lagi", color = BkColors.AmberLight)
                                    }
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_DASHBOARD,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) {
                            composable(ROUTE_INPUT) {
                                InputStudentScreen(
                                    formValues = formValues,
                                    formError = formError,
                                    isSaving = isSaving,
                                    autoLivePreview = autoLivePreview,
                                    livePreviewStudent = livePreviewStudent,
                                    onToggleAutoLivePreview = { viewModel.toggleAutoLivePreview() },
                                    onUpdateForm = { viewModel.updateFormField(it) },
                                    onLoadSample = { viewModel.loadSampleStudent() },
                                    onReset = { viewModel.resetFormForNewStudent() },
                                    onSubmit = {
                                        viewModel.submitStudentForm {
                                            navigateTopLevel(ROUTE_DASHBOARD)
                                        }
                                    },
                                    onOpenDashboard = { navigateTopLevel(ROUTE_DASHBOARD) }
                                )
                            }

                            composable(ROUTE_DASHBOARD) {
                                DashboardScreen(
                                    activeStudent = activeStudent,
                                    isShowingLivePreview = isShowingLivePreview,
                                    activeTab = activeTab,
                                    selectedMatrixNode = selectedMatrixNode,
                                    journalsState = journalsState,
                                    onSelectTab = { viewModel.setActiveTab(it) },
                                    onSelectMatrixNode = { viewModel.selectMatrixNode(it) },
                                    onLoadSample = {
                                        viewModel.loadSampleStudent()
                                    },
                                    onNavigateToInput = { navigateTopLevel(ROUTE_INPUT) },
                                    onAddJournalEntry = { tgl, topik, isi, onSuccess ->
                                        viewModel.addJournalEntry(tgl, topik, isi, onSuccess)
                                    },
                                    onDeleteJournalEntry = { viewModel.deleteJournalEntry(it) },
                                    onNotify = { viewModel.notifyMessage(it) }
                                )
                            }

                            composable(ROUTE_ARCHIVE) {
                                StudentArchiveScreen(
                                    studentsState = studentsState,
                                    activeStudentId = activeSavedStudent?.id,
                                    searchQuery = searchQuery,
                                    filterClass = filterClass,
                                    filterType = filterType,
                                    onSearchChange = { viewModel.updateSearchQuery(it) },
                                    onFilterClassChange = { viewModel.updateFilterClass(it) },
                                    onFilterTypeChange = { viewModel.updateFilterType(it) },
                                    onSelectStudent = { student ->
                                        viewModel.selectStudent(student.id)
                                        navigateTopLevel(ROUTE_DASHBOARD)
                                    },
                                    onEditStudent = { student ->
                                        viewModel.editStudent(student)
                                        navigateTopLevel(ROUTE_INPUT)
                                    },
                                    onDeleteStudent = { viewModel.deleteStudent(it) },
                                    onAddNewStudent = {
                                        viewModel.resetFormForNewStudent()
                                        navigateTopLevel(ROUTE_INPUT)
                                    }
                                )
                            }
                        }
                    }
                }

                IronManAssistantHost(
                    activeStudent = activeStudent,
                    selectedMatrixNode = selectedMatrixNode,
                    assistantState = assistantState,
                    speechEvents = viewModel.assistantSpeechEvent,
                    onAskGemini = { viewModel.askAssistantQuestion(it) },
                    onClearError = { viewModel.clearAssistantError() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 14.dp)
                )
            }
        }
    }

    if (ethicsDialogOpen) {
        AlertDialog(
            onDismissRequest = { ethicsDialogOpen = false },
            containerColor = BkColors.PanelBg,
            title = {
                Text(
                    text = stringResource(R.string.ethics_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = BkColors.AmberLight
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.ethics_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BkColors.TextPrimary
                )
            },
            confirmButton = {
                Button(onClick = { ethicsDialogOpen = false }) {
                    Text("Mengerti")
                }
            }
        )
    }
}

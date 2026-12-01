package com.example.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.AcademicRostersScreen
import com.example.ui.screens.AttendanceScheduleScreen
import com.example.ui.screens.BehaviorLogScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.StaffClassesScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.TuitionFeesScreen
import com.example.ui.theme.GoldSecondary

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_STUDENTS = "students"
const val ROUTE_ATTENDANCE_SCHEDULE = "attendance_schedule"
const val ROUTE_ROSTERS = "rosters"
const val ROUTE_STAFF_CLASSES = "staff_classes"
const val ROUTE_FEES = "fees"
const val ROUTE_BEHAVIOR = "behavior"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    NavDestination(
        route = ROUTE_DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_dashboard"
    ),
    NavDestination(
        route = ROUTE_STUDENTS,
        labelRes = R.string.nav_students,
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_students"
    ),
    NavDestination(
        route = ROUTE_ATTENDANCE_SCHEDULE,
        labelRes = R.string.nav_attendance_schedule,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_attendance_schedule"
    ),
    NavDestination(
        route = ROUTE_ROSTERS,
        labelRes = R.string.nav_rosters,
        selectedIcon = Icons.Filled.Assignment,
        unselectedIcon = Icons.Outlined.Assignment,
        testTag = "nav_rosters"
    ),
    NavDestination(
        route = ROUTE_STAFF_CLASSES,
        labelRes = R.string.nav_staff_classes,
        selectedIcon = Icons.Filled.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_staff_classes"
    )
)

@Composable
fun JaafarSchoolApp(
    viewModel: SchoolViewModel,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    useEagleEmblem: Boolean = true,
    onToggleEmblem: () -> Unit = {}
) {
    val emblemResId = if (useEagleEmblem) {
        R.drawable.img_yemeni_eagle_crest
    } else {
        R.drawable.img_launcher_crest
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DASHBOARD

    var attendanceSubTab by remember { mutableIntStateOf(0) }
    var staffSubTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val showMainNav = currentRoute != ROUTE_FEES && currentRoute != ROUTE_BEHAVIOR

            val barItemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val railItemColors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail && showMainNav) {
                        Column {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                destinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = stringResource(dest.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        colors = barItemColors,
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding(),
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                Surface(
                                    onClick = onToggleEmblem,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, GoldSecondary.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .padding(top = 8.dp, bottom = 8.dp)
                                        .size(48.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = emblemResId),
                                        contentDescription = stringResource(R.string.cd_school_logo),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                val label = stringResource(dest.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    colors = railItemColors,
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier
                                    .padding(bottom = 12.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("rail_theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = if (isDarkTheme) "تفعيل الوضع النهاري" else "تفعيل الوضع الليلي",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        VerticalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_DASHBOARD,
                                modifier = Modifier.fillMaxSize(),
                                enterTransition = {
                                    fadeIn(animationSpec = tween(240)) +
                                        slideInHorizontally(animationSpec = tween(240)) { -it / 12 }
                                },
                                exitTransition = {
                                    fadeOut(animationSpec = tween(180))
                                },
                                popEnterTransition = {
                                    fadeIn(animationSpec = tween(240)) +
                                        slideInHorizontally(animationSpec = tween(240)) { it / 12 }
                                },
                                popExitTransition = {
                                    fadeOut(animationSpec = tween(180))
                                }
                            ) {
                                composable(ROUTE_DASHBOARD) {
                                    DashboardScreen(
                                        uiState = uiState,
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = onToggleTheme,
                                        emblemResId = emblemResId,
                                        useEagleEmblem = useEagleEmblem,
                                        onToggleEmblem = onToggleEmblem,
                                        onNavigateToStudents = { navigateToTab(ROUTE_STUDENTS) },
                                        onNavigateToAttendance = {
                                            attendanceSubTab = 0
                                            navigateToTab(ROUTE_ATTENDANCE_SCHEDULE)
                                        },
                                        onNavigateToTimetable = {
                                            attendanceSubTab = 1
                                            navigateToTab(ROUTE_ATTENDANCE_SCHEDULE)
                                        },
                                        onNavigateToExams = {
                                            attendanceSubTab = 2
                                            navigateToTab(ROUTE_ATTENDANCE_SCHEDULE)
                                        },
                                        onNavigateToRosters = {
                                            navigateToTab(ROUTE_ROSTERS)
                                        },
                                        onNavigateToFees = {
                                            navController.navigate(ROUTE_FEES)
                                        },
                                        onNavigateToBehavior = {
                                            navController.navigate(ROUTE_BEHAVIOR)
                                        },
                                        onNavigateToStaff = {
                                            staffSubTab = 0
                                            navigateToTab(ROUTE_STAFF_CLASSES)
                                        },
                                        onAddAnnouncement = viewModel::saveAnnouncement,
                                        onTogglePinAnnouncement = viewModel::togglePinAnnouncement,
                                        onDeleteAnnouncement = viewModel::deleteAnnouncement
                                    )
                                }

                                composable(ROUTE_STUDENTS) {
                                    StudentsScreen(
                                        uiState = uiState,
                                        emblemResId = emblemResId,
                                        onSaveStudent = viewModel::saveStudent,
                                        onDeleteStudent = viewModel::deleteStudent,
                                        onSaveGrade = viewModel::saveGrade,
                                        onDeleteGrade = viewModel::deleteGrade
                                    )
                                }

                                composable(ROUTE_ATTENDANCE_SCHEDULE) {
                                    AttendanceScheduleScreen(
                                        uiState = uiState,
                                        initialSubTab = attendanceSubTab,
                                        onSetAttendance = viewModel::setAttendance,
                                        onMarkAllPresent = viewModel::markAllPresent,
                                        onSaveScheduleSlot = viewModel::saveScheduleSlot,
                                        onDeleteScheduleSlot = viewModel::deleteScheduleSlot,
                                        onSaveExam = viewModel::saveExam,
                                        onToggleExamCompleted = viewModel::toggleExamCompleted,
                                        onDeleteExam = viewModel::deleteExam
                                    )
                                }

                                composable(ROUTE_ROSTERS) {
                                    AcademicRostersScreen(
                                        uiState = uiState,
                                        emblemResId = emblemResId
                                    )
                                }

                                composable(ROUTE_FEES) {
                                    TuitionFeesScreen(
                                        uiState = uiState,
                                        onNavigateBack = { navController.popBackStack() },
                                        onSaveFee = viewModel::saveFee,
                                        onRecordPayment = viewModel::recordFeePayment,
                                        onDeleteFee = viewModel::deleteFee
                                    )
                                }

                                composable(ROUTE_BEHAVIOR) {
                                    BehaviorLogScreen(
                                        uiState = uiState,
                                        onNavigateBack = { navController.popBackStack() },
                                        onAddBehaviorRecord = viewModel::addBehaviorRecord,
                                        onDeleteBehaviorRecord = viewModel::deleteBehaviorRecord
                                    )
                                }

                                composable(ROUTE_STAFF_CLASSES) {
                                    StaffClassesScreen(
                                        uiState = uiState,
                                        initialSubTab = staffSubTab,
                                        onSaveTeacher = viewModel::saveTeacher,
                                        onToggleTeacherActive = viewModel::toggleTeacherActive,
                                        onDeleteTeacher = viewModel::deleteTeacher,
                                        onSaveSchoolClass = viewModel::saveSchoolClass,
                                        onDeleteSchoolClass = viewModel::deleteSchoolClass
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

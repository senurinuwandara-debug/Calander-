package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.domain.stringsFor
import com.example.ui.components.MathraGradientBackground
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.EventDetailScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MathraTheme
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

object MathraRoutes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val CLOCK = "clock"
    const val EVENTS = "events"
    const val SETTINGS = "settings"
    const val GALLERY = "gallery"
    const val SEARCH = "search"
    const val ADMIN = "admin"
    const val EVENT_DETAIL = "event_detail/{holidayId}"
    fun eventDetail(id: String) = "event_detail/$id"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun MathraApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val holidays by viewModel.holidays.collectAsStateWithLifecycle()
    val personalEvents by viewModel.personalEvents.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val countdowns by viewModel.customCountdowns.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val todayHoliday by viewModel.todayHoliday.collectAsStateWithLifecycle()
    val nextPoya by viewModel.nextPoyaHoliday.collectAsStateWithLifecycle()
    val upcomingHolidays by viewModel.upcomingHolidays.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val stopwatch by viewModel.stopwatch.collectAsStateWithLifecycle()
    val timer by viewModel.timer.collectAsStateWithLifecycle()
    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()

    val strings = remember(settings.language) { stringsFor(settings.language) }
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: MathraRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showSplash by remember { mutableStateOf(true) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        delay(1150L)
        showSplash = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    val navItems = remember(strings) {
        listOf(
            NavDestination(MathraRoutes.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home),
            NavDestination(MathraRoutes.CALENDAR, strings.navCalendar, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
            NavDestination(MathraRoutes.CLOCK, strings.navClock, Icons.Rounded.Schedule, Icons.Outlined.Schedule),
            NavDestination(MathraRoutes.EVENTS, strings.navEvents, Icons.Rounded.Event, Icons.Outlined.Event),
            NavDestination(MathraRoutes.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    val showChrome = currentRoute in navItems.map { it.route }

    MathraTheme(themeMode = settings.themeMode, language = settings.language) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 600.dp

            MathraGradientBackground(reduceAnimations = settings.reduceAnimations) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isExpanded && showChrome) {
                        NavigationRail(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(MathraRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            if (!isExpanded && showChrome) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    navItems.forEach { item ->
                                        val selected = currentRoute == item.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                navController.navigate(item.route) {
                                                    popUpTo(MathraRoutes.HOME) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                                            label = { Text(item.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = MathraRoutes.HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(MathraRoutes.HOME) {
                                HomeScreen(
                                    settings = settings,
                                    strings = strings,
                                    nowMillis = nowMillis,
                                    todayHoliday = todayHoliday,
                                    nextPoya = nextPoya,
                                    upcomingHolidays = upcomingHolidays,
                                    weatherState = weatherState,
                                    onOpenHoliday = { id -> navController.navigate(MathraRoutes.eventDetail(id)) },
                                    onOpenCalendar = { navController.navigate(MathraRoutes.CALENDAR) },
                                    onOpenClock = { navController.navigate(MathraRoutes.CLOCK) },
                                    onOpenGallery = { navController.navigate(MathraRoutes.GALLERY) },
                                    onOpenSearch = { navController.navigate(MathraRoutes.SEARCH) },
                                    onOpenEvents = { navController.navigate(MathraRoutes.EVENTS) },
                                    onRefreshWeather = { viewModel.refreshWeather() }
                                )
                            }

                            composable(MathraRoutes.CALENDAR) {
                                CalendarScreen(
                                    settings = settings,
                                    strings = strings,
                                    selectedDate = selectedDate,
                                    holidays = holidays,
                                    personalEvents = personalEvents,
                                    onSelectDate = viewModel::selectDate,
                                    onOpenHoliday = { id -> navController.navigate(MathraRoutes.eventDetail(id)) },
                                    onOpenSearch = { navController.navigate(MathraRoutes.SEARCH) }
                                )
                            }

                            composable(MathraRoutes.CLOCK) {
                                ClockScreen(
                                    settings = settings,
                                    strings = strings,
                                    nowMillis = nowMillis,
                                    alarms = alarms,
                                    stopwatch = stopwatch,
                                    timer = timer,
                                    onSelectClockStyle = viewModel::setClockStyle,
                                    onToggle24Hour = viewModel::set24Hour,
                                    onSaveAlarm = viewModel::saveAlarm,
                                    onToggleAlarm = viewModel::toggleAlarm,
                                    onDeleteAlarm = viewModel::deleteAlarm,
                                    onToggleStopwatch = viewModel::toggleStopwatch,
                                    onLapStopwatch = viewModel::lapStopwatch,
                                    onResetStopwatch = viewModel::resetStopwatch,
                                    onSetTimer = viewModel::setTimerDuration,
                                    onToggleTimer = viewModel::toggleTimer,
                                    onResetTimer = viewModel::resetTimer
                                )
                            }

                            composable(MathraRoutes.EVENTS) {
                                EventsScreen(
                                    strings = strings,
                                    nowMillis = nowMillis,
                                    personalEvents = personalEvents,
                                    customCountdowns = countdowns,
                                    onSaveEvent = viewModel::savePersonalEvent,
                                    onDeleteEvent = viewModel::deletePersonalEvent,
                                    onSaveCountdown = viewModel::saveCountdown,
                                    onDeleteCountdown = viewModel::deleteCountdown
                                )
                            }

                            composable(MathraRoutes.SETTINGS) {
                                SettingsScreen(
                                    settings = settings,
                                    strings = strings,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetTheme = viewModel::setTheme,
                                    onSetClockStyle = viewModel::setClockStyle,
                                    onToggle24Hour = viewModel::set24Hour,
                                    onToggleReduceAnim = viewModel::setReduceAnimations,
                                    onToggleWeekMonday = viewModel::setWeekStartsOnMonday,
                                    onToggleNotifHolidays = viewModel::setNotifHolidays,
                                    onToggleNotifPoya = viewModel::setNotifPoya,
                                    onToggleNotifPersonal = viewModel::setNotifPersonal,
                                    onSelectCity = viewModel::setCity,
                                    onUseLocation = { viewModel.selectCityFromLocation(context) },
                                    onExportJson = { viewModel.exportBackupJson() },
                                    onImportJson = viewModel::importBackupJson,
                                    onOpenAdmin = { navController.navigate(MathraRoutes.ADMIN) }
                                )
                            }

                            composable(MathraRoutes.GALLERY) {
                                GalleryScreen(
                                    photos = photos,
                                    language = settings.language,
                                    strings = strings,
                                    onToggleFavorite = viewModel::togglePhotoFavorite,
                                    onAddPhotoUri = { uri, cat ->
                                        viewModel.addUserPhoto(
                                            uriString = uri,
                                            category = cat,
                                            titleEn = "Festival Photo",
                                            titleSi = "උත්සව ඡායාරූපය",
                                            titleTa = "திருவிழா புகைப்படம்",
                                            caption = "Uploaded via Android Photo Picker",
                                            attribution = "Device Photo Picker",
                                            licence = "User-provided"
                                        )
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MathraRoutes.SEARCH) {
                                SearchScreen(
                                    language = settings.language,
                                    strings = strings,
                                    holidays = holidays,
                                    personalEvents = personalEvents,
                                    onOpenHoliday = { id -> navController.navigate(MathraRoutes.eventDetail(id)) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MathraRoutes.ADMIN) {
                                AdminScreen(
                                    settings = settings,
                                    strings = strings,
                                    holidays = holidays,
                                    onSetPasscode = viewModel::setAdminPasscode,
                                    onVerifyPasscode = viewModel::verifyAdminPasscode,
                                    onSaveHoliday = viewModel::saveHoliday,
                                    onDeleteHoliday = viewModel::deleteHoliday,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = MathraRoutes.EVENT_DETAIL,
                                arguments = listOf(navArgument("holidayId") { type = NavType.StringType })
                            ) { entry ->
                                val id = entry.arguments?.getString("holidayId").orEmpty()
                                val holiday = holidays.firstOrNull { it.id == id }
                                if (holiday != null) {
                                    EventDetailScreen(
                                        holiday = holiday,
                                        photos = photos,
                                        language = settings.language,
                                        strings = strings,
                                        onToggleFavorite = viewModel::togglePhotoFavorite,
                                        onBack = { navController.popBackStack() }
                                    )
                                } else {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("Holiday not found")
                                    }
                                }
                            }
                        }
                    }
                }

                // 3D-inspired animated splash overlay
                AnimatedVisibility(visible = showSplash, exit = fadeOut()) {
                    SplashOverlay()
                }
            }
        }
    }
}

@Composable
private fun SplashOverlay() {
    var launched by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { launched = true }
    val scale by animateFloatAsState(
        targetValue = if (launched) 1f else 0.72f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
        label = "splash_scale"
    )
    val rotY by animateFloatAsState(
        targetValue = if (launched) 0f else 28f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow),
        label = "splash_rot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C101B), Color(0xFF1A1F38)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationY = rotY
            }
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_art),
                contentDescription = "Mathra Calendar Logo",
                modifier = Modifier.size(124.dp).clip(CircleShape)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "MATHRA",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                letterSpacing = 6.sp,
                color = Color(0xFFE6B84C)
            )
            Text(
                text = "CALENDAR & CLOCK",
                fontFamily = OutfitFontFamily,
                fontSize = 12.sp,
                letterSpacing = 3.sp,
                color = Color(0xFFB3BCD1)
            )
        }
    }
}

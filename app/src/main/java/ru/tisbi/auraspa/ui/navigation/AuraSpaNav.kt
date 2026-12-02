package ru.tisbi.auraspa.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.tisbi.auraspa.data.Role
import ru.tisbi.auraspa.ui.MainViewModel
import ru.tisbi.auraspa.ui.screens.BookingDetailScreen
import ru.tisbi.auraspa.ui.screens.BookingsScreen
import ru.tisbi.auraspa.ui.screens.ClientsScreen
import ru.tisbi.auraspa.ui.screens.CreateBookingScreen
import ru.tisbi.auraspa.ui.screens.EmployeesScreen
import ru.tisbi.auraspa.ui.screens.LoginScreen
import ru.tisbi.auraspa.ui.screens.ProfileScreen
import ru.tisbi.auraspa.ui.screens.ReportsScreen

private data class Tab(val route: String, val title: String, val icon: ImageVector)

@Composable
fun AuraSpaNav(vm: MainViewModel) {
    val session by vm.session.collectAsStateWithLifecycle()
    val message by vm.actionMessage.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        val text = message ?: return@LaunchedEffect
        snackbar.showSnackbar(text)
        vm.consumeMessage()
    }

    if (session == null) {
        Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
            Box(Modifier.padding(padding)) {
                LoginScreen(vm, onLoggedIn = {})
            }
        }
        return
    }

    val tabs = when (session!!.role) {
        Role.ADMIN -> listOf(
            Tab("bookings", "Записи", Icons.AutoMirrored.Filled.List),
            Tab("clients", "Клиенты", Icons.Default.Group),
            Tab("employees", "Сотрудники", Icons.Default.Spa),
            Tab("reports", "Отчёт", Icons.Default.Assessment),
            Tab("profile", "Профиль", Icons.Default.Person)
        )
        Role.HALL_ADMIN -> listOf(
            Tab("bookings", "Записи", Icons.AutoMirrored.Filled.List),
            Tab("clients", "Клиенты", Icons.Default.Group),
            Tab("reports", "Отчёт", Icons.Default.Assessment),
            Tab("profile", "Профиль", Icons.Default.Person)
        )
        Role.MASTER -> listOf(
            Tab("bookings", "Записи", Icons.AutoMirrored.Filled.List),
            Tab("profile", "Профиль", Icons.Default.Person)
        )
    }

    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val showBar = tabs.any { it.route == current }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "bookings",
            modifier = Modifier.padding(padding)
        ) {
            composable("bookings") {
                BookingsScreen(
                    vm = vm,
                    onOpen = { nav.navigate("booking/$it") },
                    onCreate = { nav.navigate("create") }
                )
            }
            composable("clients") { ClientsScreen(vm) }
            composable("employees") { EmployeesScreen(vm) }
            composable("reports") { ReportsScreen(vm) }
            composable("profile") {
                ProfileScreen(vm, onLogout = { /* session null rebuilds LoginScreen */ })
            }
            composable("create") {
                CreateBookingScreen(
                    vm = vm,
                    onBack = { nav.popBackStack() },
                    onCreated = { id ->
                        nav.popBackStack()
                        nav.navigate("booking/$id")
                    }
                )
            }
            composable(
                route = "booking/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                BookingDetailScreen(
                    bookingId = id,
                    vm = vm,
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}

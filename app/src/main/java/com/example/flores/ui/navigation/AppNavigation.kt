package com.example.flores.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flores.R
import com.example.flores.data.AppContainer
import com.example.flores.data.UserModel
import com.example.flores.ui.auth.AuthViewModel
import com.example.flores.ui.auth.AuthViewModelFactory
import com.example.flores.ui.screens.auth.ClientHomeScreen
import com.example.flores.ui.screens.auth.LoginScreen
import com.example.flores.ui.screens.auth.RegisterScreen
import com.example.flores.ui.screens.detail.DetailScreen
import com.example.flores.ui.screens.form.FormScreen
import com.example.flores.ui.screens.home.HomeScreen
import com.example.flores.ui.screens.inventory.InventoryScreen
import com.example.flores.ui.screens.inventory.ProductFormScreen
import com.example.flores.ui.screens.settings.SettingsScreen
import com.example.flores.ui.utils.FloresContentType
import com.example.flores.ui.utils.FloresNavigationType
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    windowSize: WindowWidthSizeClass = WindowWidthSizeClass.Compact
) {
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(AppContainer.authRepository)
    )

    val user by authViewModel.user.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    val message by authViewModel.message.collectAsState()
    val sessionChecked by authViewModel.sessionChecked.collectAsState()

    LaunchedEffect(Unit) {
        authViewModel.checkSession()
    }

    if (!sessionChecked) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (user == null) {
        val authNavController = rememberNavController()

        // Centra el formulario de Login/Registro en pantallas medianas y grandes
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 500.dp)
            ) {
                NavHost(
                    navController = authNavController,
                    startDestination = Screen.Login.route
                ) {
                    composable(Screen.Login.route) {
                        LoginScreen(
                            onLogin = { email, password ->
                                authViewModel.login(email, password)
                            },
                            onNavigateToRegister = {
                                authViewModel.clearMessage()
                                authNavController.navigate(Screen.Register.route)
                            },
                            isLoading = isLoading,
                            message = message
                        )
                    }

                    composable(Screen.Register.route) {
                        RegisterScreen(
                            onRegister = { name, email, password, phone, address ->
                                authViewModel.register(name, email, password, phone, address)
                            },
                            onNavigateToLogin = {
                                authViewModel.clearMessage()
                                authNavController.popBackStack()
                            },
                            isLoading = isLoading,
                            message = message
                        )
                    }
                }
            }
        }
    } else if (user?.role == UserModel.ADMINISTRADOR) {
        AdminNavigation(
            windowSize = windowSize,
            onLogout = { authViewModel.logout() }
        )
    } else {
        // Centra la vista de Cliente en tablets para que no se estire de lado a lado
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                ClientHomeScreen(
                    user = user!!,
                    onLogout = { authViewModel.logout() }
                )
            }
        }
    }
}

@Composable
private fun AdminNavigation(
    windowSize: WindowWidthSizeClass,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Selección de navegación y contenido según WindowWidthSizeClass (Codelab Unidad 4)
    val navigationType: FloresNavigationType
    val contentType: FloresContentType

    when (windowSize) {
        WindowWidthSizeClass.Compact -> {
            navigationType = FloresNavigationType.MODAL_DRAWER
            contentType = FloresContentType.LIST_ONLY
        }
        WindowWidthSizeClass.Medium -> {
            navigationType = FloresNavigationType.NAVIGATION_RAIL
            contentType = FloresContentType.LIST_ONLY
        }
        WindowWidthSizeClass.Expanded -> {
            navigationType = FloresNavigationType.PERMANENT_DRAWER
            contentType = FloresContentType.LIST_AND_DETAIL
        }
        else -> {
            navigationType = FloresNavigationType.MODAL_DRAWER
            contentType = FloresContentType.LIST_ONLY
        }
    }

    val openDrawerAction: () -> Unit = {
        if (navigationType == FloresNavigationType.MODAL_DRAWER) {
            scope.launch { drawerState.open() }
        }
    }

    when (navigationType) {
        FloresNavigationType.PERMANENT_DRAWER -> {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(modifier = Modifier.width(240.dp)) {
                        AdminDrawerContent(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                navController.navigate(route) {
                                    popUpTo(Screen.Home.route)
                                    launchSingleTop = true
                                }
                            },
                            onLogout = onLogout
                        )
                    }
                }
            ) {
                AdminNavHost(
                    navController = navController,
                    contentType = contentType,
                    showMenuButton = false,
                    onOpenDrawer = {}
                )
            }
        }

        FloresNavigationType.NAVIGATION_RAIL -> {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail {
                    Spacer(modifier = Modifier.height(16.dp))
                    NavigationRailItem(
                        selected = currentRoute == Screen.Home.route,
                        onClick = { navController.navigate(Screen.Home.route) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Pedidos") },
                        label = { Text("Pedidos") }
                    )
                    NavigationRailItem(
                        selected = currentRoute == Screen.Form.route,
                        onClick = { navController.navigate(Screen.Form.route) },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Nuevo") },
                        label = { Text("Nuevo") }
                    )
                    NavigationRailItem(
                        selected = currentRoute == Screen.Inventory.route,
                        onClick = { navController.navigate(Screen.Inventory.route) },
                        icon = { Icon(Icons.Default.List, contentDescription = "Catálogo") },
                        label = { Text("Catálogo") }
                    )
                    NavigationRailItem(
                        selected = currentRoute == Screen.Settings.route,
                        onClick = { navController.navigate(Screen.Settings.route) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Ajustes") },
                        label = { Text("Ajustes") }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    NavigationRailItem(
                        selected = false,
                        onClick = onLogout,
                        icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir") },
                        label = { Text("Salir") }
                    )
                }

                AdminNavHost(
                    navController = navController,
                    contentType = contentType,
                    showMenuButton = false,
                    onOpenDrawer = {}
                )
            }
        }

        FloresNavigationType.MODAL_DRAWER -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        AdminDrawerContent(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                scope.launch { drawerState.close() }
                                navController.navigate(route) {
                                    popUpTo(Screen.Home.route)
                                    launchSingleTop = true
                                }
                            },
                            onLogout = {
                                scope.launch { drawerState.close() }
                                onLogout()
                            }
                        )
                    }
                }
            ) {
                AdminNavHost(
                    navController = navController,
                    contentType = contentType,
                    showMenuButton = true,
                    onOpenDrawer = openDrawerAction
                )
            }
        }
    }
}

@Composable
private fun AdminDrawerContent(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "${stringResource(id = R.string.app_name)} • Admin",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(16.dp)
    )
    HorizontalDivider()
    Spacer(modifier = Modifier.height(8.dp))

    NavigationDrawerItem(
        label = { Text("Pedidos") },
        selected = currentRoute == Screen.Home.route,
        icon = { Icon(Icons.Default.Home, contentDescription = null) },
        onClick = { onNavigate(Screen.Home.route) }
    )
    NavigationDrawerItem(
        label = { Text("Registrar Pedido") },
        selected = currentRoute == Screen.Form.route,
        icon = { Icon(Icons.Default.Add, contentDescription = null) },
        onClick = { onNavigate(Screen.Form.route) }
    )
    NavigationDrawerItem(
        label = { Text("Catálogo e Inventario") },
        selected = currentRoute == Screen.Inventory.route,
        icon = { Icon(Icons.Default.List, contentDescription = null) },
        onClick = { onNavigate(Screen.Inventory.route) }
    )
    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    NavigationDrawerItem(
        label = { Text(stringResource(id = R.string.menu_settings)) },
        selected = currentRoute == Screen.Settings.route,
        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
        onClick = { onNavigate(Screen.Settings.route) }
    )
    NavigationDrawerItem(
        label = { Text("Cerrar sesión") },
        selected = false,
        icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
        onClick = onLogout
    )
}

@Composable
private fun AdminNavHost(
    navController: NavHostController,
    contentType: FloresContentType,
    showMenuButton: Boolean,
    onOpenDrawer: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                contentType = contentType,
                showMenuButton = showMenuButton,
                onNavigateToDetail = { itemId ->
                    navController.navigate(Screen.Detail.createRoute(itemId))
                },
                onNavigateToForm = {
                    navController.navigate(Screen.Form.route)
                },
                onOpenDrawer = onOpenDrawer
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
            DetailScreen(
                itemId = itemId,
                onBack = { navController.popBackStack() },
                onOpenDrawer = onOpenDrawer
            )
        }

        composable(route = Screen.Form.route) {
            FormScreen(
                showMenuButton = showMenuButton,
                onBack = { navController.popBackStack() },
                onOpenDrawer = onOpenDrawer
            )
        }

        composable(route = Screen.Inventory.route) {
            InventoryScreen(
                contentType = contentType,
                showMenuButton = showMenuButton,
                onNavigateToProductForm = {
                    navController.navigate(Screen.ProductForm.route)
                },
                onOpenDrawer = onOpenDrawer
            )
        }

        composable(route = Screen.ProductForm.route) {
            ProductFormScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Settings.route) {
            SettingsScreen(
                showMenuButton = showMenuButton,
                onOpenDrawer = onOpenDrawer
            )
        }
    }
}
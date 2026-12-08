package com.example.ternaku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ternaku.AppContainer
import com.example.ternaku.ui.auth.LoginScreen
import com.example.ternaku.ui.auth.LoginViewModel
import com.example.ternaku.ui.hewan.HewanDetailScreen
import com.example.ternaku.ui.hewan.HewanDetailViewModel
import com.example.ternaku.ui.hewan.HewanFormScreen
import com.example.ternaku.ui.hewan.HewanFormViewModel
import com.example.ternaku.ui.hewan.HewanListScreen
import com.example.ternaku.ui.hewan.HewanListViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String,
    container: AppContainer,
) {
    // Hapus token, lalu kembali ke login dengan mengosongkan back stack
    val goToLogin: () -> Unit = {
        container.authRepository.logout()
        navController.navigate(Screen.Login.route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = viewModel(
                factory = LoginViewModel.factory(container.authRepository),
            )
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.HewanList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.HewanList.route) {
            val viewModel: HewanListViewModel = viewModel(
                factory = HewanListViewModel.factory(container.hewanRepository),
            )
            HewanListScreen(
                viewModel = viewModel,
                isAdmin = container.tokenManager.isAdmin(),
                onAddClick = { navController.navigate(Screen.HewanForm.createRoute()) },
                onItemClick = { id -> navController.navigate(Screen.HewanDetail.createRoute(id)) },
                onEditClick = { id -> navController.navigate(Screen.HewanForm.createRoute(id)) },
                onLogout = goToLogin,
                onSessionExpired = goToLogin,
            )

        }

        composable(
            route = Screen.HewanForm.route,
            arguments = listOf(
                navArgument(Screen.HewanForm.ARG_HEWAN_ID) {
                    type = NavType.IntType
                    defaultValue = Screen.HewanForm.NEW_ID
                },
            ),
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Screen.HewanForm.ARG_HEWAN_ID)
                ?: Screen.HewanForm.NEW_ID
            val viewModel: HewanFormViewModel = viewModel(
                key = "hewan_form_$hewanId",
                factory = HewanFormViewModel.factory(
                    repository = container.hewanRepository,
                    hewanId = hewanId.takeIf { it != Screen.HewanForm.NEW_ID },
                ),
            )
            HewanFormScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSessionExpired = goToLogin,
            )
        }

        composable(
            route = Screen.HewanDetail.route,
            arguments = listOf(
                navArgument(Screen.HewanDetail.ARG_HEWAN_ID) { type = NavType.IntType },
            ),
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Screen.HewanDetail.ARG_HEWAN_ID) ?: 0
            val viewModel: HewanDetailViewModel = viewModel(
                key = "hewan_detail_$hewanId",
                factory = HewanDetailViewModel.factory(container.hewanRepository, hewanId),
            )
            HewanDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Screen.HewanForm.createRoute(hewanId)) },
                onSessionExpired = goToLogin,
            )
        }
    }
}

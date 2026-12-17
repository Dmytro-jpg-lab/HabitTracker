package com.example.habittracker.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.habittracker.ui.screens.HabitDetailScreen
import com.example.habittracker.ui.screens.HabitEditScreen
import com.example.habittracker.ui.screens.HabitListScreen

/** Cesty (routes) mezi obrazovkami. */
private object Routes {
    const val LIST = "list"
    const val DETAIL = "detail/{id}"
    const val EDIT = "edit/{id}"
    fun detail(id: Long) = "detail/$id"
    fun edit(id: Long?) = "edit/${id ?: NEW_HABIT}"
    const val NEW_HABIT = -1L
}

/** Navigace aplikace: seznam → detail → úprava. Všechny obrazovky sdílí jeden ViewModel. */
@Composable
fun HabitApp(viewModel: HabitViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            HabitListScreen(
                viewModel = viewModel,
                onAddHabit = { navController.navigate(Routes.edit(null)) },
                onOpenHabit = { id -> navController.navigate(Routes.detail(id)) }
            )
        }
        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: return@composable
            HabitDetailScreen(
                viewModel = viewModel,
                habitId = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.edit(id)) },
                onDeleted = {
                    navController.popBackStack()
                    viewModel.deleteHabit(id)
                }
            )
        }
        composable(
            Routes.EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: Routes.NEW_HABIT
            HabitEditScreen(
                viewModel = viewModel,
                habitId = if (id == Routes.NEW_HABIT) null else id,
                onDone = { navController.popBackStack() }
            )
        }
    }
}

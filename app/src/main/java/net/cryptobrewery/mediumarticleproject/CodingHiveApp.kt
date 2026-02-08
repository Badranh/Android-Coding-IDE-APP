package net.cryptobrewery.mediumarticleproject

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import net.cryptobrewery.mediumarticleproject.ui.editor.EditorScreen
import net.cryptobrewery.mediumarticleproject.ui.projects.ProjectsScreen

@Composable
fun CodingHiveApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "projects") {
        composable("projects") {
            ProjectsScreen(
                onNavigateToEditor = { projectName ->
                    navController.navigate("editor/$projectName")
                }
            )
        }

        composable(
            route = "editor/{projectName}",
            arguments = listOf(
                navArgument("projectName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val projectName = backStackEntry.arguments?.getString("projectName") ?: ""
            EditorScreen(
                projectName = projectName,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

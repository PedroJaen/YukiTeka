package com.yukiteka.android.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yukiteka.android.AppContainer
import com.yukiteka.android.ui.detail.PublicationDetailScreen
import com.yukiteka.android.ui.detail.PublicationDetailViewModel
import com.yukiteka.android.ui.edit.PublicationEditScreen
import com.yukiteka.android.ui.edit.PublicationEditViewModel
import com.yukiteka.android.ui.library.LibraryScreen
import com.yukiteka.android.ui.library.LibraryViewModel

private const val ROUTE_LIBRARY = "library"
private const val ROUTE_DETAIL = "publication/{publicationId}"
private const val ROUTE_EDITOR = "editor?publicationId={publicationId}"
private const val ARG_PUBLICATION_ID = "publicationId"

@Composable
fun YukiTekaNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ROUTE_LIBRARY,
        modifier = modifier,
    ) {
        composable(ROUTE_LIBRARY) {
            val factory = remember(container) {
                LibraryViewModel.Factory(container.publicationRepository, container.syncCoordinator)
            }
            val viewModel: LibraryViewModel = viewModel(factory = factory)
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LibraryScreen(
                state = state,
                onSearchChange = viewModel::setSearch,
                onToggleType = viewModel::toggleType,
                onToggleStatus = viewModel::toggleStatus,
                onSortChange = viewModel::setSort,
                onClearFilters = viewModel::clearFilters,
                onAdd = { navController.navigate(ROUTE_EDITOR) },
                onOpen = { id ->
                    navController.navigate("publication/${Uri.encode(id)}")
                },
                onRetry = viewModel::retry,
                onSync = viewModel::syncNow,
                onClearSyncStatus = viewModel::clearSyncStatus,
            )
        }

        composable(
            route = ROUTE_DETAIL,
            arguments = listOf(navArgument(ARG_PUBLICATION_ID) { type = NavType.StringType }),
        ) { entry ->
            val publicationId = entry.arguments?.getString(ARG_PUBLICATION_ID) ?: return@composable
            val factory = remember(container, publicationId) {
                PublicationDetailViewModel.Factory(
                    repository = container.publicationRepository,
                    service = container.publicationService,
                    id = publicationId,
                )
            }
            val viewModel: PublicationDetailViewModel = viewModel(factory = factory)
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.publication?.deletedAt) {
                if (state.publication?.deletedAt != null) {
                    navController.popBackStack()
                }
            }

            PublicationDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onEdit = {
                    navController.navigate(
                        "editor?$ARG_PUBLICATION_ID=${Uri.encode(publicationId)}",
                    )
                },
                onDelete = viewModel::delete,
                onRetry = viewModel::retry,
                onSetCollectionStatus = viewModel::setCollectionStatus,
                onSetUnitStatus = viewModel::setUnitStatus,
                onOpen = { relatedId ->
                    navController.navigate("publication/${Uri.encode(relatedId)}")
                },
            )
        }

        composable(
            route = ROUTE_EDITOR,
            arguments = listOf(
                navArgument(ARG_PUBLICATION_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { entry ->
            val publicationId = entry.arguments?.getString(ARG_PUBLICATION_ID)
            val factory = remember(container, publicationId) {
                PublicationEditViewModel.Factory(
                    repository = container.publicationRepository,
                    service = container.publicationService,
                    id = publicationId,
                )
            }
            val viewModel: PublicationEditViewModel = viewModel(factory = factory)
            val state by viewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(state.saved) {
                if (state.saved) {
                    navController.popBackStack()
                }
            }

            PublicationEditScreen(
                state = state,
                onFormChange = viewModel::updateForm,
                onSave = viewModel::save,
                onBack = { navController.popBackStack() },
                onRetry = viewModel::retryLoad,
            )
        }
    }
}

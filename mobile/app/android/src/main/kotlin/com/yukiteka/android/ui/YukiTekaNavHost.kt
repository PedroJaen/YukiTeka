package com.yukiteka.android.ui

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yukiteka.android.AppContainer
import com.yukiteka.android.data.sync.DriveSyncWorker
import com.yukiteka.android.data.sync.GoogleDriveAuth
import com.yukiteka.android.ui.detail.PublicationDetailScreen
import com.yukiteka.android.ui.detail.PublicationDetailViewModel
import com.yukiteka.android.ui.edit.PublicationEditScreen
import com.yukiteka.android.ui.edit.PublicationEditViewModel
import com.yukiteka.android.ui.library.LibraryScreen
import com.yukiteka.android.ui.library.LibraryViewModel
import kotlinx.coroutines.launch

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
                LibraryViewModel.Factory(
                    container.publicationRepository,
                    container.localSyncCoordinator,
                    container.driveSyncCoordinator,
                )
            }
            val viewModel: LibraryViewModel = viewModel(factory = factory)
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            fun storeTokenAndSync(token: String) {
                container.accessTokenProvider.setAccessToken(token)
                DriveSyncWorker.enqueueNow(context)
                viewModel.syncDriveNow(onAuthError = { container.accessTokenProvider.setAccessToken(null) })
            }
            val authLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartIntentSenderForResult(),
            ) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    runCatching {
                        GoogleDriveAuth.getResultFromIntent(context, result.data).accessToken
                    }.onSuccess { token ->
                        if (!token.isNullOrBlank()) {
                            storeTokenAndSync(token)
                        }
                    }
                }
            }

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
                onDriveSync = {
                    val activity = context as? Activity ?: return@LibraryScreen
                    scope.launch {
                        runCatching { GoogleDriveAuth.authorize(activity) }
                            .onSuccess { authResult ->
                                val token = authResult.accessToken
                                if (!token.isNullOrBlank()) {
                                    storeTokenAndSync(token)
                                } else {
                                    val pending = authResult.pendingIntent ?: return@onSuccess
                                    authLauncher.launch(
                                        IntentSenderRequest.Builder(pending.intentSender).build(),
                                    )
                                }
                            }
                            .onFailure {
                                // Surface through normal sync status by attempting sync (will fail with clear message).
                                viewModel.syncDriveNow(onAuthError = { container.accessTokenProvider.setAccessToken(null) })
                            }
                    }
                },
                onClearDriveSyncStatus = viewModel::clearDriveSyncStatus,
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

package com.watchly.tv.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.watchly.tv.data.local.ProfileStore
import com.watchly.tv.data.local.TokenStore
import com.watchly.tv.presentation.auth.AuthScreen
import com.watchly.tv.presentation.auth.AuthViewModel
import com.watchly.tv.presentation.components.LocalFocusMemory
import com.watchly.tv.presentation.details.DetailsScreen
import com.watchly.tv.presentation.home.BrowseScreen
import com.watchly.tv.presentation.library.*
import com.watchly.tv.presentation.player.PlayerScreen
import com.watchly.tv.presentation.profile.ProfileEditScreen
import com.watchly.tv.presentation.profile.ProfileSelectionScreen
import com.watchly.tv.presentation.splash.SplashScreen

@Composable
fun WatchlyApp(vm: AppViewModel) {

    val state by vm.state.collectAsState()

    val authVm = remember { AuthViewModel() }
    val authState by authVm.state.collectAsState()

    val context = LocalContext.current
    val tokenStore = remember { TokenStore(context) }

    var splashFinished by rememberSaveable {
        mutableStateOf(false)
    }

    var navigationCompleted by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        authVm.checkSession(tokenStore.getToken())
    }

    LaunchedEffect(authState.authResponse) {
        val response = authState.authResponse
        val token = response?.token

        if (!token.isNullOrBlank()) {
            tokenStore.saveToken(token)

            if (!navigationCompleted) {
                navigationCompleted = true
                vm.authenticationSucceeded(token, response.name)
            }
        }
    }

    LaunchedEffect(
        splashFinished,
        authState.sessionChecked,
        authState.authResponse
    ) {
        if (
            splashFinished &&
            authState.sessionChecked &&
            !navigationCompleted
        ) {
            val response = authState.authResponse
            val token = response?.token

            if (!token.isNullOrBlank()) {
                navigationCompleted = true
                vm.authenticationSucceeded(token, response.name)
            } else if (authState.errorMessage == null) {
                navigationCompleted = true
                vm.showAuth()
            } else if (
                authState.errorMessage?.contains("Session expired") == true
            ) {
                tokenStore.clearAllTokens()
                navigationCompleted = true
                vm.showAuth()
            }
        }
    }

    // Fetch real profiles whenever the account session becomes available.
    LaunchedEffect(state.accountToken) {
        if (!state.accountToken.isNullOrBlank()) {
            vm.loadProfiles(context)
        }
    }

    LaunchedEffect(state.profiles) {
        ProfileStore(context).save(state.profiles)
    }

    val holder = rememberSaveableStateHolder()

    BackHandler(enabled = state.backStack.size > 1) {
        vm.back()
    }

    Surface(
        Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Crossfade(
            targetState = state.backStack.last(),
            label = "screen"
        ) { screen ->

            holder.SaveableStateProvider(screen.toString()) {

                val memory = rememberSaveable {
                    mutableStateOf<String?>(null)
                }

                CompositionLocalProvider(
                    LocalFocusMemory provides memory
                ) {

                    when (screen) {

                        Screen.Splash -> SplashScreen(
                            onFinished = { splashFinished = true }
                        )

                        Screen.Auth -> AuthScreen(
                            onLogin = { email, password ->
                                authVm.login(email, password)
                            },
                            onRegister = { name, email, password ->
                                authVm.register(name, email, password)
                            },
                            isLoading = authState.isLoading,
                            errorMessage = authState.errorMessage
                        )

                        Screen.Profiles -> ProfileSelectionScreen(
                            profiles = state.profiles,
                            onSelect = { profile ->
                                vm.select(profile, context)
                            },
                            onEdit = {
                                vm.open(Screen.EditProfile(it))
                            }
                        )

                        is Screen.EditProfile -> ProfileEditScreen(
                            profile = state.profiles.find {
                                it.id == screen.id
                            },
                            canDelete = state.profiles.size > 1,
                            onSave = { name, color ->
                                if (screen.id == null) {
                                    vm.createBackendProfile(
                                        context,
                                        name
                                    )
                                    true
                                } else {
                                    vm.save(screen.id, name, color)
                                }
                            },
                            onDelete = {
                                screen.id?.let(vm::delete)
                            },
                            onCancel = vm::back
                        )

                        Screen.Home,
                        Screen.Movies,
                        Screen.Shows -> BrowseScreen(
                            screen,
                            state,
                            vm
                        )

                        is Screen.Search -> SearchScreen(
                            screen.query,
                            state,
                            vm
                        )

                        Screen.MyList -> MyListScreen(
                            state,
                            vm
                        )

                        Screen.Continue -> ContinueScreen(
                            state,
                            vm
                        )

                        Screen.Settings -> SettingsScreen(
                            state,
                            vm
                        )

                        is Screen.Details -> DetailsScreen(
                            screen.id,
                            state,
                            vm
                        )

                        is Screen.Player -> PlayerScreen(
                            screen.id,
                            screen.episode,
                            state,
                            vm
                        )
                    }
                }
            }
        }
    }
}


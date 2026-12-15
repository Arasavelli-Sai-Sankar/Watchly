package com.watchly.tv.presentation.navigation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.watchly.tv.data.local.ProfileStore
import com.watchly.tv.data.local.TokenStore
import com.watchly.tv.data.model.*
import com.watchly.tv.data.remote.ProfileRepository
import com.watchly.tv.data.sample.SampleProfiles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Splash : Screen
    data object Auth : Screen
    data object Profiles : Screen
    data class EditProfile(val id: Int?) : Screen
    data object Home : Screen
    data object Movies : Screen
    data object Shows : Screen
    data class Search(val query: String = "") : Screen
    data object MyList : Screen
    data object Continue : Screen
    data object Settings : Screen
    data class Details(val id: Int) : Screen
    data class Player(val id: Int, val episode: String = "") : Screen
}

data class AppState(
    val backStack: List<Screen> = listOf(Screen.Splash),
    val profiles: List<Profile> = SampleProfiles.profiles,
    val selected: Profile? = null,
    val myList: List<Int> = listOf(2, 101),
    val progress: Map<Int, Progress> = mapOf(
        1 to Progress(0.42f),
        101 to Progress(0.65f, "S1 E2 · Episode 2"),
        3 to Progress(0.18f)
    ),
    val accountToken: String? = null,
    val profileToken: String? = null,
    val userName: String? = null,
    val authError: String? = null,
    val profileError: String? = null,
    val isLoadingProfiles: Boolean = false,
    val watched: Set<String> = setOf("101:S1 E1 · Episode 1")
)

class AppViewModel : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state = _state.asStateFlow()

    private val profileRepository = ProfileRepository()

    fun restore(saved: Map<Int, Progress>) =
        _state.update { it.copy(progress = it.progress + saved) }

    fun restoreProfiles(saved: List<Profile>) {
        if (saved.isNotEmpty()) {
            _state.update { it.copy(profiles = saved) }
        }
    }

    fun showAuth() = _state.update {
        it.copy(backStack = listOf(Screen.Auth), authError = null)
    }

    fun authenticationSucceeded(token: String, name: String?) {
        _state.update {
            it.copy(
                accountToken = token,
                userName = name,
                authError = null,
                profileError = null,
                profileToken = null,
                backStack = listOf(Screen.Profiles)
            )
        }
    }

    fun loadProfiles(context: Context) {
        val accountToken = _state.value.accountToken ?: return

        viewModelScope.launch {
            _state.update {
                it.copy(isLoadingProfiles = true, profileError = null)
            }

            try {
                val profiles = profileRepository.getProfiles(accountToken)

                _state.update {
                    it.copy(
                        profiles = profiles,
                        isLoadingProfiles = false,
                        profileError = null
                    )
                }

                ProfileStore(context).save(profiles)

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingProfiles = false,
                        profileError = e.message
                            ?: "Unable to load profiles."
                    )
                }
            }
        }
    }

    fun createBackendProfile(
        context: Context,
        name: String
    ) {
        val accountToken = _state.value.accountToken ?: return
        val cleanName = name.trim()

        if (cleanName.isBlank()) return

        val current = _state.value

        if (current.profiles.size >= 5) {
            _state.update {
                it.copy(profileError = "You can add up to 5 profiles.")
            }
            return
        }

        if (current.profiles.any {
                it.name.equals(cleanName, ignoreCase = true)
            }) {
            _state.update {
                it.copy(profileError = "A profile with this name already exists.")
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(isLoadingProfiles = true, profileError = null)
            }

            try {
                val response = profileRepository.createProfile(
                    accountToken = accountToken,
                    name = cleanName
                )

                val backendId = response.profileId
                    ?: throw IllegalStateException("Profile ID missing")

                val color = current.profiles.size
                    .let { SampleProfiles.avatarColors[it % SampleProfiles.avatarColors.size] }

                val newProfile = Profile(
                    id = ((_state.value.profiles.maxOfOrNull { it.id } ?: 0) + 1),
                    name = response.profileName ?: cleanName,
                    avatarColor = color,
                    backendId = backendId
                )

                val updatedProfiles = _state.value.profiles + newProfile

                ProfileStore(context).save(updatedProfiles)

                _state.update {
                    it.copy(
                        profiles = updatedProfiles,
                        isLoadingProfiles = false,
                        profileError = null,
                        backStack = it.backStack.dropLast(1)
                    )
                }

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingProfiles = false,
                        profileError = e.message ?: "Unable to create profile."
                    )
                }
            }
        }
    }
    fun select(profile: Profile, context: Context) {
        val accountToken = _state.value.accountToken ?: return
        val backendId = profile.backendId

        if (backendId.isNullOrBlank()) {
            _state.update {
                it.copy(
                    profileError = "This profile is not linked to your account. Refresh profiles and try again."
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(isLoadingProfiles = true, profileError = null)
            }

            try {
                val response = profileRepository.selectProfile(
                    accountToken,
                    backendId
                )

                val profileToken = response.token
                    ?: throw IllegalStateException("Profile token missing")

                TokenStore(context).saveProfileToken(profileToken)

                _state.update {
                    it.copy(
                        selected = profile,
                        profileToken = profileToken,
                        isLoadingProfiles = false,
                        profileError = null,
                        backStack = listOf(Screen.Profiles, Screen.Home)
                    )
                }

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingProfiles = false,
                        profileError = e.message
                            ?: "Unable to select profile."
                    )
                }
            }
        }
    }

    fun setAuthError(message: String?) = _state.update {
        it.copy(authError = message)
    }

    fun logout() = _state.update {
        it.copy(
            accountToken = null,
            profileToken = null,
            userName = null,
            selected = null,
            authError = null,
            profileError = null,
            backStack = listOf(Screen.Auth)
        )
    }

    fun finishSplash() = _state.update {
        it.copy(backStack = listOf(Screen.Auth))
    }

    fun open(screen: Screen) =
        _state.update { it.copy(backStack = it.backStack + screen) }

    fun openTab(screen: Screen) = _state.update {
        val root = listOf(Screen.Profiles, Screen.Home)
        it.copy(backStack = if (screen == Screen.Home) root else root + screen)
    }

    fun switchProfile() = _state.update {
        it.copy(backStack = listOf(Screen.Profiles))
    }

    fun back() = _state.update {
        if (it.backStack.size > 1) {
            it.copy(backStack = it.backStack.dropLast(1))
        } else it
    }

    fun selectLocal(profile: Profile) {
        _state.update {
            it.copy(selected = profile)
        }
        open(Screen.Home)
    }

    fun toggleList(id: Int) = _state.update {
        it.copy(myList = if (id in it.myList) it.myList - id else it.myList + id)
    }

    fun saveProgress(id: Int, episode: String, fraction: Float) =
        _state.update {
            val done = fraction >= 0.9f
            it.copy(
                progress = when {
                    done -> it.progress - id
                    fraction > 0f -> it.progress + (id to Progress(fraction, episode))
                    else -> it.progress
                },
                watched = if (done && episode.isNotEmpty()) {
                    it.watched + "$id:$episode"
                } else it.watched
            )
        }

    fun save(id: Int?, name: String, color: Long): Boolean {
        val current = _state.value
        val cleanName = name.trim()

        if (cleanName.isBlank()) return false

        if (current.profiles.any {
                it.id != id && it.name.equals(cleanName, ignoreCase = true)
            }) return false

        if (id == null && current.profiles.size >= 5) return false
        if (id != null && current.profiles.none { it.id == id }) return false

        val updated = if (id == null) {
            val newId = (current.profiles.maxOfOrNull { it.id } ?: 0) + 1
            current.profiles + Profile(newId, cleanName, color)
        } else {
            current.profiles.map {
                if (it.id == id) {
                    it.copy(name = cleanName, avatarColor = color)
                } else it
            }
        }

        _state.update { it.copy(profiles = updated) }
        back()
        return true
    }

    fun delete(id: Int) {
        _state.update { s ->
            if (s.profiles.size <= 1) s
            else s.copy(profiles = s.profiles.filterNot { it.id == id })
        }
        back()
    }
}



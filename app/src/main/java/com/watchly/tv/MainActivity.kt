package com.watchly.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.watchly.tv.data.local.ProgressStore
import com.watchly.tv.data.local.ProfileStore
import com.watchly.tv.presentation.navigation.AppViewModel
import com.watchly.tv.presentation.navigation.WatchlyApp
import com.watchly.tv.ui.theme.WatchlyTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            viewModel.restore(ProgressStore(this).all())
            viewModel.restoreProfiles(ProfileStore(this).all())
        }
        setContent { WatchlyTheme { WatchlyApp(viewModel) } }
    }
}

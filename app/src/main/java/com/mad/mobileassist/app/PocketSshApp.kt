package com.mad.mobileassist.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.fragment.app.FragmentActivity
import com.mad.mobileassist.data.BiometricSecretVault
import com.mad.mobileassist.data.JschSshSessionRepository
import com.mad.mobileassist.data.SecureHostStorage
import com.mad.mobileassist.presentation.SshViewModel
import com.mad.mobileassist.presentation.screens.SshWorkbenchScreen

@Composable
fun PocketSshApp() {
    val context = LocalContext.current
    val storage = remember(context) { SecureHostStorage(context) }
    val biometricVault = remember(context) { BiometricSecretVault(context) }
    val sessionRepository = remember { JschSshSessionRepository() }
    val viewModel: SshViewModel = viewModel(
        factory = SshViewModel.factory(sessionRepository, storage, biometricVault)
    )
    SshWorkbenchScreen(
        viewModel = viewModel,
        hostActivity = context as? FragmentActivity
    )
}

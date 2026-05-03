package com.mad.mobileassist

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.mad.mobileassist.app.PocketSshApp
import com.mad.mobileassist.ui.theme.MobileAssistTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MobileAssistTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PocketSshApp()
                }
            }
        }
    }
}

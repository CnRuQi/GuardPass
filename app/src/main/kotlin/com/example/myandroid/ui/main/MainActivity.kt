package com.example.myandroid.ui.main

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.myandroid.R
import com.example.myandroid.ui.AppNavHost
import com.example.myandroid.ui.theme.GuardPassTheme
import com.example.myandroid.util.BiometricHelper
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

class MainActivity : FragmentActivity() {
    private val locked = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        locked.value = shouldLock()
        setContent {
            GuardPassTheme {
                AppLockGate(
                    activity = this,
                    locked = locked.value,
                    onUnlock = { locked.value = false }
                ) {
                    AppNavHost()
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && shouldLock()) {
            locked.value = true
        }
    }

    private fun shouldLock(): Boolean =
        BiometricHelper.isEnabled(this) && BiometricHelper.isBiometricAvailable(this)
}

@Composable
private fun AppLockGate(
    activity: FragmentActivity,
    locked: Boolean,
    onUnlock: () -> Unit,
    content: @Composable () -> Unit
) {
    var attempt by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }

    if (!locked) {
        content()
    } else {
        LaunchedEffect(locked, attempt) {
            BiometricHelper.authenticate(activity, object : BiometricHelper.AuthenticationCallback {
                override fun onAuthenticated() {
                    error = null
                    onUnlock()
                }

                override fun onError(message: String) {
                    error = message.ifBlank { "验证未完成" }
                }

                override fun onFailed() {
                    error = "未匹配，请重试"
                }
            })
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MiuixTheme.colorScheme.surface
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    cornerRadius = 20.dp,
                    insideMargin = PaddingValues(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_lock),
                            contentDescription = "应用已锁定",
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "GuardPass 已锁定",
                            style = MiuixTheme.textStyles.title2,
                            color = MiuixTheme.colorScheme.onSurfaceContainer
                        )
                        Text(
                            text = error ?: "验证身份后继续访问密码库",
                            color = if (error == null) MiuixTheme.colorScheme.onBackgroundVariant else MiuixTheme.colorScheme.error,
                            style = MiuixTheme.textStyles.body2
                        )
                        Button(
                            onClick = {
                                error = null
                                attempt++
                            },
                            minHeight = 48.dp,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("重新验证", color = MiuixTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    }
}

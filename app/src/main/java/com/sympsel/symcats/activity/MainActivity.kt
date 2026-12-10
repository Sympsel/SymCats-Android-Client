package com.sympsel.symcats.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.sympsel.symcats.ui.component.KeyboardDismissArea
import com.sympsel.symcats.ui.navigation.MainScreenWithBottomNav
import com.sympsel.symcats.viewmodel.MainViewModel

/**
 * 应用主界面容器。
 *
 * 承载底部导航、业务页面和退出登录后的登录页回跳。
 */
class MainActivity : AppCompatActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KeyboardDismissArea {
                MainScreenWithBottomNav(
                    viewModel = mainViewModel,
                    onLoggedOut = {
                        startActivity(
                            Intent(this@MainActivity, LoginActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )
                        finish()
                    }
                )
            }
        }
    }
}

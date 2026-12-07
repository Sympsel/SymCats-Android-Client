package com.sympsel.symcats.activity

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sympsel.symcats.ui.style.GlobalBackgroundColor

class MineActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MinePlaceholder()
        }
    }
}

@Composable
private fun MinePlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "个人中心")
    }
}

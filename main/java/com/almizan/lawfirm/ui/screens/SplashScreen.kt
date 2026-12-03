package com.almizan.lawfirm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.almizan.lawfirm.ui.theme.GoldAccent
import com.almizan.lawfirm.ui.theme.NavyPrimary

@Composable
fun SplashScreen(onUnlockRequested: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyPrimary)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Balance, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(84.dp))
        Spacer(Modifier.height(20.dp))
        Text("الميزان", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("منظومة إدارة مكاتب المحاماة والقضايا", color = Color(0xFFDDE3FF), fontSize = 15.sp)
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = onUnlockRequested,
            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Icon(Icons.Default.Fingerprint, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("الدخول ببصمة الإصبع", fontWeight = FontWeight.Bold)
        }
    }
}

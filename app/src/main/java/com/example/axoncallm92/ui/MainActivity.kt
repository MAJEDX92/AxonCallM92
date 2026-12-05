package com.example.axoncallm92.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.axoncallm92.core.Integrity
import com.example.axoncallm92.core.PhoneNumbers
import com.example.axoncallm92.ui.screens.BlockedScreen
import com.example.axoncallm92.ui.screens.EditNameDialog
import com.example.axoncallm92.ui.screens.LogScreen
import com.example.axoncallm92.ui.screens.NumberSheet
import com.example.axoncallm92.ui.screens.SearchScreen
import com.example.axoncallm92.ui.screens.SettingsScreen
import com.example.axoncallm92.ui.theme.AxonBackground
import com.example.axoncallm92.ui.theme.AxonStyles
import com.example.axoncallm92.ui.theme.AxonTheme
import com.example.axoncallm92.ui.theme.LocalAxon

class MainActivity : ComponentActivity() {

    private lateinit var state: AppState
    private var roleHeld by mutableStateOf(false)
    private var hasLogPermission by mutableStateOf(false)
    private var hasNotifyPermission by mutableStateOf(false)

    private val roleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        updateStatus()
        askPermissions()
    }
    private val permLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        updateStatus()
        state.refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        state = AppState(this)
        updateStatus()
        handleIntent(intent)

        val genuine = Integrity.isGenuine(this)
        setContent {
            AxonTheme(if (genuine) state.style else AxonStyles.GlassBlack) {
                AxonBackground {
                    if (genuine) MainUi() else TamperedUi()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        state.refresh()
    }

    private fun handleIntent(intent: Intent) {
        val number = intent.getStringExtra(EXTRA_NUMBER)?.let { PhoneNumbers.normalize(it) }
        if (number.isNullOrEmpty()) return
        if (intent.getBooleanExtra(EXTRA_EDIT, false)) state.editNumber = number
        else state.sheetNumber = number
        intent.removeExtra(EXTRA_NUMBER)
    }

    private fun updateStatus() {
        roleHeld = getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        hasLogPermission = checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
        hasNotifyPermission = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    private fun setup() {
        val rm = getSystemService(RoleManager::class.java)
        if (!roleHeld && rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
        } else {
            askPermissions()
        }
    }

    private fun askPermissions() {
        val perms = buildList {
            if (!hasLogPermission) add(Manifest.permission.READ_CALL_LOG)
            if (!hasNotifyPermission && Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (perms.isNotEmpty()) permLauncher.launch(perms.toTypedArray())
    }

    @Composable
    private fun MainUi() {
        val s = LocalAxon.current
        val setupNeeded = !roleHeld || !hasLogPermission || !hasNotifyPermission
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { Header() },
            bottomBar = {
                NavigationBar(containerColor = s.bgBottom.copy(alpha = 0.92f), tonalElevation = 0.dp) {
                    TabItem(Tab.LOG, "السجل", Icons.Rounded.History)
                    TabItem(Tab.SEARCH, "بحث", Icons.Rounded.Search)
                    TabItem(Tab.BLOCKED, "الحظر", Icons.Rounded.Block)
                    TabItem(Tab.SETTINGS, "الإعدادات", Icons.Rounded.Settings)
                }
            }
        ) { padding ->
            when (state.tab) {
                Tab.LOG -> LogScreen(state, padding, setupNeeded, hasLogPermission, ::setup)
                Tab.SEARCH -> SearchScreen(state, padding)
                Tab.BLOCKED -> BlockedScreen(state, padding)
                Tab.SETTINGS -> SettingsScreen(state, padding, roleHeld, ::setup)
            }
        }
        state.sheetNumber?.let { NumberSheet(state, it) }
        state.editNumber?.let { EditNameDialog(state, it) }
    }

    @Composable
    private fun androidx.compose.foundation.layout.RowScope.TabItem(tab: Tab, label: String, icon: ImageVector) {
        val s = LocalAxon.current
        NavigationBarItem(
            selected = state.tab == tab,
            onClick = { state.tab = tab },
            icon = { Icon(icon, null) },
            label = { Text(label, fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = s.accent,
                selectedTextColor = s.accent,
                indicatorColor = s.accent.copy(alpha = 0.14f),
                unselectedIconColor = s.textDim,
                unselectedTextColor = s.textDim
            )
        )
    }

    @Composable
    private fun Header() {
        val s = LocalAxon.current
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("AxonCall", color = s.text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("معرّف المتصل وحظر الإزعاج", color = s.textDim, fontSize = 12.sp)
            }
            Text("M92", color = s.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    private fun TamperedUi() {
        val s = LocalAxon.current
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Warning, null, tint = s.danger, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(16.dp))
            Text("نسخة معدّلة غير رسمية", color = s.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "هذه النسخة ليست موقّعة من مطوّر AxonCall M92. حمّل النسخة الرسمية من github.com/MAJEDX92/AxonCallM92",
                color = s.textDim, textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(1.dp))
        }
    }

    companion object {
        const val EXTRA_NUMBER = "number"
        const val EXTRA_EDIT = "edit"
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.UserEntity
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.QualityVerificationScreen
import com.example.ui.screens.SendMediaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransfersScreen
import com.example.ui.theme.OriginalShareTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NavTab

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            OriginalShareTheme {
                val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
                val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
                val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
                val transfers by viewModel.transfers.collectAsStateWithLifecycle()
                val selectedMedia by viewModel.selectedMedia.collectAsStateWithLifecycle()
                val selectedRecipient by viewModel.selectedRecipient.collectAsStateWithLifecycle()
                val contacts by viewModel.contacts.collectAsStateWithLifecycle()
                val testSuiteState by viewModel.testSuiteState.collectAsStateWithLifecycle()
                val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                var showOnboarding by remember { mutableStateOf(false) }

                LaunchedEffect(userMessage) {
                    userMessage?.let { msg ->
                        snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
                        viewModel.clearUserMessage()
                    }
                }

                if (showOnboarding) {
                    OnboardingScreen(
                        onCompleteAuth = { _, _ ->
                            showOnboarding = false
                        }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.background
                            ) {
                                NavigationBarItem(
                                    selected = selectedTab == NavTab.TRANSFERS,
                                    onClick = { viewModel.setTab(NavTab.TRANSFERS) },
                                    icon = { Icon(imageVector = Icons.Default.History, contentDescription = "Transfers") },
                                    label = { Text("Transfers", fontWeight = if (selectedTab == NavTab.TRANSFERS) FontWeight.ExtraBold else FontWeight.Medium) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = com.example.ui.theme.BoldPrimary,
                                        selectedTextColor = com.example.ui.theme.BoldPrimary,
                                        indicatorColor = com.example.ui.theme.BoldPrimaryContainer
                                    )
                                )

                                NavigationBarItem(
                                    selected = selectedTab == NavTab.SEND,
                                    onClick = { viewModel.setTab(NavTab.SEND) },
                                    icon = { Icon(imageVector = Icons.Default.Send, contentDescription = "Send") },
                                    label = { Text("Send Media", fontWeight = if (selectedTab == NavTab.SEND) FontWeight.ExtraBold else FontWeight.Medium) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = com.example.ui.theme.BoldPrimary,
                                        selectedTextColor = com.example.ui.theme.BoldPrimary,
                                        indicatorColor = com.example.ui.theme.BoldPrimaryContainer
                                    )
                                )

                                NavigationBarItem(
                                    selected = selectedTab == NavTab.CONTACTS,
                                    onClick = { viewModel.setTab(NavTab.CONTACTS) },
                                    icon = { Icon(imageVector = Icons.Default.People, contentDescription = "Contacts") },
                                    label = { Text("Contacts", fontWeight = if (selectedTab == NavTab.CONTACTS) FontWeight.ExtraBold else FontWeight.Medium) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = com.example.ui.theme.BoldPrimary,
                                        selectedTextColor = com.example.ui.theme.BoldPrimary,
                                        indicatorColor = com.example.ui.theme.BoldPrimaryContainer
                                    )
                                )

                                NavigationBarItem(
                                    selected = selectedTab == NavTab.TEST_SUITE,
                                    onClick = { viewModel.setTab(NavTab.TEST_SUITE) },
                                    icon = { Icon(imageVector = Icons.Default.Verified, contentDescription = "Test Suite") },
                                    label = { Text("Verify Test", fontWeight = if (selectedTab == NavTab.TEST_SUITE) FontWeight.ExtraBold else FontWeight.Medium) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = com.example.ui.theme.BoldPrimary,
                                        selectedTextColor = com.example.ui.theme.BoldPrimary,
                                        indicatorColor = com.example.ui.theme.BoldPrimaryContainer
                                    )
                                )

                                NavigationBarItem(
                                    selected = selectedTab == NavTab.SETTINGS,
                                    onClick = { viewModel.setTab(NavTab.SETTINGS) },
                                    icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings") },
                                    label = { Text("Settings", fontWeight = if (selectedTab == NavTab.SETTINGS) FontWeight.ExtraBold else FontWeight.Medium) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = com.example.ui.theme.BoldPrimary,
                                        selectedTextColor = com.example.ui.theme.BoldPrimary,
                                        indicatorColor = com.example.ui.theme.BoldPrimaryContainer
                                    )
                                )
                            }
                        }
                    ) { innerPadding ->
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (selectedTab) {
                                NavTab.TRANSFERS -> {
                                    TransfersScreen(
                                        transfers = transfers,
                                        activeFilter = historyFilter,
                                        onFilterChange = { viewModel.setHistoryFilter(it) },
                                        onDownload = { viewModel.downloadReceivedTransfer(it) },
                                        onDelete = { viewModel.deleteTransfer(it) },
                                        onNavigateToSend = { viewModel.setTab(NavTab.SEND) }
                                    )
                                }

                                NavTab.SEND -> {
                                    SendMediaScreen(
                                        selectedMedia = selectedMedia,
                                        selectedRecipient = selectedRecipient,
                                        contacts = contacts,
                                        onAddUris = { viewModel.addSelectedUris(it) },
                                        onRemoveItem = { viewModel.removeSelectedMedia(it) },
                                        onSelectRecipient = { viewModel.selectRecipient(it) },
                                        onAddSampleImage = { viewModel.addSample4KTestImage() },
                                        onAddSampleVideo = { viewModel.addSample4KTestVideo() },
                                        onSendUpload = { viewModel.startMediaUpload() }
                                    )
                                }

                                NavTab.CONTACTS -> {
                                    ContactsScreen(
                                        contacts = contacts,
                                        onSelectContactToSend = { contact ->
                                            viewModel.selectRecipient(contact)
                                            viewModel.setTab(NavTab.SEND)
                                        }
                                    )
                                }

                                NavTab.TEST_SUITE -> {
                                    QualityVerificationScreen(
                                        state = testSuiteState,
                                        onRun4KVideoTest = { viewModel.runVerificationTestSuite(is4KVideoTest = true) },
                                        onRunImageTest = { viewModel.runVerificationTestSuite(is4KVideoTest = false) }
                                    )
                                }

                                NavTab.SETTINGS -> {
                                    SettingsScreen(
                                        user = currentUser
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

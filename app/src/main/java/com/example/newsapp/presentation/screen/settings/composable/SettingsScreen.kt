package com.example.newsapp.presentation.screen.settings.composable

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.newsapp.R
import com.example.newsapp.presentation.screen.settings.viewmodel.SettingsCommand
import com.example.newsapp.presentation.screen.settings.viewmodel.SettingsState
import com.example.newsapp.presentation.screen.settings.viewmodel.SettingsViewModel
import com.example.newsapp.presentation.utils.toReadableFormat


@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(), onResult = {
            viewModel.processCommands(SettingsCommand.SetNotificationEnabled(it))
        })
    Scaffold(
        modifier = modifier.fillMaxSize(), topBar = {
            TopAppBar(title = {
                Text(
                    text = stringResource(R.string.settings)
                )
            }, navigationIcon = {
                Icon(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clickable {
                            onBackClick()
                        },
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back_arrow)
                )
            })
        }) { innerPadding ->
        val state = viewModel.state.collectAsState()

        when (val currentState = state.value) {
            is SettingsState.Configuration -> {

                LazyColumn(
                    contentPadding = innerPadding, verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCard(
                            modifier = Modifier.padding(16.dp),
                            title = stringResource(R.string.language),
                            subtitle = stringResource(R.string.select_app_language)
                        ) {
                            SettingsDropdown(
                                items = currentState.languages,
                                selectedItem = currentState.language,
                                onItemClick = {
                                    viewModel.processCommands(
                                        SettingsCommand.SelectLanguage(
                                            it
                                        )
                                    )
                                },
                                itemAsString = {
                                    it.toReadableFormat()
                                })
                        }
                    }

                    item {
                        SettingsCard(
                            modifier = Modifier.padding(16.dp),
                            title = stringResource(R.string.update_interval),
                            subtitle = stringResource(R.string.how_often_the_news_should_be_updated)
                        ) {
                            SettingsDropdown(
                                items = currentState.intervals,
                                selectedItem = currentState.interval,
                                onItemClick = {
                                    viewModel.processCommands(
                                        SettingsCommand.SelectInterval(
                                            it
                                        )
                                    )
                                },
                                itemAsString = {
                                    it.toReadableFormat()
                                })
                        }
                    }

                    item {
                        SettingsCard(
                            modifier = Modifier.padding(16.dp),
                            title = stringResource(R.string.notifications),
                            subtitle = stringResource(R.string.enable_or_disable_notifications)
                        ) {
                            Switch(
                                checked = currentState.notificationEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        viewModel.processCommands(
                                            SettingsCommand.SetNotificationEnabled(
                                                enabled
                                            )
                                        )
                                    }
                                })
                        }
                    }

                    item {
                        SettingsCard(
                            modifier = Modifier.padding(16.dp),
                            title = stringResource(R.string.data_usage),
                            subtitle = stringResource(R.string.update_over_wifi_only)
                        ) {
                            Switch(
                                checked = currentState.wifiOnly, onCheckedChange = {
                                    viewModel.processCommands(
                                        SettingsCommand.SetWifiOnly(
                                            it
                                        )
                                    )
                                })
                        }
                    }

                }
            }

            is SettingsState.Initial -> {
                Text(
                    text = stringResource(R.string.loading)
                )
            }

        }
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier, title: String, subtitle: String, content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title, fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun <T> SettingsDropdown(
    modifier: Modifier = Modifier,
    items: List<T>,
    selectedItem: T,
    onItemClick: (T) -> Unit,
    itemAsString: @Composable (T) -> String
) {

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        modifier = modifier.fillMaxWidth(),
        expanded = expanded,
        onExpandedChange = { expanded = it }) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true
                ),
            value = itemAsString(selectedItem),
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            })
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },

            ) {
            items.forEach { item ->
                DropdownMenuItem(text = { Text(text = itemAsString(item)) }, onClick = {
                    onItemClick(item)
                    expanded = false
                })
            }
        }
    }
}

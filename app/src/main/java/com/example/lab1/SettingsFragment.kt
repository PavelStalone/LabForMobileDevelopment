package com.example.lab1

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.compose.content
import com.example.lab1.store.StarWarsCache
import com.example.lab1.store.datastore.SettingsDataStore
import com.example.lab1.store.file.ExternalFileStorage
import com.example.lab1.store.file.InternalFileStorage
import com.example.lab1.store.inMemory.InMemoryCache
import com.example.lab1.store.sharedPrefs.SettingsSharedPreferences
import com.example.lab1.ui.icon.CloneTrooper
import com.example.lab1.ui.icon.CustomIcons
import com.example.lab1.ui.icon.DarthVader
import com.example.lab1.ui.theme.AppTheme
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = content {
        AppTheme {
            Scaffold { innerPadding ->
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()
                val dataStore = remember(context) { SettingsDataStore(context) }
                val sharedPreferences = remember(context) { SettingsSharedPreferences(context) }
                val externalFile = remember(context) {
                    ExternalFileStorage(
                        context = context,
                        fileName = "starWarsCache",
                    )
                }
                val internalFile = remember(context) {
                    InternalFileStorage(
                        context = context,
                        fileName = "starWarsCache",
                    )
                }

                val isDarkTheme by dataStore.currentTheme.collectAsState(false)

                var isNotification by rememberSaveable { mutableStateOf(sharedPreferences.notification) }
                var canRemoveBackup by remember { mutableStateOf(externalFile.findFileUri() != null) }
                var canRestoreBackup by remember { mutableStateOf(internalFile.fileExists()) }
                var fileCreatedDate by remember {
                    mutableStateOf(
                        externalFile.getFileCreationDateString() ?: ""
                    )
                }

                SettingsScreen(
                    modifier = Modifier.padding(innerPadding),
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { newTheme ->
                        coroutineScope.launch {
                            dataStore.setTheme(newTheme)
                        }
                    },
                    notificationsEnabled = isNotification,
                    onNotificationsChange = {
                        isNotification = it
                        sharedPreferences.setNotification(it)
                    },
                    canRemoveBackup = canRemoveBackup,
                    onCreateBackup = {
                        externalFile.writeToFile(
                            InMemoryCache.starWarsCache,
                            StarWarsCache.serializer(),
                        )
                        canRemoveBackup = externalFile.findFileUri() != null
                        fileCreatedDate = externalFile.getFileCreationDateString() ?: ""
                        internalFile.deleteFile()
                    },
                    fileCreatedDate = fileCreatedDate,
                    onRemoveBackup = {
                        externalFile.readFromFile(StarWarsCache.serializer())?.let {
                            internalFile.writeToFile(it, StarWarsCache.serializer())
                            canRestoreBackup = true
                        }
                        externalFile.deleteFile()
                        fileCreatedDate = ""
                    },
                    onRestoreBackup = {
                        internalFile.readFromFile(StarWarsCache.serializer())?.let {
                            Log.d("SettingsFragment", "Restore Cache: $it")
                            externalFile.writeToFile(it, StarWarsCache.serializer())
                            internalFile.deleteFile()
                            canRestoreBackup = false
                            canRemoveBackup = externalFile.findFileUri() != null
                            fileCreatedDate = externalFile.getFileCreationDateString() ?: ""
                        }
                    },
                    canRestoreBackup = canRestoreBackup
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    canRemoveBackup: Boolean,
    canRestoreBackup: Boolean,
    onCreateBackup: () -> Unit,
    onRemoveBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    fileCreatedDate: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Change theme")
                MultiChoiceSegmentedButtonRow {
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        checked = !isDarkTheme,
                        onCheckedChange = {
                            onThemeChange(false)
                        },
                        icon = { Icon(CustomIcons.CloneTrooper, contentDescription = null) },
                    ) {
                        Text("Light")
                    }
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        checked = isDarkTheme,
                        onCheckedChange = {
                            onThemeChange(true)
                        },
                        icon = { Icon(CustomIcons.DarthVader, contentDescription = null) },
                    ) {
                        Text("Dark")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Enable notification")
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = onNotificationsChange
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Backup")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(onClick = onCreateBackup) {
                        Text("Create")
                    }
                    Button(
                        onClick = onRemoveBackup,
                        colors = ButtonDefaults.buttonColors()
                            .copy(containerColor = MaterialTheme.colorScheme.error),
                        enabled = canRemoveBackup
                    ) {
                        Text("Remove")
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AnimatedVisibility(
                    visible = fileCreatedDate != "",
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        text = fileCreatedDate,
                    )
                }
                AnimatedVisibility(
                    visible = canRestoreBackup,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Button(
                        onClick = onRestoreBackup,
                    ) {
                        Text("Restore")
                    }
                }
            }
        }
    }
}

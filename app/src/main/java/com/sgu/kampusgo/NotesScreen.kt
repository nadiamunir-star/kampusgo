package com.sgu.kampusgo

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sgu.kampusgo.ui.NoteViewModel

@Composable
fun NotesScreen(
    modifier: Modifier = Modifier,
    viewModel: NoteViewModel = viewModel(),
) {
    val context = LocalContext.current
    val notes by viewModel.notes.collectAsState()

    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var notifyDenied by remember { mutableStateOf(false) }
    var pending by remember {
        mutableStateOf<Pair<String, String>?>(null)
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val note = pending
        pending = null

        if (granted && note != null) {
            notifyDenied = false
            showNoteNotification(
                context,
                savedNoteTitle(note.first),
                note.second
            )
        } else if (!granted) {
            notifyDenied = true
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            label = { Text("Body") },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = {
                val savedTitle = title
                val savedBody = body

                viewModel.add(savedTitle, savedBody)

                title = ""
                body = ""

                when {
                    canPostNotifications(context) -> {
                        notifyDenied = false
                        showNoteNotification(
                            context,
                            savedNoteTitle(savedTitle),
                            savedBody
                        )
                    }

                    notifyDenied -> Unit

                    else -> {
                        pending = savedTitle to savedBody
                        launcher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }
            },
            enabled = title.isNotBlank(),
        ) {
            Text("Save")
        }

        if (notifyDenied) {
            Text(stringResource(R.string.notification_rationale))

            Button(onClick = { openAppSettings(context) }) {
                Text("Open settings")
            }
        }

        if (notes.isEmpty()) {
            Text(
                "No notes yet",
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(notes, key = { it.id }) { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(note.title)
                            Text(note.body)
                        }

                        TextButton(
                            onClick = { viewModel.delete(note) }
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

private fun canPostNotifications(context: Context): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
}
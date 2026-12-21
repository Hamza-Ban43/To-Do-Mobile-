package com.taskflow.app.presentation.agent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taskflow.app.agent.TaskAgent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.Int

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentScreen(
    taskAgent: TaskAgent,
    onBackClick: () -> Unit
) {

    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val messages = remember {
        val history = taskAgent.getChatHistory()
        val list = mutableStateListOf<ChatMessage>()
        if (history.length() == 0) {
            list.add(
                ChatMessage(
                    "Hello! How can I help you manage your tasks?",
                    false
                )
            )
        } else {
            var i = 0
            while (i < history.length()) {
                val item = history.getJSONObject(i)
                val role = item.optString("role")
                val msg = item.optString("message")
                list.add(ChatMessage(msg, role == "assistant"))
                i += 1
            }
        }
        list
    }

    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(
                messages.lastIndex
            )
        }
    }
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false

                messages.add(
                    ChatMessage(taskAgent.cancelDelete(), false)
                )
            },

            title = {
                Text("Delete Task?")
            },

            text = {
                Text(
                    "Are you sure you want to delete " +
                            "'${taskAgent.pendingDeleteTask?.title}'?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        isLoading = true

                        scope.launch {
                            try {
                                val response = taskAgent.confirmDelete()

                                messages.add(
                                    ChatMessage(response, false)
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                taskAgent.cancelDelete()

                                messages.add(
                                    ChatMessage("Error: ${e.message}", false)
                                )
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                ) {
                    Text("Delete")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false

                        messages.add(
                            ChatMessage(taskAgent.cancelDelete(), false)
                        )
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Task Assistant") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Back")
                    }
                }

            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(12.dp)
        ) {

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(message)
                }
            }

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Assistant is thinking...")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text("Enter your command...")
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    enabled = input.isNotBlank() && !isLoading,
                    onClick = {

                        val prompt = input.trim()

                        messages.add(
                            ChatMessage(prompt, true)
                        )

                        input = ""
                        isLoading = true

                        scope.launch {
                            try {
                                val response = taskAgent.execute(prompt)

                                messages.add(
                                    ChatMessage(response, false)
                                )

                                if (taskAgent.pendingDeleteTask != null) {
                                    showDeleteDialog = true
                                }

                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                messages.add(
                                    ChatMessage(
                                        "Error: ${e.message}",
                                        false
                                    )
                                )
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                ) {
                    Text("Send")
                }
            }
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser)
            Arrangement.End
        else
            Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = RoundedCornerShape(16.dp),
            color = if (message.isUser)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
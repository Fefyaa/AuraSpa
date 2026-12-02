package ru.tisbi.auraspa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ru.tisbi.auraspa.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBookingScreen(
    vm: MainViewModel,
    onBack: () -> Unit,
    onCreated: (Long) -> Unit
) {
    val clients by vm.clients("").collectAsStateWithLifecycle(emptyList())
    val cabins by vm.cabins().collectAsStateWithLifecycle(emptyList())
    var clientId by remember { mutableStateOf<Long?>(null) }
    var cabinId by remember { mutableStateOf<Long?>(null) }
    var comment by remember { mutableStateOf("Запись через ресепшн") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Новая запись") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SimpleDropdown(
                label = "Клиент",
                options = clients.map {
                    it.id to "${it.lastName} ${it.firstName} (${it.phone})"
                },
                selected = clientId,
                onSelect = { clientId = it }
            )
            SimpleDropdown(
                label = "Кабинет (необязательно)",
                options = cabins.map { it.id to it.name },
                selected = cabinId,
                onSelect = { cabinId = it }
            )
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Комментарий") },
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error!!, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    val c = clientId
                    if (c == null) {
                        error = "Выберите клиента"
                        return@Button
                    }
                    scope.launch {
                        val id = vm.createBooking(
                            clientId = c,
                            cabinId = cabinId,
                            comment = comment,
                            scheduledAt = System.currentTimeMillis() + 2 * 60 * 60 * 1000
                        )
                        if (id != null) {
                            vm.showMessage("Запись создана")
                            onCreated(id)
                        } else {
                            error = "Не удалось создать запись"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Создать") }
        }
    }
}

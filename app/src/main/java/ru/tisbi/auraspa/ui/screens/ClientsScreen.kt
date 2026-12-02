package ru.tisbi.auraspa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ru.tisbi.auraspa.data.Client
import ru.tisbi.auraspa.data.Role
import ru.tisbi.auraspa.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(vm: MainViewModel) {
    val session by vm.session.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val clients by vm.clients(query).collectAsStateWithLifecycle(emptyList())
    var dialog by remember { mutableStateOf(false) }
    var lastName by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val canEdit = session?.role == Role.HALL_ADMIN || session?.role == Role.ADMIN

    Scaffold(
        topBar = { TopAppBar(title = { Text("Клиенты") }) },
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(onClick = { dialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить")
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Поиск") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 0.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(clients, key = { it.id }) { c ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                "${c.lastName} ${c.firstName} ${c.middleName.orEmpty()}".trim(),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(c.phone)
                            if (!c.email.isNullOrBlank()) Text(c.email)
                            Text("Записей: ${c.bookingCount}")
                        }
                    }
                }
            }
        }
    }

    if (dialog) {
        AlertDialog(
            onDismissRequest = { dialog = false },
            title = { Text("Новый клиент") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(lastName, { lastName = it }, label = { Text("Фамилия") })
                    OutlinedTextField(firstName, { firstName = it }, label = { Text("Имя") })
                    OutlinedTextField(phone, { phone = it }, label = { Text("Телефон") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val emp = session ?: return@TextButton
                    if (lastName.isBlank() || firstName.isBlank() || phone.isBlank()) return@TextButton
                    scope.launch {
                        vm.saveClient(
                            Client(
                                branchId = emp.branchId,
                                lastName = lastName.trim(),
                                firstName = firstName.trim(),
                                middleName = null,
                                phone = phone.trim(),
                                email = null,
                                notes = null,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                        dialog = false
                        lastName = ""; firstName = ""; phone = ""
                        vm.showMessage("Клиент сохранён")
                    }
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = false }) { Text("Отмена") }
            }
        )
    }
}

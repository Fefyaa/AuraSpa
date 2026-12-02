package ru.tisbi.auraspa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ru.tisbi.auraspa.data.Employee
import ru.tisbi.auraspa.data.Role
import ru.tisbi.auraspa.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeesScreen(vm: MainViewModel) {
    val session by vm.session.collectAsStateWithLifecycle()
    val employees by vm.employees().collectAsStateWithLifecycle(emptyList())
    var dialog by remember { mutableStateOf(false) }
    var lastName by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(Role.MASTER) }
    var formError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Сотрудники") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { dialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(employees, key = { it.id }) { emp ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(emp.fullName, fontWeight = FontWeight.SemiBold)
                        Text("${emp.role.title} · ${emp.login}")
                        Text(emp.phone)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (emp.isActive) "Активен" else "Заблокирован")
                            Switch(
                                checked = emp.isActive,
                                onCheckedChange = { active ->
                                    scope.launch {
                                        vm.setEmployeeActive(emp.id, active)
                                        vm.showMessage(
                                            if (active) "Учётка разблокирована"
                                            else "Учётка заблокирована"
                                        )
                                    }
                                },
                                enabled = emp.id != session?.id
                            )
                        }
                    }
                }
            }
        }
    }

    if (dialog) {
        AlertDialog(
            onDismissRequest = { dialog = false },
            title = { Text("Новый сотрудник") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(lastName, { lastName = it }, label = { Text("Фамилия") })
                    OutlinedTextField(firstName, { firstName = it }, label = { Text("Имя") })
                    OutlinedTextField(login, { login = it }, label = { Text("Логин") })
                    OutlinedTextField(password, { password = it }, label = { Text("Пароль") })
                    OutlinedTextField(phone, { phone = it }, label = { Text("Телефон") })
                    SimpleDropdown(
                        label = "Роль",
                        options = Role.entries.map { it.ordinal.toLong() to it.title },
                        selected = role.ordinal.toLong(),
                        onSelect = { role = Role.entries[it.toInt()] }
                    )
                    if (formError != null) {
                        Text(formError!!, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val branch = session?.branchId ?: return@TextButton
                    scope.launch {
                        val result = vm.saveEmployee(
                            Employee(
                                branchId = branch,
                                lastName = lastName.trim(),
                                firstName = firstName.trim(),
                                middleName = null,
                                role = role,
                                login = login.trim().lowercase(),
                                passwordHash = "",
                                phone = phone.trim()
                            ),
                            password
                        )
                        result.onSuccess {
                            dialog = false
                            formError = null
                            lastName = ""; firstName = ""; login = ""; password = ""; phone = ""
                            vm.showMessage("Сотрудник сохранён")
                        }.onFailure { formError = it.message }
                    }
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = false }) { Text("Отмена") }
            }
        )
    }
}

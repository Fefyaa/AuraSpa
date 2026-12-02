package ru.tisbi.auraspa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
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
import ru.tisbi.auraspa.data.BookingStatus
import ru.tisbi.auraspa.data.Role
import ru.tisbi.auraspa.ui.Format
import ru.tisbi.auraspa.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: Long,
    vm: MainViewModel,
    onBack: () -> Unit
) {
    val session by vm.session.collectAsStateWithLifecycle()
    val booking by vm.booking(bookingId).collectAsStateWithLifecycle(null)
    val services by vm.bookingServices(bookingId).collectAsStateWithLifecycle(emptyList())
    val usages by vm.consumableUsages(bookingId).collectAsStateWithLifecycle(emptyList())
    val masters by vm.masters().collectAsStateWithLifecycle(emptyList())
    val cabins by vm.cabins().collectAsStateWithLifecycle(emptyList())
    val catalog by vm.services().collectAsStateWithLifecycle(emptyList())
    val consumables by vm.consumables().collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()

    var cancelOpen by remember { mutableStateOf(false) }
    var cancelReason by remember { mutableStateOf("") }
    var assignMasterId by remember { mutableStateOf<Long?>(null) }
    var assignCabinId by remember { mutableStateOf<Long?>(null) }
    var serviceId by remember { mutableStateOf<Long?>(null) }
    var consumableId by remember { mutableStateOf<Long?>(null) }

    val role = session?.role
    val canManage = role == Role.HALL_ADMIN || role == Role.ADMIN
    val canWork = role == Role.MASTER || role == Role.ADMIN

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(booking?.number ?: "Запись") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        val row = booking
        if (row == null) {
            Text("Загрузка…", Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Статус: ${row.status.title}", fontWeight = FontWeight.Bold)
                    Text("Клиент: ${row.clientName.trim()}")
                    Text("Телефон: ${row.clientPhone}")
                    Text("Визит: ${Format.dateTime(row.scheduledAt)}")
                    Text("Кабинет: ${row.cabinName ?: "—"}")
                    Text("Мастер: ${row.masterName?.trim() ?: "—"}")
                    Text("Комментарий: ${row.comment}")
                    if (row.cancelReason != null) Text("Отмена: ${row.cancelReason}")
                    Text("Сумма: ${Format.money(row.total)}", fontWeight = FontWeight.SemiBold)
                }
            }

            if (canManage && row.status == BookingStatus.NEW) {
                Text("Назначение", fontWeight = FontWeight.SemiBold)
                SimpleDropdown(
                    label = "Мастер",
                    options = masters.map { it.id to it.fullName },
                    selected = assignMasterId,
                    onSelect = { assignMasterId = it }
                )
                SimpleDropdown(
                    label = "Кабинет",
                    options = cabins.map { it.id to it.name },
                    selected = assignCabinId,
                    onSelect = { assignCabinId = it }
                )
                Button(
                    onClick = {
                        val m = assignMasterId ?: return@Button
                        scope.launch {
                            vm.assignMaster(bookingId, m, assignCabinId)
                            vm.showMessage("Мастер назначен")
                        }
                    },
                    enabled = assignMasterId != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Назначить") }
            }

            if (canWork && row.status in listOf(
                    BookingStatus.ASSIGNED,
                    BookingStatus.IN_PROGRESS,
                    BookingStatus.WAITING
                )
            ) {
                Text("Действия мастера", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (row.status == BookingStatus.ASSIGNED) {
                        Button(onClick = {
                            scope.launch { vm.setStatus(bookingId, BookingStatus.IN_PROGRESS) }
                        }) { Text("В работу") }
                    }
                    if (row.status == BookingStatus.IN_PROGRESS) {
                        OutlinedButton(onClick = {
                            scope.launch { vm.setStatus(bookingId, BookingStatus.WAITING) }
                        }) { Text("Ожидает") }
                        Button(onClick = {
                            scope.launch { vm.setStatus(bookingId, BookingStatus.DONE) }
                        }) { Text("Выполнена") }
                    }
                    if (row.status == BookingStatus.WAITING) {
                        Button(onClick = {
                            scope.launch { vm.setStatus(bookingId, BookingStatus.IN_PROGRESS) }
                        }) { Text("Продолжить") }
                        Button(onClick = {
                            scope.launch { vm.setStatus(bookingId, BookingStatus.DONE) }
                        }) { Text("Выполнена") }
                    }
                }

                Spacer(Modifier.height(4.dp))
                SimpleDropdown(
                    label = "Услуга",
                    options = catalog.map { it.id to "${it.name} (${Format.money(it.price)})" },
                    selected = serviceId,
                    onSelect = { serviceId = it }
                )
                Button(
                    onClick = {
                        val s = serviceId ?: return@Button
                        scope.launch {
                            if (vm.addService(bookingId, s, 1)) vm.showMessage("Услуга добавлена")
                        }
                    },
                    enabled = serviceId != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Добавить услугу") }

                SimpleDropdown(
                    label = "Расходник",
                    options = consumables.map { it.id to "${it.name} (${it.unit})" },
                    selected = consumableId,
                    onSelect = { consumableId = it }
                )
                Button(
                    onClick = {
                        val c = consumableId ?: return@Button
                        scope.launch {
                            if (vm.addConsumable(bookingId, c, 1)) {
                                vm.showMessage("Расходник списан")
                            }
                        }
                    },
                    enabled = consumableId != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Добавить расходник") }
            }

            if (canManage && row.status !in listOf(BookingStatus.DONE, BookingStatus.CANCELED)) {
                OutlinedButton(
                    onClick = { cancelOpen = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Отменить запись") }
            }

            Text("Оказанные услуги", fontWeight = FontWeight.SemiBold)
            if (services.isEmpty()) Text("Пока нет")
            services.forEach {
                Text("• ${it.serviceName} ×${it.quantity} — ${Format.money(it.price * it.quantity)}")
            }

            Text("Расходники", fontWeight = FontWeight.SemiBold)
            if (usages.isEmpty()) Text("Пока нет")
            usages.forEach {
                Text("• ${it.consumableName} ×${it.quantity} ${it.unit} — ${Format.money(it.price * it.quantity)}")
            }
        }
    }

    if (cancelOpen) {
        AlertDialog(
            onDismissRequest = { cancelOpen = false },
            title = { Text("Отмена записи") },
            text = {
                OutlinedTextField(
                    value = cancelReason,
                    onValueChange = { cancelReason = it },
                    label = { Text("Причина") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        vm.cancelBooking(bookingId, cancelReason)
                        cancelOpen = false
                        vm.showMessage("Запись отменена")
                    }
                }) { Text("Отменить") }
            },
            dismissButton = {
                TextButton(onClick = { cancelOpen = false }) { Text("Закрыть") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdown(
    label: String,
    options: List<Pair<Long, String>>,
    selected: Long?,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val text = options.firstOrNull { it.first == selected }?.second.orEmpty()
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = text,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (id, title) ->
                DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        onSelect(id)
                        expanded = false
                    }
                )
            }
        }
    }
}

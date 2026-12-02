package ru.tisbi.auraspa.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.tisbi.auraspa.data.BookingStatus
import ru.tisbi.auraspa.data.Role
import ru.tisbi.auraspa.ui.Format
import ru.tisbi.auraspa.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(
    vm: MainViewModel,
    onOpen: (Long) -> Unit,
    onCreate: () -> Unit
) {
    val session by vm.session.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<BookingStatus?>(null) }
    val onlyMine = session?.role == Role.MASTER
    val bookings by vm.bookings(query, status, onlyMine).collectAsStateWithLifecycle(emptyList())
    val canCreate = session?.role == Role.HALL_ADMIN || session?.role == Role.ADMIN

    Scaffold(
        topBar = { TopAppBar(title = { Text("Записи") }) },
        floatingActionButton = {
            if (canCreate) {
                FloatingActionButton(onClick = onCreate) {
                    Icon(Icons.Default.Add, contentDescription = "Создать")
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
                label = { Text("Поиск по номеру, клиенту, телефону") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = status == null,
                    onClick = { status = null },
                    label = { Text("Все") }
                )
                BookingStatus.entries.forEach { s ->
                    FilterChip(
                        selected = status == s,
                        onClick = { status = s },
                        label = { Text(s.title) }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(bookings, key = { it.id }) { row ->
                    Card(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(row.id) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(row.number, fontWeight = FontWeight.Bold)
                                Text(row.status.title, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(row.clientName.trim())
                            Text(row.clientPhone, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Визит: ${Format.dateTime(row.scheduledAt)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (row.masterName != null) {
                                Text("Мастер: ${row.masterName.trim()}")
                            }
                            if (row.cabinName != null) {
                                Text("Кабинет: ${row.cabinName}")
                            }
                            if (row.total > 0) {
                                Text(
                                    "Сумма: ${Format.money(row.total)}",
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package ru.tisbi.auraspa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.tisbi.auraspa.ui.Format
import ru.tisbi.auraspa.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(vm: MainViewModel) {
    val branch by vm.branch().collectAsStateWithLifecycle(null)
    val count by vm.bookingCount().collectAsStateWithLifecycle(0)
    val revenue by vm.revenue().collectAsStateWithLifecycle(0.0)
    val statuses by vm.statusCounts().collectAsStateWithLifecycle(emptyList())
    val load by vm.masterLoad().collectAsStateWithLifecycle(emptyList())
    val avg = if (count > 0) revenue / count else 0.0

    Scaffold(topBar = { TopAppBar(title = { Text("Отчёт филиала") }) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(branch?.name ?: "Филиал", fontWeight = FontWeight.Bold)
            Text(branch?.address.orEmpty())

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Сводка", fontWeight = FontWeight.SemiBold)
                    Text("Записей: $count")
                    Text("Выручка: ${Format.money(revenue)}")
                    Text("Средний чек: ${Format.money(avg)}")
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("По статусам", fontWeight = FontWeight.SemiBold)
                    if (statuses.isEmpty()) Text("Нет данных")
                    statuses.forEach { Text("${it.status.title}: ${it.count}") }
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Загрузка мастеров", fontWeight = FontWeight.SemiBold)
                    if (load.isEmpty()) Text("Нет данных")
                    load.forEach {
                        Text(
                            "${it.name.trim()}: выполнено ${it.doneCount}, выручка ${Format.money(it.revenue)}"
                        )
                    }
                }
            }
        }
    }
}

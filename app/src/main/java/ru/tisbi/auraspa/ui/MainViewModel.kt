package ru.tisbi.auraspa.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import ru.tisbi.auraspa.AuraSpaApp
import ru.tisbi.auraspa.data.BookingRow
import ru.tisbi.auraspa.data.BookingStatus
import ru.tisbi.auraspa.data.Branch
import ru.tisbi.auraspa.data.Cabin
import ru.tisbi.auraspa.data.Client
import ru.tisbi.auraspa.data.ClientRow
import ru.tisbi.auraspa.data.Consumable
import ru.tisbi.auraspa.data.ConsumableRow
import ru.tisbi.auraspa.data.Employee
import ru.tisbi.auraspa.data.HistoryRow
import ru.tisbi.auraspa.data.MasterLoad
import ru.tisbi.auraspa.data.Repository
import ru.tisbi.auraspa.data.Role
import ru.tisbi.auraspa.data.Service
import ru.tisbi.auraspa.data.ServiceRow
import ru.tisbi.auraspa.data.StatusCount

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo: Repository = (app as AuraSpaApp).repository

    private val _session = MutableStateFlow<Employee?>(null)
    val session = _session.asStateFlow()

    private val _ready = MutableStateFlow(false)
    val ready = _ready.asStateFlow()

    private val _loginLoading = MutableStateFlow(false)
    val loginLoading = _loginLoading.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage = _actionMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            _ready.value = true
        }
    }

    fun login(login: String, password: String, onSuccess: () -> Unit) {
        if (login.isBlank() || password.isBlank()) {
            _loginError.value = "Введите логин и пароль"
            return
        }
        _loginLoading.value = true
        _loginError.value = null
        viewModelScope.launch {
            val employee = repo.login(login, password)
            _loginLoading.value = false
            if (employee == null) {
                _loginError.value = "Неверный логин или пароль, либо учётная запись отключена"
            } else {
                _session.value = employee
                onSuccess()
            }
        }
    }

    fun logout() {
        _session.value = null
        _actionMessage.value = null
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun showMessage(text: String) {
        _actionMessage.value = text
    }

    fun consumeMessage() {
        _actionMessage.value = null
    }

    private val branchId: Long? get() = _session.value?.branchId

    fun branch(): Flow<Branch?> {
        val id = branchId ?: return flowOf(null)
        return repo.branch(id)
    }

    fun bookings(query: String, status: BookingStatus?, onlyMine: Boolean): Flow<List<BookingRow>> {
        val employee = _session.value ?: return flowOf(emptyList())
        val masterFilter = if (onlyMine || employee.role == Role.MASTER) employee.id else null
        return repo.bookings(employee.branchId, masterFilter, query, status)
    }

    fun booking(id: Long): Flow<BookingRow?> = repo.booking(id)
    fun bookingServices(id: Long): Flow<List<ServiceRow>> = repo.bookingServices(id)
    fun consumableUsages(id: Long): Flow<List<ConsumableRow>> = repo.consumableUsages(id)
    fun services(): Flow<List<Service>> = repo.services()
    fun consumables(): Flow<List<Consumable>> = repo.consumables()

    fun clients(query: String): Flow<List<ClientRow>> {
        val id = branchId ?: return flowOf(emptyList())
        return repo.clients(id, query)
    }

    fun client(id: Long): Flow<Client?> = repo.client(id)
    fun clientBookings(id: Long): Flow<List<HistoryRow>> = repo.clientBookings(id)

    fun employees(): Flow<List<Employee>> {
        val id = branchId ?: return flowOf(emptyList())
        return repo.employees(id)
    }

    fun masters(): Flow<List<Employee>> {
        val id = branchId ?: return flowOf(emptyList())
        return repo.masters(id)
    }

    fun cabins(): Flow<List<Cabin>> {
        val id = branchId ?: return flowOf(emptyList())
        return repo.cabins(id)
    }

    fun statusCounts(): Flow<List<StatusCount>> {
        val id = branchId ?: return flowOf(emptyList())
        return repo.statusCounts(id)
    }

    fun masterLoad(): Flow<List<MasterLoad>> {
        val id = branchId ?: return flowOf(emptyList())
        return repo.masterLoad(id)
    }

    fun revenue(): Flow<Double> {
        val id = branchId ?: return flowOf(0.0)
        return repo.revenue(id)
    }

    fun bookingCount(): Flow<Int> {
        val id = branchId ?: return flowOf(0)
        return repo.bookingCount(id)
    }

    suspend fun createBooking(
        clientId: Long,
        cabinId: Long?,
        comment: String,
        scheduledAt: Long
    ): Long? {
        val employee = _session.value ?: return null
        return repo.createBooking(
            branchId = employee.branchId,
            clientId = clientId,
            createdById = employee.id,
            cabinId = cabinId,
            comment = comment,
            scheduledAt = scheduledAt
        )
    }

    suspend fun assignMaster(bookingId: Long, masterId: Long, cabinId: Long?) =
        repo.assignMaster(bookingId, masterId, cabinId)

    suspend fun setStatus(bookingId: Long, status: BookingStatus) =
        repo.setStatus(bookingId, status)

    suspend fun cancelBooking(bookingId: Long, reason: String) =
        repo.cancelBooking(bookingId, reason)

    suspend fun addService(bookingId: Long, serviceId: Long, quantity: Int): Boolean {
        val employee = _session.value ?: return false
        return repo.addService(bookingId, serviceId, employee.id, quantity)
    }

    suspend fun addConsumable(bookingId: Long, consumableId: Long, quantity: Int): Boolean =
        repo.addConsumable(bookingId, consumableId, quantity)

    suspend fun saveClient(client: Client): Long = repo.saveClient(client)

    suspend fun saveEmployee(employee: Employee, password: String?): Result<Unit> =
        repo.saveEmployee(employee, password)

    suspend fun setEmployeeActive(id: Long, active: Boolean) =
        repo.setEmployeeActive(id, active)

    suspend fun changePassword(old: String, new: String): Result<Unit> {
        val employee = _session.value
            ?: return Result.failure(IllegalStateException("Сессия не найдена"))
        return repo.changePassword(employee.id, old, new)
    }
}

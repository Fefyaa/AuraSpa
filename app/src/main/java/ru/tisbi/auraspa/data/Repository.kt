package ru.tisbi.auraspa.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.Locale

/**
 * Единая точка доступа к данным. Экраны не работают с Room напрямую.
 * Методы изменения выполняются в транзакциях — в записке это роль «хранимых процедур» SQLite.
 */
class Repository(private val db: AppDatabase) {

    suspend fun ensureSeeded() = SeedData.populate(db)

    suspend fun login(login: String, password: String): Employee? {
        val employee = db.employeeDao().findByLogin(login.trim().lowercase()) ?: return null
        if (!employee.isActive) return null
        if (employee.passwordHash != PasswordHasher.hash(password)) return null
        return employee
    }

    fun branch(id: Long): Flow<Branch?> = db.branchDao().observe(id)
    fun branches(): Flow<List<Branch>> = db.branchDao().observeAll()

    fun bookings(
        branchId: Long,
        masterId: Long?,
        query: String,
        status: BookingStatus?
    ): Flow<List<BookingRow>> =
        db.bookingDao().observeBookings(branchId, masterId, query.trim(), status)

    fun booking(id: Long): Flow<BookingRow?> = db.bookingDao().observeBooking(id)
    fun clients(branchId: Long, query: String): Flow<List<ClientRow>> =
        db.clientDao().observeClients(branchId, query.trim())

    fun client(id: Long): Flow<Client?> = db.clientDao().observeClient(id)
    fun clientBookings(id: Long): Flow<List<HistoryRow>> = db.bookingDao().observeByClient(id)
    fun employees(branchId: Long): Flow<List<Employee>> = db.employeeDao().observeByBranch(branchId)
    fun masters(branchId: Long): Flow<List<Employee>> = db.employeeDao().observeMasters(branchId)
    fun cabins(branchId: Long): Flow<List<Cabin>> = db.cabinDao().observeByBranch(branchId)
    fun services(): Flow<List<Service>> = db.serviceDao().observeAll()
    fun consumables(): Flow<List<Consumable>> = db.consumableDao().observeAll()
    fun bookingServices(bookingId: Long): Flow<List<ServiceRow>> =
        db.bookingServiceDao().observeForBooking(bookingId)

    fun consumableUsages(bookingId: Long): Flow<List<ConsumableRow>> =
        db.consumableUsageDao().observeForBooking(bookingId)

    fun statusCounts(branchId: Long): Flow<List<StatusCount>> =
        db.reportDao().observeStatusCounts(branchId)

    fun masterLoad(branchId: Long): Flow<List<MasterLoad>> =
        db.reportDao().observeMasterLoad(branchId)

    fun revenue(branchId: Long): Flow<Double> = db.reportDao().observeRevenue(branchId)
    fun bookingCount(branchId: Long): Flow<Int> = db.reportDao().observeBookingCount(branchId)

    suspend fun createBooking(
        branchId: Long,
        clientId: Long,
        createdById: Long,
        cabinId: Long?,
        comment: String,
        scheduledAt: Long
    ): Long = db.withTransaction {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val number = String.format(Locale.US, "З-%d-%04d", year, db.bookingDao().count() + 1)
        db.bookingDao().insert(
            Booking(
                branchId = branchId,
                number = number,
                clientId = clientId,
                cabinId = cabinId,
                masterId = null,
                createdById = createdById,
                status = BookingStatus.NEW,
                comment = comment,
                scheduledAt = scheduledAt,
                createdAt = System.currentTimeMillis(),
                completedAt = null
            )
        )
    }

    suspend fun assignMaster(bookingId: Long, masterId: Long, cabinId: Long?) {
        db.bookingDao().assign(bookingId, masterId, cabinId, BookingStatus.ASSIGNED)
    }

    suspend fun setStatus(bookingId: Long, status: BookingStatus) {
        val completedAt = if (status == BookingStatus.DONE) System.currentTimeMillis() else null
        db.bookingDao().setStatus(bookingId, status, completedAt)
    }

    suspend fun cancelBooking(bookingId: Long, reason: String) {
        db.bookingDao().cancel(bookingId, reason.ifBlank { "Причина не указана" })
    }

    suspend fun addService(
        bookingId: Long,
        serviceId: Long,
        masterId: Long,
        quantity: Int
    ): Boolean {
        if (quantity <= 0) return false
        return db.withTransaction {
            val service = db.serviceDao().get(serviceId) ?: return@withTransaction false
            db.bookingServiceDao().insert(
                BookingService(
                    bookingId = bookingId,
                    serviceId = serviceId,
                    masterId = masterId,
                    quantity = quantity,
                    price = service.price,
                    performedAt = System.currentTimeMillis()
                )
            )
            true
        }
    }

    suspend fun addConsumable(bookingId: Long, consumableId: Long, quantity: Int): Boolean {
        if (quantity <= 0) return false
        return db.withTransaction {
            val item = db.consumableDao().get(consumableId) ?: return@withTransaction false
            db.consumableUsageDao().insert(
                ConsumableUsage(
                    bookingId = bookingId,
                    consumableId = consumableId,
                    quantity = quantity,
                    price = item.price
                )
            )
            true
        }
    }

    suspend fun saveClient(client: Client): Long =
        if (client.id == 0L) db.clientDao().insert(client) else {
            db.clientDao().update(client)
            client.id
        }

    suspend fun saveEmployee(employee: Employee, password: String?): Result<Unit> = try {
        if (employee.id == 0L) {
            require(password != null && password.length >= 5) {
                "Пароль должен содержать не менее 5 символов"
            }
            db.employeeDao().insert(employee.copy(passwordHash = PasswordHasher.hash(password)))
        } else {
            val stored = db.employeeDao().getById(employee.id)
                ?: return Result.failure(IllegalStateException("Сотрудник не найден"))
            val hash = if (password.isNullOrBlank()) stored.passwordHash else PasswordHasher.hash(password)
            db.employeeDao().update(employee.copy(passwordHash = hash))
        }
        Result.success(Unit)
    } catch (e: Exception) {
        val message = if (e.message?.contains("UNIQUE", ignoreCase = true) == true) {
            "Логин уже занят"
        } else {
            e.message ?: "Не удалось сохранить сотрудника"
        }
        Result.failure(IllegalStateException(message))
    }

    suspend fun setEmployeeActive(id: Long, active: Boolean) =
        db.employeeDao().setActive(id, active)

    suspend fun changePassword(
        employeeId: Long,
        oldPassword: String,
        newPassword: String
    ): Result<Unit> {
        val employee = db.employeeDao().getById(employeeId)
            ?: return Result.failure(IllegalStateException("Сотрудник не найден"))
        if (employee.passwordHash != PasswordHasher.hash(oldPassword)) {
            return Result.failure(IllegalStateException("Текущий пароль указан неверно"))
        }
        if (newPassword.length < 5) {
            return Result.failure(IllegalStateException("Новый пароль должен содержать не менее 5 символов"))
        }
        db.employeeDao().update(employee.copy(passwordHash = PasswordHasher.hash(newPassword)))
        return Result.success(Unit)
    }
}

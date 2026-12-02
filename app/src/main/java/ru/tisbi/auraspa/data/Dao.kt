package ru.tisbi.auraspa.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class BookingRow(
    val id: Long,
    val number: String,
    val status: BookingStatus,
    val createdAt: Long,
    val scheduledAt: Long,
    val clientId: Long,
    val clientName: String,
    val clientPhone: String,
    val cabinId: Long?,
    val cabinName: String?,
    val masterId: Long?,
    val masterName: String?,
    val comment: String,
    val cancelReason: String?,
    val total: Double
)

data class ClientRow(
    val id: Long,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val phone: String,
    val email: String?,
    val notes: String?,
    val bookingCount: Int
)

data class ServiceRow(
    val id: Long,
    val serviceName: String,
    val quantity: Int,
    val price: Double,
    val performedAt: Long
)

data class ConsumableRow(
    val id: Long,
    val consumableName: String,
    val unit: String,
    val quantity: Int,
    val price: Double
)

data class StatusCount(val status: BookingStatus, val count: Int)

data class MasterLoad(
    val masterId: Long,
    val name: String,
    val doneCount: Int,
    val revenue: Double
)

data class HistoryRow(
    val id: Long,
    val number: String,
    val createdAt: Long,
    val status: BookingStatus
)

@Dao
interface BranchDao {
    @Query("SELECT * FROM branches ORDER BY id")
    fun observeAll(): Flow<List<Branch>>

    @Query("SELECT * FROM branches WHERE id = :id")
    fun observe(id: Long): Flow<Branch?>

    @Query("SELECT * FROM branches WHERE id = :id")
    suspend fun get(id: Long): Branch?

    @Query("SELECT COUNT(*) FROM branches")
    suspend fun count(): Int

    @Insert
    suspend fun insert(branch: Branch): Long

    @Insert
    suspend fun insertAll(items: List<Branch>)
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees WHERE login = :login LIMIT 1")
    suspend fun findByLogin(login: String): Employee?

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getById(id: Long): Employee?

    @Query("SELECT COUNT(*) FROM employees")
    suspend fun count(): Int

    @Query("SELECT * FROM employees WHERE branchId = :branchId ORDER BY isActive DESC, lastName")
    fun observeByBranch(branchId: Long): Flow<List<Employee>>

    @Query(
        """
        SELECT * FROM employees
        WHERE branchId = :branchId AND role = 'MASTER' AND isActive = 1
        ORDER BY lastName
        """
    )
    fun observeMasters(branchId: Long): Flow<List<Employee>>

    @Query("UPDATE employees SET isActive = :active WHERE id = :id")
    suspend fun setActive(id: Long, active: Boolean)

    @Insert
    suspend fun insert(employee: Employee): Long

    @Insert
    suspend fun insertAll(items: List<Employee>)

    @Update
    suspend fun update(employee: Employee)
}

@Dao
interface ClientDao {
    @Query(
        """
        SELECT c.id, c.lastName, c.firstName, c.middleName, c.phone, c.email, c.notes,
               (SELECT COUNT(*) FROM bookings b WHERE b.clientId = c.id) AS bookingCount
        FROM clients c
        WHERE c.branchId = :branchId
          AND (:query = '' OR c.lastName LIKE '%' || :query || '%'
               OR c.firstName LIKE '%' || :query || '%'
               OR c.phone LIKE '%' || :query || '%')
        ORDER BY c.lastName, c.firstName
        """
    )
    fun observeClients(branchId: Long, query: String): Flow<List<ClientRow>>

    @Query("SELECT * FROM clients WHERE id = :id")
    fun observeClient(id: Long): Flow<Client?>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getClient(id: Long): Client?

    @Query("SELECT * FROM clients WHERE branchId = :branchId ORDER BY lastName")
    suspend fun listByBranch(branchId: Long): List<Client>

    @Query("SELECT COUNT(*) FROM clients")
    suspend fun count(): Int

    @Insert
    suspend fun insert(client: Client): Long

    @Insert
    suspend fun insertAll(items: List<Client>)

    @Update
    suspend fun update(client: Client)
}

@Dao
interface CabinDao {
    @Query("SELECT * FROM cabins WHERE branchId = :branchId ORDER BY name")
    fun observeByBranch(branchId: Long): Flow<List<Cabin>>

    @Query("SELECT * FROM cabins WHERE branchId = :branchId ORDER BY name")
    suspend fun listByBranch(branchId: Long): List<Cabin>

    @Query("SELECT * FROM cabins WHERE id = :id")
    suspend fun get(id: Long): Cabin?

    @Query("SELECT COUNT(*) FROM cabins")
    suspend fun count(): Int

    @Insert
    suspend fun insert(cabin: Cabin): Long

    @Insert
    suspend fun insertAll(items: List<Cabin>)
}

@Dao
interface BookingDao {
    @Query(
        """
        SELECT b.id, b.number, b.status, b.createdAt, b.scheduledAt,
               b.clientId,
               c.lastName || ' ' || c.firstName || ' ' || COALESCE(c.middleName, '') AS clientName,
               c.phone AS clientPhone,
               b.cabinId, cab.name AS cabinName,
               b.masterId,
               emp.lastName || ' ' || emp.firstName AS masterName,
               b.comment, b.cancelReason,
               COALESCE((SELECT SUM(bs.price * bs.quantity) FROM booking_services bs WHERE bs.bookingId = b.id), 0.0)
                 + COALESCE((SELECT SUM(cu.price * cu.quantity) FROM consumable_usages cu WHERE cu.bookingId = b.id), 0.0)
                 AS total
        FROM bookings b
        JOIN clients c ON c.id = b.clientId
        LEFT JOIN cabins cab ON cab.id = b.cabinId
        LEFT JOIN employees emp ON emp.id = b.masterId
        WHERE b.branchId = :branchId
          AND (:masterId IS NULL OR b.masterId = :masterId)
          AND (:status IS NULL OR b.status = :status)
          AND (:query = '' OR b.number LIKE '%' || :query || '%'
               OR c.lastName LIKE '%' || :query || '%'
               OR c.phone LIKE '%' || :query || '%'
               OR cab.name LIKE '%' || :query || '%')
        ORDER BY CASE b.status
                   WHEN 'IN_PROGRESS' THEN 0 WHEN 'ASSIGNED' THEN 1 WHEN 'NEW' THEN 2
                   WHEN 'WAITING' THEN 3 WHEN 'DONE' THEN 4 ELSE 5 END,
                 b.scheduledAt
        """
    )
    fun observeBookings(
        branchId: Long,
        masterId: Long?,
        query: String,
        status: BookingStatus?
    ): Flow<List<BookingRow>>

    @Query(
        """
        SELECT b.id, b.number, b.status, b.createdAt, b.scheduledAt,
               b.clientId,
               c.lastName || ' ' || c.firstName || ' ' || COALESCE(c.middleName, '') AS clientName,
               c.phone AS clientPhone,
               b.cabinId, cab.name AS cabinName,
               b.masterId,
               emp.lastName || ' ' || emp.firstName AS masterName,
               b.comment, b.cancelReason,
               COALESCE((SELECT SUM(bs.price * bs.quantity) FROM booking_services bs WHERE bs.bookingId = b.id), 0.0)
                 + COALESCE((SELECT SUM(cu.price * cu.quantity) FROM consumable_usages cu WHERE cu.bookingId = b.id), 0.0)
                 AS total
        FROM bookings b
        JOIN clients c ON c.id = b.clientId
        LEFT JOIN cabins cab ON cab.id = b.cabinId
        LEFT JOIN employees emp ON emp.id = b.masterId
        WHERE b.id = :id
        """
    )
    fun observeBooking(id: Long): Flow<BookingRow?>

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getBooking(id: Long): Booking?

    @Query(
        """
        SELECT id, number, createdAt, status FROM bookings
        WHERE clientId = :clientId ORDER BY createdAt DESC
        """
    )
    fun observeByClient(clientId: Long): Flow<List<HistoryRow>>

    @Query("SELECT COUNT(*) FROM bookings")
    suspend fun count(): Int

    @Insert
    suspend fun insert(booking: Booking): Long

    @Insert
    suspend fun insertAll(items: List<Booking>)

    @Query("UPDATE bookings SET masterId = :masterId, cabinId = :cabinId, status = :status WHERE id = :id")
    suspend fun assign(id: Long, masterId: Long, cabinId: Long?, status: BookingStatus)

    @Query("UPDATE bookings SET status = :status, completedAt = :completedAt WHERE id = :id")
    suspend fun setStatus(id: Long, status: BookingStatus, completedAt: Long?)

    @Query("UPDATE bookings SET status = 'CANCELED', cancelReason = :reason WHERE id = :id")
    suspend fun cancel(id: Long, reason: String)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY name")
    fun observeAll(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun get(id: Long): Service?

    @Query("SELECT COUNT(*) FROM services")
    suspend fun count(): Int

    @Insert
    suspend fun insert(service: Service): Long

    @Insert
    suspend fun insertAll(items: List<Service>)
}

@Dao
interface BookingServiceDao {
    @Query(
        """
        SELECT bs.id, s.name AS serviceName, bs.quantity, bs.price, bs.performedAt
        FROM booking_services bs JOIN services s ON s.id = bs.serviceId
        WHERE bs.bookingId = :bookingId
        ORDER BY bs.performedAt DESC
        """
    )
    fun observeForBooking(bookingId: Long): Flow<List<ServiceRow>>

    @Query("SELECT COUNT(*) FROM booking_services")
    suspend fun count(): Int

    @Insert
    suspend fun insert(item: BookingService): Long

    @Insert
    suspend fun insertAll(items: List<BookingService>)
}

@Dao
interface ConsumableDao {
    @Query("SELECT * FROM consumables ORDER BY name")
    fun observeAll(): Flow<List<Consumable>>

    @Query("SELECT * FROM consumables WHERE id = :id")
    suspend fun get(id: Long): Consumable?

    @Query("SELECT COUNT(*) FROM consumables")
    suspend fun count(): Int

    @Insert
    suspend fun insert(item: Consumable): Long

    @Insert
    suspend fun insertAll(items: List<Consumable>)
}

@Dao
interface ConsumableUsageDao {
    @Query(
        """
        SELECT cu.id, c.name AS consumableName, c.unit, cu.quantity, cu.price
        FROM consumable_usages cu JOIN consumables c ON c.id = cu.consumableId
        WHERE cu.bookingId = :bookingId
        ORDER BY cu.id DESC
        """
    )
    fun observeForBooking(bookingId: Long): Flow<List<ConsumableRow>>

    @Query("SELECT COUNT(*) FROM consumable_usages")
    suspend fun count(): Int

    @Insert
    suspend fun insert(item: ConsumableUsage): Long

    @Insert
    suspend fun insertAll(items: List<ConsumableUsage>)
}

@Dao
interface ReportDao {
    @Query(
        """
        SELECT status, COUNT(*) AS count FROM bookings
        WHERE branchId = :branchId GROUP BY status
        """
    )
    fun observeStatusCounts(branchId: Long): Flow<List<StatusCount>>

    @Query(
        """
        SELECT emp.id AS masterId, emp.lastName || ' ' || emp.firstName AS name,
               COUNT(DISTINCT CASE WHEN b.status = 'DONE' THEN b.id END) AS doneCount,
               COALESCE(SUM(bs.price * bs.quantity), 0.0) AS revenue
        FROM employees emp
        LEFT JOIN bookings b ON b.masterId = emp.id
        LEFT JOIN booking_services bs ON bs.bookingId = b.id
        WHERE emp.branchId = :branchId AND emp.role = 'MASTER'
        GROUP BY emp.id
        ORDER BY revenue DESC
        """
    )
    fun observeMasterLoad(branchId: Long): Flow<List<MasterLoad>>

    @Query(
        """
        SELECT COALESCE(SUM(bs.price * bs.quantity), 0.0)
               + COALESCE((
                   SELECT SUM(cu.price * cu.quantity)
                   FROM consumable_usages cu
                   JOIN bookings b2 ON b2.id = cu.bookingId
                   WHERE b2.branchId = :branchId
               ), 0.0)
        FROM booking_services bs
        JOIN bookings b ON b.id = bs.bookingId
        WHERE b.branchId = :branchId
        """
    )
    fun observeRevenue(branchId: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM bookings WHERE branchId = :branchId")
    fun observeBookingCount(branchId: Long): Flow<Int>
}

package ru.tisbi.auraspa.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Роли сотрудников AuraSpa. */
enum class Role(val title: String) {
    ADMIN("Администратор"),
    HALL_ADMIN("Администратор зала"),
    MASTER("Мастер")
}

/** Жизненный цикл записи на услугу. */
enum class BookingStatus(val title: String) {
    NEW("Новая"),
    ASSIGNED("Назначена"),
    IN_PROGRESS("В работе"),
    WAITING("Ожидает"),
    DONE("Выполнена"),
    CANCELED("Отменена")
}

@Entity(tableName = "branches")
data class Branch(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String,
    val phone: String,
    val email: String
)

@Entity(
    tableName = "employees",
    foreignKeys = [ForeignKey(
        entity = Branch::class,
        parentColumns = ["id"],
        childColumns = ["branchId"]
    )],
    indices = [Index("branchId"), Index(value = ["login"], unique = true)]
)
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val branchId: Long,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val role: Role,
    val login: String,
    val passwordHash: String,
    val phone: String,
    val isActive: Boolean = true
) {
    val fullName: String
        get() = "$lastName $firstName ${middleName.orEmpty()}".trim()

    val shortName: String
        get() = "$lastName ${firstName.firstOrNull()?.let { "$it." } ?: ""}".trim()
}

@Entity(
    tableName = "clients",
    foreignKeys = [ForeignKey(
        entity = Branch::class,
        parentColumns = ["id"],
        childColumns = ["branchId"]
    )],
    indices = [Index("branchId")]
)
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val branchId: Long,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val phone: String,
    val email: String?,
    val notes: String?,
    val createdAt: Long
) {
    val fullName: String
        get() = "$lastName $firstName ${middleName.orEmpty()}".trim()
}

@Entity(
    tableName = "cabins",
    foreignKeys = [ForeignKey(
        entity = Branch::class,
        parentColumns = ["id"],
        childColumns = ["branchId"]
    )],
    indices = [Index("branchId")]
)
data class Cabin(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val branchId: Long,
    val name: String,
    val floor: Int,
    val capacity: Int,
    val equipment: String
)

@Entity(
    tableName = "bookings",
    foreignKeys = [
        ForeignKey(entity = Branch::class, parentColumns = ["id"], childColumns = ["branchId"]),
        ForeignKey(entity = Client::class, parentColumns = ["id"], childColumns = ["clientId"]),
        ForeignKey(entity = Cabin::class, parentColumns = ["id"], childColumns = ["cabinId"]),
        ForeignKey(entity = Employee::class, parentColumns = ["id"], childColumns = ["masterId"]),
        ForeignKey(entity = Employee::class, parentColumns = ["id"], childColumns = ["createdById"])
    ],
    indices = [
        Index("branchId"),
        Index("clientId"),
        Index("cabinId"),
        Index("masterId"),
        Index(value = ["number"], unique = true)
    ]
)
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val branchId: Long,
    val number: String,
    val clientId: Long,
    val cabinId: Long?,
    val masterId: Long?,
    val createdById: Long,
    val status: BookingStatus,
    val comment: String,
    val scheduledAt: Long,
    val createdAt: Long,
    val completedAt: Long?,
    val cancelReason: String? = null
)

@Entity(
    tableName = "services",
    indices = [Index(value = ["name"], unique = true)]
)
data class Service(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val price: Double,
    val durationMin: Int,
    val category: String
)

@Entity(
    tableName = "booking_services",
    foreignKeys = [
        ForeignKey(
            entity = Booking::class,
            parentColumns = ["id"],
            childColumns = ["bookingId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(entity = Service::class, parentColumns = ["id"], childColumns = ["serviceId"]),
        ForeignKey(entity = Employee::class, parentColumns = ["id"], childColumns = ["masterId"])
    ],
    indices = [Index("bookingId"), Index("serviceId"), Index("masterId")]
)
data class BookingService(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingId: Long,
    val serviceId: Long,
    val masterId: Long,
    val quantity: Int,
    val price: Double,
    val performedAt: Long
)

@Entity(tableName = "consumables")
data class Consumable(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unit: String,
    val price: Double
)

@Entity(
    tableName = "consumable_usages",
    foreignKeys = [
        ForeignKey(
            entity = Booking::class,
            parentColumns = ["id"],
            childColumns = ["bookingId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(entity = Consumable::class, parentColumns = ["id"], childColumns = ["consumableId"])
    ],
    indices = [Index("bookingId"), Index("consumableId")]
)
data class ConsumableUsage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingId: Long,
    val consumableId: Long,
    val quantity: Int,
    val price: Double
)

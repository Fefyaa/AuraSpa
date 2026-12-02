package ru.tisbi.auraspa.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Branch::class,
        Employee::class,
        Client::class,
        Cabin::class,
        Booking::class,
        Service::class,
        BookingService::class,
        Consumable::class,
        ConsumableUsage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun branchDao(): BranchDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun clientDao(): ClientDao
    abstract fun cabinDao(): CabinDao
    abstract fun bookingDao(): BookingDao
    abstract fun serviceDao(): ServiceDao
    abstract fun bookingServiceDao(): BookingServiceDao
    abstract fun consumableDao(): ConsumableDao
    abstract fun consumableUsageDao(): ConsumableUsageDao
    abstract fun reportDao(): ReportDao

    companion object {
        /**
         * Триггеры SQLite обеспечивают целостность даже при прямом SQL:
         * количество > 0, причина отмены обязательна, дата закрытия при DONE.
         */
        private val TRIGGERS = listOf(
            """
            CREATE TRIGGER IF NOT EXISTS trg_service_quantity_positive
            BEFORE INSERT ON booking_services
            WHEN NEW.quantity <= 0
            BEGIN SELECT RAISE(ABORT, 'quantity must be positive'); END
            """.trimIndent(),
            """
            CREATE TRIGGER IF NOT EXISTS trg_consumable_quantity_positive
            BEFORE INSERT ON consumable_usages
            WHEN NEW.quantity <= 0
            BEGIN SELECT RAISE(ABORT, 'quantity must be positive'); END
            """.trimIndent(),
            """
            CREATE TRIGGER IF NOT EXISTS trg_cancel_needs_reason
            BEFORE UPDATE OF status ON bookings
            WHEN NEW.status = 'CANCELED' AND (NEW.cancelReason IS NULL OR NEW.cancelReason = '')
            BEGIN SELECT RAISE(ABORT, 'cancel reason is required'); END
            """.trimIndent(),
            """
            CREATE TRIGGER IF NOT EXISTS trg_done_sets_completed
            AFTER UPDATE OF status ON bookings
            WHEN NEW.status = 'DONE' AND NEW.completedAt IS NULL
            BEGIN
              UPDATE bookings
              SET completedAt = CAST(strftime('%s','now') AS INTEGER) * 1000
              WHERE id = NEW.id;
            END
            """.trimIndent()
        )

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "auraspa.db")
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        TRIGGERS.forEach { db.execSQL(it) }
                    }
                })
                .build()
    }
}

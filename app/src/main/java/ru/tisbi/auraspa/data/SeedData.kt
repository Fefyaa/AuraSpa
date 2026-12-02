package ru.tisbi.auraspa.data

import androidx.room.withTransaction

/**
 * Первичное наполнение: ≥ 10 строк в каждой из 9 таблиц.
 * Демо-логины: admin/admin123, hall/hall123, master/master123.
 */
object SeedData {
    private val now = System.currentTimeMillis()
    private val day = 24L * 60 * 60 * 1000

    suspend fun populate(db: AppDatabase) {
        if (db.branchDao().count() > 0) return
        db.withTransaction {
            seedBranches(db)
            seedEmployees(db)
            seedClients(db)
            seedCabins(db)
            seedServices(db)
            seedConsumables(db)
            seedBookings(db)
            seedBookingServices(db)
            seedConsumableUsages(db)
        }
    }

    private suspend fun seedBranches(db: AppDatabase) {
        val cities = listOf(
            "Казань, ул. Баумана, 12" to "aura-kazan@auraspa.ru",
            "Казань, пр. Победы, 88" to "aura-pobeda@auraspa.ru",
            "Набережные Челны, ул. Мира, 5" to "aura-chelny@auraspa.ru",
            "Москва, ул. Арбат, 20" to "aura-arbat@auraspa.ru",
            "Москва, Ленинский пр., 45" to "aura-leninsky@auraspa.ru",
            "Санкт-Петербург, Невский, 100" to "aura-spb@auraspa.ru",
            "Нижний Новгород, ул. Горького, 7" to "aura-nn@auraspa.ru",
            "Самара, ул. Молодогвардейская, 33" to "aura-samara@auraspa.ru",
            "Уфа, ул. Ленина, 15" to "aura-ufa@auraspa.ru",
            "Екатеринбург, ул. Малышева, 50" to "aura-ekb@auraspa.ru"
        )
        db.branchDao().insertAll(
            cities.mapIndexed { i, (addr, email) ->
                Branch(
                    name = "AuraSpa ${i + 1}",
                    address = addr,
                    phone = "+7 (843) 200-${"%02d".format(10 + i)}-${"%02d".format(20 + i)}",
                    email = email
                )
            }
        )
    }

    private suspend fun seedEmployees(db: AppDatabase) {
        val pwd = PasswordHasher.hash("admin123")
        val hallPwd = PasswordHasher.hash("hall123")
        val masterPwd = PasswordHasher.hash("master123")
        val staff = mutableListOf(
            Employee(0, 1, "Поляков", "Кирилл", "Вячеславович", Role.ADMIN, "admin", pwd, "+7 900 100-00-01"),
            Employee(0, 1, "Иванова", "Мария", "Сергеевна", Role.HALL_ADMIN, "hall", hallPwd, "+7 900 100-00-02"),
            Employee(0, 1, "Смирнов", "Алексей", "Игоревич", Role.MASTER, "master", masterPwd, "+7 900 100-00-03"),
            Employee(0, 1, "Козлова", "Елена", "Петровна", Role.MASTER, "master2", masterPwd, "+7 900 100-00-04"),
            Employee(0, 1, "Новиков", "Дмитрий", "Андреевич", Role.MASTER, "master3", masterPwd, "+7 900 100-00-05"),
            Employee(0, 2, "Соколова", "Анна", "Викторовна", Role.HALL_ADMIN, "hall2", hallPwd, "+7 900 100-00-06"),
            Employee(0, 2, "Морозов", "Павел", "Олегович", Role.MASTER, "master4", masterPwd, "+7 900 100-00-07"),
            Employee(0, 3, "Волкова", "Ольга", "Николаевна", Role.ADMIN, "admin2", pwd, "+7 900 100-00-08"),
            Employee(0, 3, "Лебедев", "Игорь", "Семёнович", Role.MASTER, "master5", masterPwd, "+7 900 100-00-09"),
            Employee(0, 1, "Фёдорова", "Наталья", "Ильинична", Role.HALL_ADMIN, "hall3", hallPwd, "+7 900 100-00-10"),
            Employee(0, 4, "Кузнецов", "Роман", "Валерьевич", Role.MASTER, "master6", masterPwd, "+7 900 100-00-11"),
            Employee(0, 1, "Заблокирован", "Тест", null, Role.MASTER, "blocked", masterPwd, "+7 900 100-00-12", isActive = false)
        )
        db.employeeDao().insertAll(staff)
    }

    private suspend fun seedClients(db: AppDatabase) {
        val names = listOf(
            Triple("Алиева", "Диана", "Ринатовна"),
            Triple("Белов", "Артём", "Максимович"),
            Triple("Гаврилова", "Юлия", "Александровна"),
            Triple("Денисов", "Кирилл", "Павлович"),
            Triple("Ершова", "Виктория", "Олеговна"),
            Triple("Жуков", "Михаил", "Сергеевич"),
            Triple("Зайцева", "Алина", "Игоревна"),
            Triple("Ильин", "Никита", "Дмитриевич"),
            Triple("Карпова", "Светлана", "Андреевна"),
            Triple("Ларин", "Егор", "Владимирович"),
            Triple("Малышева", "Полина", "Романовна"),
            Triple("Никитин", "Тимур", "Алексеевич")
        )
        db.clientDao().insertAll(
            names.mapIndexed { i, (ln, fn, mn) ->
                Client(
                    branchId = if (i < 10) 1 else 2,
                    lastName = ln,
                    firstName = fn,
                    middleName = mn,
                    phone = "+7 917 ${"%03d".format(100 + i)}-${"%02d".format(10 + i)}-${"%02d".format(20 + i)}",
                    email = "${ln.lowercase()}@mail.ru",
                    notes = if (i % 3 == 0) "VIP" else null,
                    createdAt = now - (i + 1) * day
                )
            }
        )
    }

    private suspend fun seedCabins(db: AppDatabase) {
        val items = listOf(
            Cabin(0, 1, "Кабинет «Сакура»", 1, 1, "Массажный стол, аромалампа"),
            Cabin(0, 1, "Кабинет «Бамбук»", 1, 2, "Два кресла, гидромассаж"),
            Cabin(0, 1, "Кабинет «Лотос»", 2, 1, "Тайский мат, подушки"),
            Cabin(0, 1, "Кабинет «Жасмин»", 2, 1, "Косметологическое кресло"),
            Cabin(0, 1, "Кабинет «Мята»", 1, 1, "Стол для обертываний"),
            Cabin(0, 1, "Кабинет «Лаванда»", 2, 2, "Парная кушетка"),
            Cabin(0, 2, "Кабинет «Кедр»", 1, 1, "Массажный стол"),
            Cabin(0, 2, "Кабинет «Имбирь»", 1, 1, "SPA-ванна"),
            Cabin(0, 3, "Кабинет «Роза»", 1, 1, "Косметология"),
            Cabin(0, 3, "Кабинет «Чайное дерево»", 2, 1, "Массаж лица"),
            Cabin(0, 4, "Кабинет «Олива»", 1, 1, "Массажный стол"),
            Cabin(0, 1, "Кабинет «Эвкалипт»", 3, 1, "Ароматерапия")
        )
        db.cabinDao().insertAll(items)
    }

    private suspend fun seedServices(db: AppDatabase) {
        val items = listOf(
            Service(0, "Классический массаж тела", 3500.0, 60, "Массаж"),
            Service(0, "Тайский массаж", 4200.0, 90, "Массаж"),
            Service(0, "Массаж лица", 2800.0, 45, "Массаж"),
            Service(0, "Стоун-терапия", 4800.0, 75, "Массаж"),
            Service(0, "Обёртывание шоколадное", 3200.0, 50, "Уход"),
            Service(0, "Обёртывание водорослевое", 3600.0, 55, "Уход"),
            Service(0, "Пилинг тела", 2900.0, 40, "Уход"),
            Service(0, "Уход за лицом «Glow»", 4500.0, 70, "Косметология"),
            Service(0, "SPA-ритуал «Aura»", 6500.0, 120, "Комплекс"),
            Service(0, "Аромарелакс", 2500.0, 40, "Релакс"),
            Service(0, "Маникюр SPA", 2200.0, 60, "Ногти"),
            Service(0, "Педикюр SPA", 2600.0, 70, "Ногти")
        )
        db.serviceDao().insertAll(items)
    }

    private suspend fun seedConsumables(db: AppDatabase) {
        val items = listOf(
            Consumable(0, "Масло кокосовое", "мл", 3.5),
            Consumable(0, "Масло жожоба", "мл", 4.2),
            Consumable(0, "Крем увлажняющий", "мл", 5.0),
            Consumable(0, "Скраб кофейный", "г", 2.8),
            Consumable(0, "Маска глиняная", "г", 3.1),
            Consumable(0, "Водоросли ламинария", "г", 4.5),
            Consumable(0, "Шоколадный мусс", "г", 3.8),
            Consumable(0, "Эфирное масло лаванды", "мл", 6.0),
            Consumable(0, "Гель алоэ", "мл", 2.5),
            Consumable(0, "Сыворотка витамин C", "мл", 8.0),
            Consumable(0, "Соль Гималайская", "г", 1.5),
            Consumable(0, "Парафин косметический", "г", 2.0)
        )
        db.consumableDao().insertAll(items)
    }

    private suspend fun seedBookings(db: AppDatabase) {
        val statuses = listOf(
            BookingStatus.NEW,
            BookingStatus.ASSIGNED,
            BookingStatus.IN_PROGRESS,
            BookingStatus.WAITING,
            BookingStatus.DONE,
            BookingStatus.DONE,
            BookingStatus.CANCELED,
            BookingStatus.ASSIGNED,
            BookingStatus.IN_PROGRESS,
            BookingStatus.NEW,
            BookingStatus.DONE,
            BookingStatus.ASSIGNED
        )
        val bookings = statuses.mapIndexed { i, status ->
            val idx = i + 1
            Booking(
                branchId = 1,
                number = "З-2026-${"%04d".format(idx)}",
                clientId = ((i % 10) + 1).toLong(),
                cabinId = if (status == BookingStatus.NEW) null else ((i % 6) + 1).toLong(),
                masterId = when (status) {
                    BookingStatus.NEW -> null
                    else -> ((i % 3) + 3).toLong() // master ids 3,4,5
                },
                createdById = 2,
                status = status,
                comment = when (status) {
                    BookingStatus.WAITING -> "Ожидает свободный кабинет"
                    else -> "Запись через ресепшн"
                },
                scheduledAt = now + (i - 3) * day / 2,
                createdAt = now - (12 - i) * day / 3,
                completedAt = if (status == BookingStatus.DONE) now - day else null,
                cancelReason = if (status == BookingStatus.CANCELED) "Клиент отменил по телефону" else null
            )
        }
        db.bookingDao().insertAll(bookings)
    }

    private suspend fun seedBookingServices(db: AppDatabase) {
        val items = (1..12).map { i ->
            BookingService(
                bookingId = ((i % 10) + 1).toLong().coerceAtLeast(2), // skip pure NEW without work
                serviceId = ((i - 1) % 12 + 1).toLong(),
                masterId = ((i % 3) + 3).toLong(),
                quantity = 1,
                price = listOf(3500.0, 4200.0, 2800.0, 4800.0, 3200.0, 3600.0, 2900.0, 4500.0, 6500.0, 2500.0, 2200.0, 2600.0)[i - 1],
                performedAt = now - (i * day / 4)
            )
        }
        // Prefer bookings that are not NEW/CANCELED for realism: use 2..11
        val adjusted = items.mapIndexed { i, item ->
            item.copy(bookingId = ((i % 10) + 2).toLong())
        }
        db.bookingServiceDao().insertAll(adjusted)
    }

    private suspend fun seedConsumableUsages(db: AppDatabase) {
        val items = (1..12).map { i ->
            ConsumableUsage(
                bookingId = ((i % 10) + 2).toLong(),
                consumableId = ((i - 1) % 12 + 1).toLong(),
                quantity = (i % 5) + 1,
                price = listOf(3.5, 4.2, 5.0, 2.8, 3.1, 4.5, 3.8, 6.0, 2.5, 8.0, 1.5, 2.0)[i - 1]
            )
        }
        db.consumableUsageDao().insertAll(items)
    }
}

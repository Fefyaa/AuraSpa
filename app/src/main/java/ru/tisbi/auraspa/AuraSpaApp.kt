package ru.tisbi.auraspa

import android.app.Application
import ru.tisbi.auraspa.data.AppDatabase
import ru.tisbi.auraspa.data.Repository

class AuraSpaApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.build(this) }
    val repository: Repository by lazy { Repository(database) }
}

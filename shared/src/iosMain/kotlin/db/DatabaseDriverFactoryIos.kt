package db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.aletsis.cleanup.db.CleanUpDatabase

class DatabaseDriverFactoryIos : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        return NativeSqliteDriver(CleanUpDatabase.Schema, "cleanup.db")
    }
}

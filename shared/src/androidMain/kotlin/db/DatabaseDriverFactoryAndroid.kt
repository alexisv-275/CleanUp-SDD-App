package db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.aletsis.cleanup.db.CleanUpDatabase

class DatabaseDriverFactoryAndroid(
    private val context: Context
) : DatabaseDriverFactory {

    override fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = CleanUpDatabase.Schema,
            context = context,
            name = DATABASE_NAME
        )
    }

    private companion object {
        const val DATABASE_NAME = "cleanup.db"
    }
}

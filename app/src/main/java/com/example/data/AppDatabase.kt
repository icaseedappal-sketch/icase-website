package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        OrderEntity::class,
        RepairBookingEntity::class,
        AppSettingsEntity::class,
        ReviewEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reviews ADD COLUMN productId TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE products ADD COLUMN videoUrl TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE products ADD COLUMN extraImagesJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE products ADD COLUMN compatibleModelsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE products ADD COLUMN isVisible INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE products ADD COLUMN isFeatured INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE orders ADD COLUMN phoneModel TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE orders ADD COLUMN installationOption TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE orders ADD COLUMN installCharge REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE orders ADD COLUMN installDay TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE orders ADD COLUMN installTimeSlot TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE orders ADD COLUMN couponCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE orders ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE orders ADD COLUMN paymentMethod TEXT NOT NULL DEFAULT 'Cash on Delivery'")
                db.execSQL("ALTER TABLE orders ADD COLUMN cancelReason TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE repair_bookings ADD COLUMN quotedPrice REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE repair_bookings ADD COLUMN estimatedDate TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "icase_database"
                )
                    .addMigrations(MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.appDao())
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        val dao = database.appDao()
                        val alreadySeeded = dao.getSettingDirect(ScreenGuardCatalog.CATALOG_SEEDED_KEY)?.value == "true"
                        val count = dao.getProductCount()
                        if (!alreadySeeded && count == 0) {
                            populateDatabase(dao)
                        } else {
                            if (!alreadySeeded && count > 0) {
                                dao.insertSetting(AppSettingsEntity(ScreenGuardCatalog.CATALOG_SEEDED_KEY, "true"))
                            }
                            val v2Seeded = dao.getSettingDirect("catalog_v2_powerbanks_seeded")?.value == "true"
                            if (!v2Seeded) {
                                val deletedIds = parseDeletedProductIds(
                                    dao.getSettingDirect(ScreenGuardCatalog.DELETED_PRODUCTS_KEY)?.value
                                )
                                val existingIds = dao.getAllProductsDirect().map { it.id }.toSet()
                                val extras = InitialData.products.filter {
                                    it.id in setOf("prod_13", "prod_14", "prod_15") &&
                                        !deletedIds.contains(it.id) &&
                                        !existingIds.contains(it.id)
                                }
                                if (extras.isNotEmpty()) {
                                    dao.insertAllProducts(extras)
                                }
                                dao.insertSetting(AppSettingsEntity("catalog_v2_powerbanks_seeded", "true"))
                            }
                            for (setting in InitialData.defaultSettings) {
                                if (dao.getSettingDirect(setting.key) == null) {
                                    dao.insertSetting(setting)
                                }
                            }
                        }
                    }
                }
            }

            private fun parseDeletedProductIds(raw: String?): Set<String> {
                if (raw.isNullOrBlank()) return emptySet()
                val trimmed = raw.trim()
                if (trimmed.startsWith("[")) {
                    try {
                        val arr = org.json.JSONArray(trimmed)
                        return (0 until arr.length())
                            .mapNotNull { arr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }
                            .toSet()
                    } catch (_: Exception) {
                    }
                }
                return trimmed.split(",")
                    .map { it.trim().trim('"', '[', ']') }
                    .filter { it.isNotBlank() }
                    .toSet()
            }

            private suspend fun populateDatabase(dao: AppDao) {
                val deletedRaw = dao.getSettingDirect(ScreenGuardCatalog.DELETED_PRODUCTS_KEY)?.value
                val deletedIds = parseDeletedProductIds(deletedRaw)
                val toSeed = InitialData.products.filterNot { deletedIds.contains(it.id) }
                if (toSeed.isNotEmpty()) {
                    dao.insertAllProducts(toSeed)
                }
                for (order in InitialData.orders) {
                    dao.insertOrder(order)
                }
                for (repair in InitialData.repairs) {
                    dao.insertRepair(repair)
                }
                dao.insertAllSettings(InitialData.defaultSettings)
                dao.insertSetting(AppSettingsEntity(ScreenGuardCatalog.CATALOG_SEEDED_KEY, "true"))
            }
        }
    }
}

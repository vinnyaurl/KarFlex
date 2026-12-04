package com.example.karflex.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.karflex.model.RentalItem
import com.example.karflex.model.User
import com.example.karflex.model.Vehicle
import com.example.karflex.util.DateUtils

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "karflex.db"
        private const val DB_VERSION = 1

        // Tabel
        const val TABLE_USERS = "Users"
        const val TABLE_VEHICLE = "Vehicle"
        const val TABLE_RENTALS = "Rentals"

        // Status rental
        const val STATUS_ACTIVE = "Active"
        const val STATUS_COMPLETED = "Completed"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                UserID INTEGER PRIMARY KEY AUTOINCREMENT,
                Username TEXT NOT NULL UNIQUE,
                Password TEXT NOT NULL,
                PhoneNumber TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_VEHICLE (
                VehicleID INTEGER PRIMARY KEY,
                ModelName TEXT NOT NULL,
                Type TEXT NOT NULL,
                Brand TEXT NOT NULL,
                PricePerDay INTEGER NOT NULL,
                Transmission TEXT NOT NULL,
                Image TEXT NOT NULL,
                Description TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_RENTALS (
                RentalID INTEGER PRIMARY KEY AUTOINCREMENT,
                VehicleID INTEGER NOT NULL,
                UserID INTEGER NOT NULL,
                Duration INTEGER NOT NULL,
                StartDate TEXT NOT NULL,
                Status TEXT NOT NULL,
                FOREIGN KEY (VehicleID) REFERENCES $TABLE_VEHICLE(VehicleID),
                FOREIGN KEY (UserID) REFERENCES $TABLE_USERS(UserID)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RENTALS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VEHICLE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ======================================================================
    // USERS
    // ======================================================================

    /** @return UserID baru, atau -1 jika gagal (misalnya username sudah ada). */
    fun registerUser(username: String, password: String, phoneNumber: String): Long {
        val values = ContentValues().apply {
            put("Username", username)
            put("Password", password)
            put("PhoneNumber", phoneNumber)
        }
        return writableDatabase.insert(TABLE_USERS, null, values)
    }

    fun isUsernameTaken(username: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLE_USERS WHERE Username = ? LIMIT 1",
            arrayOf(username)
        ).use { return it.moveToFirst() }
    }

    /** @return User jika username + password cocok, selain itu null. */
    fun loginUser(username: String, password: String): User? {
        readableDatabase.rawQuery(
            "SELECT UserID, Username, Password, PhoneNumber FROM $TABLE_USERS " +
                    "WHERE Username = ? AND Password = ? LIMIT 1",
            arrayOf(username, password)
        ).use { return if (it.moveToFirst()) cursorToUser(it) else null }
    }

    fun getUserById(userId: Int): User? {
        readableDatabase.rawQuery(
            "SELECT UserID, Username, Password, PhoneNumber FROM $TABLE_USERS " +
                    "WHERE UserID = ? LIMIT 1",
            arrayOf(userId.toString())
        ).use { return if (it.moveToFirst()) cursorToUser(it) else null }
    }

    // ======================================================================
    // VEHICLE
    // ======================================================================

    /** Simpan hasil fetch JSON. Data yang sudah ada diperbarui (tidak dobel). */
    fun upsertVehicles(vehicles: List<Vehicle>) {
        val db = writableDatabase
        val sql = """
            INSERT OR REPLACE INTO $TABLE_VEHICLE
                (VehicleID, ModelName, Type, Brand, PricePerDay, Transmission, Image, Description)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """.trimIndent()

        db.beginTransaction()
        try {
            val stmt = db.compileStatement(sql)
            for (v in vehicles) {
                stmt.clearBindings()
                stmt.bindLong(1, v.vehicleId.toLong())
                stmt.bindString(2, v.modelName)
                stmt.bindString(3, v.type)
                stmt.bindString(4, v.brand)
                stmt.bindLong(5, v.pricePerDay.toLong())
                stmt.bindString(6, v.transmission)
                stmt.bindString(7, v.image)
                stmt.bindString(8, v.description)
                stmt.executeInsert()
            }
            stmt.close()
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getAllVehicles(): List<Vehicle> {
        val list = mutableListOf<Vehicle>()
        readableDatabase.rawQuery(
            "SELECT VehicleID, ModelName, Type, Brand, PricePerDay, Transmission, Image, Description " +
                    "FROM $TABLE_VEHICLE ORDER BY VehicleID ASC",
            null
        ).use { while (it.moveToNext()) list.add(cursorToVehicle(it)) }
        return list
    }

    fun getVehicleById(vehicleId: Int): Vehicle? {
        readableDatabase.rawQuery(
            "SELECT VehicleID, ModelName, Type, Brand, PricePerDay, Transmission, Image, Description " +
                    "FROM $TABLE_VEHICLE WHERE VehicleID = ? LIMIT 1",
            arrayOf(vehicleId.toString())
        ).use { return if (it.moveToFirst()) cursorToVehicle(it) else null }
    }

    // ======================================================================
    // RENTALS
    // ======================================================================

    /** Ubah Active -> Completed untuk rental yang sudah melewati startDate + duration. */
    fun refreshRentalStatuses() {
        val db = writableDatabase
        val expiredIds = mutableListOf<Int>()

        db.rawQuery(
            "SELECT RentalID, StartDate, Duration FROM $TABLE_RENTALS WHERE Status = ?",
            arrayOf(STATUS_ACTIVE)
        ).use {
            while (it.moveToNext()) {
                if (DateUtils.isExpired(it.getString(1), it.getInt(2))) {
                    expiredIds.add(it.getInt(0))
                }
            }
        }
        if (expiredIds.isEmpty()) return

        db.beginTransaction()
        try {
            for (id in expiredIds) {
                val values = ContentValues().apply { put("Status", STATUS_COMPLETED) }
                db.update(TABLE_RENTALS, values, "RentalID = ?", arrayOf(id.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Kendaraan yang sedang disewa (oleh siapa pun). Panggil refreshRentalStatuses() dulu. */
    fun getRentedVehicleIds(): Set<Int> {
        val ids = mutableSetOf<Int>()
        readableDatabase.rawQuery(
            "SELECT DISTINCT VehicleID FROM $TABLE_RENTALS WHERE Status = ?",
            arrayOf(STATUS_ACTIVE)
        ).use { while (it.moveToNext()) ids.add(it.getInt(0)) }
        return ids
    }

    fun isVehicleRented(vehicleId: Int): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLE_RENTALS WHERE VehicleID = ? AND Status = ? LIMIT 1",
            arrayOf(vehicleId.toString(), STATUS_ACTIVE)
        ).use { return it.moveToFirst() }
    }

    /** @return RentalID baru, atau -1 jika gagal. Status awal selalu Active. */
    fun insertRental(vehicleId: Int, userId: Int, duration: Int, startDate: String): Long {
        val values = ContentValues().apply {
            put("VehicleID", vehicleId)
            put("UserID", userId)
            put("Duration", duration)
            put("StartDate", startDate)
            put("Status", STATUS_ACTIVE)
        }
        return writableDatabase.insert(TABLE_RENTALS, null, values)
    }

    /** Rental Active milik satu user (untuk halaman My Rental). */
    fun getActiveRentals(userId: Int): List<RentalItem> {
        val list = mutableListOf<RentalItem>()
        readableDatabase.rawQuery(
            RENTAL_ITEM_SELECT +
                    "WHERE r.UserID = ? AND r.Status = ? " +
                    "ORDER BY r.RentalID DESC",
            arrayOf(userId.toString(), STATUS_ACTIVE)
        ).use { while (it.moveToNext()) list.add(cursorToRentalItem(it)) }
        return list
    }

    /**
     * Riwayat rental (Active + Completed), terbaru ke terlama.
     * [query] memfilter berdasarkan nama kendaraan; kosong = semua.
     */
    fun getRentalHistory(userId: Int, query: String = ""): List<RentalItem> {
        val list = mutableListOf<RentalItem>()
        readableDatabase.rawQuery(
            RENTAL_ITEM_SELECT +
                    "WHERE r.UserID = ? AND v.ModelName LIKE ? " +
                    "ORDER BY r.StartDate DESC, r.RentalID DESC",
            arrayOf(userId.toString(), "%${query.trim()}%")
        ).use { while (it.moveToNext()) list.add(cursorToRentalItem(it)) }
        return list
    }

    /** @return jumlah baris yang berubah (1 = berhasil). */
    fun updateRentalDuration(rentalId: Int, newDuration: Int): Int {
        val values = ContentValues().apply { put("Duration", newDuration) }
        return writableDatabase.update(
            TABLE_RENTALS, values, "RentalID = ?", arrayOf(rentalId.toString())
        )
    }

    /** Hapus fisik dari database. @return jumlah baris yang terhapus. */
    fun deleteRental(rentalId: Int): Int {
        return writableDatabase.delete(
            TABLE_RENTALS, "RentalID = ?", arrayOf(rentalId.toString())
        )
    }

    // ======================================================================
    // CURSOR MAPPERS
    // ======================================================================

    private val RENTAL_ITEM_SELECT =
        "SELECT r.RentalID, r.VehicleID, r.UserID, r.Duration, r.StartDate, r.Status, " +
                "v.ModelName, v.Brand, v.Image " +
                "FROM $TABLE_RENTALS r " +
                "JOIN $TABLE_VEHICLE v ON r.VehicleID = v.VehicleID "

    private fun cursorToUser(c: Cursor) = User(
        userId = c.getInt(0),
        username = c.getString(1),
        password = c.getString(2),
        phoneNumber = c.getString(3)
    )

    private fun cursorToVehicle(c: Cursor) = Vehicle(
        vehicleId = c.getInt(0),
        modelName = c.getString(1),
        type = c.getString(2),
        brand = c.getString(3),
        pricePerDay = c.getInt(4),
        transmission = c.getString(5),
        image = c.getString(6),
        description = c.getString(7)
    )

    private fun cursorToRentalItem(c: Cursor) = RentalItem(
        rentalId = c.getInt(0),
        vehicleId = c.getInt(1),
        userId = c.getInt(2),
        duration = c.getInt(3),
        startDate = c.getString(4),
        status = c.getString(5),
        modelName = c.getString(6),
        brand = c.getString(7),
        image = c.getString(8)
    )
}
package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DueRecord
import com.example.data.model.Expense
import com.example.data.model.MadrasaProject
import com.example.data.model.Member
import com.example.data.model.Notice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Member::class,
        DueRecord::class,
        Expense::class,
        Notice::class,
        MadrasaProject::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MadrasaDatabase : RoomDatabase() {
    abstract fun madrasaDao(): MadrasaDao

    companion object {
        @Volatile
        private var INSTANCE: MadrasaDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): MadrasaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MadrasaDatabase::class.java,
                    "ali_azgar_madrasa_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

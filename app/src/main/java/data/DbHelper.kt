package data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DbHelper(context: Context): SQLiteOpenHelper(context, "SafeAlert.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase?) {
        val createTable =
            "CREATE TABLE contacte (id INTEGER PRIMARY KEY AUTOINCREMENT, nume TEXT, numarTelefon TEXT)"
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS contacte")
        onCreate(db)
    }

    fun adaugaContact(nume: String, numarTelefon: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nume", nume)
            put("numarTelefon", numarTelefon)
        }
        val rezultat = db.insert("contacte", null, values)
        db.close()
        return rezultat
    }

    fun obtineNumere(): List<String> {
        val listaNumere = mutableListOf<String>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT numarTelefon FROM contacte", null)

        if (cursor.moveToFirst()) {
            do {
                listaNumere.add(cursor.getString(0))

            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return listaNumere
    }
    fun stergeContact(numar: String){
        val db = this.writableDatabase
        db.delete("contacte", "numarTelefon = ?", arrayOf(numar))
        db.close()
    }
}
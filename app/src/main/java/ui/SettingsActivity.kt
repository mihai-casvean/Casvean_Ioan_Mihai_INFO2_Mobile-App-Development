package ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.sosalert.R
import data.DbHelper

class SettingsActivity: AppCompatActivity() {
    private lateinit var etNumeContact: EditText
    private lateinit var etNumarContact: EditText
    private lateinit var btnAdaugaContact: Button
    private lateinit var etTimpInactivitate: EditText
    private lateinit var btnSalveazaSetari: Button
    private lateinit var listaContacteView: ListView
    private lateinit var adapterLista: ArrayAdapter<String>
    private var numereSalvate = mutableListOf<String>()

    override fun onCreate(SavedInstanceState: Bundle?){
        super.onCreate(SavedInstanceState)
        setContentView(R.layout.activity_settings)
        etNumarContact = findViewById(R.id.etNumarContact)
        etNumeContact = findViewById(R.id.etNumeContact)
        btnAdaugaContact = findViewById(R.id.btnAdaugaContact)
        etTimpInactivitate = findViewById(R.id.etTimpInactivitate)
        btnSalveazaSetari = findViewById(R.id.btnSalveazaSetari)
        listaContacteView = findViewById(R.id.ListaContacteView)

        actualizeazaLista()

        listaContacteView.setOnItemLongClickListener { _, _, position, _ ->
            val numarAles = numereSalvate[position]

            val builder = AlertDialog.Builder(this)
            builder.setTitle("Stergere Contact")
            builder.setMessage("Esti sigur ca vrei sa stergi $numarAles?")

            builder.setPositiveButton("Da") { _, _ ->

                val dbHelper = DbHelper(this)
                dbHelper.stergeContact(numarAles)
                actualizeazaLista()
                Toast.makeText(this, "Contact sters cu succes", Toast.LENGTH_SHORT).show()
            }
            builder.setNegativeButton("Anuleaza",null)
            builder.show()
            true
        }

        btnAdaugaContact.setOnClickListener {
            val nume = etNumeContact.text.toString().trim()
            val numar = etNumarContact.text.toString().trim()

            if (nume.isNotEmpty() && numar.isNotEmpty()) {
                val dbHelper = DbHelper(this@SettingsActivity)
                val rezultat = dbHelper.adaugaContact(nume, numar)

                if (rezultat != -1L) {
                    Toast.makeText(
                        this@SettingsActivity,
                        "Contact adaugat cu succes",
                        Toast.LENGTH_SHORT
                    ).show()
                    etNumeContact.text.clear()
                    etNumarContact.text.clear()
                    actualizeazaLista()
                } else {
                    Toast.makeText(
                        this@SettingsActivity,
                        "Eroare la adaugarea contactului",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }else{
                Toast.makeText(this, "Completati campurile", Toast.LENGTH_SHORT).show()
            }

        }
        btnSalveazaSetari.setOnClickListener {
            val timp = etTimpInactivitate.text.toString().trim()
            if(timp.isNotEmpty()){
                val sharedPreferences = getSharedPreferences("SetariSafeAlert", MODE_PRIVATE)
                with(sharedPreferences.edit()){
                    putInt("timpInactivitate",timp.toInt())
                    apply()
                }
                Toast.makeText(this, "Salvat cu succes", Toast.LENGTH_SHORT).show()
                etTimpInactivitate.text.clear()
            }
            else{
                Toast.makeText(this, "Completati campurile", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun actualizeazaLista(){
        val dbHelper = DbHelper(this)
        numereSalvate.clear()
        numereSalvate.addAll(dbHelper.obtineNumere())
        adapterLista = ArrayAdapter(this, android.R.layout.simple_list_item_1, numereSalvate)
        listaContacteView.adapter = adapterLista
    }


}
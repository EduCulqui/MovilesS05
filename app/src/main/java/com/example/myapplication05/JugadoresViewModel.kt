package com.example.myapplication05

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.mutableStateOf
import com.google.firebase.firestore.FirebaseFirestore
import com.example.myapplication05.ListJugador

class JugadorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()
    var jugadores = mutableStateOf<List<ListJugador>>(emptyList())
        private set
    var isLoading = mutableStateOf(false)
    fun cargarJugadores() {
        isLoading.value = true
        db.collection("jugadores")
            .get()
            .addOnSuccessListener { result ->
                val lista = result.map { doc ->
                    ListJugador(
                        id = doc.id,
                        nombre = doc.getString("nombre") ?: "",
                        nacionalidad = doc.getString("nacionalidad") ?: "",
                        equipo = doc.getString("equipo") ?: ""
                    )
                }
                jugadores.value = lista
                isLoading.value = false
            }
            .addOnFailureListener {
                isLoading.value = false
            }
    }
    fun agregarJugador(nombre: String, nacionalidad: String, equipo: String, onSuccess: () -> Unit) {
        val nuevoId = db.collection("jugadores").document().id
        val jugador = ListJugador(nuevoId, nombre, nacionalidad, equipo)

        db.collection("jugadores")
            .document(nuevoId)
            .set(jugador)
            .addOnSuccessListener {
                // guardar en SharedPreferences que se agregó
                val prefs = getApplication<Application>().getSharedPreferences("com.example.myapplication05", Context.MODE_PRIVATE)
                prefs.edit().putBoolean("AGREGO_JUGADOR", true).apply()
                onSuccess()
            }
    }
}
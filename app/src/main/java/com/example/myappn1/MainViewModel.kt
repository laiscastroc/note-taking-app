package com.example.myappn1

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

val iconesDisponiveis: List<ImageVector> = listOf(
    Icons.Default.Cake,
    Icons.Default.Work,
    Icons.Default.School,
    Icons.Default.Favorite,
    Icons.Default.Fastfood
)

data class Anotacao(
    val id: Int,
    var texto: String,
    val data: String,
    val icone: ImageVector
)

class MainViewModel : ViewModel() {
    private var contadorID = 0
    var lista = mutableStateListOf<Anotacao>()
        private set

    private fun dataNota(): String {
        val dataF = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return dataF.format(Date())
    }

    fun addNota(texto: String, icone: ImageVector) {
        lista.add(
            Anotacao(
                id = contadorID++,
                texto = texto,
                data = dataNota(),
                icone = icone
            )
        )
    }

    fun editar(id: Int, novaNota: String, novoIcon: ImageVector) {
        val index = lista.indexOfFirst { it.id == id }
        if (index != -1) {
            val anotacao = lista[index]
            lista[index] = anotacao.copy(
                texto = novaNota,
                icone = novoIcon
            )
        }
    }

    fun excluir(id: Int) {
        lista.removeAll { it.id == id }
    }

    fun excluirTudo() {
        lista.clear()
    }
}
package com.example.myappn1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myappn1.ui.theme.MyAppN1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyAppN1Theme {
                App()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun App(viewModel: MainViewModel = viewModel()) {

    var iconeSelecionado by remember { mutableStateOf(iconesDisponiveis[0]) }
    var showSobreDialog by remember { mutableStateOf(false) }

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var texto by remember { mutableStateOf("") }
    var idEdicao by remember { mutableStateOf(-1) }

    var showConfirmDelete by remember { mutableStateOf(false) }
    var idDelete by remember { mutableStateOf(-1) }

    var showConfirmDeleteAll by remember { mutableStateOf(false) }

    var menuExpandido by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Anotações") },
                actions = {
                    IconButton(onClick = { menuExpandido = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "")
                    }
                    DropdownMenu(
                        expanded = menuExpandido,
                        onDismissRequest = { menuExpandido = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Excluir Tudo") },
                            onClick = {
                                menuExpandido = false
                                showConfirmDeleteAll = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Sobre o App") },
                            onClick = { menuExpandido = false },
                            leadingIcon = {
                                Icon(Icons.Default.Info, contentDescription = "")
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(128, 0, 0),
                    titleContentColor = Color.White
                )
            )
        },

        floatingActionButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 35.dp, top = 16.dp, end = 2.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                // excluir tudo
                FloatingActionButton(
                    onClick = { showConfirmDeleteAll = true },
                    containerColor = Color.Red
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "", tint = Color.White)
                }

                // informações
                FloatingActionButton(
                    onClick = { showSobreDialog = true },
                    containerColor = Color.Gray
                ) {
                    Icon(Icons.Default.Info, contentDescription = "", tint = Color.White)
                }

                // adicionar
                FloatingActionButton(
                    onClick = {
                        texto = ""
                        iconeSelecionado = iconesDisponiveis[0]
                        showAddDialog = true
                    },
                    containerColor = Color(128, 0, 0)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "", tint = Color.White)
                }
            }
        }

    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .padding(padding)
                .padding(8.dp)
        ) {
            items(viewModel.lista) { anotacao ->
                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                texto = anotacao.texto
                                idEdicao = anotacao.id
                                iconeSelecionado = anotacao.icone
                                showEditDialog = true
                            },
                            onLongClick = {
                                idDelete = anotacao.id
                                showConfirmDelete = true
                            }
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(
                            imageVector = anotacao.icone,
                            contentDescription = "",
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = anotacao.texto, color = Color.Black)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = anotacao.data, color = Color.Gray)
                    }
                }
            }
        }
    }

    // ADD
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nova Anotação") },
            text = {
                Column {
                    TextField(
                        value = texto,
                        onValueChange = { texto = it },
                        label = { Text("Texto") }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Escolha um ícone:")
                    Row {
                        iconesDisponiveis.forEach { icone ->
                            IconButton(
                                onClick = { iconeSelecionado = icone }
                            ) {
                                Icon(
                                    imageVector = icone,
                                    contentDescription = "",
                                    tint = if (icone == iconeSelecionado) Color.Red else Color.Black
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addNota(texto, iconeSelecionado)
                    showAddDialog = false
                }) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                Button(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // EDIT
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Editar") },
            text = {
                Column {

                    TextField(
                        value = texto,
                        onValueChange = { texto = it }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Escolha um ícone:")

                    Row {
                        iconesDisponiveis.forEach { icone ->
                            IconButton(
                                onClick = { iconeSelecionado = icone }
                            ) {
                                Icon(
                                    imageVector = icone,
                                    contentDescription = "",
                                    tint = if (icone == iconeSelecionado) Color.Red else Color.Black
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.editar(idEdicao, texto, iconeSelecionado)
                    showEditDialog = false
                }) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                Button(onClick = { showEditDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // DELETE
    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("Confirmação") },
            text = { Text("Deseja continuar?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.excluir(idDelete)
                    showConfirmDelete = false
                }) {
                    Text("Sim")
                }
            },
            dismissButton = {
                Button(onClick = { showConfirmDelete = false }) {
                    Text("Não")
                }
            }
        )
    }

    // sobre
    if (showSobreDialog) {
        AlertDialog(
            onDismissRequest = { showSobreDialog = false },
            title = { Text("Sobre o App") },
            text = {
                Text("Este é um aplicativo desenvolvido por Lais e Hugo para a avaliação N1 da diciplina de Progamação para dispositivos moveis.")
            },
            confirmButton = {
                Button(
                    onClick = { showSobreDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(128, 0, 0),
                        contentColor = Color.White
                    )
                ) {
                    Text("OK")
                }
            }
        )
    }

    // DELETE ALL
    if (showConfirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { showConfirmDeleteAll = false },
            title = { Text("Confirmação") },
            text = { Text("Deseja excluir tudo?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.excluirTudo()
                    showConfirmDeleteAll = false
                }) {
                    Text("Sim")
                }
            },
            dismissButton = {
                Button(onClick = { showConfirmDeleteAll = false }) {
                    Text("Não")
                }
            }
        )
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewApp() {
    App()
}

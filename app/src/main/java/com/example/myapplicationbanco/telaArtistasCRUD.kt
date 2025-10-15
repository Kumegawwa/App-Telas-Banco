package com.example.myapplication

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.data.Artist
import com.example.myapplication.viewmodel.ArtistViewModel
import com.example.myapplication.viewmodel.ArtistViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistasCRUDScreen(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel: ArtistViewModel = viewModel(factory = ArtistViewModelFactory(context))
    val artists by viewModel.allArtists.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var artistToEdit by remember { mutableStateOf<Artist?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gerenciar Artistas", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF1E003D)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    artistToEdit = null
                    showDialog = true
                },
                containerColor = Color(0xFF6C1A9E)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Artista", tint = Color.White)
            }
        },
        containerColor = Color(0xFF131313)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(artists, key = { it.artistId }) { artist ->
                ArtistListItem(
                    artist = artist,
                    onEdit = {
                        artistToEdit = it
                        showDialog = true
                    },
                    onDelete = {
                        viewModel.deleteArtist(it)
                    }
                )
            }
        }

        if (showDialog) {
            ArtistDialog(
                artist = artistToEdit,
                onDismiss = { showDialog = false },
                onConfirm = { artist ->
                    if (artist.artistId == 0L) {
                        viewModel.insertArtist(artist)
                    } else {
                        viewModel.updateArtist(artist)
                    }
                    showDialog = false
                }
            )
        }
    }
}

// O resto do arquivo (ArtistListItem, ArtistDialog) permanece o mesmo.
@Composable
fun ArtistListItem(artist: Artist, onEdit: (Artist) -> Unit, onDelete: (Artist) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF222222))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(artist.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (artist.bio.isNotBlank()) {
                    Text(artist.bio, color = Color.Gray, fontSize = 14.sp)
                }
            }
            IconButton(onClick = { onEdit(artist) }) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.White)
            }
            IconButton(onClick = { onDelete(artist) }) {
                Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = Color.Red)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDialog(artist: Artist?, onDismiss: () -> Unit, onConfirm: (Artist) -> Unit) {
    var name by remember { mutableStateOf(artist?.name ?: "") }
    var bio by remember { mutableStateOf(artist?.bio ?: "") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (artist == null) "Adicionar Artista" else "Editar Artista", color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Artista") },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.Gray,
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Biografia (Opcional)") },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.Gray,
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val newOrUpdatedArtist = artist?.copy(name = name, bio = bio) ?: Artist(name = name, bio = bio)
                        onConfirm(newOrUpdatedArtist)
                    } else {
                        Toast.makeText(context, "O nome do artista não pode estar vazio.", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = Color(0xFF222222)
    )
}
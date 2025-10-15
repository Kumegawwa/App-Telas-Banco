package com.example.myapplication

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.data.*
import com.example.myapplication.viewmodel.PlaylistViewModel
import com.example.myapplication.viewmodel.PlaylistViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilUsuarioTela(
    navController: NavHostController,
    viewModel: PlaylistViewModel = viewModel(factory = PlaylistViewModelFactory(LocalContext.current))
) {
    val playlists by viewModel.playlists.collectAsState(initial = emptyList())
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var editingPlaylist by remember { mutableStateOf<PlaylistWithSongs?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(Color(0xFF1E003D), Color(0xFF131313))))
    ) {
        Scaffold(
            topBar = { SubScreenTopBar(navController = navController, "Meu Perfil") },
            bottomBar = { AppBottomBar() },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(Color(0xFF131313).copy(alpha = 0.25f), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountCircle, "Avatar", tint = Color.LightGray, modifier = Modifier.size(100.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Lucas K", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("@kumegawa_lucas", color = Color.LightGray, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        EstatisticaItem("12", "Playlists")
                        EstatisticaItem("142", "Seguidores")
                        EstatisticaItem("89", "Seguindo")
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    // Alinhando o título à esquerda
                    Text(
                        text = "Playlists Públicas",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    CreatePlaylistItem {
                        editingPlaylist = null
                        showCreatePlaylistDialog = true
                    }
                }

                items(playlists, key = { it.playlist.playlistId }) { playlistWithSongs ->
                    PlaylistItemUsuario(
                        playlistWithSongs = playlistWithSongs,
                        onEdit = {
                            editingPlaylist = it
                            showCreatePlaylistDialog = true
                        },
                        onDelete = {
                            viewModel.deletePlaylist(it.playlist)
                        }
                    )
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            playlistToEdit = editingPlaylist,
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { name, songs ->
                viewModel.insertPlaylist(name, songs)
                showCreatePlaylistDialog = false
            },
            onUpdate = { playlist, songs ->
                viewModel.updatePlaylist(playlist, songs)
                showCreatePlaylistDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePlaylistDialog(
    playlistToEdit: PlaylistWithSongs? = null,
    onDismiss: () -> Unit,
    onCreate: (String, List<Song>) -> Unit,
    onUpdate: (Playlist, List<Song>) -> Unit,
    viewModel: PlaylistViewModel = viewModel(factory = PlaylistViewModelFactory(LocalContext.current))
) {
    var playlistName by remember { mutableStateOf(playlistToEdit?.playlist?.name ?: "") }
    val allSongs by viewModel.allSongs.collectAsState(initial = emptyList())
    val selectedSongs = remember { mutableStateListOf<Song>() }
    val context = LocalContext.current

    LaunchedEffect(playlistToEdit) {
        if (playlistToEdit != null) {
            selectedSongs.clear()
            selectedSongs.addAll(playlistToEdit.songs)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (playlistToEdit == null) "Criar Nova Playlist" else "Editar Playlist", color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Nome da Playlist") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.Gray,
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Selecione as músicas:", color = Color.LightGray)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(allSongs) { song ->
                        val isSelected = selectedSongs.any { it.songId == song.songId }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isSelected) {
                                        selectedSongs.removeIf { it.songId == song.songId }
                                    } else {
                                        selectedSongs.add(song)
                                    }
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) {
                                        selectedSongs.add(song)
                                    } else {
                                        selectedSongs.removeIf { it.songId == song.songId }
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(song.title, color = Color.White)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (playlistName.isNotBlank()) {
                        if (playlistToEdit == null) {
                            onCreate(playlistName, selectedSongs.toList())
                        } else {
                            val updatedPlaylist = playlistToEdit.playlist.copy(name = playlistName)
                            onUpdate(updatedPlaylist, selectedSongs.toList())
                        }
                    } else {
                        Toast.makeText(context, "O nome da playlist não pode estar vazio.", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text(if (playlistToEdit == null) "Criar" else "Salvar")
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

@Composable
fun EstatisticaItem(numero: String, rotulo: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(numero, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(rotulo, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun CreatePlaylistItem(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .border(2.dp, Color.Transparent, shape = RoundedCornerShape(12.dp))
                .background(Color.DarkGray, shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Criar Playlist", tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Criar playlist", color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun PlaylistItemUsuario(
    playlistWithSongs: PlaylistWithSongs,
    onEdit: (PlaylistWithSongs) -> Unit,
    onDelete: (PlaylistWithSongs) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .border(2.dp, Color.Transparent, shape = RoundedCornerShape(12.dp))
                .background(Color(0xFF6C1A9E), shape = RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = Color.Magenta, modifier = Modifier.size(30.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = playlistWithSongs.playlist.name, color = Color.White, fontSize = 16.sp)
            Text(text = "${playlistWithSongs.songs.size} músicas", color = Color.Gray, fontSize = 12.sp)
        }
        IconButton(onClick = { onEdit(playlistWithSongs) }) {
            Icon(Icons.Default.Edit, "Editar", tint = Color.White)
        }
        IconButton(onClick = { onDelete(playlistWithSongs) }) {
            Icon(Icons.Default.Delete, "Apagar", tint = Color.White)
        }
    }
}
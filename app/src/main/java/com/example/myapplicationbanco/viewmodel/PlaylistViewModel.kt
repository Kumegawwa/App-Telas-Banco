package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PlaylistViewModel(private val playlistDao: PlaylistDao, private val songDao: SongDao) : ViewModel() {

    val playlists: Flow<List<PlaylistWithSongs>> = playlistDao.getAllPlaylistsWithSongs()
    val allSongs: Flow<List<Song>> = songDao.getAllSongs()

    fun insertPlaylist(playlistName: String, songs: List<Song>) = viewModelScope.launch {
        val playlistId = playlistDao.insertPlaylist(Playlist(name = playlistName))
        songs.forEach { song ->
            playlistDao.insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlistId, song.songId))
        }
    }

    fun updatePlaylist(playlist: Playlist, songs: List<Song>) = viewModelScope.launch {
        // Agora chama a função transacional que atualiza a playlist e suas músicas
        playlistDao.updatePlaylistWithSongs(playlist, songs)
    }

    fun deletePlaylist(playlist: Playlist) = viewModelScope.launch {
        playlistDao.deletePlaylist(playlist)
    }
}

class PlaylistViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlaylistViewModel::class.java)) {
            val db = AppDatabase.getDatabase(context)
            @Suppress("UNCHECKED_CAST")
            return PlaylistViewModel(db.playlistDao(), db.songDao()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
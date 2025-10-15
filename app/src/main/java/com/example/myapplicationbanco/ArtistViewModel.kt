package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Artist
import com.example.myapplication.data.ArtistDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ArtistViewModel(private val artistDao: ArtistDao) : ViewModel() {

    val allArtists: Flow<List<Artist>> = artistDao.getAllArtists()

    fun insertArtist(artist: Artist) = viewModelScope.launch {
        artistDao.insertArtist(artist)
    }

    fun updateArtist(artist: Artist) = viewModelScope.launch {
        artistDao.updateArtist(artist)
    }

    fun deleteArtist(artist: Artist) = viewModelScope.launch {
        artistDao.deleteArtist(artist)
    }
}

class ArtistViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArtistViewModel::class.java)) {
            val db = AppDatabase.getDatabase(context)
            @Suppress("UNCHECKED_CAST")
            return ArtistViewModel(db.artistDao()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
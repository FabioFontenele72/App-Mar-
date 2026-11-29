package com.mare.musica

import android.app.Application
import com.mare.musica.data.TrackRepository
import com.mare.musica.data.local.AppDatabase
import com.mare.musica.data.remote.ApiClient

class MareApp : Application() {
    val repository by lazy { TrackRepository(AppDatabase.create(this).trackDao(), ApiClient.itunes) }
}

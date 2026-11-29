@file:OptIn(ExperimentalMaterial3Api::class)

package com.mare.musica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mare.musica.ui.*

class MainActivity : ComponentActivity() {
    private val vm: MusicViewModel by viewModels {
        viewModelFactory { initializer { MusicViewModel((application as MareApp).repository) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MareTheme { MainScreen(vm) } }
    }
}

@Composable
fun MainScreen(vm: MusicViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    val library by vm.library.collectAsState()
    val search by vm.search.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); vm.clearMessage() } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = { if (tab == 0) FloatingActionButton(onClick = { showAdd = true }) { Text("+") } },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Text("🎵") }, label = { Text("Biblioteca") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Text("🔍") }, label = { Text("Buscar") })
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            if (tab == 0) LibraryScreen(library, vm::toggleFavorite, vm::delete)
            else SearchScreen(search, library, vm::search, vm::save)
        }
    }

    if (showAdd) AddTrackDialog(
        onDismiss = { showAdd = false },
        onSave = { t, a, d -> vm.addManual(t, a, d).also { if (it.ok) showAdd = false } }
    )
}

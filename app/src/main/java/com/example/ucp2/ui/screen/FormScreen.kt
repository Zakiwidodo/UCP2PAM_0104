package com.example.ucp2.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ucp2.data.model.Katalog
import com.example.ucp2.viewmodel.KatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(vm: KatalogViewModel, nav: NavController, id: Int) {
    val state by vm.state.collectAsState()
    val isEdit = id != -1
    val existing = remember(id) { state.items.find { it.id == id } }

    var nama by remember { mutableStateOf(existing?.nama ?: "") }
    var jenis by remember { mutableStateOf(existing?.jenis ?: "") }
    var harga by remember { mutableStateOf(existing?.harga?.toString() ?: "") }
    var deskripsi by remember { mutableStateOf(existing?.deskripsi ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { vm.clearFormError() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = nama, onValueChange = { nama = it },
                label = { Text("Nama") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = jenis, onValueChange = { jenis = it },
                label = { Text("Jenis") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = harga, onValueChange = { harga = it.filter { c -> c.isDigit() } },
                label = { Text("Harga") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = deskripsi, onValueChange = { deskripsi = it },
                label = { Text("Deskripsi") },
                modifier = Modifier.fillMaxWidth()
            )

            (localError ?: state.formError)?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))
            Button(
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (nama.isBlank() || jenis.isBlank() || harga.isBlank()) {
                        localError = "Nama, jenis, dan harga wajib diisi"
                        return@Button
                    }
                    localError = null
                    vm.save(
                        Katalog(
                            id = if (isEdit) id else null,
                            nama = nama.trim(),
                            jenis = jenis.trim(),
                            harga = harga.toIntOrNull() ?: 0,
                            deskripsi = deskripsi.trim().ifBlank { null }
                        )
                    ) { nav.popBackStack() }
                }
            ) {
                if (state.saving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isEdit) "Simpan Perubahan" else "Tambah")
                }
            }
        }
    }
}
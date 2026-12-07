package com.example.ucp2.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2.data.Hewan
import com.example.ucp2.viewmodel.TernakViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TernakViewModel,
    onLogout: () -> Unit
) {
    var showFormDialog by remember { mutableStateOf(false) }
    var editingHewan by remember { mutableStateOf<Hewan?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchHewan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Ternak", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.fetchHewan() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingHewan = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Hewan")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            viewModel.errorMessage?.let { err ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            viewModel.infoMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (viewModel.isLoading && viewModel.hewanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (viewModel.hewanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Belum ada data hewan. Tekan + untuk menambah.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viewModel.hewanList, key = { it.id ?: it.hashCode() }) { hewan ->
                        HewanCard(
                            hewan = hewan,
                            onEdit = {
                                editingHewan = hewan
                                showFormDialog = true
                            },
                            onDelete = {
                                hewan.id?.let { viewModel.deleteHewan(it) }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        HewanFormDialog(
            initialHewan = editingHewan,
            onDismiss = {
                showFormDialog = false
                editingHewan = null
            },
            onSave = { hewanInput ->
                val targetId = editingHewan?.id
                if (targetId != null) {
                    viewModel.updateHewan(targetId, hewanInput) {
                        showFormDialog = false
                        editingHewan = null
                    }
                } else {
                    viewModel.addHewan(hewanInput) {
                        showFormDialog = false
                        editingHewan = null
                    }
                }
            }
        )
    }
}

@Composable
private fun HewanCard(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Jenis: ${hewan.jenis} • Umur: ${hewan.umur} bln",
                    style = MaterialTheme.typography.bodyMedium
                )
                val detailTambahan = buildList {
                    hewan.berat?.let { add("Berat: $it kg") }
                    hewan.kondisi?.let { add("Kondisi: $it") }
                }.joinToString(" • ")
                if (detailTambahan.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = detailTambahan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun HewanFormDialog(
    initialHewan: Hewan?,
    onDismiss: () -> Unit,
    onSave: (Hewan) -> Unit
) {
    var nama by remember(initialHewan) { mutableStateOf(initialHewan?.nama ?: "") }
    var jenis by remember(initialHewan) { mutableStateOf(initialHewan?.jenis ?: "") }
    var umurText by remember(initialHewan) { mutableStateOf(initialHewan?.umur?.toString() ?: "") }
    var beratText by remember(initialHewan) { mutableStateOf(initialHewan?.berat?.toString() ?: "") }
    var kondisi by remember(initialHewan) { mutableStateOf(initialHewan?.kondisi ?: "Sehat") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialHewan == null) "Tambah Hewan" else "Edit Hewan")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Hewan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis (mis. Sapi, Kambing)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = umurText,
                    onValueChange = { umurText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Umur (bulan)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = beratText,
                    onValueChange = { beratText = it },
                    label = { Text("Berat (kg, opsional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kondisi,
                    onValueChange = { kondisi = it },
                    label = { Text("Kondisi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val umur = umurText.toIntOrNull() ?: 0
                    val berat = beratText.toDoubleOrNull()
                    if (nama.isBlank() || jenis.isBlank()) return@Button
                    onSave(
                        Hewan(
                            id = initialHewan?.id,
                            nama = nama.trim(),
                            jenis = jenis.trim(),
                            umur = umur,
                            berat = berat,
                            kondisi = kondisi.trim().ifBlank { "Sehat" }
                        )
                    )
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
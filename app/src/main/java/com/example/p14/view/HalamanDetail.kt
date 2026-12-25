package com.example.p14.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.p14.modeldata.Siswa
import com.example.p14.view.route.DestinasiDetail
import com.example.p14.viewmodel.DetailViewModel
import com.example.p14.viewmodel.PenyediaViewModel
import com.example.p14.viewmodel.StatusUIDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    navigateToEditItem: (Long) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(
        factory = PenyediaViewModel.Factory
    )
) {
    LaunchedEffect(Unit) {
        viewModel.getSatuSiswa()
    }

    LaunchedEffect(viewModel.selesai) {
        if (viewModel.selesai) navigateBack()
    }

    val status = viewModel.statusUIDetail

    Scaffold(
        modifier = modifier,
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (
                status is StatusUIDetail.Success &&
                !viewModel.sibuk &&
                !viewModel.selesai
            ) {
                FloatingActionButton(
                    onClick = {
                        navigateToEditItem(status.satusiswa.id)
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Siswa"
                    )
                }
            }
        }
    ) { innerPadding ->
        BodyDetailDataSiswa(
            statusUIDetail = status,
            onDelete = viewModel::hapusSatuSiswa,
            onRetry = viewModel::getSatuSiswa,
            sibuk = viewModel.sibuk || viewModel.selesai,
            pesan = viewModel.pesan,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
private fun BodyDetailDataSiswa(
    statusUIDetail: StatusUIDetail,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    sibuk: Boolean,
    pesan: String?,
    modifier: Modifier = Modifier
) {
    var deleteConfirmationRequired by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (statusUIDetail) {
            is StatusUIDetail.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is StatusUIDetail.Error -> {
                Text(
                    text = pesan ?: "Gagal memuat data siswa.",
                    color = MaterialTheme.colorScheme.error
                )

                Button(onClick = onRetry) {
                    Text("Coba Lagi")
                }
            }

            is StatusUIDetail.Success -> {
                DetailDataSiswa(
                    siswa = statusUIDetail.satusiswa,
                    modifier = Modifier.fillMaxWidth()
                )

                if (pesan != null) {
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedButton(
                    onClick = {
                        deleteConfirmationRequired = true
                    },
                    enabled = !sibuk,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (sibuk) "Menghapus..." else "Hapus"
                    )
                }
            }
        }

        if (deleteConfirmationRequired) {
            DeleteConfirmationDialog(
                onDeleteConfirm = {
                    deleteConfirmationRequired = false
                    onDelete()
                },
                onDeleteCancel = {
                    deleteConfirmationRequired = false
                }
            )
        }
    }
}

@Composable
fun DetailDataSiswa(
    siswa: Siswa,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.primaryContainer,
            contentColor =
                MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BarisDetailData(
                label = "Nama Siswa",
                nilai = siswa.nama
            )

            BarisDetailData(
                label = "Alamat Siswa",
                nilai = siswa.alamat
            )

            BarisDetailData(
                label = "No. Telepon",
                nilai = siswa.telpon
            )
        }
    }
}

@Composable
private fun BarisDetailData(
    label: String,
    nilai: String
) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = nilai,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDeleteCancel,
        title = {
            Text("Perhatian")
        },
        text = {
            Text("Apakah Anda yakin ingin menghapus data ini?")
        },
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text("Tidak")
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text("Ya")
            }
        }
    )
}
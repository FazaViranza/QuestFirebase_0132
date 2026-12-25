package com.example.p14.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.p14.view.route.DestinasiEdit
import com.example.p14.viewmodel.EditViewModel
import com.example.p14.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSiswaScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(viewModel.selesai) {
        if (viewModel.selesai) navigateBack()
    }

    Scaffold(
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (viewModel.memuat) {
            CircularProgressIndicator(Modifier.padding(innerPadding))
        } else if (!viewModel.tersedia) {
            Column(Modifier.padding(innerPadding)) {
                Text(viewModel.pesan ?: "Siswa tidak ditemukan.")
                Button(onClick = viewModel::getSatuSiswa) { Text("Coba lagi") }
            }
        } else EntrySiswaBody(
            uiStateSiswa = viewModel.uiStateSiswa,
            onSiswaValueChange = viewModel::updateUiState,
            onSaveClick = viewModel::editSatuSiswa,
            sibuk = viewModel.sibuk || viewModel.selesai,
            pesan = viewModel.pesan,
            modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState())
        )
    }
}
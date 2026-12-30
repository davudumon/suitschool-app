package com.example.suitschoolapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThirdScreen(vm: UsersViewModel = viewModel(), onBack: () -> Unit, onSelect: (User) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(containerColor = Color.White, topBar = { AppTopBar("Third Screen", onBack) }) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = vm::refresh,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            LazyColumn(Modifier.fillMaxSize()) {
                items(state.users, key = { it.id }) { user ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(user) }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(user.avatar, null, Modifier.size(49.dp).clip(CircleShape))
                        Spacer(Modifier.width(20.dp))
                        Column {
                            PText("${user.firstName} ${user.lastName}", 16, FontWeight.Medium)
                            PText(user.email.uppercase(), 10, color = Color(0xFF686777))
                        }
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = Color(0xFFE2E3E4))
                }

                if (state.users.isEmpty() && !state.isLoading) {
                    item {
                        Column(
                            Modifier.fillParentMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(state.error ?: "Data kosong")
                            TextButton(onClick = vm::refresh) { Text("Coba lagi") }
                        }
                    }
                } else if (state.error != null) {
                    item { TextButton(onClick = vm::loadNext) { Text("Gagal memuat. Coba lagi") } }
                } else if (state.hasMore) {
                    item {
                        LaunchedEffect(state.users.size, state.isLoading) { vm.loadNext() }
                        Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
package com.heider.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class AccountHubTab(val label: String) {
    MI_CUENTA("Mi Cuenta"),
    MI_LISTA("Mi lista"),
    BLOQUEO("Bloqueo"),
    COMPARTIR("Compartir APP"),
    SOBRE("Sobre nosotros"),
    CONFIG("Configuración")
}

@Composable
internal fun AccountHubScreen(
    initialTab: AccountHubTab = AccountHubTab.MI_CUENTA,
    userName: String,
    userEmail: String,
    activeListsCount: Int,
    totalChannelsCount: Int,
    historyItems: List<XuperPosterData>,
    favoriteItems: List<XuperPosterData>,
    onBack: () -> Unit,
    onSelectPoster: (XuperPosterData) -> Unit,
    onClearHistory: () -> Unit,
    onRefreshLists: () -> Unit,
    onOpenUrlLock: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(XuperBg)
    ) {
        Column(
            modifier = Modifier
                .width(196.dp)
                .fillMaxHeight()
                .background(XuperSurface)
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            AccountMenuButton(
                label = "← Volver a HEIDER TV",
                isSelected = false,
                accentColor = XuperCyan,
                onClick = onBack
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(AccountHubTab.values().toList()) { tab ->
                    AccountMenuButton(
                        label = tab.label,
                        isSelected = tab == selectedTab,
                        onClick = { selectedTab = tab }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            when (selectedTab) {
                AccountHubTab.MI_CUENTA -> AccountProfilePane(
                    userName = userName,
                    userEmail = userEmail,
                    activeListsCount = activeListsCount,
                    totalChannelsCount = totalChannelsCount,
                    onRefreshLists = onRefreshLists,
                    onOpenUrlLock = onOpenUrlLock,
                    onLogout = onLogout
                )
                AccountHubTab.MI_LISTA -> AccountMyListPane(
                    historyItems = historyItems,
                    favoriteItems = favoriteItems,
                    onSelectPoster = onSelectPoster,
                    onClearHistory = onClearHistory
                )
                AccountHubTab.BLOQUEO -> AccountInfoCard(
                    title = "Bloqueo de URLs y Listas",
                    subtitle = "El acceso para agregar listas M3U, códigos numéricos o películas VOD está protegido con contraseña de administrador.",
                    actionLabel = "Desbloquear con clave",
                    onAction = onOpenUrlLock
                )
                AccountHubTab.COMPARTIR -> AccountInfoCard(
                    title = "Compartir HEIDER TV",
                    subtitle = "Instala HEIDER TV en celulares Android, Android TV, TV Box o Fire TV Stick usando tu archivo APK o el código de Downloader.",
                    actionLabel = "Abrir gestor de listas",
                    onAction = onOpenUrlLock
                )
                AccountHubTab.SOBRE -> AccountInfoCard(
                    title = "Sobre HEIDER TV",
                    subtitle = "Reproductor privado de TV en vivo, películas, series y contenido cristiano. $totalChannelsCount canales cargados en $activeListsCount listas activas.",
                    actionLabel = "Actualizar listas",
                    onAction = onRefreshLists
                )
                AccountHubTab.CONFIG -> AccountInfoCard(
                    title = "Configuración general",
                    subtitle = "Puedes recargar las listas M3U activas o entrar al panel protegido con clave para administrar códigos numéricos y URLs.",
                    actionLabel = "Recargar canales ahora",
                    onAction = onRefreshLists
                )
            }
        }
    }
}

@Composable
private fun AccountMenuButton(
    label: String,
    isSelected: Boolean,
    accentColor: Color = XuperTextPrimary,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bg = when {
        isSelected -> XuperBlue
        isFocused -> XuperCard
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(
                width = if (isFocused && !isSelected) 1.dp else 0.dp,
                color = if (isFocused && !isSelected) XuperCyan else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else accentColor,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AccountProfilePane(
    userName: String,
    userEmail: String,
    activeListsCount: Int,
    totalChannelsCount: Int,
    onRefreshLists: () -> Unit,
    onOpenUrlLock: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(XuperCard)
                        .border(2.dp, XuperBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1).uppercase().ifBlank { "H" },
                        color = XuperCyan,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column {
                    Text(
                        text = userName.ifBlank { "Usuario HEIDER TV" },
                        color = XuperTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Acceso gratuito activo • $totalChannelsCount canales",
                        color = XuperGreen,
                        fontSize = 11.sp
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRefreshLists) {
                    Text("Actualizar", color = XuperTextPrimary, fontSize = 12.sp)
                }
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = XuperCard,
                        contentColor = XuperRed
                    )
                ) {
                    Text("Salir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        AccountDetailRow(
            label = "Listas M3U y códigos numéricos",
            value = "$activeListsCount listas activas (protegido con clave)",
            actionLabel = "Gestionar URLs",
            onAction = onOpenUrlLock
        )
        AccountDetailRow(
            label = "Correo registrado",
            value = userEmail.ifBlank { "No configurado" },
            actionLabel = "Cambiar cuenta",
            onAction = onLogout
        )
    }
}

@Composable
private fun AccountMyListPane(
    historyItems: List<XuperPosterData>,
    favoriteItems: List<XuperPosterData>,
    onSelectPoster: (XuperPosterData) -> Unit,
    onClearHistory: () -> Unit
) {
    var listTab by remember { mutableStateOf(0) } // 0 = Historia, 1 = Mi favoritos
    val currentItems = if (listTab == 0) historyItems else favoriteItems

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                AccountTopSubTab("Historia", selected = listTab == 0) { listTab = 0 }
                AccountTopSubTab("Mi favoritos", selected = listTab == 1) { listTab = 1 }
            }
            if (listTab == 0 && historyItems.isNotEmpty()) {
                OutlinedButton(onClick = onClearHistory) {
                    Text("Borrar historial", color = XuperRed, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Total ${currentItems.size}",
            color = XuperGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (currentItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(XuperCard),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (listTab == 0) {
                        "Aún no tienes reproducciones en tu historial."
                    } else {
                        "Todavía no has marcado favoritos."
                    },
                    color = XuperTextMuted,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 118.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(currentItems, key = { it.id }) { poster ->
                    XuperPosterCard(
                        item = poster,
                        onClick = { onSelectPoster(poster) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountTopSubTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .focusable()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = if (selected) XuperCyan else XuperTextMuted,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(2.dp)
                .background(if (selected) XuperBlue else Color.Transparent)
        )
    }
}

@Composable
private fun AccountDetailRow(
    label: String,
    value: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(XuperCard)
            .border(1.dp, XuperBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = XuperTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(3.dp))
            Text(value, color = XuperTextMuted, fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(
                containerColor = XuperBlue,
                contentColor = Color.White
            )
        ) {
            Text(actionLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AccountInfoCard(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(XuperCard)
            .border(1.dp, XuperBorder, RoundedCornerShape(12.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = XuperTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = XuperTextMuted, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(
                containerColor = XuperBlue,
                contentColor = Color.White
            )
        ) {
            Text(actionLabel, fontWeight = FontWeight.Bold)
        }
    }
}

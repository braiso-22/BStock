package com.braiso22.bstock.ui.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import bstock.shared.generated.resources.Res
import bstock.shared.generated.resources.ic_add
import bstock.shared.generated.resources.ic_back
import bstock.shared.generated.resources.ic_remove
import com.braiso22.bstock.data.Item
import com.braiso22.bstock.ui.components.ItemImage
import com.braiso22.bstock.ui.components.LoadingContent
import com.braiso22.bstock.ui.components.MessageContent
import org.jetbrains.compose.resources.painterResource

/**
 * Al terminar la compra: lo que había en el carro ([ids]) con el stock que tendrá cada item al sumarle
 * lo comprado. Lo comprado se ajusta con +/- (en packs si el item va por packs); a 0 ese item no se toca.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockUpdateScreen(
    state: ItemsUiState,
    shopping: ShoppingUiState,
    ids: List<String>,
    update: StockUpdateUiState,
    onPacksChange: (Item, Int) -> Unit,
    onConfirm: () -> Unit,
    onFinishWithoutUpdate: () -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    LaunchedEffect(update.isDone) {
        if (update.isDone) onDone()
    }
    val items = (state as? ItemsUiState.Success)?.items.orEmpty().associateBy { it.id }.let { byId -> ids.mapNotNull { byId[it] } }
    val toUpdate = items.count { shopping.packsToBuy(it) > 0 }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Actualizar stock") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !update.isSaving) {
                        Icon(painterResource(Res.drawable.ic_back), contentDescription = "Volver a la compra")
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(
                    modifier = Modifier.navigationBarsPadding().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    update.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = toUpdate > 0 && !update.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (update.isSaving) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(if (toUpdate > 0) "Actualizar stock (${productsCount(toUpdate)})" else "Nada que actualizar")
                        }
                    }
                    TextButton(
                        onClick = onFinishWithoutUpdate,
                        enabled = !update.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Terminar sin actualizar")
                    }
                }
            }
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (state) {
            ItemsUiState.Loading -> LoadingContent(modifier)
            is ItemsUiState.Error -> MessageContent(state.message, modifier)
            is ItemsUiState.Success -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Text(
                        text = "Se sumará lo comprado al stock. Ajusta lo que no cuadre antes de confirmar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(items, key = { it.id }) { item ->
                    StockUpdateRow(
                        item = item,
                        packs = shopping.packsToBuy(item),
                        enabled = !update.isSaving,
                        onPacksChange = { onPacksChange(item, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StockUpdateRow(item: Item, packs: Int, enabled: Boolean, onPacksChange: (Int) -> Unit) {
    val units = packs * item.packSize
    Card(modifier = Modifier.fillMaxWidth().alpha(if (packs > 0) 1f else 0.6f)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ItemImage(item.imageUrl, Modifier.size(64.dp), grayscale = packs == 0)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (packs == 0) {
                        buildAnnotatedString { append("Tienes ${item.quantity} · No se actualiza") }
                    } else {
                        buildAnnotatedString {
                            append("Tienes ${item.quantity} → ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)) {
                                append("${item.quantity + units}")
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = { onPacksChange(packs - 1) }, enabled = enabled && packs > 0) {
                        Icon(painterResource(Res.drawable.ic_remove), contentDescription = "Uno menos")
                    }
                    Text(
                        text = boughtLabel(item, packs),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    FilledTonalIconButton(onClick = { onPacksChange(packs + 1) }, enabled = enabled) {
                        Icon(painterResource(Res.drawable.ic_add), contentDescription = "Uno más")
                    }
                }
            }
        }
    }
}

/** Lo comprado: "+3" en unidades sueltas o "+2 packs (12)" con las unidades entre paréntesis. */
private fun boughtLabel(item: Item, packs: Int): String = when {
    item.packSize == 1 -> "+$packs"
    packs == 1 -> "+1 pack (${item.packSize})"
    else -> "+$packs packs (${packs * item.packSize})"
}

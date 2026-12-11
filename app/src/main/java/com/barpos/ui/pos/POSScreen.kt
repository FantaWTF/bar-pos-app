package com.barpos.ui.pos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barpos.BarApplication
import com.barpos.data.database.entity.Category
import com.barpos.data.database.entity.Member
import com.barpos.data.database.entity.Product
import com.barpos.ui.common.*
import com.barpos.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PanelShape = RoundedCornerShape(26.dp)

/** How long the "Skrevet på" card stays before the till is ready for the next person. */
object PosTiming {
    /** 0 turns the automatic close off (used by the screenshot tests). */
    var receiptAutoCloseSeconds = 6
}

@Composable
fun POSScreen(
    application: BarApplication,
    onNavigateToHistory: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToPayment: (Long) -> Unit,
    viewModel: POSViewModel = viewModel(factory = POSViewModel.Factory(application))
) {
    val members by viewModel.members.collectAsStateWithLifecycle()
    val filteredMembers by viewModel.filteredMembers.collectAsStateWithLifecycle()
    val memberQuery by viewModel.memberQuery.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val selectedMember by viewModel.selectedMember.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartQuantities by viewModel.cartQuantities.collectAsStateWithLifecycle()
    val cartTotal by viewModel.cartTotal.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val receipt by viewModel.receipt.collectAsStateWithLifecycle()
    val productLayout by application.uiPrefs.productLayout.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    val categoryNames = remember(categories) { categories.associate { it.id to it.name } }

    Box(
        Modifier
            .fillMaxSize()
            .background(SkyGlow)
    ) {
        Column(Modifier.fillMaxSize()) {
            PosTopBar(
                barName = settings?.barName?.takeIf { it.isNotBlank() } ?: "Bar",
                onHistory = onNavigateToHistory,
                onAdmin = onNavigateToAdmin
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MemberPanel(
                    totalCount = members.size,
                    members = filteredMembers,
                    query = memberQuery,
                    selectedId = selectedMember?.id,
                    onQueryChange = viewModel::setMemberQuery,
                    onSelect = {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        viewModel.selectMember(if (it.id == selectedMember?.id) null else it)
                    },
                    modifier = Modifier
                        .width(272.dp)
                        .fillMaxHeight()
                )
                ProductArea(
                    categories = categories,
                    selectedCategoryId = selectedCategoryId,
                    products = filteredProducts,
                    categoryNames = categoryNames,
                    quantities = cartQuantities,
                    layout = productLayout,
                    onCategory = viewModel::selectCategory,
                    onProduct = {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        viewModel.addToCart(it)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                CartPanel(
                    member = selectedMember,
                    items = cartItems,
                    total = cartTotal,
                    onIncrement = viewModel::incrementQuantity,
                    onDecrement = viewModel::decrementQuantity,
                    onClear = viewModel::clearCart,
                    onDeselect = { viewModel.selectMember(null) },
                    onCharge = {
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        viewModel.addToAccount()
                    },
                    onPay = { selectedMember?.let { onNavigateToPayment(it.id) } },
                    modifier = Modifier
                        .width(352.dp)
                        .fillMaxHeight()
                )
            }
        }

        // Keep the last receipt while the card fades out.
        var shownReceipt by remember { mutableStateOf<SaleReceipt?>(null) }
        if (receipt != null) shownReceipt = receipt
        AnimatedVisibility(
            visible = receipt != null,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(200))
        ) {
            shownReceipt?.let { r ->
                ReceiptOverlay(
                    receipt = r,
                    onUndo = viewModel::undoLastSale,
                    onDone = viewModel::dismissReceipt
                )
            }
        }
    }
}

// ---------------------------------------------------------------- top bar

@Composable
private fun PosTopBar(barName: String, onHistory: () -> Unit, onAdmin: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandMark(size = 46.dp)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(barName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            LocalClubName.current.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
        Spacer(Modifier.weight(1f))
        LiveClock()
        Spacer(Modifier.width(20.dp))
        TopPillButton(icon = Icons.Default.History, label = "Historik", onClick = onHistory)
        Spacer(Modifier.width(10.dp))
        TopPillButton(icon = Icons.Default.Lock, label = "Admin", onClick = onAdmin)
    }
}

@Composable
private fun LiveClock() {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000L - now % 1_000L)
        }
    }
    val locale = remember { Locale.forLanguageTag("da-DK") }
    val time = remember(now / 60_000) { SimpleDateFormat("HH:mm", locale).format(Date(now)) }
    val date = remember(now / 3_600_000) {
        SimpleDateFormat("EEEE d. MMMM", locale).format(Date(now)).replaceFirstChar { it.uppercase() }
    }
    Column(horizontalAlignment = Alignment.End) {
        Text(time, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(date, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun TopPillButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = TextMuted)
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ---------------------------------------------------------------- members

@Composable
private fun MemberPanel(
    totalCount: Int,
    members: List<Member>,
    query: String,
    selectedId: Long?,
    onQueryChange: (String) -> Unit,
    onSelect: (Member) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = PanelShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Medlemmer", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                CountPill(totalCount)
            }
            Spacer(Modifier.height(12.dp))
            SearchField(query = query, onChange = onQueryChange)
            Spacer(Modifier.height(10.dp))
            when {
                totalCount == 0 -> EmptyState(
                    icon = Icons.Default.Groups,
                    title = "Ingen medlemmer",
                    hint = "Opret dem under Admin"
                )
                members.isEmpty() -> EmptyState(
                    icon = Icons.Default.PersonSearch,
                    title = "Ingen fundet",
                    hint = "Prøv et andet navn"
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(members, key = { it.id }) { member ->
                        MemberRow(member, selected = member.id == selectedId, onClick = { onSelect(member) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Søg navn …", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
            }
            BasicTextField(
                value = query,
                onValueChange = onChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextHigh),
                cursorBrush = SolidColor(FknfCrimsonBright),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onChange(""); focus.clearFocus() }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Ryd søgning", tint = TextMuted)
            }
        }
    }
}

@Composable
private fun MemberRow(member: Member, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .then(if (selected) Modifier.border(1.5.dp, FknfCrimsonBright, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(member.name, size = 42.dp, highlighted = selected)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                member.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                balanceLabel(member.balance),
                style = MaterialTheme.typography.bodySmall,
                color = balanceColor(member.balance)
            )
        }
        if (selected) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Valgt", tint = FknfCrimsonBright, modifier = Modifier.size(22.dp))
        }
    }
}

// ---------------------------------------------------------------- products

@Composable
private fun ProductArea(
    categories: List<Category>,
    selectedCategoryId: Long?,
    products: List<Product>,
    categoryNames: Map<Long, String>,
    quantities: Map<Long, Int>,
    layout: ProductLayout,
    onCategory: (Long?) -> Unit,
    onProduct: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            item {
                CategoryChip(
                    label = "Alle",
                    icon = Icons.Default.Apps,
                    accent = TextHigh,
                    selected = selectedCategoryId == null,
                    onClick = { onCategory(null) }
                )
            }
            items(categories, key = { it.id }) { category ->
                val kind = productKind(category.name, null)
                CategoryChip(
                    label = category.name,
                    icon = kind.icon,
                    accent = kind.color,
                    selected = selectedCategoryId == category.id,
                    onClick = { onCategory(category.id) }
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        if (products.isEmpty()) {
            EmptyState(
                icon = Icons.Default.LocalBar,
                title = "Ingen produkter her",
                hint = "Tilføj produkter under Admin › Produkter"
            )
        } else {
            val gap = if (layout == ProductLayout.COMPACT || layout == ProductLayout.LIST) 10.dp else 12.dp
            val columns = when (layout) {
                ProductLayout.TILES, ProductLayout.GROUPED -> GridCells.Adaptive(minSize = 134.dp)
                ProductLayout.LARGE -> GridCells.Fixed(3)
                ProductLayout.COMPACT -> GridCells.Fixed(5)
                ProductLayout.LIST -> GridCells.Fixed(2)
            }
            @Composable
            fun Item(product: Product) {
                val kind = productKind(product.name, product.categoryId?.let { categoryNames[it] })
                val qty = quantities[product.id] ?: 0
                val click = { onProduct(product) }
                when (layout) {
                    ProductLayout.LARGE -> ProductTile(product, kind, qty, click, large = true)
                    ProductLayout.COMPACT -> CompactTile(product, kind, qty, click)
                    ProductLayout.LIST -> ProductRow(product, kind, qty, click)
                    else -> ProductTile(product, kind, qty, click)
                }
            }
            key(layout) { LazyVerticalGrid(
                columns = columns,
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalArrangement = Arrangement.spacedBy(gap),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (layout == ProductLayout.GROUPED) {
                    // groupBy keeps the order the products already have (category order, then name).
                    products.groupBy { it.categoryId }.forEach { (categoryId, group) ->
                        item(key = "header-$categoryId", span = { GridItemSpan(maxLineSpan) }) {
                            GroupHeader(categoryId?.let { categoryNames[it] } ?: "Uden kategori", group.size)
                        }
                        items(group, key = { it.id }) { Item(it) }
                    }
                } else {
                    items(products, key = { it.id }) { Item(it) }
                }
            } }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = CircleShape
    Row(
        modifier = Modifier
            .height(50.dp)
            .clip(shape)
            .then(
                if (selected) Modifier.background(CrimsonGradient)
                else Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Color.White else accent, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else TextHigh
        )
    }
}

@Composable
private fun ProductTile(product: Product, kind: ProductKind, quantity: Int, onClick: () -> Unit, large: Boolean = false) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tileScale"
    )
    val shape = RoundedCornerShape(22.dp)
    val inCart = quantity > 0
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (large) 168.dp else 128.dp)
            .scale(scale)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .background(Brush.verticalGradient(listOf(kind.color.copy(alpha = 0.16f), Color.Transparent)))
            .border(if (inCart) 2.dp else 1.dp, if (inCart) kind.color else MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .padding(if (large) 18.dp else 14.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .size(if (large) 52.dp else 40.dp)
                    .clip(CircleShape)
                    .background(kind.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(kind.icon, contentDescription = null, tint = kind.color, modifier = Modifier.size(if (large) 30.dp else 23.dp))
            }
            Spacer(Modifier.weight(1f))
            val nameStyle = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall
            Text(
                product.name,
                style = nameStyle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = nameStyle.fontSize * 1.25f
            )
            Text(
                formatKr(product.price),
                style = if (large) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = kind.color
            )
        }
        if (inCart) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CrimsonGradient),
                contentAlignment = Alignment.Center
            ) {
                Text("$quantity", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun pressScale(interaction: MutableInteractionSource): Float {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale"
    )
    return scale
}

@Composable
private fun QuantityBadge(quantity: Int, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(CrimsonGradient),
        contentAlignment = Alignment.Center
    ) {
        Text("$quantity", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

/** Five across, no icon: for a bar with many products. */
@Composable
private fun CompactTile(product: Product, kind: ProductKind, quantity: Int, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction)
    val shape = RoundedCornerShape(18.dp)
    val inCart = quantity > 0
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .scale(scale)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(if (inCart) 2.dp else 1.dp, if (inCart) kind.color else MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(5.dp)
                .background(kind.color)
        )
        Column(Modifier.fillMaxSize().padding(start = 13.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)) {
            Text(
                product.name,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, lineHeight = 16.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = if (inCart) 22.dp else 0.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                formatKr(product.price),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = kind.color
            )
        }
        if (inCart) QuantityBadge(quantity, 26.dp, Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp))
    }
}

/** A row with name and price; two columns of them. */
@Composable
private fun ProductRow(product: Product, kind: ProductKind, quantity: Int, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction)
    val shape = RoundedCornerShape(18.dp)
    val inCart = quantity > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .scale(scale)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(if (inCart) 2.dp else 1.dp, if (inCart) kind.color else MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(kind.color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(kind.icon, contentDescription = null, tint = kind.color, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            product.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (inCart) {
            QuantityBadge(quantity, 28.dp)
            Spacer(Modifier.width(10.dp))
        }
        Text(
            formatKr(product.price),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = kind.color
        )
    }
}

@Composable
private fun GroupHeader(name: String, count: Int) {
    Row(
        Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(10.dp))
        CountPill(count)
    }
}

// ---------------------------------------------------------------- cart

@Composable
private fun CartPanel(
    member: Member?,
    items: List<CartItem>,
    total: Double,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    onClear: () -> Unit,
    onDeselect: () -> Unit,
    onCharge: () -> Unit,
    onPay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = PanelShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(18.dp)) {
            SelectedMemberCard(member = member, onDeselect = onDeselect)
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Kurv", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                CountPill(items.sumOf { it.quantity })
                Spacer(Modifier.weight(1f))
                if (items.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp), tint = TextMuted)
                        Spacer(Modifier.width(6.dp))
                        Text("Ryd", color = TextMuted)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.weight(1f)) {
                if (items.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.ShoppingBasket,
                        title = "Kurven er tom",
                        hint = "Tryk på et produkt"
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(items, key = { it.product.id }) { item ->
                            CartLine(
                                item = item,
                                onIncrement = { onIncrement(item.product.id) },
                                onDecrement = { onDecrement(item.product.id) }
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("I alt", style = MaterialTheme.typography.titleMedium, color = TextMuted)
                Spacer(Modifier.weight(1f))
                Text(formatKr(total), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(14.dp))
            val canCharge = member != null && items.isNotEmpty()
            BigButton(
                text = when {
                    items.isEmpty() -> "Vælg produkter"
                    member == null -> "Vælg et medlem"
                    else -> "Skriv på ${firstNameOf(member.name)}"
                },
                icon = if (canCharge) Icons.Default.Edit else null,
                enabled = canCharge,
                onClick = onCharge
            )
            if (member != null && member.balance < -0.004) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onPay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Sky.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Sky)
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("Betal saldo · ${formatKr(-member.balance)}", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SelectedMemberCard(member: Member?, onDeselect: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    if (member == null) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = TextMuted)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Hvem skal have?", style = MaterialTheme.typography.titleSmall)
                Text("Vælg et navn i listen til venstre", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    } else {
        Row(
            Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(FknfCrimson.copy(alpha = 0.35f), MaterialTheme.colorScheme.surfaceContainer)))
                .border(1.dp, FknfCrimsonBright.copy(alpha = 0.5f), shape)
                .padding(start = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(member.name, size = 50.dp, highlighted = true)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(member.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(balanceLabel(member.balance), style = MaterialTheme.typography.bodyMedium, color = balanceColor(member.balance), fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = onDeselect) {
                Icon(Icons.Default.Close, contentDescription = "Fjern medlem", tint = TextMuted)
            }
        }
    }
}

@Composable
private fun CartLine(item: CartItem, onIncrement: () -> Unit, onDecrement: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.product.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(formatKr(item.totalPrice), style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        StepButton(Icons.Default.Remove, "Fjern én", onDecrement)
        Text(
            "${item.quantity}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(34.dp)
        )
        StepButton(Icons.Default.Add, "Tilføj én", onIncrement)
    }
}

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(shape)
            .then(
                if (enabled) Modifier.background(CrimsonGradient)
                else Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (enabled) Color.White else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ---------------------------------------------------------------- confirmation

@Composable
private fun ReceiptOverlay(receipt: SaleReceipt, onUndo: () -> Unit, onDone: () -> Unit) {
    val progress = remember(receipt.transactionId) { Animatable(1f) }
    val checkScale = remember(receipt.transactionId) { Animatable(0.4f) }
    LaunchedEffect(receipt.transactionId) {
        checkScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
    }
    LaunchedEffect(receipt.transactionId) {
        val seconds = PosTiming.receiptAutoCloseSeconds
        if (seconds > 0) {
            progress.animateTo(0f, tween(seconds * 1000, easing = androidx.compose.animation.core.LinearEasing))
            onDone()
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDone),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .width(480.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
        ) {
          Box {
            Column(
                Modifier.padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(92.dp)
                        .scale(checkScale.value)
                        .clip(CircleShape)
                        .background(Mint.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(Mint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Night0, modifier = Modifier.size(40.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Skrevet på ${receipt.memberName}", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Text(formatKr(receipt.total), style = MaterialTheme.typography.displayMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    receipt.items.joinToString("  ·  ") { "${it.quantity} × ${it.product.name}" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Ny saldo: ${formatKr(receipt.newBalance)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = balanceColor(receipt.newBalance)
                )
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onUndo,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = TextHigh)
                        Spacer(Modifier.width(8.dp))
                        Text("Fortryd", color = TextHigh, style = MaterialTheme.typography.labelLarge)
                    }
                    BigButton(
                        text = "Næste",
                        onClick = onDone,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                    )
                }
                Spacer(Modifier.height(22.dp))
            }
            Box(Modifier.align(Alignment.BottomStart)) {
                LinearProgressIndicator(
                    progress = { progress.value },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = Mint,
                    trackColor = Color.Transparent,
                    drawStopIndicator = {}
                )
            }
          }
        }
    }
}

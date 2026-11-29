package com.ia.tawsilfood.ui.restaurant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.ia.tawsilfood.auth.EyebrowLabel
import com.ia.tawsilfood.auth.MenuItem
import com.ia.tawsilfood.auth.MenuSection
import com.ia.tawsilfood.auth.Restaurant
import com.ia.tawsilfood.auth.brandHeroBrush
import java.util.Locale

@Composable
fun RestaurantDetailScreen(
    restaurantId: String,
    onBack: () -> Unit,
    onAddToCart: (Restaurant, MenuItem, Int) -> Unit,
    detailViewModel: RestaurantDetailViewModel = viewModel(key = "restaurant-$restaurantId"),
) {
    val state by detailViewModel.uiState.collectAsState()

    LaunchedEffect(restaurantId) {
        detailViewModel.load(restaurantId)
    }

    RestaurantDetailContent(
        state = state,
        onBack = onBack,
        onRetry = detailViewModel::retry,
        onAddToCart = onAddToCart,
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun RestaurantDetailContent(
    state: RestaurantDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAddToCart: (Restaurant, MenuItem, Int) -> Unit,
) {
    val restaurant = when (state) {
        RestaurantDetailUiState.Loading -> null
        is RestaurantDetailUiState.Content -> state.restaurant
        is RestaurantDetailUiState.Failure -> state.restaurant
    }
    var selectedDish by remember { mutableStateOf<MenuItem?>(null) }
    val sheetState = rememberModalBottomSheetState()
    val listState = rememberLazyListState()

    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val collapseDistancePx = with(LocalDensity.current) { CollapseDistance.toPx() }
    val collapseFraction by remember(collapseDistancePx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / collapseDistancePx).coerceIn(0f, 1f)
            }
        }
    }
    val collapsedHeight = CollapsedBarHeight + statusBarTop
    val headerHeight = ExpandedHeaderHeight + (collapsedHeight - ExpandedHeaderHeight) * collapseFraction

    val sections = (state as? RestaurantDetailUiState.Content)?.sections.orEmpty()
    val visibleSections = remember(sections, selectedCategoryId, query) {
        filterSections(sections, selectedCategoryId, query)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CollapsingHeader(
            restaurant = restaurant,
            height = headerHeight,
            collapseFraction = collapseFraction,
            onBack = onBack,
        )

        if (state is RestaurantDetailUiState.Content && sections.isNotEmpty()) {
            MenuControls(
                query = query,
                onQueryChange = { query = it },
                sections = sections,
                selectedCategoryId = selectedCategoryId,
                onSelectCategory = { selectedCategoryId = it },
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state) {
                RestaurantDetailUiState.Loading -> item(key = "loading") {
                    LoadingSkeleton()
                }

                is RestaurantDetailUiState.Failure -> {
                    state.restaurant?.let { loadedRestaurant ->
                        item(key = "summary") { RestaurantSummary(loadedRestaurant) }
                    }
                    item(key = "failure") {
                        MenuError(
                            title = if (state.restaurant == null) {
                                "Restaurant indisponible"
                            } else {
                                "Menu indisponible"
                            },
                            message = state.message,
                            onRetry = onRetry,
                        )
                    }
                }

                is RestaurantDetailUiState.Content -> {
                    item(key = "summary") { RestaurantSummary(state.restaurant) }

                    if (state.sections.isEmpty()) {
                        item(key = "empty") { EmptyMenu() }
                    } else if (visibleSections.isEmpty()) {
                        item(key = "no-results") { NoResults(query) }
                    } else {
                        visibleSections.forEach { section ->
                            item(key = "category-${section.category.id}") { SectionHeader(section) }
                            items(section.items, key = { "dish-${it.id}" }) { dish ->
                                DishCard(dish = dish, onClick = { selectedDish = dish })
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDish?.let { dish ->
        DishSheet(
            dish = dish,
            sheetState = sheetState,
            onDismiss = { selectedDish = null },
            onAddToCart = { quantity ->
                restaurant?.let { loadedRestaurant -> onAddToCart(loadedRestaurant, dish, quantity) }
                selectedDish = null
            },
        )
    }
}

// ============================================================================
// COLLAPSING HEADER
// ============================================================================
@Composable
private fun CollapsingHeader(
    restaurant: Restaurant?,
    height: Dp,
    collapseFraction: Float,
    onBack: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val coverAlpha = (1f - collapseFraction * 1.5f).coerceIn(0f, 1f)
    val titleAlpha = ((collapseFraction - 0.4f) / 0.6f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(scheme.surface),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = coverAlpha },
        ) {
            Box(modifier = Modifier.matchParentSize().background(brandHeroBrush()))
            restaurant?.coverUrl?.takeIf(String::isNotBlank)?.let { coverUrl ->
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.35f),
                            ),
                        ),
                    ),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(CollapsedBarHeight)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderBackButton(collapseFraction = collapseFraction, onBack = onBack)
            if (titleAlpha > 0f && restaurant != null) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .graphicsLayer { alpha = titleAlpha },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ImageOrInitial(
                        url = restaurant.logoUrl,
                        label = restaurant.nom,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp).clip(CircleShape),
                        textStyle = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        restaurant.nom,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(scheme.outlineVariant.copy(alpha = collapseFraction)),
        )
    }
}

@Composable
private fun HeaderBackButton(collapseFraction: Float, onBack: () -> Unit) {
    val containerColor = Color.Black.copy(alpha = 0.35f * (1f - collapseFraction))
    val contentColor = lerp(Color.White, MaterialTheme.colorScheme.onSurface, collapseFraction)
    IconButton(
        onClick = onBack,
        modifier = Modifier
            .background(containerColor, CircleShape)
            .semantics { contentDescription = "Retour" },
    ) {
        Text("←", style = MaterialTheme.typography.titleLarge, color = contentColor)
    }
}

// ============================================================================
// MENU CONTROLS (search + sticky category filter)
// ============================================================================
@Composable
private fun MenuControls(
    query: String,
    onQueryChange: (String) -> Unit,
    sections: List<MenuSection>,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Rechercher un plat") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Effacer")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 0.dp),
            ) {
                item(key = "all") {
                    CategoryChip(
                        label = "Tout",
                        selected = selectedCategoryId == null,
                        onClick = { onSelectCategory(null) },
                    )
                }
                items(sections, key = { it.category.id }) { section ->
                    CategoryChip(
                        label = section.category.nom,
                        selected = selectedCategoryId == section.category.id,
                        onClick = { onSelectCategory(section.category.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        shape = MaterialTheme.shapes.small,
    )
}

// ============================================================================
// SUMMARY
// ============================================================================
@Composable
private fun RestaurantSummary(restaurant: Restaurant) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ImageOrInitial(
                url = restaurant.logoUrl,
                label = restaurant.nom,
                contentDescription = "Logo de ${restaurant.nom}",
                modifier = Modifier.size(58.dp).clip(CircleShape),
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    restaurant.nom,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    restaurant.adresse,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        restaurant.deliveryFee?.let { fee ->
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Text(
                    if (fee <= 0.0) "Livraison gratuite" else "Livraison ${formatPrice(fee)}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        restaurant.description?.takeIf(String::isNotBlank)?.let { description ->
            Spacer(Modifier.height(12.dp))
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(16.dp))
        EyebrowLabel("Menu")
    }
}

@Composable
private fun SectionHeader(section: MenuSection) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            section.category.nom,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Text(
            if (section.items.size == 1) "1 plat" else "${section.items.size} plats",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ============================================================================
// DISH CARD + SHEET
// ============================================================================
@Composable
private fun DishCard(dish: MenuItem, onClick: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            ImageOrInitial(
                url = dish.imageUrl,
                label = dish.nom,
                contentDescription = null,
                modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.medium),
                textStyle = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    dish.nom,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                dish.description?.takeIf(String::isNotBlank)?.let { description ->
                    Spacer(Modifier.height(3.dp))
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!dish.isAvailable) {
                    Spacer(Modifier.height(6.dp))
                    AvailabilityBadge()
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        dish.prix?.let(::formatPrice) ?: "—",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = onClick,
                        enabled = dish.isAvailable && dish.prix != null,
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                    ) {
                        Text("Ajouter", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun DishSheet(
    dish: MenuItem,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onAddToCart: (Int) -> Unit,
) {
    var quantity by remember { mutableIntStateOf(1) }
    val price = dish.prix
    val canAdd = dish.isAvailable && price != null

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 28.dp),
        ) {
            ImageOrInitial(
                url = dish.imageUrl,
                label = dish.nom,
                contentDescription = "Image de ${dish.nom}",
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(MaterialTheme.shapes.large),
                textStyle = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                dish.nom,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            dish.description?.takeIf(String::isNotBlank)?.let { description ->
                Spacer(Modifier.height(8.dp))
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                price?.let(::formatPrice) ?: "Prix indisponible",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            if (!dish.isAvailable) {
                Spacer(Modifier.height(8.dp))
                AvailabilityBadge()
            }
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Quantité",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { quantity = (quantity - 1).coerceAtLeast(1) },
                    enabled = quantity > 1,
                ) { Text("−", style = MaterialTheme.typography.titleLarge) }
                Text(
                    quantity.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { contentDescription = "Quantité $quantity" },
                )
                IconButton(onClick = { quantity += 1 }) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Total",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    price?.let { formatPrice(it * quantity) } ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { onAddToCart(quantity) },
                enabled = canAdd,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("Ajouter") }
        }
    }
}

@Composable
private fun AvailabilityBadge() {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Text(
            "Indisponible",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

// ============================================================================
// STATES
// ============================================================================
@Composable
private fun LoadingSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            )
        }
    }
}

@Composable
private fun EmptyMenu() {
    StateMessage(
        title = "Menu indisponible pour le moment.",
        subtitle = "Ce restaurant n'a pas encore publié ses plats.",
    )
}

@Composable
private fun NoResults(query: String) {
    StateMessage(
        title = if (query.isBlank()) "Aucun plat dans cette catégorie" else "Aucun résultat",
        subtitle = if (query.isBlank()) {
            "Choisissez une autre catégorie."
        } else {
            "Aucun plat ne correspond à « $query »."
        },
    )
}

@Composable
private fun StateMessage(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MenuError(title: String, message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = MaterialTheme.shapes.medium,
        ) { Text("Réessayer") }
    }
}

// ============================================================================
// HELPERS
// ============================================================================
@Composable
private fun ImageOrInitial(
    url: String?,
    label: String,
    contentDescription: String?,
    modifier: Modifier,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label.trim().take(1).uppercase(),
            style = textStyle,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        url?.takeIf(String::isNotBlank)?.let { imageUrl ->
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun filterSections(
    sections: List<MenuSection>,
    selectedCategoryId: String?,
    query: String,
): List<MenuSection> {
    val normalized = query.trim()
    return sections
        .filter { selectedCategoryId == null || it.category.id == selectedCategoryId }
        .map { section ->
            val filteredItems = if (normalized.isEmpty()) {
                section.items
            } else {
                section.items.filter { dish ->
                    dish.nom.contains(normalized, ignoreCase = true) ||
                        (dish.description?.contains(normalized, ignoreCase = true) == true)
                }
            }
            section.copy(items = filteredItems)
        }
        .filter { it.items.isNotEmpty() }
}

private val ExpandedHeaderHeight = 190.dp
private val CollapsedBarHeight = 56.dp
private val CollapseDistance = 120.dp

private fun formatPrice(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)
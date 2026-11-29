package com.ia.tawsilfood.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.ia.tawsilfood.auth.BrandMark
import com.ia.tawsilfood.auth.NotificationPermissionBanner
import com.ia.tawsilfood.auth.RequestNotificationPermissionOnce
import com.ia.tawsilfood.auth.Restaurant
import com.ia.tawsilfood.auth.SignOutConfirmationDialog
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import com.ia.tawsilfood.ui.splash.ClientSession
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    session: ClientSession,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onRestaurantClick: (Restaurant) -> Unit,
    cartItemCount: Int,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onProfileClick: () -> Unit,
    homeViewModel: HomeViewModel = viewModel(),
) {
    val state by homeViewModel.uiState.collectAsState()
    var showSignOutDialog by remember { mutableStateOf(false) }
    var notificationsDenied by rememberSaveable { mutableStateOf(false) }

    if (session is ClientSession.Client) {
        RequestNotificationPermissionOnce { granted ->
            notificationsDenied = !granted
        }
    }

    HomeContent(
        session = session,
        state = state,
        onQueryChange = homeViewModel::onQueryChange,
        onCategoryChange = homeViewModel::onCategoryChange,
        onClearFilters = homeViewModel::onClearFilters,
        onRetry = homeViewModel::loadRestaurants,
        onSignIn = onSignIn,
        onSignOut = { showSignOutDialog = true },
        notificationsDenied = notificationsDenied,
        onRestaurantClick = onRestaurantClick,
        cartItemCount = cartItemCount,
        onCartClick = onCartClick,
        onOrdersClick = onOrdersClick,
        onProfileClick = onProfileClick,
    )

    if (showSignOutDialog) {
        SignOutConfirmationDialog(
            onConfirm = {
                showSignOutDialog = false
                onSignOut()
            },
            onDismiss = { showSignOutDialog = false },
        )
    }
}

@Composable
private fun HomeContent(
    session: ClientSession,
    state: HomeUiState,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (RestaurantCategory) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    notificationsDenied: Boolean,
    onRestaurantClick: (Restaurant) -> Unit,
    cartItemCount: Int,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            ClientBottomBar(
                selectedTab = 0,
                cartItemCount = cartItemCount,
                onHomeClick = {},
                onOrdersClick = onOrdersClick,
                onCartClick = onCartClick,
                onProfileClick = onProfileClick,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state) {
                HomeUiState.Loading -> HomeSkeleton(
                    session = session,
                    onSignIn = onSignIn,
                    onSignOut = onSignOut,
                )

                is HomeUiState.Failure -> Column(Modifier.fillMaxSize()) {
                    HomeHeader(session, onSignIn, onSignOut)
                    CatalogueError(
                        message = state.message,
                        onRetry = onRetry,
                        modifier = Modifier.weight(1f),
                    )
                }

                is HomeUiState.Content -> {
                    DiscoveryFeed(
                        session = session,
                        state = state,
                        onQueryChange = onQueryChange,
                        onCategoryChange = onCategoryChange,
                        onClearFilters = onClearFilters,
                        onSignIn = onSignIn,
                        onSignOut = onSignOut,
                        notificationsDenied = notificationsDenied,
                        onRestaurantClick = onRestaurantClick,
                        bottomInset = if (cartItemCount > 0) 96.dp else 24.dp,
                    )
                    AnimatedVisibility(
                        visible = cartItemCount > 0,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp),
                    ) {
                        CartPill(count = cartItemCount, onClick = onCartClick)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Feed: browse mode (discovery) vs. search mode (results)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DiscoveryFeed(
    session: ClientSession,
    state: HomeUiState.Content,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (RestaurantCategory) -> Unit,
    onClearFilters: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    notificationsDenied: Boolean,
    onRestaurantClick: (Restaurant) -> Unit,
    bottomInset: Dp,
) {
    val listState = rememberLazyListState()
    val isBrowsing = state.isBrowsing
    val searchIsPinned by remember { derivedStateOf { listState.firstVisibleItemIndex >= 1 } }

    // Switching mode swaps the whole list: keep the search bar in view instead of
    // leaving the user stranded at an arbitrary scroll offset.
    LaunchedEffect(isBrowsing, state.category) {
        if (listState.firstVisibleItemIndex > 1) listState.scrollToItem(1)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomInset),
    ) {
        item(key = "header", contentType = "header") {
            HomeHeader(session, onSignIn, onSignOut)
        }

        stickyHeader(key = "search", contentType = "search") {
            SearchHeader(
                query = state.query,
                onQueryChange = onQueryChange,
                pinned = searchIsPinned,
            )
        }

        if (notificationsDenied) {
            item(key = "notifications", contentType = "banner") {
                Box(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    NotificationPermissionBanner()
                }
            }
        }

        item(key = "categories", contentType = "categories") {
            CategoryTiles(
                categories = state.availableCategories,
                selected = state.category,
                onSelect = onCategoryChange,
            )
        }

        if (isBrowsing) {
            browseSections(state.feed, onRestaurantClick)
        } else {
            searchResults(state, onClearFilters, onRestaurantClick)
        }
    }
}

private fun LazyListScope.browseSections(
    feed: DiscoverFeed,
    onRestaurantClick: (Restaurant) -> Unit,
) {
    if (feed.spotlight.isNotEmpty()) {
        item(key = "hero", contentType = "hero") {
            HeroCarousel(
                restaurants = feed.spotlight,
                isPromo = feed.spotlightIsPromo,
                onRestaurantClick = onRestaurantClick,
            )
        }
    }

    if (feed.lowFeeShelf.isNotEmpty()) {
        item(key = "shelf-low-fee", contentType = "shelf") {
            RestaurantShelf(
                title = "Petits prix de livraison",
                subtitle = "Les livraisons les moins chères en premier",
                restaurants = feed.lowFeeShelf,
                onRestaurantClick = onRestaurantClick,
            )
        }
    }

    items(
        items = feed.categoryShelves,
        key = { "shelf-${it.category.name}" },
        contentType = { "shelf" },
    ) { shelf ->
        RestaurantShelf(
            title = shelf.category.label,
            subtitle = null,
            restaurants = shelf.restaurants,
            onRestaurantClick = onRestaurantClick,
        )
    }

    item(key = "all-title", contentType = "section-title") {
        SectionHeader(
            title = "Tous les restaurants",
            subtitle = "${feed.all.size} ${if (feed.all.size > 1) "restaurants" else "restaurant"}",
            modifier = Modifier.padding(top = 28.dp, bottom = 8.dp),
        )
    }

    items(
        items = feed.all,
        key = { "all-${it.id}" },
        contentType = { "feature" },
    ) { restaurant ->
        FeatureCard(
            restaurant = restaurant,
            onClick = { onRestaurantClick(restaurant) },
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
    }
}

private fun LazyListScope.searchResults(
    state: HomeUiState.Content,
    onClearFilters: () -> Unit,
    onRestaurantClick: (Restaurant) -> Unit,
) {
    val results = state.visibleRestaurants

    item(key = "results-header", contentType = "results-header") {
        ResultsHeader(
            count = results.size,
            query = state.query,
            category = state.category,
            onClear = onClearFilters,
        )
    }

    if (results.isEmpty()) {
        item(key = "results-empty", contentType = "empty") {
            EmptyResults(query = state.query, onClear = onClearFilters)
        }
    } else {
        items(
            items = results,
            key = { "result-${it.id}" },
            contentType = { "result" },
        ) { restaurant ->
            ResultRow(
                restaurant = restaurant,
                onClick = { onRestaurantClick(restaurant) },
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Header, search, categories
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HomeHeader(
    session: ClientSession,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark(
            size = 40.dp,
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            shadowElevation = 0.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                greetingTitle(session),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                greetingSubtitle(session),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        AccountButton(session, onSignIn, onSignOut)
    }
}

@Composable
private fun AccountButton(
    session: ClientSession,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    when (session) {
        ClientSession.Guest -> FilledTonalButton(
            onClick = onSignIn,
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            Text("Connexion")
        }

        is ClientSession.Client -> {
            var expanded by remember { mutableStateOf(false) }
            val initial = remember(session) { clientInitial(session) }
            Box {
                Surface(
                    onClick = { expanded = true },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(44.dp)
                        .semantics { contentDescription = "Menu du compte" },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            initial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Se déconnecter") },
                        onClick = {
                            expanded = false
                            onSignOut()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    pinned: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val elevation by animateDpAsState(
        targetValue = if (pinned) 4.dp else 0.dp,
        label = "searchElevation",
    )

    Surface(
        color = colors.background,
        shadowElevation = elevation,
        modifier = Modifier.fillMaxWidth(),
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            singleLine = true,
            maxLines = 1,
            shape = CircleShape,
            placeholder = {
                Text(
                    text = "Un plat, un restaurant, une adresse…",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Effacer la recherche",
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { focusManager.clearFocus() }
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceVariant,
                unfocusedContainerColor = colors.surfaceVariant,
                disabledContainerColor = colors.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
            ),
        )
    }
}

@Composable
private fun CategoryTiles(
    categories: List<RestaurantCategory>,
    selected: RestaurantCategory,
    onSelect: (RestaurantCategory) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(categories, key = { it.name }, contentType = { "tile" }) { category ->
            CategoryTile(
                category = category,
                selected = category == selected,
                onClick = { onSelect(category) },
            )
        }
    }
}

@Composable
private fun CategoryTile(
    category: RestaurantCategory,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.surfaceVariant,
        label = "tileContainer",
    )

    Column(
        modifier = Modifier
            .width(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.title,
                tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            category.title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.primary else colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Browse mode: hero, shelves, feature cards
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HeroCarousel(
    restaurants: List<Restaurant>,
    isPromo: Boolean,
    onRestaurantClick: (Restaurant) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { restaurants.size })

    if (restaurants.size > 1) {
        LaunchedEffect(pagerState, restaurants.size) {
            while (true) {
                delay(5_000.milliseconds)
                if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(
                        (pagerState.currentPage + 1) % restaurants.size,
                    )
                }
            }
        }
    }

    Column(modifier = Modifier.padding(top = 12.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val restaurant = restaurants[page]
            HeroCard(
                restaurant = restaurant,
                isPromo = isPromo,
                onClick = { onRestaurantClick(restaurant) },
            )
        }
        if (restaurants.size > 1) {
            Spacer(Modifier.height(12.dp))
            PagerDots(pagerState)
        }
    }
}

@Composable
private fun PagerDots(pagerState: PagerState) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(pagerState.pageCount) { index ->
            val active = pagerState.currentPage == index
            val width by animateDpAsState(
                targetValue = if (active) 20.dp else 6.dp,
                label = "dotWidth",
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(if (active) colors.primary else colors.outlineVariant),
            )
        }
    }
}

@Composable
private fun HeroCard(
    restaurant: Restaurant,
    isPromo: Boolean,
    onClick: () -> Unit,
) {
    val content = brandHeroContentColor()
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp),
    ) {
        Box(modifier = Modifier.background(brandHeroBrush())) {
            // Decorative disc, purely visual.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 56.dp, y = (-56).dp)
                    .size(200.dp)
                    .background(content.copy(alpha = 0.08f), CircleShape),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = content.copy(alpha = 0.18f),
                        contentColor = content,
                    ) {
                        Text(
                            if (isPromo) "Livraison offerte" else "À découvrir",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Column {
                        Text(
                            restaurant.nom,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = content,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        restaurant.description?.takeIf { it.isNotBlank() }?.let { description ->
                            Spacer(Modifier.height(2.dp))
                            Text(
                                description,
                                style = MaterialTheme.typography.bodySmall,
                                color = content.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = content,
                        contentColor = colors.primary,
                    ) {
                        Text(
                            "Voir le menu",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                RestaurantLogo(
                    restaurant = restaurant,
                    size = 96.dp,
                    corner = 28.dp,
                    elevation = 8.dp,
                )
            }
        }
    }
}

@Composable
private fun RestaurantShelf(
    title: String,
    subtitle: String?,
    restaurants: List<Restaurant>,
    onRestaurantClick: (Restaurant) -> Unit,
) {
    Column(modifier = Modifier.padding(top = 28.dp)) {
        SectionHeader(title = title, subtitle = subtitle)
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(restaurants, key = { it.id }, contentType = { "shelf-card" }) { restaurant ->
                ShelfCard(
                    restaurant = restaurant,
                    onClick = { onRestaurantClick(restaurant) },
                )
            }
        }
    }
}

@Composable
private fun ShelfCard(
    restaurant: Restaurant,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.width(168.dp),
    ) {
        Column {
            RestaurantArtwork(restaurant = restaurant, height = 104.dp, logoSize = 64.dp)
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    restaurant.nom,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (restaurant.hasFreeDelivery) {
                        restaurant.adresse
                    } else {
                        restaurant.deliveryLabel() ?: restaurant.adresse
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(
    restaurant: Restaurant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            RestaurantArtwork(restaurant = restaurant, height = 148.dp, logoSize = 92.dp)
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        restaurant.nom,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!restaurant.hasFreeDelivery) {
                        restaurant.deliveryLabel()?.let { label ->
                            Spacer(Modifier.width(8.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
                restaurant.description?.takeIf { it.isNotBlank() }?.let { description ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        restaurant.adresse,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Tinted "cover" with the logo centred; the free-delivery badge floats on top. */
@Composable
private fun RestaurantArtwork(
    restaurant: Restaurant,
    height: Dp,
    logoSize: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.linearGradient(
                    listOf(
                        colors.primaryContainer,
                        colors.primaryContainer.copy(alpha = 0.5f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        RestaurantLogo(
            restaurant = restaurant,
            size = logoSize,
            corner = logoSize / 4,
            elevation = 4.dp,
        )
        if (restaurant.hasFreeDelivery) {
            FreeDeliveryBadge(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
            )
        }
    }
}

@Composable
private fun RestaurantLogo(
    restaurant: Restaurant,
    size: Dp,
    corner: Dp,
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(corner),
        color = colors.surface,
        shadowElevation = elevation,
        modifier = modifier.size(size),
    ) {
        if (restaurant.logoUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    restaurant.nom.trim().take(1).uppercase(),
                    fontSize = (size.value * 0.42f).sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimaryContainer,
                )
            }
        } else {
            AsyncImage(
                model = restaurant.logoUrl,
                contentDescription = "Logo du restaurant ${restaurant.nom}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun FreeDeliveryBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier,
    ) {
        Text(
            "Livraison offerte",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Search mode
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ResultsHeader(
    count: Int,
    query: String,
    category: RestaurantCategory,
    onClear: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val filters = listOfNotNull(
        category.takeIf { it != RestaurantCategory.All }?.label,
        query.trim().takeIf { it.isNotEmpty() }?.let { "« $it »" },
    ).joinToString(" · ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "$count ${if (count > 1) "résultats" else "résultat"}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            if (filters.isNotEmpty()) {
                Text(
                    filters,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        TextButton(onClick = onClear) { Text("Tout effacer") }
    }
}

@Composable
private fun ResultRow(
    restaurant: Restaurant,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RestaurantLogo(restaurant = restaurant, size = 64.dp, corner = 18.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    restaurant.nom,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    restaurant.adresse,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                restaurant.deliveryLabel()?.let { label ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (restaurant.hasFreeDelivery) colors.primary
                        else colors.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
        Box(
            modifier = Modifier
                .padding(start = 98.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.outlineVariant.copy(alpha = 0.4f)),
        )
    }
}

@Composable
private fun EmptyResults(
    query: String,
    onClear: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            if (query.isBlank()) "Aucun restaurant dans cette catégorie"
            else "Aucun résultat pour « ${query.trim()} »",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Essayez un autre nom, une autre adresse ou une autre catégorie.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        FilledTonalButton(onClick = onClear) { Text("Revenir aux restaurants") }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Cart pill, loading, error, bottom bar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CartPill(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.primary,
        contentColor = colors.onPrimary,
        shadowElevation = 8.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Voir le panier",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.onPrimary.copy(alpha = 0.2f))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
                Text(
                    if (count > 99) "99+" else count.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun HomeSkeleton(
    session: ClientSession,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    val pulse = rememberPulse()
    Column(modifier = Modifier.fillMaxSize()) {
        HomeHeader(session, onSignIn, onSignOut)
        SkeletonBlock(
            pulse = pulse,
            shape = CircleShape,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .fillMaxWidth()
                .height(56.dp),
        )
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(4) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SkeletonBlock(
                        pulse = pulse,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.size(64.dp),
                    )
                    SkeletonBlock(
                        pulse = pulse,
                        shape = CircleShape,
                        modifier = Modifier
                            .width(44.dp)
                            .height(10.dp),
                    )
                }
            }
        }
        SkeletonBlock(
            pulse = pulse,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, top = 12.dp)
                .fillMaxWidth()
                .height(192.dp),
        )
        Spacer(Modifier.height(28.dp))
        SkeletonBlock(
            pulse = pulse,
            shape = CircleShape,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .width(180.dp)
                .height(20.dp),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(2) {
                SkeletonBlock(
                    pulse = pulse,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .width(168.dp)
                        .height(160.dp),
                )
            }
        }
    }
}

/** One shared pulse for the whole skeleton; read only inside graphicsLayer (no recomposition). */
@Composable
private fun rememberPulse(): State<Float> {
    val transition = rememberInfiniteTransition(label = "skeleton")
    return transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeletonPulse",
    )
}

@Composable
private fun SkeletonBlock(
    pulse: State<Float>,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = pulse.value }
            .clip(shape)
            .background(color),
    )
}

@Composable
private fun CatalogueError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Restaurant,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Catalogue indisponible",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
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
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text("Réessayer")
        }
    }
}

@Composable
fun ClientBottomBar(
    selectedTab: Int,
    cartItemCount: Int,
    onHomeClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = onHomeClick,
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text("Accueil") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = onOrdersClick,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = null,
                )
            },
            label = { Text("Commandes") },
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = onCartClick,
            icon = {
                BadgedBox(
                    badge = {
                        if (cartItemCount > 0) {
                            Badge {
                                Text(
                                    if (cartItemCount > 99) "99+"
                                    else cartItemCount.toString(),
                                )
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription = null,
                    )
                }
            },
            label = { Text("Panier") },
        )
        NavigationBarItem(
            selected = selectedTab == 3,
            onClick = onProfileClick,
            icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
            label = { Text("Profil") },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Pure helpers
// ─────────────────────────────────────────────────────────────────────────────

private fun greetingTitle(session: ClientSession): String = when (session) {
    ClientSession.Guest -> "Bienvenue !"
    is ClientSession.Client -> {
        val name = listOf(session.profile.prenom, session.profile.nom)
            .filter(String::isNotBlank)
            .joinToString(" ")
        if (name.isBlank()) "Bonjour !" else "Bonjour, $name"
    }
}

private fun greetingSubtitle(session: ClientSession): String = when (session) {
    ClientSession.Guest -> "Découvrez les meilleurs restaurants près de chez vous."
    is ClientSession.Client -> "Que souhaitez-vous déguster aujourd'hui ?"
}

private fun clientInitial(session: ClientSession.Client): String =
    listOf(session.profile.prenom, session.profile.nom)
        .firstOrNull(String::isNotBlank)
        ?.trim()
        ?.take(1)
        ?.uppercase()
        ?: "T"

private fun Restaurant.deliveryLabel(): String? = deliveryFee?.let { fee ->
    if (fee == 0.0) "Livraison offerte" else "Livraison ${formatDeliveryFee(fee)}"
}

private fun formatDeliveryFee(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)
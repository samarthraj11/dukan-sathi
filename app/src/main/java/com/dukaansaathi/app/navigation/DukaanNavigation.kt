package com.dukaansaathi.app.navigation

import com.dukaansaathi.feature.orderdetail.OrderDetailViewModel
import com.dukaansaathi.feature.orderdetail.OrderDetailScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.sign
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.dukaansaathi.core.designsystem.BottomNav
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.dukaansaathi.app.AppContainer
import com.dukaansaathi.core.designsystem.Tab
import com.dukaansaathi.feature.account.AccountScreen
import com.dukaansaathi.feature.account.AccountViewModel
import com.dukaansaathi.feature.adddistributor.AddDistributorScreen
import com.dukaansaathi.feature.adddistributor.AddDistributorViewModel
import com.dukaansaathi.feature.cart.CartScreen
import com.dukaansaathi.feature.cart.CartViewModel
import com.dukaansaathi.feature.catalogue.CatalogueScreen
import com.dukaansaathi.feature.catalogue.CatalogueViewModel
import com.dukaansaathi.feature.home.HomeScreen
import com.dukaansaathi.feature.home.HomeViewModel
import com.dukaansaathi.feature.login.PhoneScreen
import com.dukaansaathi.feature.login.PhoneViewModel
import com.dukaansaathi.feature.login.PinScreen
import com.dukaansaathi.feature.login.PinViewModel
import com.dukaansaathi.feature.orders.OrdersScreen
import com.dukaansaathi.feature.resetpin.ResetPinScreen
import com.dukaansaathi.feature.resetpin.ResetPinViewModel
import com.dukaansaathi.feature.orders.OrdersViewModel
import com.dukaansaathi.feature.placed.OrderPlacedScreen
import com.dukaansaathi.feature.placed.OrderPlacedViewModel

private const val NAV_ANIMATION_MS = 300
private const val FADE_MS = 250

private fun fade(): ContentTransform = fadeIn(tween(FADE_MS)) togetherWith fadeOut(tween(FADE_MS))

/** Full-width slide: a screen to the right enters from the right, one to the left from the left. */
private fun slide(direction: Int): ContentTransform =
    slideInHorizontally(tween(NAV_ANIMATION_MS)) { it * direction } togetherWith slideOutHorizontally(tween(NAV_ANIMATION_MS)) { -it * direction }

private data object LoginRoute
private data class PinRoute(val phone: String, val returning: Boolean, val name: String, val address: String)
private data class ResetPinRoute(val phone: String)
private data class OrderDetailRoute(val orderId: String)
private data object HomeRoute
private data object CatalogueRoute
private data object OrdersRoute
private data object AccountRoute
private data object CartRoute
private data class PlacedRoute(val orderId: String)
private data object AddDistributorRoute

private fun Tab.route(): Any = when (this) {
    Tab.Home -> HomeRoute
    Tab.Catalogue -> CatalogueRoute
    Tab.Orders -> OrdersRoute
    Tab.Account -> AccountRoute
}

// Position of a route in the bottom tab order, or null for screens that are not tabs.
private fun tabIndexOf(route: Any): Int? = when (route) {
    HomeRoute -> Tab.Home.ordinal
    CatalogueRoute -> Tab.Catalogue.ordinal
    OrdersRoute -> Tab.Orders.ordinal
    AccountRoute -> Tab.Account.ordinal
    else -> null
}

@Composable
fun DukaanApp() {
    val repository = AppContainer.repository
    val backStack = remember { mutableStateListOf<Any>(if (AppContainer.isSignedIn()) HomeRoute else LoginRoute) }
    val activity = LocalContext.current.findActivity()
    // +1 / -1 while sliding to a screen on the right / left of the current one, 0 to fade.
    val slideDirection = remember { IntArray(1) }

    // Tabs are ordered as in the bar, and every other screen sits to the right of all of them.
    // Call before changing the stack.
    fun slideTo(route: Any) {
        val from = backStack.lastOrNull()?.let(::tabIndexOf)
        val to = tabIndexOf(route)
        slideDirection[0] = when {
            route == LoginRoute || backStack.lastOrNull() is PinRoute || backStack.lastOrNull() is ResetPinRoute -> 0
            from != null && to != null -> (to - from).sign
            from != null -> 1
            to != null -> -1
            else -> 0
        }
    }

    fun back() {
        if (backStack.size > 1) {
            slideTo(backStack[backStack.lastIndex - 1])
            backStack.removeAt(backStack.lastIndex)
        }
    }
    fun open(route: Any) { slideTo(route); backStack.add(route) }
    fun reset(route: Any) { slideTo(route); backStack.clear(); backStack.add(route) }
    fun openTab(tab: Tab) = reset(tab.route())

    // Tabs sit alone on the stack: back goes to Home, and back on Home leaves the app.
    BackHandler {
        val top = backStack.last()
        when {
            backStack.size > 1 -> back()
            top == HomeRoute || top == LoginRoute -> activity?.finish()
            else -> openTab(Tab.Home)
        }
    }

    LaunchedEffect(Unit) { repository.sessionExpired.collect { reset(LoginRoute) } }

    // The bar is drawn over the screens, so it stays put while tabs slide. Each tab screen keeps
    // room for it, and no screen changes size when the bar comes or goes.
    var barHeight by remember { mutableIntStateOf(0) }
    val barSpace = with(LocalDensity.current) { barHeight.toDp() }
    val inTab: @Composable (@Composable () -> Unit) -> Unit = { screen ->
        Box(Modifier.fillMaxSize().padding(bottom = barSpace)) { screen() }
    }
    val transition = { if (slideDirection[0] != 0) slide(slideDirection[0]) else fade() }

    Box(Modifier.fillMaxSize()) {
        NavDisplay(
            modifier = Modifier.fillMaxSize(),
            backStack = backStack,
            onBack = ::back,
            // Screens slide toward the side the new one sits on; signing in and out fades.
            transitionSpec = { transition() },
            popTransitionSpec = { transition() },
            predictivePopTransitionSpec = { transition() },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<LoginRoute> {
                    val vm = viewModel { PhoneViewModel(repository) }
                    PhoneScreen(vm) { phone, returning, name, address -> open(PinRoute(phone, returning, name, address)) }
                }
                entry<PinRoute> { route ->
                    val vm = viewModel(key = "pin-${route.phone}-${route.returning}-${route.name}-${route.address}") { PinViewModel(route.phone, route.returning, route.name, route.address, repository) }
                    PinScreen(vm, onBack = ::back, onForgot = { open(ResetPinRoute(route.phone)) }, onSignedIn = { reset(HomeRoute) })
                }
                entry<OrderDetailRoute> { route ->
                val vm = viewModel(key = "order-${route.orderId}") { OrderDetailViewModel(route.orderId, repository) }
                OrderDetailScreen(vm, onBack = ::back)
            }
            entry<ResetPinRoute> { route ->
                val vm = viewModel(key = "reset-${route.phone}") { ResetPinViewModel(route.phone, repository) }
                ResetPinScreen(vm, onBack = ::back, onSignedIn = { reset(HomeRoute) })
            }
            entry<HomeRoute> {
                    val vm = viewModel { HomeViewModel(repository) }
                    inTab { HomeScreen(vm, onAddDistributor = { open(AddDistributorRoute) }, onOpenCart = { open(CartRoute) }, onOpenOrder = { open(OrderDetailRoute(it)) }, onOrder = { openTab(Tab.Catalogue) }, onViewOrders = { openTab(Tab.Orders) }) }
                }
                entry<CatalogueRoute> {
                    val vm = viewModel { CatalogueViewModel(repository) }
                    inTab { CatalogueScreen(vm, onAddDistributor = { open(AddDistributorRoute) }, onOpenCart = { open(CartRoute) }) }
                }
                entry<OrdersRoute> {
                    val vm = viewModel { OrdersViewModel(repository) }
                    inTab { OrdersScreen(vm, onOpenOrder = { open(OrderDetailRoute(it)) }, onAddDistributor = { open(AddDistributorRoute) }) }
                }
                entry<AccountRoute> {
                    val vm = viewModel { AccountViewModel(repository) }
                    inTab { AccountScreen(vm, onAddDistributor = { open(AddDistributorRoute) }, onLogout = { reset(LoginRoute) }) }
                }
                entry<CartRoute> {
                    val vm = viewModel { CartViewModel(repository) }
                    CartScreen(
                        vm,
                        onBack = ::back,
                        onOpenCatalogue = { openTab(Tab.Catalogue) },
                        onPlaced = { id -> slideDirection[0] = 0; backStack[backStack.lastIndex] = PlacedRoute(id) },
                        onAddDistributor = { open(AddDistributorRoute) },
                    )
                }
                entry<PlacedRoute> { route ->
                    val vm = viewModel(key = "placed-${route.orderId}") { OrderPlacedViewModel(route.orderId, repository) }
                    OrderPlacedScreen(vm, onDone = { reset(HomeRoute) })
                }
                entry<AddDistributorRoute> {
                    val vm = viewModel { AddDistributorViewModel(repository) }
                    AddDistributorScreen(vm, onBack = ::back)
                }
            },
        )
        // Leaves and returns with the tab screens, which are always the left-hand side of a slide.
        val tabIndex = backStack.lastOrNull()?.let(::tabIndexOf)
        val lastTab = remember { IntArray(1) }
        if (tabIndex != null) lastTab[0] = tabIndex
        AnimatedVisibility(
            visible = tabIndex != null,
            modifier = Modifier.align(Alignment.BottomCenter).onSizeChanged { if (it.height > 0) barHeight = it.height },
            enter = if (slideDirection[0] != 0) slideInHorizontally(tween(NAV_ANIMATION_MS)) { -it } else fadeIn(tween(FADE_MS)),
            exit = if (slideDirection[0] != 0) slideOutHorizontally(tween(NAV_ANIMATION_MS)) { -it } else fadeOut(tween(FADE_MS)),
        ) { BottomNav(Tab.entries[lastTab[0]], ::openTab) }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

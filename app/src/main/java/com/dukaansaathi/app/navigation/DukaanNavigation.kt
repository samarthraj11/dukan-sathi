package com.dukaansaathi.app.navigation

import com.dukaansaathi.feature.orderdetail.OrderDetailViewModel
import com.dukaansaathi.feature.orderdetail.OrderDetailScreen
import androidx.compose.foundation.layout.Column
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

private fun fade(): ContentTransform = fadeIn(tween(250)) togetherWith fadeOut(tween(250))

/** Full-width slide between tabs: a tab to the right enters from the right, one to the left from the left. */
private fun tabSlide(direction: Int): ContentTransform =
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
    // +1 / -1 while switching to a tab on the right / left of the current one, else 0.
    val tabDirection = remember { IntArray(1) }

    fun back() { tabDirection[0] = 0; if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
    fun open(route: Any) { tabDirection[0] = 0; backStack.add(route) }
    fun reset(route: Any) { tabDirection[0] = 0; backStack.clear(); backStack.add(route) }
    fun openTab(tab: Tab) {
        val current = backStack.lastOrNull()?.let(::tabIndexOf)
        tabDirection[0] = when {
            current == null || current == tab.ordinal -> 0
            tab.ordinal > current -> 1
            else -> -1
        }
        backStack.clear(); backStack.add(tab.route())
    }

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

    // The bar sits outside the screens, so it stays put while they slide.
    Column(Modifier.fillMaxSize()) {
        NavDisplay(
            modifier = Modifier.weight(1f),
            backStack = backStack,
            onBack = ::back,
            // Switching bottom tabs slides toward the side the tab sits on; everything else fades.
            transitionSpec = { if (tabDirection[0] != 0) tabSlide(tabDirection[0]) else fade() },
            popTransitionSpec = { if (tabDirection[0] != 0) tabSlide(tabDirection[0]) else fade() },
            predictivePopTransitionSpec = { if (tabDirection[0] != 0) tabSlide(tabDirection[0]) else fade() },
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
                    HomeScreen(vm, onAddDistributor = { open(AddDistributorRoute) }, onOpenCart = { open(CartRoute) }, onOpenOrder = { open(OrderDetailRoute(it)) }, onOrder = { openTab(Tab.Catalogue) }, onViewOrders = { openTab(Tab.Orders) })
                }
                entry<CatalogueRoute> {
                    val vm = viewModel { CatalogueViewModel(repository) }
                    CatalogueScreen(vm, onAddDistributor = { open(AddDistributorRoute) }, onOpenCart = { open(CartRoute) })
                }
                entry<OrdersRoute> {
                    val vm = viewModel { OrdersViewModel(repository) }
                    OrdersScreen(vm, onOpenOrder = { open(OrderDetailRoute(it)) }, onAddDistributor = { open(AddDistributorRoute) })
                }
                entry<AccountRoute> {
                    val vm = viewModel { AccountViewModel(repository) }
                    AccountScreen(vm, onAddDistributor = { open(AddDistributorRoute) }, onLogout = { reset(LoginRoute) })
                }
                entry<CartRoute> {
                    val vm = viewModel { CartViewModel(repository) }
                    CartScreen(
                        vm,
                        onBack = ::back,
                        onOpenCatalogue = { openTab(Tab.Catalogue) },
                        onPlaced = { id -> backStack.removeAt(backStack.lastIndex); open(PlacedRoute(id)) },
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
        backStack.lastOrNull()?.let(::tabIndexOf)?.let { BottomNav(Tab.entries[it], ::openTab) }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

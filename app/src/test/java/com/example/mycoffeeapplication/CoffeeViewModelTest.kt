package com.example.mycoffeeapplication

import com.example.mycoffeeapplication.presentation.viewmodel.CoffeeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoffeeViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: CoffeeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = CoffeeViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialProductsLoaded() {
        val products = viewModel.allProducts
        assertTrue(products.isNotEmpty())
        assertEquals(7, products.size)
    }

    @Test
    fun testSearchQueryFiltering() = runTest {
        viewModel.setSearchQuery("Arabica")
        testDispatcher.scheduler.advanceUntilIdle()
        val filtered = viewModel.uiState.value.filteredProducts
        assertEquals(1, filtered.size)
        assertEquals("Arabica", filtered[0].name)
    }

    @Test
    fun testToggleBookmark() = runTest {
        val productId = 1
        viewModel.toggleBookmark(productId)
        assertTrue(viewModel.uiState.value.bookmarks.contains(productId))
        viewModel.toggleBookmark(productId)
        assertTrue(!viewModel.uiState.value.bookmarks.contains(productId))
    }

    @Test
    fun testCartOperations() = runTest {
        val product = viewModel.allProducts[0]
        viewModel.addToCart(product, "M", 2)
        assertEquals(1, viewModel.uiState.value.cartItems.size)
        assertEquals(2, viewModel.uiState.value.cartItems[0].quantity)

        viewModel.updateCartQuantity(product.id, "M", 5)
        assertEquals(5, viewModel.uiState.value.cartItems[0].quantity)

        viewModel.removeFromCart(product.id, "M")
        assertTrue(viewModel.uiState.value.cartItems.isEmpty())
    }
}

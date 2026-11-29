package com.swaglabsmobileapp.tests.ui

import com.swaglabsmobileapp.tests.BaseTest
import com.swaglabsmobileapp.tests.pages.LoginPage
import com.swaglabsmobileapp.tests.pages.ProductsPage
import com.swaglabsmobileapp.tests.pages.CartPage
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.api.Assertions.*

@Epic("Swag Labs Mobile")
@Feature("Cart")
@Execution(ExecutionMode.CONCURRENT)
class CartTests : BaseTest() {

    @Test
    @Story("Add to cart")
    fun testAddToCart() {
        val loginPage = LoginPage()
        val productsPage = ProductsPage()
        val cartPage = CartPage()
        loginPage.login("standard_user", "secret_sauce")

        // До добавления товаров нет
        assertEquals(0, productsPage.getRemoveButtonsCount(), "No item should be added before clicking ADD TO CART")

        productsPage.addToCart(0)

        // Надёжный индикатор на экране товаров (подтверждён в Appium Inspector):
        // кнопка ADD TO CART заменяется на REMOVE у добавленного товара
        assertEquals(1, productsPage.getRemoveButtonsCount(), "Item should show REMOVE after adding to cart")

        productsPage.openCart()
        assertEquals(1, cartPage.getCartItemsCount(), "Cart should contain 1 item after adding")
    }

    @Test
    @Story("Remove from cart")
    fun testRemoveFromCart() {
        val loginPage = LoginPage()
        val productsPage = ProductsPage()
        val cartPage = CartPage()
        loginPage.login("standard_user", "secret_sauce")
        productsPage.addToCart(0)
        productsPage.openCart()
        cartPage.removeItem(0)
        assertEquals(0, cartPage.getCartItemsCount(), "Cart should be empty after removal")
    }

    @Test
    @Story("Checkout flow")
    fun testCheckoutFlow() {
        val loginPage = LoginPage()
        val productsPage = ProductsPage()
        val cartPage = CartPage()
        loginPage.login("standard_user", "secret_sauce")
        productsPage.addToCart(0)
        productsPage.openCart()
        cartPage.goToCheckout()

        // Реальная проверка вместо заглушки (реальные селекторы Swag Labs checkout)
        assertTrue(cartPage.isCheckoutFormDisplayed(), "Checkout form should be displayed")
        cartPage.fillCheckoutInfo("Test", "User", "12345")
        cartPage.tapContinue()
        assertTrue(cartPage.isCheckoutOverviewDisplayed(), "Checkout overview should be displayed after CONTINUE")
    }
}

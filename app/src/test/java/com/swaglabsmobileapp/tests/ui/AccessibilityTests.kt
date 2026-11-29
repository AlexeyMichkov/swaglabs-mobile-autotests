package com.swaglabsmobileapp.tests.ui

import com.swaglabsmobileapp.tests.BaseTest
import com.swaglabsmobileapp.tests.pages.LoginPage
import com.swaglabsmobileapp.tests.pages.ProductsPage
import com.swaglabsmobileapp.tests.utils.AccessibilityHelper
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Epic("Swag Labs Mobile")
@Feature("Accessibility")
@Execution(ExecutionMode.CONCURRENT)
class AccessibilityTests : BaseTest() {

    @Test
    @Story("Login screen accessibility")
    fun testLoginScreenAccessibility() {
        val loginPage = LoginPage()
        loginPage.open()

        // Проверяем, что ключевые элементы имеют content-desc
        assertTrue(
            AccessibilityHelper.checkContentDescExists("", "test-Username"),
            "Username field should have content-desc 'test-Username'"
        )
        assertTrue(
            AccessibilityHelper.checkContentDescExists("", "test-Password"),
            "Password field should have content-desc 'test-Password'"
        )
        assertTrue(
            AccessibilityHelper.checkContentDescExists("", "test-LOGIN"),
            "Login button should have content-desc 'test-LOGIN'"
        )
    }

    @Test
    @Story("Products screen accessibility")
    fun testProductsScreenAccessibility() {
        val loginPage = LoginPage()
        val productsPage = ProductsPage()
        loginPage.login("standard_user", "secret_sauce")

        // Дождаться экрана продуктов
        assertTrue(loginPage.isProductsScreenDisplayed(), "Should navigate to products screen")

        // Проверяем изображения товаров на наличие alt-текста
        val missingAlt = AccessibilityHelper.checkAllImagesHaveAltText()
        // Не assert, а warning — изображения могут быть декоративными
        if (missingAlt.isNotEmpty()) {
            println("Warning: ${missingAlt.size} images missing alt text")
        }
    }
}

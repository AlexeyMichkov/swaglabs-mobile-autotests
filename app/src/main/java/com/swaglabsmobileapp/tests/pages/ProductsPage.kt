package com.swaglabsmobileapp.tests.pages

import com.swaglabsmobileapp.tests.drivers.DriverFactory
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.kotlin.Step
import org.openqa.selenium.By
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

class ProductsPage {
    private val driver: AndroidDriver = DriverFactory.getDriver()
    private val wait = WebDriverWait(driver, Duration.ofSeconds(10))

    private val addToCartButton = AppiumBy.accessibilityId("test-ADD TO CART")
    private val removeButton = AppiumBy.accessibilityId("test-REMOVE")
    private val cartIcon = AppiumBy.accessibilityId("test-Cart")
    private val cartContent = AppiumBy.accessibilityId("test-Cart Content")
    private val menuButton = AppiumBy.accessibilityId("test-Menu")
    private val logoutButton = AppiumBy.accessibilityId("test-LOGOUT")

    @Step("Add product to cart: index {productId}")
    fun addToCart(productId: Int) {
        // Ждём загрузки списка товаров: кнопки ADD TO CART видимы и кликабельны
        val buttons: List<WebElement> =
            wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(addToCartButton))
        if (productId !in buttons.indices) {
            throw IllegalArgumentException(
                "No 'ADD TO CART' button with index $productId, found ${buttons.size}"
            )
        }
        val removeCountBefore = driver.findElements(removeButton).size
        buttons[productId].click()
        // Надёжный индикатор добавления (подтверждён в Appium Inspector):
        // кнопка ADD TO CART заменяется на test-REMOVE для этого товара
        wait.until(ExpectedConditions.numberOfElementsToBe(removeButton, removeCountBefore + 1))
    }

    @Step("Open cart")
    fun openCart() {
        wait.until(ExpectedConditions.elementToBeClickable(cartIcon))
        driver.findElement(cartIcon).click()
        // Дожидаемся загрузки экрана корзины (реальный селектор: test-Cart Content)
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartContent))
    }

    @Step("Logout")
    fun logout() {
        wait.until(ExpectedConditions.elementToBeClickable(menuButton))
        driver.findElement(menuButton).click()
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton))
        driver.findElement(logoutButton).click()
    }

    @Step("Check that cart icon is displayed")
    fun isCartIconDisplayed(): Boolean {
        return try {
            driver.findElement(cartIcon).isDisplayed
        } catch (e: Exception) {
            false
        }
    }

    @Step("Get number of REMOVE buttons (items in cart)")
    fun getRemoveButtonsCount(): Int {
        return try {
            driver.findElements(removeButton).size
        } catch (e: Exception) {
            0
        }
    }

    @Step("Get cart badge count")
    fun getCartBadgeCount(): String {
        return try {
            val cartContainer = driver.findElement(cartIcon)
            val badge = cartContainer.findElement(By.className("android.widget.TextView"))
            badge.text.trim()
        } catch (e: Exception) {
            "0"
        }
    }
}

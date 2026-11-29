package com.swaglabsmobileapp.tests.pages

import com.swaglabsmobileapp.tests.drivers.DriverFactory
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.kotlin.Step
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

class CartPage {
    private val driver: AndroidDriver = DriverFactory.getDriver()
    private val wait = WebDriverWait(driver, Duration.ofSeconds(15))

    private val checkoutButton = AppiumBy.accessibilityId("test-CHECKOUT")
    private val removeButton = AppiumBy.accessibilityId("test-REMOVE")
    private val cartTitle = AppiumBy.accessibilityId("test-Cart Content")
    private val cartItem = AppiumBy.accessibilityId("test-Item")

    // Checkout: Your Info (реальные селекторы из Appium Inspector)
    private val checkoutTitle = AppiumBy.accessibilityId("test-Checkout: Your Info")
    private val firstNameInput = AppiumBy.accessibilityId("test-First Name")
    private val lastNameInput = AppiumBy.accessibilityId("test-Last Name")
    private val zipInput = AppiumBy.accessibilityId("test-Zip/Postal Code")
    private val continueButton = AppiumBy.accessibilityId("test-CONTINUE")
    // Checkout: Overview
    private val checkoutOverview = AppiumBy.accessibilityId("test-CHECKOUT: OVERVIEW")

    // Короткое ожидание для проверок «пусто/не пусто», чтобы не ждать 15с на пустой корзине
    private val shortWait = WebDriverWait(driver, Duration.ofSeconds(3))

    @Step("Get cart items count")
    fun getCartItemsCount(): Int {
        // 1) Дождаться загрузки экрана корзины (реальный селектор из Appium Inspector)
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartTitle))
        // 2) Дождаться рендера списка: пока не появится товар — считаем только после стабилизации.
        //    На пустой корзине товаров нет — это валидный результат 0, не ошибка.
        try {
            shortWait.until(ExpectedConditions.presenceOfElementLocated(cartItem))
        } catch (e: Exception) {
            // Пустая корзина — возвращаем 0
        }
        // 3) Считаем товары по надёжному индикатору: кнопка test-REMOVE у каждого товара
        return driver.findElements(removeButton).size
    }

    @Step("Go to checkout")
    fun goToCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton))
        driver.findElement(checkoutButton).click()
    }

    @Step("Check that CHECKOUT button is displayed")
    fun isCheckoutButtonDisplayed(): Boolean {
        return try {
            driver.findElement(checkoutButton).isDisplayed
        } catch (e: Exception) {
            false
        }
    }

    @Step("Check that checkout form is displayed")
    fun isCheckoutFormDisplayed(): Boolean {
        return try {
            // Дождаться появления формы оформления заказа и всех полей
            wait.until(ExpectedConditions.visibilityOfElementLocated(checkoutTitle))
            driver.findElement(firstNameInput).isDisplayed &&
                driver.findElement(lastNameInput).isDisplayed &&
                driver.findElement(zipInput).isDisplayed &&
                driver.findElement(continueButton).isDisplayed
        } catch (e: Exception) {
            false
        }
    }

    @Step("Fill checkout info: firstName={firstName}, lastName={lastName}, zipCode={zipCode}")
    fun fillCheckoutInfo(firstName: String, lastName: String, zipCode: String) {
        // Поля рендерятся на экране checkout; дожидаемся каждого перед вводом
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput)).sendKeys(firstName)
        wait.until(ExpectedConditions.visibilityOfElementLocated(lastNameInput)).sendKeys(lastName)
        wait.until(ExpectedConditions.visibilityOfElementLocated(zipInput)).sendKeys(zipCode)
    }

    @Step("Tap CONTINUE on checkout")
    fun tapContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(continueButton))
        driver.findElement(continueButton).click()
    }

    @Step("Check that checkout overview is displayed")
    fun isCheckoutOverviewDisplayed(): Boolean {
        return try {
            // После CONTINUE открывается CHECKOUT: OVERVIEW
            wait.until(ExpectedConditions.visibilityOfElementLocated(checkoutOverview))
            true
        } catch (e: Exception) {
            false
        }
    }

    @Step("Remove item from cart: index {productId}")
    fun removeItem(productId: Int) {
        // Дожидаемся появления кнопок REMOVE на экране корзины
        val buttons: List<WebElement> = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(removeButton))
        if (productId in buttons.indices) {
            val countBefore = buttons.size
            buttons[productId].click()
            // Дожидаемся исчезновения кнопки REMOVE удалённого товара
            try {
                shortWait.until(ExpectedConditions.numberOfElementsToBe(removeButton, countBefore - 1))
            } catch (e: Exception) {
                // Если не дождались — позволим последующему подсчёту показать реальное состояние
            }
        }
    }
}

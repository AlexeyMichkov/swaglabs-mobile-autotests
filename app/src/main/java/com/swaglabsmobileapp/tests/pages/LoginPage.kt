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

class LoginPage {
    
    private val driver: AndroidDriver = DriverFactory.getDriver()
    private val wait = WebDriverWait(driver, Duration.ofSeconds(10))

    @Step("Open login screen")
    fun open() {
        // Appium уже запустил приложение через capabilities, просто ждём отображения
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            io.appium.java_client.AppiumBy.accessibilityId("test-Username")
        ))
    }
    private val usernameInput = AppiumBy.accessibilityId("test-Username")
    private val passwordInput = AppiumBy.accessibilityId("test-Password")
    private val loginButton = AppiumBy.accessibilityId("test-LOGIN")
    private val errorContainer = AppiumBy.accessibilityId("test-Error message")

    @Step("Login with username: {username}")
    fun login(username: String, password: String) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput))
        driver.findElement(usernameInput).sendKeys(username)
        driver.findElement(passwordInput).sendKeys(password)
        driver.findElement(loginButton).click()
    }

    @Step("Get login error message")
    fun getErrorMessage(): String {
        wait.until(ExpectedConditions.visibilityOfElementLocated(errorContainer))
        val container = driver.findElement(errorContainer)
        val textView: WebElement = container.findElement(By.className("android.widget.TextView"))
        return textView.text
    }

    @Step("Check that LOGIN button is displayed")
    fun isLoginButtonDisplayed(): Boolean {
        return try {
            driver.findElement(loginButton).isDisplayed
        } catch (e: Exception) {
            false
        }
    }

    @Step("Check if products screen is displayed")
    fun isProductsScreenDisplayed(): Boolean {
        return try {
            // Дожидаемся рендера экрана продуктов (меню test-Menu)
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("test-Menu")))
            true
        } catch (e: Exception) {
            false
        }
    }
}

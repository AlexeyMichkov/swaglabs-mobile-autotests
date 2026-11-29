package com.swaglabsmobileapp.tests.ui

import com.swaglabsmobileapp.tests.BaseTest
import com.swaglabsmobileapp.tests.pages.LoginPage
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

@Epic("Swag Labs Mobile")
@Feature("Login")
@Execution(ExecutionMode.CONCURRENT)
class LoginTests : BaseTest() {

    @ParameterizedTest(name = "{0} — expect success: {2}")
    @CsvSource(
        "standard_user, secret_sauce, true",
        "locked_out_user, secret_sauce, false",
        "standard_user, wrong_password, false"
    )
    @Story("Parameterized login")
    fun testLogin(username: String, password: String, expectSuccess: Boolean) {
        val loginPage = LoginPage()
        loginPage.login(username, password)

        if (expectSuccess) {
            // Успешный вход — проверяем, что открылся экран продуктов
            assertTrue(loginPage.isProductsScreenDisplayed(), "Should navigate to products screen")
        } else {
            // Неудачный вход — проверяем сообщение об ошибке
            val error = loginPage.getErrorMessage()
            assertTrue(error.isNotEmpty(), "Error message should not be empty")
        }
    }
}

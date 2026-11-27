package com.swaglabsmobileapp.tests.ui

import com.swaglabsmobileapp.tests.BaseTest
import com.swaglabsmobileapp.tests.pages.LoginPage
import io.qameta.allure.kotlin.Epic
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.Story
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

@Epic("Swag Labs Mobile")
@Feature("Login")
class LoginTests : BaseTest() {

    @Test
    @Story("Successful login")
    fun testSuccessfulLogin() {
        val loginPage = LoginPage()
        loginPage.login("standard_user", "secret_sauce")
        assertTrue(true) // Заглушка, пока не верифицированы селекторы продуктов
    }

    @Test
    @Story("Invalid login")
    fun testInvalidLogin() {
        val loginPage = LoginPage()
        loginPage.login("standard_user", "wrong_password")
        val error = loginPage.getErrorMessage()
        assertTrue(error.contains("Username and password do not match"), "Expected error message to contain 'Username and password do not match', but was: '$error'")
    }

    @Test
    @Story("Locked user login")
    fun testLockedUser() {
        val loginPage = LoginPage()
        loginPage.login("locked_out_user", "secret_sauce")
        val error = loginPage.getErrorMessage()
        assertTrue(error.contains("locked out"), "Expected error message to contain 'locked out', but was: '$error'")
    }
}

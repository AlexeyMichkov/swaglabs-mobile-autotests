package com.swaglabsmobileapp.tests

import com.swaglabsmobileapp.tests.drivers.DriverFactory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach

abstract class BaseTest {
    @BeforeEach
    fun setUp() {
        DriverFactory.createAndroidDriver()
    }

    @AfterEach
    fun tearDown() {
        DriverFactory.quitDriver()
    }
}

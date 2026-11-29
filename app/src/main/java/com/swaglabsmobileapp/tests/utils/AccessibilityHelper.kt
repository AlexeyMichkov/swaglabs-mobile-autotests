package com.swaglabsmobileapp.tests.utils

import com.swaglabsmobileapp.tests.drivers.DriverFactory
import io.qameta.allure.Allure
import org.openqa.selenium.By

object AccessibilityHelper {

    fun checkContentDescExists(selector: String, expectedDesc: String): Boolean {
        return try {
            val driver = DriverFactory.getDriver()
            val element = driver.findElement(By.xpath("//*[@content-desc='$expectedDesc']"))
            val isDisplayed = element.isDisplayed
            Allure.addAttachment(
                "Accessibility: $expectedDesc",
                "text/plain",
                "Element with content-desc '$expectedDesc' exists and is displayed: $isDisplayed"
            )
            isDisplayed
        } catch (e: Exception) {
            Allure.addAttachment(
                "Accessibility: $expectedDesc",
                "text/plain",
                "FAIL: Element with content-desc '$expectedDesc' not found"
            )
            false
        }
    }

    fun checkAllImagesHaveAltText(): List<String> {
        val driver = DriverFactory.getDriver()
        val images = driver.findElements(By.className("android.widget.ImageView"))
        val missingAlt = mutableListOf<String>()

        images.forEachIndexed { index, img ->
            val contentDesc = img.getAttribute("content-desc")
            if (contentDesc.isNullOrBlank()) {
                missingAlt.add("ImageView[$index] has no content-desc")
            }
        }

        if (missingAlt.isNotEmpty()) {
            Allure.addAttachment(
                "Accessibility: Missing alt text",
                "text/plain",
                missingAlt.joinToString("\n")
            )
        }

        return missingAlt
    }
}

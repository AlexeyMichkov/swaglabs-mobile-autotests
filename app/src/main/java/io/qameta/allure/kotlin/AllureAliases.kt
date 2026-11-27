package io.qameta.allure.kotlin

// Thin aliases so that Kotlin code can use `io.qameta.allure.kotlin.*` names,
// while the actual processing is done by the `io.qameta.allure:allure-junit5`
// integration, which reads the underlying `io.qameta.allure.*` annotations.

typealias Step = io.qameta.allure.Step
typealias Epic = io.qameta.allure.Epic
typealias Feature = io.qameta.allure.Feature
typealias Story = io.qameta.allure.Story

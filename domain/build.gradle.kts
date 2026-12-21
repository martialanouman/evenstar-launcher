plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-test-fixtures`
    alias(libs.plugins.ktlint)
}

kotlin { jvmToolchain(21) }

dependencies {
    testImplementation(libs.junit)
}

plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-test-fixtures`
    alias(libs.plugins.ktlint)
    alias(libs.plugins.android.lint)
}

kotlin { jvmToolchain(21) }

dependencies {
    testImplementation(libs.junit)
}

plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.android") version "2.3.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.21" apply false
    // Keep the KSP version used in the CSC 402 Lecture 10 build guide.
    id("com.google.devtools.ksp") version "2.3.7" apply false
}

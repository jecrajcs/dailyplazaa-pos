plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.androidx.room) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.firebase.perf) apply false
}

// Ensure KSP's registered output classes directory exists before kotlinc runs so
// Gradle 9 / Kotlin 2.2 does not emit "Specified Dependency Does Not Exist" warnings
// when KSP processors (e.g., Hilt) only emit Java/Kotlin sources and no raw .class files.
subprojects {
    pluginManager.withPlugin("com.google.devtools.ksp") {
        val kspDebugClassesDir = layout.buildDirectory.dir("generated/ksp/debug/classes")
        val kspReleaseClassesDir = layout.buildDirectory.dir("generated/ksp/release/classes")
        tasks.configureEach {
            when (name) {
                "compileDebugKotlin",
                "compileDebugUnitTestKotlin",
                "compileDebugAndroidTestKotlin",
                -> doFirst { kspDebugClassesDir.get().asFile.mkdirs() }

                "compileReleaseKotlin",
                "compileReleaseUnitTestKotlin",
                -> doFirst { kspReleaseClassesDir.get().asFile.mkdirs() }
            }
        }
    }
}

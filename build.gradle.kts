import org.gradle.api.tasks.Delete

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
}

allprojects {
    configurations {
        all {
            resolutionStrategy {
                // failOnVersionConflict() removed to allow automatic highest-version resolution
            }
        }
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
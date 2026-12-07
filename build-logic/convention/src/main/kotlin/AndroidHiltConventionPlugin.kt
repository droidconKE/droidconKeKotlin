/* Copyright 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


import com.android254.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("dagger.hilt.android.plugin")
                apply("com.google.devtools.ksp")
            }

            // Dagger/Hilt's transitive kotlin-metadata-jvm lags behind newer Kotlin minor releases.
            // Align it with the project's Kotlin version wherever an annotation processor pulls it in.
            val kotlinVersion = libs.findVersion("kotlin").get().requiredVersion
            configurations.configureEach {
                resolutionStrategy.eachDependency {
                    if (requested.group == "org.jetbrains.kotlin" && requested.name == "kotlin-metadata-jvm") {
                        useVersion(kotlinVersion)
                        because("Hilt's bundled kotlin-metadata-jvm lags behind Kotlin $kotlinVersion")
                    }
                }
            }

            dependencies {
                "implementation"(libs.findLibrary("android.hilt").get())
                "implementation"(libs.findLibrary("android.hilt.navigation.compose").get())
                "implementation"(libs.findLibrary("hilt.work").get())
                "implementation"(libs.findLibrary("hilt.common").get())
                "ksp"(libs.findLibrary("android.hilt.androidx.compiler").get())
                "ksp"(libs.findLibrary("android.hilt.compiler").get())
                "kspAndroidTest"(libs.findLibrary("android.hilt.compiler").get())
                "kspTest"(libs.findLibrary("android.hilt.compiler").get())
                "androidTestImplementation"(libs.findLibrary("android.hilt.testing").get())
                "testImplementation"(libs.findLibrary("android.hilt.compiler").get())
            }
        }
    }
}
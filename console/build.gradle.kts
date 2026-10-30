import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.lang.System

plugins {
    kotlin("jvm")
    application
}

application {
    mainClass.set("com.example.guesstheword.TextInterfaceKt")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

sourceSets {
    main {
        kotlin.srcDir("../app/src/main/java")
    }
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

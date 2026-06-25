// Cyber Expert — Loyiha darajasidagi build konfiguratsiyasi
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Bu classpath app/build.gradle.kts ichida shartli "apply(plugin=...)" ishlashi uchun kerak.
        // google-services.json haqiqiy bo'lmasa ham, classpath mavjudligi xato chiqarmaydi —
        // plugin shunchaki ishlatilmaydi (apply qilinmaydi).
        classpath("com.google.gms:google-services:4.4.2")
    }
}

plugins {
    id("com.android.application") version "8.5.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}

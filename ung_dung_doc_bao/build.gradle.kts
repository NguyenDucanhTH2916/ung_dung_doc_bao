// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // XÓA dòng alias(libs.plugins.android.library) bị lỗi đi

    // Thêm dòng này để định nghĩa Kotlin cho toàn dự án
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}
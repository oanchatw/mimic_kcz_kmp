// 此 root build 不宣告任何 source — 只 register plugins 給 sub-projects 用。
// 真正的 source 全部在 :composeApp。
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
}

package io.github.lovkem1.okk.core.xposed

/**
 * 兼容占位：OKK 实际使用 PublicConfigStore 读写配置，此类不参与真实读写。
 * 保留仅为兼容历史代码引用；API 102 下不依赖框架 XSharedPreferences。
 */
class XSharedPreferences(
    @Suppress("UNUSED_PARAMETER") private val packageName: String,
    @Suppress("UNUSED_PARAMETER") private val prefFileName: String
) {
    fun reload(): Boolean = false
    fun contains(key: String): Boolean = false
    fun getBoolean(key: String, defValue: Boolean): Boolean = defValue
    fun getString(key: String, defValue: String?): String? = defValue
    fun getFloat(key: String, defValue: Float): Float = defValue
    fun getInt(key: String, defValue: Int): Int = defValue
}

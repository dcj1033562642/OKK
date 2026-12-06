package io.github.lovkem1.okk.core.compat

/**
 * 暂不适配的功能清单。
 *
 * 微信 8.0.80 上主题壁纸、存储重定向与虚拟定位尚未真正生效（壁纸只能铺一层、
 * 保存入口换成 ExportFileUtil 后的重定向仍在验证中、定位改写后微信位置页仍显示
 * 真实地址）。为了避免用户以为「打开了却没反应」，这里统一标记为暂停：
 * 设置页置灰、点击给提示、对应 hook 也不安装。
 *
 * 解除某个功能时，只需把它的 key 从 [KEYS] 里删掉（UI 与 hook 会同时恢复）。
 */
object FeatureSuspend {
    /** 点击置灰项时的统一提示 */
    const val HINT = "饼需慢慢画"

    /** 状态页 / 首屏加载时的辅助说明 */
    const val LOADING_HINT = "功能适配中"

    /**
     * 是否在启动页展示「功能适配中」浮层。
     * 用户要求先关掉：默认 false；需要时改回 true 即可，浮层实现仍在 SplashAdaptHint。
     */
    const val SPLASH_HINT_ENABLED = false

    val KEYS: Set<String> = setOf(
        "theme_wallpaper_enabled",
        "download_redirect_enabled",
        "virtual_location_enabled"
    )

    fun contains(key: String?): Boolean = key != null && key in KEYS
}

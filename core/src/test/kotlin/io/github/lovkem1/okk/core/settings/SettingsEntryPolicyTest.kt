package io.github.lovkem1.okk.core.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsEntryPolicyTest {
    @Test
    fun `matches modern and legacy wechat settings pages`() {
        assertTrue(
            SettingsEntryPolicy.shouldInjectInto(
                "com.tencent.mm.plugin.setting.ui.setting_new.MainSettingsUI"
            )
        )
        assertTrue(
            SettingsEntryPolicy.shouldInjectInto(
                "com.tencent.mm.plugin.setting.ui.setting.SettingsUI"
            )
        )
    }

    @Test
    fun `rejects unrelated wechat pages`() {
        assertFalse(SettingsEntryPolicy.shouldInjectInto("com.tencent.mm.ui.LauncherUI"))
        assertFalse(SettingsEntryPolicy.shouldInjectInto("com.tencent.mm.ui.chatting.ChattingUI"))
    }

    @Test
    fun `exposes stable entry text`() {
        assertEquals("abc_module_settings_entry", SettingsEntryPolicy.entryKey)
        // 1.2.63 起品牌更名为 Lokk（commit 0d8b1d6），副标题留空由设置页 UI 自行决定
        assertEquals("Lokk", SettingsEntryPolicy.entryTitle)
        assertEquals("", SettingsEntryPolicy.entrySubtitle)
    }
}

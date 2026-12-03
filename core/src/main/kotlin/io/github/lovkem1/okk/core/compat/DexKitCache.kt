package io.github.lovkem1.okk.core.compat

import android.content.Context
import android.util.Log
import io.github.lovkem1.okk.core.xposed.XposedBridge
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

object DexKitCache {
    private const val TAG = "OKK-DexKitCache"
    @Volatile private var isLoaded = false
    private val cacheMap = ConcurrentHashMap<String, String>()
    @Volatile private var cacheFile: File? = null

    private fun ensureLoaded(context: Context) {
        if (isLoaded) return
        synchronized(this) {
            if (isLoaded) return
            val ver = WeChatVersion.resolve(context)
            val dir = File("/storage/emulated/0/Android/media/com.tencent.mm/OKK")
            if (!dir.exists()) dir.mkdirs()
            cacheFile = File(dir, "dexkit_cache_${ver.versionCode}.json")
            if (cacheFile?.exists() == true) {
                runCatching {
                    val json = JSONObject(cacheFile!!.readText())
                    json.keys().forEach { k ->
                        cacheMap[k] = json.getString(k)
                    }
                    xlog("loaded ${cacheMap.size} entries for v${ver.versionCode}")
                }.onFailure { xlog("load err: $it") }
            }
            isLoaded = true
        }
    }

    @Synchronized
    private fun save() {
        val file = cacheFile ?: return
        val tmp = File(file.parentFile, file.name + ".tmp")
        runCatching {
            val json = JSONObject()
            cacheMap.forEach { (k, v) -> json.put(k, v) }
            tmp.writeText(json.toString())
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
        }
    }

    fun get(context: Context, key: String): String? {
        ensureLoaded(context)
        return cacheMap[key]
    }

    fun put(context: Context, key: String, value: String) {
        ensureLoaded(context)
        if (cacheMap[key] != value) {
            cacheMap[key] = value
            save()
        }
    }

    /** 值为 null 时不缓存（避免瞬时失败被永久固化），并清除旧的负结果。 */
    fun putNullable(context: Context, key: String, value: String?) {
        ensureLoaded(context)
        if (value == null) {
            if (cacheMap.remove(key) != null) save()
        } else {
            put(context, key, value)
        }
    }

    fun getList(context: Context, key: String): List<String>? {
        val str = get(context, key) ?: return null
        if (str == "EMPTY") return emptyList()
        return str.split(",").filter { it.isNotBlank() }
    }

    fun putList(context: Context, key: String, list: List<String>) {
        // 负结果不落盘：一次瞬时失败（native 未就绪）不应永久毒化该版本缓存。
        if (list.isEmpty()) {
            cacheMap.remove(key)
            return
        }
        put(context, key, list.joinToString(","))
    }

    private fun xlog(msg: String) {
        Log.i(TAG, msg)
        runCatching { XposedBridge.log("[$TAG] $msg") }
    }
}

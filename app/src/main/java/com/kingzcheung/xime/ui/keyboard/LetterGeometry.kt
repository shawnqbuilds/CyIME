package com.kingzcheung.xime.ui.keyboard

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Rect
import com.kingzcheung.xime.keyboard.LetterKeyRect
import com.kingzcheung.xime.keyboard.encodeLetterNeighbors

/** Main-thread layout collector. Only immutable encoded maps cross into the input queue. */
class LetterGeometry(private val publish: (String) -> Unit) {
    private val keys = mutableMapOf<Char, LetterKeyRect>()
    fun place(text: String, rect: Rect) {
        val key = glideKey(text) ?: return
        val measured = LetterKeyRect(rect.left, rect.top, rect.width, rect.height)
        if (keys.put(key, measured) != measured) publish(encodeLetterNeighbors(keys))
    }

    /** 当前各字母键的根坐标矩形（滑行识别用）。 */
    fun snapshot(): Map<Char, LetterKeyRect> = keys.toMap()

    /**
     * 滑行认得的键：26 个字母，加上分号 —— 微软、搜狗双拼把 ing 放在分号键上
     * （#700：滑行时分号不参与识别，经常、情况这类词滑不出来）。
     * 中文标点键面写的是全角「；」（SemicolonShiftKey.semicolonKeyLabel），全半角都认成同一个键。
     */
    private fun glideKey(text: String): Char? = when (val c = text.lowercase().singleOrNull()) {
        null -> null
        in 'a'..'z' -> c
        ';', '；' -> ';'
        else -> null
    }
}

val LocalLetterGeometry = staticCompositionLocalOf<LetterGeometry?> { null }

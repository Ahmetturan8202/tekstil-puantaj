package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Sayı kutularında yazarken binlik nokta gösterir (1000 → 1.000, 12500,5 → 12.500,5).
 * Kutunun gerçek değeri değişmez; yalnızca görünüm biçimlenir.
 * Ondalık ayırıcı olarak "." ya da "," yazılabilir, ekranda "," görünür.
 */
object ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val sepIdx = raw.indexOfFirst { it == '.' || it == ',' }
        val intLen = if (sepIdx < 0) raw.length else sepIdx

        val out = StringBuilder()
        // origToTrans[i] = dönüştürülmüş metindeki konum (i: orijinal imleç konumu, 0..raw.length)
        val origToTrans = IntArray(raw.length + 1)
        for (i in 0 until raw.length) {
            if (i in 1 until intLen && (intLen - i) % 3 == 0) out.append('.')
            origToTrans[i] = out.length
            val ch = raw[i]
            out.append(if (i == sepIdx) ',' else ch)
        }
        origToTrans[raw.length] = out.length

        val transLen = out.length
        val transToOrig = IntArray(transLen + 1)
        var o = 0
        for (t in 0..transLen) {
            while (o < raw.length && origToTrans[o + 1] <= t) o++
            transToOrig[t] = o
        }

        return TransformedText(
            AnnotatedString(out.toString()),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = origToTrans[offset.coerceIn(0, raw.length)]
                override fun transformedToOriginal(offset: Int): Int = transToOrig[offset.coerceIn(0, transLen)]
            }
        )
    }
}

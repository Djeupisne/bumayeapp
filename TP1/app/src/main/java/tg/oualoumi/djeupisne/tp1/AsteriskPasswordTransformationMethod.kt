package tg.oualoumi.djeupisne.tp1

import android.text.method.PasswordTransformationMethod
import android.view.View

class AsteriskPasswordTransformationMethod : PasswordTransformationMethod() {
    override fun getTransformation(source: CharSequence?, view: View?): CharSequence {
        return object : CharSequence {
            override val length: Int
                get() = source?.length ?: 0

            override fun get(index: Int): Char {
                return '*'
            }

            override fun subSequence(startIndex: Int, endIndex: Int): CharSequence {
                val builder = StringBuilder()
                for (i in startIndex until endIndex) {
                    builder.append('*')
                }
                return builder.toString()
            }
        }
    }
}
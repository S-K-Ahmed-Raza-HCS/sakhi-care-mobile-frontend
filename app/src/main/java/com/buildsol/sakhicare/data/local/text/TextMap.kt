package com.buildsol.sakhicare.data.local.text

import com.buildsol.sakhicare.data.remote.dto.uiText.TextDto

class TextMap {

    private val textMap = mutableMapOf<String, String>()

    fun update(
        texts: Map<String, TextDto>
    ) {
        textMap.clear()
        texts.forEach { (key, text) ->
            if (text.isActive) {
                textMap[key] = text.value
            }
        }
    }

    fun get(key: String): String? {
        return textMap[key]
    }

    fun getOrDefault(
        key: String,
        default: String = ""
    ): String {
        return textMap[key] ?: default
    }

    fun clear() {
        textMap.clear()
    }

    fun isEmpty(): Boolean {
        return textMap.isEmpty()
    }
}
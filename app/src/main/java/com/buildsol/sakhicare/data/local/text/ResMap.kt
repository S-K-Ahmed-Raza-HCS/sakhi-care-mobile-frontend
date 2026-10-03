package com.buildsol.sakhicare.data.local.text

import com.buildsol.sakhicare.data.remote.dto.uiText.ResDto

class ResMap {

    private val textMap = mutableMapOf<String, String>()
    private val imageMap = mutableMapOf<String, String>()

    fun update(
        resources: Map<String, ResDto>
    ) {
        textMap.clear()
        imageMap.clear()
        resources.forEach { (key, res) ->
            if (res.isActive) {
                if (res.isImageUrl) {
                    imageMap[key] = res.value
                } else {
                    textMap[key] = res.value
                }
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

    fun getOrDefaultImages(
        key: String,
        default: String = ""
    ): String {
        return imageMap[key] ?: default
    }

    fun clear() {
        textMap.clear()
    }

    fun isEmpty(): Boolean {
        return textMap.isEmpty()
    }
}
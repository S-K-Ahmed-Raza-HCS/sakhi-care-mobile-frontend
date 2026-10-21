package com.buildsol.sakhicare.data.local.text

import com.buildsol.sakhicare.data.remote.dto.uiText.ResDto

class ResMap {

    private val textMap = mutableMapOf<String, String>()


    fun update(
        resources: Map<String, ResDto>
    ) {
        textMap.clear()
        resources.forEach { (key, res) ->
            if (res.isActive) {
                textMap[key] = res.value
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
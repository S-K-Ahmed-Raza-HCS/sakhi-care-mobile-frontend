package com.buildsol.sakhicare.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath


fun DataStore(context: Context): DataStore<Preferences>{
    return PreferenceDataStoreFactory.createWithPath(
        produceFile = {context.filesDir.resolve(DATA_STORE_FILE_NAME).absolutePath.toPath()}
    )

}
internal const val DATA_STORE_FILE_NAME = "sakhicare.preferences_pb"


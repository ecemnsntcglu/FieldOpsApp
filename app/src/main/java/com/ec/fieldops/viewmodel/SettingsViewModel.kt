package com.ec.fieldops.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.repository.FopsRepository
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: FopsRepository
) : ViewModel() {

    private val _messageEvent = MutableSharedFlow<String>()
    val messageEvent = _messageEvent.asSharedFlow()

    // tüm veriyi sıfırladik
    fun clearAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearAllTasks() // Toplu silme
            _messageEvent.emit("Tüm veriler sıfırlandı.")
            onComplete()
        }
    }

    // export icin, disari aktariyor
    fun getBackupData(onDataReady: (String) -> Unit) {
        viewModelScope.launch {
            val tasks = repository.getAllTasks().first()
            val jsonString = Gson().toJson(tasks)
            onDataReady(jsonString)
            // 💡 E10: Export başarılı mesajı
            _messageEvent.emit("Veriler başarıyla dışa aktarıldı.")
        }
    }

    //disardan jsoni alip yukler
    fun importData(jsonString: String) {
        viewModelScope.launch {
            try {
                // json dogrulama
                val type = object : TypeToken<List<Task>>() {}.type
                val importedTasks: List<Task> = Gson().fromJson(jsonString, type)

                if (importedTasks.isEmpty()) throw Exception("Boş dosya")

                repository.clearAllTasks()
                importedTasks.forEach { repository.insertTask(it) }

                // basarili mesaji
                _messageEvent.emit("Veriler başarıyla içeri aktarıldı.")
            } catch (e: Exception) {
                // hata varssa bildirim
                _messageEvent.emit("Hata: Geçersiz dosya formatı!")
                Log.e("IMPORT_ERROR", e.message.toString())
            }
        }
    }
}
package com.io.github.com.ralvanos.mydose.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.io.github.com.ralvanos.mydose.data.DatabaseProvider
import com.io.github.com.ralvanos.mydose.data.DoseLogEntity
import com.io.github.com.ralvanos.mydose.data.DoseRepository
import com.io.github.com.ralvanos.mydose.stats.StatsCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DoseViewModel(application: Application) : AndroidViewModel(application) {
    private val repo =
        DoseRepository(DatabaseProvider.get(application).doseDao())

    val logs =
        repo.observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentDoseNames = logs.map { list ->
        list.groupBy { it.name }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .map { it.first }
            .take(8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats = logs.map { list ->
        StatsCalculator.calculateStats(list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val chartData = logs.map { list ->
        StatsCalculator.calculateChartData(list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun addDose(
        name: String,
        amount: String,
        unit: String,
        takenAtMillis: Long,
        note: String,
        onDone: (Long) -> Unit = {},
    ) {
        viewModelScope.launch {
            val id = repo.insert(name, amount, unit, takenAtMillis, note)
            onDone(id)
        }
    }

    fun updateDose(entity: DoseLogEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.update(entity)
            onDone()
        }
    }

    fun deleteDose(entity: DoseLogEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.delete(entity)
            onDone()
        }
    }

    fun loadDose(id: Long, onLoaded: (DoseLogEntity?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val entity = repo.getById(id)
            withContext(Dispatchers.Main) { onLoaded(entity) }
        }
    }
}

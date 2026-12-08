package com.example.ternaku.data.repository

import com.example.ternaku.data.remote.ApiService
import com.example.ternaku.data.remote.dto.HewanDto
import com.example.ternaku.data.remote.dto.HewanRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Repository hewan. Cache StateFlow di sini membuat semua layar (list, detail, form)
 * otomatis ter-update setelah create, update, atau delete.
 */
class HewanRepository(private val api: ApiService) {

    private val _hewanList = MutableStateFlow<List<HewanDto>>(emptyList())
    val hewanList: StateFlow<List<HewanDto>> = _hewanList.asStateFlow()

    /** Aliran satu hewan yang ikut berubah bila cache diperbarui. */
    fun observeById(id: Int): Flow<HewanDto?> =
        _hewanList.map { list -> list.firstOrNull { it.id == id } }

    suspend fun fetchAll(): Resource<List<HewanDto>> {
        val result = safeApiCall { api.getAllHewan() }.flatMap { it.toResource() }
        if (result is Resource.Success) _hewanList.value = result.data
        return result
    }

    suspend fun fetchById(id: Int): Resource<HewanDto> {
        val result = safeApiCall { api.getHewanById(id) }.flatMap { it.toResource() }
        if (result is Resource.Success) upsert(result.data)
        return result
    }

    suspend fun create(request: HewanRequest): Resource<HewanDto> {
        val result = safeApiCall { api.createHewan(request) }.flatMap { it.toResource() }
        if (result is Resource.Success) _hewanList.update { listOf(result.data) + it }
        return result
    }

    suspend fun update(id: Int, request: HewanRequest): Resource<HewanDto> {
        val result = safeApiCall { api.updateHewan(id, request) }.flatMap { it.toResource() }
        if (result is Resource.Success) upsert(result.data)
        return result
    }

    suspend fun delete(id: Int): Resource<Unit> {
        val result = safeApiCall { api.deleteHewan(id) }.map { Unit }
        if (result is Resource.Success) _hewanList.update { list -> list.filterNot { it.id == id } }
        return result
    }

    private fun upsert(hewan: HewanDto) {
        _hewanList.update { list ->
            if (list.any { it.id == hewan.id }) {
                list.map { if (it.id == hewan.id) hewan else it }
            } else {
                listOf(hewan) + list
            }
        }
    }
}

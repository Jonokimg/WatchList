package com.example.assignment3.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.assignment3.data.MediaModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MediaViewModel : ViewModel() {

    companion object {
        private const val TAG = "MediaViewModel"
    }

    private val db = FirebaseFirestore.getInstance()
    private val collectionRef = db.collection("media")

    // All items — HomeFragment observes this
    private val _mediaList = MutableLiveData<List<MediaModel>>()
    val mediaList: LiveData<List<MediaModel>> = _mediaList

    // Active filter chip selection — "All", "Plan to Watch", "In Progress", "Completed"
    private val _activeFilter = MutableLiveData("All")
    val activeFilter: LiveData<String> = _activeFilter

    // Filtered list derived from _mediaList + _activeFilter
    private val _filteredList = MutableLiveData<List<MediaModel>>()
    val filteredList: LiveData<List<MediaModel>> = _filteredList

    // Single item for DetailFragment
    private val _selectedItem = MutableLiveData<MediaModel?>()
    val selectedItem: LiveData<MediaModel?> = _selectedItem

    // Operation feedback
    private val _operationStatus = MutableLiveData<String?>()
    val operationStatus: LiveData<String?> = _operationStatus

    private var listenerRegistration: ListenerRegistration? = null

    init {
        startListening()
    }

    // ── Real-time Firestore snapshot listener ──────────────────────────────
    private fun startListening() {
        Log.d(TAG, "Registering active snapshot listener on collection: 'media' ordered by 'addedAt'")
        listenerRegistration = collectionRef
            .orderBy("addedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val items = snapshot.toObjects(MediaModel::class.java)
                _mediaList.value = items
                applyFilter(items, _activeFilter.value ?: "All")
            }
    }

    // ── Filter ─────────────────────────────────────────────────────────────
    fun setFilter(filter: String) {
        Log.i(TAG, "Changing active UI filter selection state to: '$filter'")
        _activeFilter.value = filter
        applyFilter(_mediaList.value ?: emptyList(), filter)
    }

    private fun applyFilter(items: List<MediaModel>, filter: String) {
        _filteredList.value = if (filter == "All") items
        else items.filter { it.status == filter }
    }

    // ── CRUD ───────────────────────────────────────────────────────────────
    fun addMedia(item: MediaModel) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                collectionRef.add(item).await()
                Log.d("MediaViewModel", "Firestore Update SUCCESS for ID: ${item.id}")
                _operationStatus.postValue("Added successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Database error: Failed to apply target update on Firestore Document: ${item.id}", e)
                _operationStatus.postValue("Error: ${e.message}")
            }
        }
    }

    fun updateMedia(item: MediaModel) {
        if (item.id.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                collectionRef.document(item.id).set(item).await()
                Log.d(TAG, "Firestore edit action completed successfully")
                _operationStatus.postValue("Updated successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Database error: Failed to apply target update")
                _operationStatus.postValue("Error: ${e.message}")
            }
        }
    }

    fun deleteMedia(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                collectionRef.document(id).delete().await()
                Log.d(TAG, "Firestore deletion action completed successfully")
                _operationStatus.postValue("Deleted")
            } catch (e: Exception) {
                Log.e(TAG, "Database error: Failed to process deletion")
                _operationStatus.postValue("Error: ${e.message}")
            }
        }
    }

    fun selectItem(item: MediaModel) {
        _selectedItem.value = item
    }

    fun clearStatus() {
        _operationStatus.value = null
    }

    // ── Stats helpers for ProfileFragment ──────────────────────────────────
    fun getTotalCount(): Int = _mediaList.value?.size ?: 0
    fun getCompletedCount(): Int = _mediaList.value?.count { it.status == "Completed" } ?: 0
    fun getInProgressCount(): Int = _mediaList.value?.count { it.status == "In Progress" } ?: 0
    fun getPlanCount(): Int = _mediaList.value?.count { it.status == "Plan to Watch" } ?: 0

    fun getAverageRating(): Float {
        val rated = _mediaList.value?.filter { it.rating > 0 } ?: return 0f
        return if (rated.isEmpty()) 0f else rated.map { it.rating }.average().toFloat()
    }

    fun getTopGenre(): String {
        return _mediaList.value
            ?.filter { it.genre.isNotBlank() }
            ?.groupBy { it.genre }
            ?.maxByOrNull { it.value.size }
            ?.key ?: "—"
    }

    fun getGenreCounts(): Map<String, Int> {
        return _mediaList.value
            ?.filter { it.genre.isNotBlank() }
            ?.groupBy { it.genre }
            ?.mapValues { it.value.size }
            ?.entries
            ?.sortedByDescending { it.value }
            ?.take(4)
            ?.associate { it.key to it.value }
            ?: emptyMap()
    }

    override fun onCleared() {
        Log.i(TAG, "MediaViewModel scope clean sequence initiated")
        super.onCleared()
        listenerRegistration?.remove()
    }
}
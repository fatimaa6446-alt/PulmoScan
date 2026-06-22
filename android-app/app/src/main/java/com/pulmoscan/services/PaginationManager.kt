package com.pulmoscan.services

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

data class PaginationState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = true,
    val currentPage: Int = 0,
    val pageSize: Int = 20,
    val totalItems: Int = 0
)

interface IPaginationManager<T> {
    suspend fun loadNextPage(): Boolean
    suspend fun loadPreviousPage(): Boolean
    suspend fun refreshData(): Boolean
    suspend fun loadPage(pageNumber: Int): Boolean
    fun getState(): StateFlow<PaginationState<T>>
    suspend fun reset()
}

class FirestorePaginationManager<T>(
    private val firestore: FirebaseFirestore,
    private val collectionPath: String,
    private val modelClass: Class<T>,
    private val pageSize: Int = 20,
    private val sortBy: String? = null,
    private val descending: Boolean = true
) : IPaginationManager<T> {

    private val _state = MutableStateFlow(PaginationState<T>(pageSize = pageSize))
    override fun getState(): StateFlow<PaginationState<T>> = _state

    private var lastDocument: com.google.firebase.firestore.DocumentSnapshot? = null
    private var firstDocumentOfPage: com.google.firebase.firestore.DocumentSnapshot? = null

    override suspend fun loadNextPage(): Boolean {
        return try {
            _state.value = _state.value.copy(isLoading = true)

            val query = buildQuery()
                .limit((pageSize + 1).toLong())

            val startQuery = if (lastDocument != null) {
                query.startAfter(lastDocument!!)
            } else {
                query
            }

            val snapshot = startQuery.get().await()
            val documents = snapshot.documents

            val items = documents
                .take(pageSize)
                .mapNotNull { it.toObject(modelClass) }

            lastDocument = documents.lastOrNull()
            firstDocumentOfPage = documents.firstOrNull()

            _state.value = _state.value.copy(
                items = _state.value.items + items,
                isLoading = false,
                currentPage = _state.value.currentPage + 1,
                hasMore = documents.size > pageSize,
                error = null
            )

            true
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                error = e.message ?: "Failed to load page"
            )
            false
        }
    }

    override suspend fun loadPreviousPage(): Boolean {
        return try {
            if (_state.value.currentPage <= 0) return false

            _state.value = _state.value.copy(isLoading = true)

            val query = buildQuery().limit(pageSize.toLong())

            val snapshot = query.get().await()
            val documents = snapshot.documents

            val items = documents.mapNotNull { it.toObject(modelClass) }

            _state.value = _state.value.copy(
                items = items,
                isLoading = false,
                currentPage = (_state.value.currentPage - 1).coerceAtLeast(0),
                hasMore = true,
                error = null
            )

            true
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                error = e.message ?: "Failed to load previous page"
            )
            false
        }
    }

    override suspend fun loadPage(pageNumber: Int): Boolean {
        return try {
            _state.value = _state.value.copy(isLoading = true)

            val offset = pageNumber * pageSize

            var query: Query = firestore.collection(collectionPath)

            if (sortBy != null) {
                query = if (descending) {
                    query.orderBy(sortBy, Query.Direction.DESCENDING)
                } else {
                    query.orderBy(sortBy, Query.Direction.ASCENDING)
                }
            }

            val snapshot = query
                .offset(offset)
                .limit((pageSize + 1).toLong())
                .get()
                .await()

            val documents = snapshot.documents
            val items = documents
                .take(pageSize)
                .mapNotNull { it.toObject(modelClass) }

            lastDocument = documents.lastOrNull()

            _state.value = _state.value.copy(
                items = items,
                isLoading = false,
                currentPage = pageNumber,
                hasMore = documents.size > pageSize,
                error = null
            )

            true
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                error = e.message ?: "Failed to load page"
            )
            false
        }
    }

    override suspend fun refreshData(): Boolean {
        return try {
            _state.value = _state.value.copy(isLoading = true)
            lastDocument = null
            firstDocumentOfPage = null

            val snapshot = buildQuery()
                .limit(pageSize.toLong())
                .get()
                .await()

            val items = snapshot.documents.mapNotNull { it.toObject(modelClass) }
            lastDocument = snapshot.documents.lastOrNull()

            _state.value = _state.value.copy(
                items = items,
                isLoading = false,
                currentPage = 0,
                hasMore = snapshot.documents.size >= pageSize,
                error = null
            )

            true
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                error = e.message ?: "Failed to refresh data"
            )
            false
        }
    }

    override suspend fun reset() {
        _state.value = PaginationState(pageSize = pageSize)
        lastDocument = null
        firstDocumentOfPage = null
    }

    private fun buildQuery(): Query {
        var query: Query = firestore.collection(collectionPath)

        if (sortBy != null) {
            query = if (descending) {
                query.orderBy(sortBy, Query.Direction.DESCENDING)
            } else {
                query.orderBy(sortBy, Query.Direction.ASCENDING)
            }
        }

        return query
    }
}

// Generic pagination helper for lists in memory
class InMemoryPaginationManager<T>(
    private val items: List<T>,
    private val pageSize: Int = 20
) : IPaginationManager<T> {

    private val _state = MutableStateFlow(PaginationState<T>(pageSize = pageSize))
    override fun getState(): StateFlow<PaginationState<T>> = _state

    init {
        _state.value = _state.value.copy(
            totalItems = items.size,
            hasMore = items.size > pageSize
        )
    }

    override suspend fun loadNextPage(): Boolean {
        val nextPage = _state.value.currentPage + 1
        return loadPage(nextPage)
    }

    override suspend fun loadPreviousPage(): Boolean {
        val prevPage = (_state.value.currentPage - 1).coerceAtLeast(0)
        return loadPage(prevPage)
    }

    override suspend fun loadPage(pageNumber: Int): Boolean {
        return try {
            val start = pageNumber * pageSize
            val end = (start + pageSize).coerceAtMost(items.size)

            if (start >= items.size) return false

            val pageItems = items.subList(start, end)

            _state.value = _state.value.copy(
                items = pageItems,
                currentPage = pageNumber,
                hasMore = end < items.size,
                error = null
            )

            true
        } catch (e: Exception) {
            _state.value = _state.value.copy(error = e.message)
            false
        }
    }

    override suspend fun refreshData(): Boolean {
        return loadPage(0)
    }

    override suspend fun reset() {
        _state.value = PaginationState(
            pageSize = pageSize,
            totalItems = items.size,
            hasMore = items.size > pageSize
        )
    }
}

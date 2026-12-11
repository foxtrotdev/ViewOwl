package eu.mokrzycki.viewowl.core.data

import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryInspectionRepository @Inject constructor() : InspectionRepository {
    private val _current = MutableStateFlow<InspectionSnapshot?>(null)
    override val current: StateFlow<InspectionSnapshot?> = _current.asStateFlow()

    private val _selectedUid = MutableStateFlow<Int?>(null)
    override val selectedUid: StateFlow<Int?> = _selectedUid.asStateFlow()

    override fun setSnapshot(snapshot: InspectionSnapshot, selectedUid: Int?) {
        _current.value = snapshot
        _selectedUid.value = selectedUid ?: snapshot.targetRoot?.uid
    }

    override fun select(uid: Int?) {
        _selectedUid.value = uid
    }

    override fun clear() {
        _current.value = null
        _selectedUid.value = null
    }
}

package eu.mokrzycki.viewowl.core.data

import eu.mokrzycki.viewowl.core.model.InspectionSnapshot
import kotlinx.coroutines.flow.StateFlow

interface InspectionRepository {
    val current: StateFlow<InspectionSnapshot?>
    val selectedUid: StateFlow<Int?>

    fun setSnapshot(snapshot: InspectionSnapshot, selectedUid: Int? = snapshot.targetRoot?.uid)
    fun select(uid: Int?)
    fun clear()
}

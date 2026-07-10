package com.example.feetracker.data

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FeeViewModel : ViewModel() {
    private val _fees = MutableStateFlow<List<Fee>>(emptyList())
    val fees: StateFlow<List<Fee>> = _fees.asStateFlow()

    fun addFee(name: String, amount: Double, date: String) {
        val newFee = Fee(name = name, amount = amount, date = date)
        _fees.update { it + newFee }
    }

    fun deleteFee(feeId: String) {
        _fees.update { it.filter { fee -> fee.id != feeId } }
    }

    fun togglePaidStatus(feeId: String) {
        _fees.update { list ->
            list.map { fee ->
                if (fee.id == feeId) fee.copy(isPaid = !fee.isPaid) else fee
            }
        }
    }

    fun getTotalAmount(): Double {
        return _fees.value.sumOf { it.amount }
    }
}

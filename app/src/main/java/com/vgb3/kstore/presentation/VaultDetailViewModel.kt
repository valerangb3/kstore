package com.vgb3.kstore.presentation

import androidx.lifecycle.ViewModel
import com.vgb3.kstore.domain.interactor.VaultInteractor

class VaultDetailViewModel(
    private val vaultInteractor: VaultInteractor,
    private val vaultId: Long
): ViewModel() {
}
package com.vgb3.kstore.presentation

import com.vgb3.kstore.domain.interactor.VaultInteractor
import com.vgb3.kstore.domain.model.VaultItem
import com.vgb3.kstore.domain.model.output.VaultItemDetails
import com.vgb3.kstore.presentation.model.VaultDetailsUiState
import com.vgb3.kstore.presentation.utils.map.toDetailDataUi
import com.vgb3.kstore.rules.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VaultDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val vaultInteractor = mockk<VaultInteractor>()
    private val vaultId = 1L
    private val createdAt = 1_700_000_000_000L

    private fun genVaultLogin() = VaultItem.VaultLogin(
        id = vaultId,
        title = "ya.ru",
        url = "ya.ru",
        login = "foo",
        password = "bar",
        createdAt = createdAt,
        updatedAt = createdAt,
        isFavorite = false,
        categoryId = 1
    )

    private fun TestScope.collectUiState(vm: VaultDetailViewModel) {
        backgroundScope.launch {
            vm.vaultDetailsUiState.collect { }
        }
    }

    @Test
    fun `should start in loading state`() = runTest {
        every { vaultInteractor.observeVaultItem(vaultId) } returns emptyFlow()

        val vm = VaultDetailViewModel(vaultInteractor, vaultId)

        assertEquals(VaultDetailsUiState.Loading, vm.vaultDetailsUiState.value)
    }

    @Test
    fun `should return content when vault item exists`() = runTest {
        val vaultLogin = genVaultLogin()
        val itemDetails = VaultItemDetails(
            categoryKey = "WORK",
            vaultItem = vaultLogin
        )
        every { vaultInteractor.observeVaultItem(vaultId) } returns flowOf(itemDetails)
        val expected = VaultDetailsUiState.Content(itemDetails.toDetailDataUi())

        val vm = VaultDetailViewModel(vaultInteractor, vaultId)

        collectUiState(vm)

        runCurrent()

        assertEquals(expected, vm.vaultDetailsUiState.value)
    }

    @Test
    fun `should return not found when vault item does not exist`() = runTest {
        every { vaultInteractor.observeVaultItem(vaultId) } returns flowOf(null)
        val expected = VaultDetailsUiState.NotFound

        val vm = VaultDetailViewModel(vaultInteractor, vaultId)

        collectUiState(vm)

        runCurrent()

        assertEquals(expected, vm.vaultDetailsUiState.value)
    }

    @Test
    fun `should return error when observing vault item fails`() = runTest {
        every { vaultInteractor.observeVaultItem(vaultId) } returns flow {
            throw IllegalStateException()
        }
        val expected = VaultDetailsUiState.Error

        val vm = VaultDetailViewModel(vaultInteractor, vaultId)

        collectUiState(vm)

        runCurrent()

        assertEquals(expected, vm.vaultDetailsUiState.value)
    }

    @Test
    fun `should update content when vault item changes`() = runTest {
        val vaultLogin = genVaultLogin()
        val itemDetails = VaultItemDetails(
            categoryKey = "WORK",
            vaultItem = vaultLogin
        )
        val itemFlow = MutableStateFlow(itemDetails)
        every { vaultInteractor.observeVaultItem(vaultId) } returns itemFlow
        val initialContentState = VaultDetailsUiState.Content(itemDetails.toDetailDataUi())

        val vm = VaultDetailViewModel(vaultInteractor, vaultId)

        collectUiState(vm)

        runCurrent()

        assertEquals(initialContentState, vm.vaultDetailsUiState.value)

        val updatedItemDetails = itemDetails.copy(
            vaultItem = vaultLogin.copy(
                title = "Updated title"
            )
        )
        itemFlow.value = updatedItemDetails
        val updatedContentState = VaultDetailsUiState.Content(updatedItemDetails.toDetailDataUi())

        runCurrent()

        assertEquals(updatedContentState, vm.vaultDetailsUiState.value)
    }

    @Test
    fun `should return not found when vault item is deleted`() = runTest {
        val vaultLogin = genVaultLogin()
        val itemDetails = VaultItemDetails(
            categoryKey = "WORK",
            vaultItem = vaultLogin
        )
        val itemFlow = MutableStateFlow<VaultItemDetails?>(itemDetails)
        every { vaultInteractor.observeVaultItem(vaultId) } returns itemFlow
        val initialContentState = VaultDetailsUiState.Content(itemDetails.toDetailDataUi())

        val vm = VaultDetailViewModel(vaultInteractor, vaultId)

        collectUiState(vm)

        runCurrent()

        assertEquals(initialContentState, vm.vaultDetailsUiState.value)

        itemFlow.value = null

        runCurrent()

        assertEquals(VaultDetailsUiState.NotFound, vm.vaultDetailsUiState.value)
    }
}
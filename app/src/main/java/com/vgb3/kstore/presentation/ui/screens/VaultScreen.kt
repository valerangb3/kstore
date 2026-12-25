package com.vgb3.kstore.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.model.VaultResult
import com.vgb3.kstore.presentation.ui.model.RecordFormType
import com.vgb3.kstore.presentation.ui.model.RecordTypeUi
import com.vgb3.kstore.presentation.ui.widgets.Buttons.PrimaryButton
import com.vgb3.kstore.presentation.ui.widgets.CreateMenuBottomSheet
import com.vgb3.kstore.presentation.ui.widgets.CreatePasswordFab
import com.vgb3.kstore.presentation.ui.widgets.DeleteVaultItemDialog
import com.vgb3.kstore.presentation.ui.widgets.VaultEmptyState
import com.vgb3.kstore.presentation.ui.widgets.VaultItemRow
import com.vgb3.kstore.presentation.ui.widgets.RecordTypeButton
import com.vgb3.kstore.presentation.ui.widgets.utils.styleFor
import com.vgb3.kstore.ui.theme.KStoreTheme
import de.charlex.compose.RevealDirection
import de.charlex.compose.RevealSwipe
import de.charlex.compose.rememberRevealState
import kotlinx.coroutines.launch


@Composable
fun VaultContent(
    vaultScreenState: VaultResult,
    onDeleteRequest: (VaultItemSummary) -> Unit,
    modifier: Modifier = Modifier,
    onCreateClick: () -> Unit = {},
    onNavigateToDetailsScreen: (vaultId: Long, vaultType: VaultRecordType) -> Unit
) {
    when (vaultScreenState) {
        is VaultResult.Idle -> {}
        is VaultResult.Error -> {}
        is VaultResult.Loading -> {}
        is VaultResult.VaultContent -> {
            VaultData(
                modifier = modifier,
                vaultItems = vaultScreenState.vaultList,
                onCreateClick = onCreateClick,
                onDeleteRequest = onDeleteRequest,
                onNavigateToDetailsScreen = onNavigateToDetailsScreen
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    vaultState: VaultResult,
    recordTypes: List<RecordTypeUi>,
    onDeleteRequest: (VaultItemSummary) -> Unit,
    onNavigateToDetailsScreen: (vaultId: Long, vaultType: VaultRecordType) -> Unit,
    modifier: Modifier = Modifier,
    pendingDelete: VaultItemSummary? = null,
    onNavigateToCreate: (RecordFormType) -> Unit = {},
    onConfirmDelete: () -> Unit = {},
    onDismissDelete: () -> Unit = {}
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    val showFab = (vaultState as? VaultResult.VaultContent)?.vaultList?.isNotEmpty() == true


    Scaffold(
        floatingActionButton = {
            if (showFab) {
                CreatePasswordFab(
                    onClick =  {
                        showBottomSheet = true
                    }
                )
            }
        }
    ) { paddingValues ->
        VaultContent(
            modifier = modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
            onCreateClick = {
                showBottomSheet = true
            },
            vaultScreenState = vaultState,
            onDeleteRequest = onDeleteRequest,
            onNavigateToDetailsScreen = onNavigateToDetailsScreen
        )
    }

    val clickHandler: (RecordTypeUi) -> Unit = { recordType ->
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                showBottomSheet = false
                RecordFormType.fromKey(recordType.type)?.let(onNavigateToCreate)
            }
        }
    }

    pendingDelete?.let { item ->
        DeleteVaultItemDialog(
            itemTitle = item.title,
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDelete,
        )
    }

    if (showBottomSheet) {
        CreateMenuBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                showBottomSheet = false
            },
        ) {
            Column(
                Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.new_record),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.choose_what_to_save),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recordTypes.forEach { recordType ->
                        RecordTypeButton(
                            recordType = recordType,
                            style = styleFor(recordType.type),
                        ) {
                            clickHandler(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VaultData(
    vaultItems: List<VaultItemSummary>,
    modifier: Modifier = Modifier,
    onCreateClick: () -> Unit = {},
    onDeleteRequest: (VaultItemSummary) -> Unit = {},
    onNavigateToDetailsScreen: (vaultId: Long, vaultType: VaultRecordType) -> Unit
) {
    if (vaultItems.isNotEmpty()) {
        val rowShape = RoundedCornerShape(24.dp)
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(vaultItems, key = { it.id }) { vaultItem ->
                RevealSwipe(
                    modifier = Modifier
                        .dropShadow(
                            shape = rowShape,
                            shadow = Shadow(
                                radius = 16.dp,
                                spread = 0.dp,
                                color = Color(0x0A000000),
                                offset = DpOffset(x = 0.dp, y = 4.dp)
                            )
                        )
                        .clip(rowShape),
                    shape = rowShape,
                    closeOnContentClick = true,
                    state = rememberRevealState(directions = setOf(RevealDirection.EndToStart)),
                    backgroundCardEndColor = MaterialTheme.colorScheme.error,
                    onContentClick = {
                        onNavigateToDetailsScreen(vaultItem.id, vaultItem.type)
                    },
                    onBackgroundEndClick = {
                        onDeleteRequest(vaultItem)
                        true
                    },
                    hiddenContentEnd = {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onError
                        )
                    },
                    backgroundCardStartColor = MaterialTheme.colorScheme.surface,
                    backgroundStartActionLabel = "Mark entry as favorite",//todo
                    backgroundEndActionLabel = stringResource(R.string.delete),
                    card = { shape, content ->
                        Card(
                            modifier = Modifier.matchParentSize(),
                            shape = shape,
                            colors = CardDefaults.cardColors(
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                containerColor = Color.Transparent
                            ),
                            content = content
                        )
                    }
                ) { shape ->
                    VaultItemRow(
                        modifier = Modifier.fillMaxWidth(),
                        shape = shape,
                        vaultItem = vaultItem,
                        onAction = {},
                        onPasswordCopy = {},
                    )
                }
            }
        }
    } else {
        VaultEmptyState(
            title = stringResource(R.string.empty_vault_title),
            description = stringResource(R.string.empty_vault_description),
            topEndIcon = {
                Icon(
                    painter = painterResource(R.drawable.success_check_mark),
                    contentDescription = null,
                    tint = KStoreTheme.colors.success
                )
            },
            bottomStartIcon = {
                Icon(
                    painter = painterResource(R.drawable.key_icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            mainIcon = {
                Icon(
                    painter = painterResource(R.drawable.account_secure),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            action = {
                PrimaryButton(
                    onClick = onCreateClick,
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                modifier = Modifier.size(14.dp),
                                contentDescription = null,
                                painter = painterResource(R.drawable.plus)
                            )
                            Text(
                                text = stringResource(R.string.create_record_title) ,
                                fontSize = 16.sp,
                            )
                        }
                    }
                )
            },
        )
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun VaultScreenPreview() {
    KStoreTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            floatingActionButton = {
                CreatePasswordFab(
                    onClick =  {}
                )
            }
        ) { innerPadding ->
            val topPadding = innerPadding.calculateTopPadding()
            val bottomPadding = innerPadding.calculateTopPadding()
            VaultData(
                modifier = Modifier.padding(
                    top = topPadding,
                    start = 24.dp,
                    bottom = bottomPadding,
                    end = 24.dp,
                ),
                vaultItems = listOf(
                    VaultItemSummary(
                        id = 1,
                        title = "youtube",
                        subTitle = "vgb3@gmail.com",
                        isFavorite = true,
                        categoryId = 1,
                        createdAt = 1,
                        updatedAt = 2,
                        type = VaultRecordType.LOGIN
                    ),
                    VaultItemSummary(
                        id = 2,
                        title = "google",
                        subTitle = "vgb3@gmail.com",
                        isFavorite = true,
                        categoryId = 1,
                        createdAt = 1,
                        updatedAt = 2,
                        type = VaultRecordType.LOGIN
                    )
                ),
                onNavigateToDetailsScreen = { _, _ -> }
            )
        }
    }
}
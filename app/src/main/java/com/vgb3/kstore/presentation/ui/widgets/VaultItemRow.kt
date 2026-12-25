package com.vgb3.kstore.presentation.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.domain.model.output.VaultItemSummary
import com.vgb3.kstore.domain.model.output.VaultRecordType
import com.vgb3.kstore.presentation.ui.widgets.utils.styleFor
import com.vgb3.kstore.presentation.utils.initialsForTitle
import com.vgb3.kstore.ui.theme.KStoreTheme

@Composable
fun VaultItemRow(
    vaultItem: VaultItemSummary,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    onAction: () -> Unit = {},
    onPasswordCopy: () -> Unit = {},
) {
    val curStyle = styleFor(vaultItem.type)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VaultItemAvatar(
            modifier = Modifier.size(48.dp),
            style = curStyle,
            initials = if (vaultItem.type == VaultRecordType.LOGIN && vaultItem.title.isNotBlank())
                initialsForTitle(vaultItem.title)
            else
                "",
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                maxLines = 1,
                text = vaultItem.title.ifBlank { stringResource(R.string.vault_item_untitled) },
                fontWeight = FontWeight.W700,
                fontSize = 16.sp,
                overflow = TextOverflow.Ellipsis
            )
            vaultItem.subTitle?.let {
                Text(
                    maxLines = 1,
                    text = it,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Row {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {}
                ) {
                    Icon(
                        painter = painterResource(R.drawable.copy),
                        contentDescription = null,
                        tint = KStoreTheme.colors.placeholderText
                    )
                }
            }
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {}
                ) {
                    Icon(
                        painter = painterResource(R.drawable.more_horizontal),
                        contentDescription = null,
                        tint = KStoreTheme.colors.placeholderText
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun VaultItemRowPreview() {
    KStoreTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val rowShape = RoundedCornerShape(24.dp)
            VaultItemRow(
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
                vaultItem = VaultItemSummary(
                    id = 1,
                    title = "youtube",
                    subTitle = "vgb3@gmail.com",
                    isFavorite = false,
                    categoryId = 0,
                    createdAt = 1L,
                    updatedAt = 1L,
                    type = VaultRecordType.LOGIN
                )
            )
            VaultItemRow(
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
                vaultItem = VaultItemSummary(
                    id = 1,
                    title = "",
                    subTitle = "vgb3@gmail.com",
                    isFavorite = false,
                    categoryId = 0,
                    createdAt = 1L,
                    updatedAt = 1L,
                    type = VaultRecordType.LOGIN
                )
            )
            VaultItemRow(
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
                vaultItem = VaultItemSummary(
                    id = 1,
                    title = "t-bank",
                    subTitle = "•••• 1357",
                    isFavorite = false,
                    categoryId = 0,
                    createdAt = 1L,
                    updatedAt = 1L,
                    type = VaultRecordType.BANK_CARD
                )
            )
            VaultItemRow(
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
                vaultItem = VaultItemSummary(
                    id = 1,
                    title = "wifi",
                    subTitle = "wifi password 357",
                    isFavorite = false,
                    categoryId = 0,
                    createdAt = 1L,
                    updatedAt = 1L,
                    type = VaultRecordType.SECURE_NOTE
                )
            )
        }
    }
}
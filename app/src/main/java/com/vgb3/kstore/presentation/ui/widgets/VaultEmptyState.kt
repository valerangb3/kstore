package com.vgb3.kstore.presentation.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vgb3.kstore.R
import com.vgb3.kstore.presentation.ui.widgets.Buttons.PrimaryButton
import com.vgb3.kstore.ui.theme.KStoreTheme

@Composable
fun VaultEmptyState(
    title: String,
    description: String,
    mainIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    topEndIcon: (@Composable () -> Unit)? = null,
    bottomStartIcon: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        VaultEmptyStateIllustration(
            mainIcon = mainIcon,
            topEndIcon = topEndIcon,
            bottomStartIcon = bottomStartIcon
        )
        Spacer(
            modifier = Modifier.height(24.dp)
        )
        Text(
            modifier = Modifier
                .fillMaxWidth(),
            fontSize = 24.sp,
            text = title,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.W700
        )
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            text = description,
        )

        action?.let {
            Spacer(
                modifier = Modifier.height(40.dp)
            )
            it()
        }
    }
}

@Preview(
    showSystemUi = true, showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
fun VaultEmptyStatePreview() {
    KStoreTheme {
        Surface {
            VaultEmptyState(
                action = {
                    PrimaryButton(
                        onClick = {},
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
                }
            )
        }
    }
}
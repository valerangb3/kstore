package com.vgb3.kstore.presentation.ui.widgets

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vgb3.kstore.R

@Composable
fun Favorites(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inFavourite: Boolean = false,
    tint: Color = LocalContentColor.current,
) {
    IconButton(
        modifier = modifier.size(40.dp),
        onClick = onClick
    ) {
        Icon(
            painter = if (!inFavourite)
                painterResource(R.drawable.favorites)
            else
                painterResource(R.drawable.favorites_filled),
            contentDescription = if (!inFavourite)
                stringResource(R.string.add_to_favourites)
            else
                stringResource(R.string.delete_from_favourites),
            tint = tint
        )
    }
}
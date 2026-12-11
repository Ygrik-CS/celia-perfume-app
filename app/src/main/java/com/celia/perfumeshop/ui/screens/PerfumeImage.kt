package com.celia.perfumeshop.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.celia.perfumeshop.data.Perfume

@Composable
fun PerfumeImage(
    perfume: Perfume,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val remoteUrl = perfume.imageUrl?.takeIf { it.isNotBlank() }
    if (remoteUrl != null) {
        AsyncImage(
            model = remoteUrl,
            contentDescription = perfume.name,
            placeholder = painterResource(id = perfume.imageRes),
            error = painterResource(id = perfume.imageRes),
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = perfume.imageRes),
            contentDescription = perfume.name,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

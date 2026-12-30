package com.step_gym.app.core.diseno

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.step_gym.app.R

/** El mismo dibujo del ícono de la app, con su nombre al lado. No cambia con el color elegido. */
@Composable
internal fun Logo(modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
            // El ícono trae un borde que Android recorta: aquí se recorta igual.
            listOf(R.drawable.ic_launcher_background, R.drawable.ic_launcher_foreground).forEach {
                Image(painterResource(it), contentDescription = null, Modifier.requiredSize(60.dp))
            }
        }
        Text(
            stringResource(R.string.app_name),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

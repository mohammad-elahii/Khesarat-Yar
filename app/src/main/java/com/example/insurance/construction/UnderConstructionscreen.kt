package com.example.insurance.construction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.insurance.R

@Composable
fun UnderConstructionScreen(modifier: Modifier = Modifier) {
    Box(modifier = Modifier
        .fillMaxSize()
        //.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_construction),
                contentDescription = null,
                tint = Color(0xFF516171),
                modifier = Modifier.size(80.dp)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "این صفحه در دست احداث میباشد",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF516171),

                )

            Spacer(Modifier.height(8.dp))

            Text(
                "صبور باشید",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF516171),

                )

        }

    }
}

@Preview
@Composable
private fun UnderPrev() {
    UnderConstructionScreen()

}
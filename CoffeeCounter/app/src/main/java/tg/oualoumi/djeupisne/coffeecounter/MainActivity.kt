package com.example.coffeecounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CoffeeCounterApp()
        }
    }
}

@Composable
fun CoffeeCounterApp() {
    var coffeeCount by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "☕ Compteur de Café",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = coffeeCount.toString(),
            fontSize = 48.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { if (coffeeCount > 0) coffeeCount-- }) {
                Text("-1")
            }
            Button(onClick = { coffeeCount++ }) {
                Text("+1")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { coffeeCount = 0 }) {
            Text("Réinitialiser")
        }
    }
}


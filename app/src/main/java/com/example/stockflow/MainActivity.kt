package com.example.stockflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import com.example.stockflow.navigation.NavGraph
import com.example.stockflow.ui.theme.StockFlowTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            StockFlowTheme {

                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {

                    NavGraph()

                }
            }
        }
    }
}
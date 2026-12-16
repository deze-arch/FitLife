package com.dennis.fitlife

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dennis.fitlife.navigation.FitLifeNavGraph
import com.dennis.fitlife.ui.components.FitLifeBottomBar
import com.dennis.fitlife.ui.theme.FitLifeTheme
import com.dennis.fitlife.viewmodel.FitLifeViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitLifeTheme {
                FitLifeApp()
            }
        }
    }
}

@Composable
fun FitLifeApp(viewModel: FitLifeViewModel = viewModel()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { FitLifeBottomBar(viewModel = viewModel) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            FitLifeNavGraph(viewModel = viewModel)
        }
    }
}

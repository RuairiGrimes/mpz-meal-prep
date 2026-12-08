package com.mpz.mealprep

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpz.mealprep.ui.components.AnimatedMeshBackground
import com.mpz.mealprep.ui.state.MpzViewModel
import com.mpz.mealprep.ui.theme.MPZTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val container = (application as MpzApplication).appContainer
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      val mpzViewModel: MpzViewModel = viewModel(factory = MpzViewModel.factory(container))
      MPZTheme {
        Box(modifier = Modifier.fillMaxSize()) {
          AnimatedMeshBackground()
          MpzNavigation(viewModel = mpzViewModel)
        }
      }
    }
  }
}

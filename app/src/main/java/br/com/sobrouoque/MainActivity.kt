package br.com.sobrouoque

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.sobrouoque.ui.navigation.AppNavigation
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SobrouOQueTheme {
                AppNavigation()
            }
        }
    }
}

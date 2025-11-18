package minimal.consulta_escola

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = Firebase.auth
        val currentUser = auth.currentUser

        if (currentUser != null && currentUser.isEmailVerified) {
            navigateToMainActivity()
            return
        }

        setContent {
            // Usamos um tema básico, mas você pode criar um tema customizado depois
            MaterialTheme {
                Surface {
                    // 1. CHAMAMOS O AUTHSCREEN QUE CRIAMOS
                    // Passamos a função de navegação como um callback.
                    AuthScreen(onUserVerified = {
                        navigateToMainActivity()
                    })
                }
            }
        }
    }

    /**
     * Navega para a MainActivity e finaliza a AuthActivity.
     */
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
// 2. A FUNÇÃO AuthScreenRoot() FOI REMOVIDA, POIS NÃO É MAIS NECESSÁRIA.

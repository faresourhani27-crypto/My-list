package app.mylist

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.mylist.ui.ListScreen
import app.mylist.ui.ListViewModel
import app.mylist.ui.theme.MyListTheme

class MainActivity : ComponentActivity() {
    private val vm: ListViewModel by viewModels()
    lateinit var doneSound: DoneSound
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        // The opening screen: the Calm Stones stones stack up, then it fades into the list.
        val splash = installSplashScreen()
        splash.setOnExitAnimationListener { provider ->
            val wait = (provider.iconAnimationStartMillis + provider.iconAnimationDurationMillis -
                System.currentTimeMillis()).coerceIn(0L, 1200L) + 220L
            ObjectAnimator.ofFloat(provider.view, View.ALPHA, 1f, 0f).apply {
                startDelay = wait
                duration = 260L
                doOnEnd { provider.remove() }
                start()
            }
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        doneSound = DoneSound(this)
        setContent {
            MyListTheme {
                ListScreen(vm, playDoneSound = doneSound::play)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Changes are saved a moment after they stop; don't let leaving the app skip that.
        vm.saveNow()
    }

    override fun onDestroy() {
        super.onDestroy()
        doneSound.release()
    }
}

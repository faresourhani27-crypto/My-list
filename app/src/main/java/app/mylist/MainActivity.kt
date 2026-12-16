package app.mylist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.mylist.ui.ListScreen
import app.mylist.ui.ListViewModel
import app.mylist.ui.theme.MyListTheme

class MainActivity : ComponentActivity() {
    private val vm: ListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyListTheme {
                ListScreen(vm)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Changes are saved a moment after they stop; don't let leaving the app skip that.
        vm.saveNow()
    }
}

package com.example.myapplication.base

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import androidx.lifecycle.repeatOnLifecycle

abstract class BaseActivity<T : ViewBinding, V : BaseViewModel> : AppCompatActivity() {
    abstract fun getLazyBinding(): Lazy<T>
    abstract fun getLazyViewModel(): Lazy<V>

    protected val binding: T by this.getLazyBinding()
    protected val viewModel: V by this.getLazyViewModel()

    private val onHandleBackPressed: OnHandleBackPressed = OnHandleBackPressed()
    private val onCustomBackPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            onHandleBackPressed.invoke()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ), navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(binding.root)
        handleInsets()
        setupInit()
        registerOnBackPressedCallback()
    }

    protected fun setIsLightTheme(value: Boolean = true) {
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            value
    }

    private fun handleInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val imeInsets = windowInsets.getInsets(WindowInsetsCompat.Type.ime())
            val imeVisible = windowInsets.isVisible(WindowInsetsCompat.Type.ime())
            val systemBarInsets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                top = systemBarInsets.top,
                bottom = if (imeVisible) imeInsets.bottom else systemBarInsets.bottom
            )
            handleInset(binding.root, systemBarInsets)
            windowInsets
        }
    }

    open fun handleInset(view: View, graphInsets: Insets) {}

    abstract fun setupInit()

    private fun registerOnBackPressedCallback() {
        onBackPressedDispatcher.addCallback(this@BaseActivity, onCustomBackPressedCallback)
        onCustomBackPressedCallback.isEnabled = onHandleCustomBackPressed(onHandleBackPressed)
    }

    protected fun handleBackPressed() {
        onBackPressedDispatcher.onBackPressed()
    }

    open fun onHandleCustomBackPressed(callback: OnHandleBackPressed): Boolean {
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    protected inline fun <T> Flow<T>.launchAndCollect(
        lifecycleState: Lifecycle.State = Lifecycle.State.STARTED,
        crossinline action: (T) -> Unit,
    ) {
        with(this) {
            lifecycleScope.launch {
                repeatOnLifecycle(lifecycleState) {
                    collect { action(it) }
                }
            }
        }
    }

    class OnHandleBackPressed {

        private var onCustomBackPressed: (() -> Unit)? = null

        fun setBackPressed(onBackPressed: () -> Unit) {
            onCustomBackPressed = onBackPressed
        }

        operator fun invoke() {
            onCustomBackPressed?.invoke()
        }
    }
}
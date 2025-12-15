package com.example.espressoa11y

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.espressoa11y.databinding.ActivityInstructionsBinding

class InstructionsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInstructionsBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInstructionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Basic WebView setup to load BrowserStack instructions inside the app.
        binding.instructionsWebView.settings.javaScriptEnabled = true
        binding.instructionsWebView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                binding.progress.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
                binding.progress.progress = newProgress
            }
        }
        binding.instructionsWebView.webViewClient = WebViewClient()

        binding.instructionsWebView.loadUrl(BROWSERSTACK_GUIDE_URL)
    }

    companion object {
        private const val BROWSERSTACK_GUIDE_URL =
            "https://www.browserstack.com/docs/app-automate/espresso/getting-started"
    }
}



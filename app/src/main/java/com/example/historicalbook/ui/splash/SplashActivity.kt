package com.example.historicalbook.ui.splash

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.appcompat.app.AppCompatActivity
import com.example.historicalbook.R
import com.example.historicalbook.ui.NavigationActivity

class SplashActivity : AppCompatActivity(), SurfaceHolder.Callback {

    private lateinit var surfaceView: SurfaceView
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var surfaceHolder: SurfaceHolder
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        android.util.Log.d("SplashActivity", "=== SPLASH ACTIVITY STARTED ===")

        surfaceView = findViewById(R.id.surfaceView)
        surfaceHolder = surfaceView.holder
        surfaceHolder.addCallback(this)

        setupClickListeners()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        android.util.Log.d("SplashActivity", "Surface created")
        setupMediaPlayer()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        android.util.Log.d("SplashActivity", "Surface changed: ${width}x${height}")
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        android.util.Log.d("SplashActivity", "Surface destroyed")
        releaseMediaPlayer()
    }

    private fun setupMediaPlayer() {
        try {
            mediaPlayer = MediaPlayer()
            val assetFileDescriptor = resources.openRawResourceFd(R.raw.splash_animation)

            mediaPlayer.setDataSource(
                assetFileDescriptor.fileDescriptor,
                assetFileDescriptor.startOffset,
                assetFileDescriptor.length
            )
            assetFileDescriptor.close()

            mediaPlayer.setDisplay(surfaceHolder)
            mediaPlayer.isLooping = false
            mediaPlayer.setVolume(0f, 0f)

            mediaPlayer.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)

            mediaPlayer.setOnPreparedListener { mp ->
                android.util.Log.d("SplashActivity", "Video prepared - duration: ${mp.duration}ms")

                stretchVideoToFullScreen()

                mp.start()

                handler.postDelayed({
                    navigateToMainApp()
                }, mp.duration.toLong())
            }

            mediaPlayer.setOnErrorListener { mp, what, extra ->
                android.util.Log.e("SplashActivity", "Video error - what: $what, extra: $extra")
                handler.postDelayed({
                    navigateToMainApp()
                }, 3000)
                true
            }

            mediaPlayer.setOnCompletionListener {
                android.util.Log.d("SplashActivity", "Video completed")
            }

            mediaPlayer.prepareAsync()

        } catch (e: Exception) {
            android.util.Log.e("SplashActivity", "MediaPlayer setup error: ${e.message}")
            handler.postDelayed({
                navigateToMainApp()
            }, 3000)
        }
    }

    private fun stretchVideoToFullScreen() {
        try {
            val displayMetrics = resources.displayMetrics
            val screenWidth = displayMetrics.widthPixels
            val screenHeight = displayMetrics.heightPixels

            surfaceView.layoutParams.width = screenWidth
            surfaceView.layoutParams.height = screenHeight
            surfaceView.requestLayout()

            android.util.Log.d("SplashActivity", "Stretched to full screen: ${screenWidth}x${screenHeight}")

        } catch (e: Exception) {
            android.util.Log.e("SplashActivity", "Stretching error: ${e.message}")
        }
    }

    private fun setupClickListeners() {
        surfaceView.setOnClickListener {
            android.util.Log.d("SplashActivity", "Video clicked - skipping")
            handler.removeCallbacksAndMessages(null)
            navigateToMainApp()
        }

        findViewById<android.view.View>(R.id.rootLayout).setOnClickListener {
            android.util.Log.d("SplashActivity", "Background clicked - skipping")
            handler.removeCallbacksAndMessages(null)
            navigateToMainApp()
        }
    }

    private fun navigateToMainApp() {
        android.util.Log.d("SplashActivity", "Navigating to NavigationActivity")
        handler.removeCallbacksAndMessages(null)
        releaseMediaPlayer()
        val intent = Intent(this, NavigationActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun releaseMediaPlayer() {
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacksAndMessages(null)
        if (::mediaPlayer.isInitialized && mediaPlayer.isPlaying) {
            mediaPlayer.pause()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::mediaPlayer.isInitialized && !mediaPlayer.isPlaying) {
            mediaPlayer.start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        releaseMediaPlayer()
    }
}
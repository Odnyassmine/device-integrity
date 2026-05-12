package com.security.deviceintegrity

import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.security.deviceintegrity.model.RiskResult

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    private lateinit var scoreProgressBar: ProgressBar
    private lateinit var tvScore: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnScan: Button
    private lateinit var rvRisksList: RecyclerView
    
    private lateinit var riskAdapter: RiskResultAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Bind UI Elements
        scoreProgressBar = findViewById(R.id.scoreProgressBar)
        tvScore = findViewById(R.id.tvScore)
        tvStatus = findViewById(R.id.tvStatus)
        btnScan = findViewById(R.id.btnScan)
        rvRisksList = findViewById(R.id.rvRisksList)

        // Setup RecyclerView
        riskAdapter = RiskResultAdapter(emptyList())
        rvRisksList.adapter = riskAdapter

        btnScan.setOnClickListener {
            viewModel.performScan()
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.scanState.observe(this) { state ->
            when (state) {
                is ScanState.Idle -> {
                    btnScan.isEnabled = true
                    tvStatus.text = "Waiting for scan..."
                }
                is ScanState.Scanning -> {
                    btnScan.isEnabled = false
                    btnScan.text = "Scanning..."
                    tvStatus.text = "Analyzing device security..."
                    
                    // Reset UI
                    scoreProgressBar.progress = 0
                    tvScore.text = "--"
                    riskAdapter.updateData(emptyList())
                }
                is ScanState.Completed -> {
                    btnScan.isEnabled = true
                    btnScan.text = "Scan Device"
                    
                    // Update theme and data first so layout settles before animation
                    updateThemeInterpretation(state.score)
                    riskAdapter.updateData(state.results)
                    
                    // Animate the score after a short delay to allow layout to complete
                    scoreProgressBar.postDelayed({
                        animateScore(state.score)
                    }, 100)
                }
            }
        }
    }

    private fun animateScore(targetScore: Int) {
        val animator = ValueAnimator.ofInt(0, targetScore)
        animator.duration = 1000 // 1 second animation
        animator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Int
            scoreProgressBar.progress = animatedValue
            tvScore.text = animatedValue.toString()
        }
        animator.start()
    }

    private fun updateThemeInterpretation(score: Int) {
        val colorResId: Int
        val statusText: String

        // 0 - 20 -> Secure
        // 21 - 50 -> Medium Risk
        // 51 - 100 -> High Risk
        when {
            score <= 20 -> {
                colorResId = R.color.colorSecure
                statusText = "Device is Secure"
            }
            score <= 50 -> {
                colorResId = R.color.colorMedium
                statusText = "Medium Risk Detected"
            }
            else -> {
                colorResId = R.color.colorDanger
                statusText = "High Risk! Device Compromised."
            }
        }

        val resolvedColor = ContextCompat.getColor(this, colorResId)
        
        tvStatus.text = statusText
        tvStatus.setTextColor(resolvedColor)
        tvScore.setTextColor(resolvedColor)
        
        // Update ProgressBar color
        scoreProgressBar.progressTintList = ColorStateList.valueOf(resolvedColor)
        
        // Optional: Update Button color
        btnScan.backgroundTintList = ColorStateList.valueOf(resolvedColor)
    }
}

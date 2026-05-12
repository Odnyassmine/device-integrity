package com.security.deviceintegrity

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.security.deviceintegrity.model.RiskResult

class RiskResultAdapter(private var risks: List<RiskResult>) :
    RecyclerView.Adapter<RiskResultAdapter.RiskViewHolder>() {

    fun updateData(newRisks: List<RiskResult>) {
        risks = newRisks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_risk_result, parent, false)
        return RiskViewHolder(view)
    }

    override fun onBindViewHolder(holder: RiskViewHolder, position: Int) {
        val risk = risks[position]
        holder.bind(risk)
    }

    override fun getItemCount(): Int = risks.size

    class RiskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvRiskTitle: TextView = itemView.findViewById(R.id.tvRiskTitle)
        private val tvRiskDescription: TextView = itemView.findViewById(R.id.tvRiskDescription)
        private val tvRiskRecommendation: TextView = itemView.findViewById(R.id.tvRiskRecommendation)
        private val tvRiskScore: TextView = itemView.findViewById(R.id.tvRiskScore)
        private val ivRiskIcon: ImageView = itemView.findViewById(R.id.ivRiskIcon)

        fun bind(risk: RiskResult) {
            tvRiskTitle.text = risk.name
            tvRiskDescription.text = risk.description

            if (risk.isDetected) {
                tvRiskScore.text = "+${risk.scoreImpact}"
                tvRiskRecommendation.text = "Recommendation: ${risk.recommendation}"
                tvRiskRecommendation.visibility = View.VISIBLE
                
                // Red theme for detected risks
                val dangerColor = ContextCompat.getColor(itemView.context, R.color.colorDanger)
                tvRiskScore.setTextColor(dangerColor)
                ivRiskIcon.setImageResource(android.R.drawable.ic_dialog_alert)
                ivRiskIcon.imageTintList = ColorStateList.valueOf(dangerColor)
            } else {
                tvRiskScore.text = "+0"
                tvRiskRecommendation.visibility = View.GONE
                
                // Green theme for secure items
                val secureColor = ContextCompat.getColor(itemView.context, R.color.colorSecure)
                tvRiskScore.setTextColor(secureColor)
                ivRiskIcon.setImageResource(android.R.drawable.checkbox_on_background)
                ivRiskIcon.imageTintList = ColorStateList.valueOf(secureColor)
            }
        }
    }
}

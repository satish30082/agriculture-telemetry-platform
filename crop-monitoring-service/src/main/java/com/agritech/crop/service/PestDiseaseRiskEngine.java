package com.agritech.crop.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.agritech.crop.entity.RiskLevel;

@Component
public class PestDiseaseRiskEngine {

    public record RiskEvaluation(
            double riskScore,
            RiskLevel riskLevel,
            String primaryThreat,
            List<String> correctiveActions,
            boolean needsIrrigation) {
    }

    public RiskEvaluation evaluate(double soilMoisture, double temperature, double humidity,
                                   double soilPh, double leafWetness, String cropType) {
        double score = 0.0;
        List<String> threats = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        boolean needsIrrigation = false;

        // 1. Fungal & Late Blight Risk (high humidity + prolonged leaf wetness)
        if (humidity >= 80.0 && leafWetness >= 70.0 && temperature >= 15.0 && temperature <= 34.0) {
            score += 35.0;
            threats.add("Fungal Blight / Powdery Mildew Surge");
            actions.add("Apply preventive organic copper or bio-fungicide spray within 12 hours.");
            actions.add("Avoid overhead sprinkler watering; switch to root-zone drip to reduce canopy wetness.");
        } else if (humidity >= 75.0 && leafWetness >= 60.0) {
            score += 20.0;
            threats.add("Moderate Foliar Fungal Pressure");
            actions.add("Increase field airflow spacing and inspect lower leaves for lesions.");
        }

        // 2. Soil Moisture Deficit & Drought Stress
        if (soilMoisture < 20.0) {
            score += 35.0;
            needsIrrigation = true;
            threats.add("Severe Drought & Wilting Stress");
            actions.add("Execute immediate emergency drip irrigation to restore soil moisture above 45%.");
        } else if (soilMoisture < 35.0) {
            score += 22.0;
            needsIrrigation = true;
            threats.add("Low Soil Moisture Deficit");
            actions.add("Trigger scheduled irrigation cycle to prevent root-zone dehydration.");
        } else if (soilMoisture > 88.0) {
            score += 25.0;
            threats.add("Waterlogging & Root Rot Risk");
            actions.add("Halt irrigation immediately and open field drainage channels.");
        }

        // 3. Heat Stress & Sap-Sucking Pest Surge (Aphids/Whiteflies/Mites)
        if (temperature >= 38.0) {
            score += 28.0;
            if (soilMoisture < 55.0) {
                needsIrrigation = true;
            }
            threats.add("Extreme Heat Stress & Whitefly/Mite Outbreak Risk");
            actions.add("Run short evaporative cooling irrigation and apply neem-oil bio-pesticide at dusk.");
        } else if (temperature >= 34.0) {
            score += 15.0;
            threats.add("Elevated Thermal Stress");
            actions.add("Monitor undersides of leaves for aphids and mites; mulch soil surface.");
        } else if (temperature < 8.0) {
            score += 18.0;
            threats.add("Cold / Frost Injury Risk");
            actions.add("Deploy row covers or thermal fleece overnight.");
        }

        // 4. Soil pH Imbalance
        if (soilPh < 5.5 || soilPh > 8.0) {
            score += 15.0;
            threats.add("Soil pH Nutrient Lockout (" + String.format("%.1f", soilPh) + ")");
            if (soilPh < 5.5) {
                actions.add("Apply agricultural lime (CaCO3) to raise soil pH toward 6.2-6.8 for " + cropType + ".");
            } else {
                actions.add("Apply elemental sulfur or organic compost to lower alkaline soil pH.");
            }
        }

        // 5. Extreme Leaf Wetness standalone warning
        if (leafWetness >= 80.0 && humidity < 80.0) {
            score += 12.0;
            threats.add("Prolonged Leaf Surface Wetness");
            actions.add("Inspect dew drainage and schedule morning scouting for bacterial spots.");
        }

        double cappedScore = Math.min(100.0, Math.round(score * 10.0) / 10.0);
        RiskLevel level = mapRiskLevel(cappedScore);

        if (threats.isEmpty()) {
            threats.add("Optimal Field Conditions - Minimal Stress");
            actions.add("Maintain current irrigation and nutrient schedule; continue routine telemetry checks.");
        }

        String primaryThreat = String.join(" + ", threats);
        return new RiskEvaluation(cappedScore, level, primaryThreat, actions, needsIrrigation);
    }

    private RiskLevel mapRiskLevel(double score) {
        if (score >= 75.0) {
            return RiskLevel.CRITICAL;
        }
        if (score >= 50.0) {
            return RiskLevel.HIGH;
        }
        if (score >= 25.0) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}

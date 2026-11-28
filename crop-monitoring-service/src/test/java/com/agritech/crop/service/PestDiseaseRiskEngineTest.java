package com.agritech.crop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.agritech.crop.entity.RiskLevel;
import com.agritech.crop.service.PestDiseaseRiskEngine.RiskEvaluation;

class PestDiseaseRiskEngineTest {

    private final PestDiseaseRiskEngine engine = new PestDiseaseRiskEngine();

    @Test
    void optimalConditionsReturnLowRiskAndNoIrrigation() {
        RiskEvaluation eval = engine.evaluate(55.0, 24.0, 55.0, 6.5, 20.0, "Wheat");

        assertEquals(RiskLevel.LOW, eval.riskLevel());
        assertEquals(0.0, eval.riskScore());
        assertFalse(eval.needsIrrigation());
    }

    @Test
    void criticalDroughtBlightAndPhStressReturnCriticalRisk() {
        RiskEvaluation eval = engine.evaluate(18.5, 39.2, 88.0, 5.2, 85.0, "Tomato");

        assertEquals(RiskLevel.CRITICAL, eval.riskLevel());
        assertTrue(eval.riskScore() >= 75.0);
        assertTrue(eval.needsIrrigation());
        assertTrue(eval.primaryThreat().contains("Drought"));
        assertFalse(eval.correctiveActions().isEmpty());
    }
}

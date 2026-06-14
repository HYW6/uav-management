package com.example.uav.service.impl;

import com.example.uav.domain.Uav;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UavAiGeneratorTest {

    private final UavAiGenerator generator = new UavAiGenerator();

    @Test
    void shouldGenerateUavWithExpectedFormat() {
        Uav uav = generator.generate(1);

        assertEquals("UAV-AI-0001", uav.getUavCode());
        assertNotNull(uav.getModel());
        assertNotNull(uav.getManufacturer());
        assertEquals(1, uav.getAiGenerated());
        assertEquals(1, uav.getStatus());
        assertTrue(uav.getMaxPayload() > 0);
        assertTrue(uav.getMaxAltitude() > 0);
        assertTrue(uav.getMaxFlightTime() > 0);
        assertTrue(uav.getMaxSpeed() > 0);
        assertTrue(uav.getWingspan() > 0);
        assertTrue(uav.getWeight() > 0);
    }

    @Test
    void shouldGenerateSequentialCodes() {
        Uav uav1 = generator.generate(1);
        Uav uav2 = generator.generate(2);

        assertEquals("UAV-AI-0001", uav1.getUavCode());
        assertEquals("UAV-AI-0002", uav2.getUavCode());
    }

    @Test
    void shouldGenerateDifferentUavsEachTime() {
        Uav uav1 = generator.generate(1);
        Uav uav2 = generator.generate(2);

        // At minimum manufacturer or model should vary across multiple runs
        // We run 20 times to verify randomness produces variety
        boolean varied = false;
        for (int i = 0; i < 20; i++) {
            Uav a = generator.generate(i);
            Uav b = generator.generate(i + 100);
            if (!a.getModel().equals(b.getModel())
                    || !a.getManufacturer().equals(b.getManufacturer())) {
                varied = true;
                break;
            }
        }
        assertTrue(varied, "AI generator should produce varied results across multiple calls");
    }

    @Test
    void shouldMarkAsAiGenerated() {
        Uav uav = generator.generate(42);

        assertEquals(1, uav.getAiGenerated());
        assertEquals("由AI规则引擎自动生成", uav.getRemark());
    }
}

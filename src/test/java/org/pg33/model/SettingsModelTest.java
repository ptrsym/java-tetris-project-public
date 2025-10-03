package org.pg33.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SettingsModelTest {

    @Test
    void getInstanceLoadsConfigurationFromJson() {
        SettingsModel firstInstance = new SettingsModel("Tetris-Settings-test.json");

        assertEquals(false, firstInstance.getExtendedPlayEnabled(), "Extended play flag should mirror the configuration file");
        assertEquals(false, firstInstance.getMusicEnabled(), "Music flag should mirror the configuration file");
        assertEquals(10, firstInstance.getFieldWidth(), "Field width should match the configured value");
        assertEquals(20, firstInstance.getFieldHeight(), "Field height should match the configured value");
        assertEquals(1, firstInstance.getLevel(), "Level should match the configured value");
    }
}

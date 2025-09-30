package org.pg33.model;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import org.pg33.util.FileUtil;

import static org.junit.jupiter.api.Assertions.*;

class SettingsModelTest {

    @Test
    void getInstanceLoadsConfigurationFromJson() {
        SettingsModel firstInstance = SettingsModel.getInstance();
        SettingsModel secondInstance = SettingsModel.getInstance();

        assertSame(firstInstance, secondInstance, "SettingsModel should return the singleton instance");

        Gson gson = new Gson();
        JsonObject configuredValues = gson.fromJson(FileUtil.loadFromJsonFile("Tetris-Settings.json"), JsonObject.class);

        assertEquals(configuredValues.get("extendedPlayEnabled").getAsBoolean(), firstInstance.getExtendedPlayEnabled(), "Extended play flag should mirror the configuration file");
        assertEquals(configuredValues.get("musicEnabled").getAsBoolean(), firstInstance.getMusicEnabled(), "Music flag should mirror the configuration file");
        assertEquals(configuredValues.get("fieldWidth").getAsInt(), firstInstance.getFieldWidth(), "Field width should match the configured value");
        assertEquals(configuredValues.get("fieldHeight").getAsInt(), firstInstance.getFieldHeight(), "Field height should match the configured value");
        assertEquals(configuredValues.get("level").getAsInt(), firstInstance.getLevel(), "Level should match the configured value");
    }
}

package com.tomw.storagesense;

import com.tomw.storagesense.config.ModConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return (Screen parent) -> {
            ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("StorageSense Config"));

            ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
            ConfigEntryBuilder eb = builder.entryBuilder();

            general.addEntry(eb.startBooleanToggle(Text.literal("Show Inventory Full Alert"), ModConfig.get().showInventoryFullAlert)
                .setDefaultValue(true)
                .setSaveConsumer(ModConfig::setShowInventoryFullAlert)
                .build());

            general.addEntry(eb.startBooleanToggle(Text.literal("Show Chest Full Alert"), ModConfig.get().showChestFullAlert)
                .setDefaultValue(true)
                .setSaveConsumer(ModConfig::setShowChestFullAlert)
                .build());

            builder.setSavingRunnable(ModConfig::save);
            return builder.build();
        };
    }
}



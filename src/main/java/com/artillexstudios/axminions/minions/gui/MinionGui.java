package com.artillexstudios.axminions.minions.gui;

import com.artillexstudios.axapi.config.YamlConfiguration;
import com.artillexstudios.axapi.context.ContextKey;
import com.artillexstudios.axapi.context.HashMapContext;
import com.artillexstudios.axapi.gui.configuration.ConfigurationBackedGui;
import com.artillexstudios.axapi.gui.configuration.ConfigurationBackedGuiBuilder;
import com.artillexstudios.axapi.gui.configuration.actions.Actions;
import com.artillexstudios.axapi.gui.inventory.Gui;
import com.artillexstudios.axapi.gui.inventory.GuiItem;
import com.artillexstudios.axapi.gui.inventory.GuiKeys;
import com.artillexstudios.axapi.items.WrappedItemStack;
import com.artillexstudios.axminions.AxMinionsPlugin;
import com.artillexstudios.axminions.minions.Minion;
import com.artillexstudios.axminions.minions.gui.actions.ChargeMinionAction;
import com.artillexstudios.axminions.minions.gui.actions.LinkToContainerAction;
import com.artillexstudios.axminions.minions.gui.actions.PickupMinionAction;
import com.artillexstudios.axminions.utils.FileUtils;
import org.bukkit.inventory.ItemStack;

public final class MinionGui {
    public static ContextKey<Minion> MINION = new ContextKey<>("minion", Minion.class);
    private static final YamlConfiguration<?> MINION_CONFIG = YamlConfiguration.of(FileUtils.PLUGIN_DIRECTORY.resolve("guis").resolve("minion.yml"))
            .withDefaults(AxMinionsPlugin.instance().getResource("guis/minion.yml"))
            .build();

    public static final ConfigurationBackedGui<Gui> GUI;

    static {
        Actions.INSTANCE.register("charge", ChargeMinionAction::new);
        Actions.INSTANCE.register("pickup", PickupMinionAction::new);
        Actions.INSTANCE.register("link", LinkToContainerAction::new);
        MINION_CONFIG.load();
        GUI = ConfigurationBackedGuiBuilder.builder(MINION_CONFIG, false)
                .onPlayerInventoryClick(guiEventContext -> {
                    HashMapContext context = guiEventContext.context();
                    Minion minion = context.get(MINION);
                    if (minion == null) {
                        return;
                    }

                    ItemStack tool = minion.tool();
                    if (tool == null || tool.getType().isAir()) {
                        minion.withTool(guiEventContext.event().getCurrentItem());
                        guiEventContext.event().setCancelled(true);
                        guiEventContext.event().setCurrentItem(null);
                    } else {
                        minion.withTool(guiEventContext.event().getCurrentItem());
                        guiEventContext.event().setCancelled(true);
                        guiEventContext.event().setCurrentItem(tool);
                    }

                    Gui gui1 = context.get(GuiKeys.GUI);
                    gui1.open();
                }).withPostConfigurationLoadContext(((gui, globalContext) -> {
                    Integer integer = MINION_CONFIG.getInteger("tool-slot");
                    Minion minion = globalContext.get(MINION);
                    if (minion == null) {
                        return;
                    }

                    gui.setItem(integer == null ? 0 : integer, new GuiItem(_ -> WrappedItemStack.wrap(minion.tool()), (context, inventoryClickEvent) -> {
                        Minion clickedMinion = context.get(MINION);
                        if (clickedMinion == null) {
                            return;
                        }

                        ItemStack tool = clickedMinion.tool();
                        minion.withTool(null);
                        inventoryClickEvent.setCancelled(true);
                        inventoryClickEvent.setCurrentItem(tool);
                        Gui gui1 = context.get(GuiKeys.GUI);
                        gui1.open();
                    }));
                })).build();
    }
}

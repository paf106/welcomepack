package com.pabloaf.welcomepack;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import static net.minecraftforge.versions.forge.ForgeVersion.MOD_ID;

// The value here should match an entry in the META-INF/mods.toml file
@Mod("welcomepackmod")
public class WelcomePackMod {
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TAG_KEY = MOD_ID + ":received_starter_items";

    public WelcomePackMod() {
        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getPlayer();

        // Solo en servidor (evita doble ejecución en cliente)
        if (player.level.isClientSide) return;

        CompoundTag persistent = player.getPersistentData();
        if (persistent.getBoolean(TAG_KEY)) {
            return; // ya recibió el kit
        }

        // --- Da objetos ---
        giveOrDrop(player, new ItemStack(Items.IRON_SWORD, 1));
        giveOrDrop(player, new ItemStack(Items.BREAD, 16));
        giveOrDrop(player, new ItemStack(Items.TORCH, 32));

        // Marcar como entregado
        persistent.putBoolean(TAG_KEY, true);
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        // Intenta meterlo en inventario; si no cabe, lo suelta en el suelo
        boolean added = player.getInventory().add(stack);
        if (!added) {
            player.drop(stack, false);
        }
    }


}

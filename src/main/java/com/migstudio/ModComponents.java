package com.migstudio;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import org.jetbrains.annotations.NotNull;

public class ModComponents {
    public static final DataComponentType<@NotNull ItemStack> ATTACHED_DISC_COMPONENT = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(PortableJukeboxReloaded.MOD_ID, "song"),
            DataComponentType.<@NotNull ItemStack>builder().persistent(ItemStack.CODEC).build()
    );

    public static void initialize() {
        PortableJukeboxReloaded.LOGGER.info("PortableJukeboxReloaded components initialized!");
    }
}

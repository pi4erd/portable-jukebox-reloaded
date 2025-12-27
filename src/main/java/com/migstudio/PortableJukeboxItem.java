package com.migstudio;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;

public class PortableJukeboxItem extends Item {
    public PortableJukeboxItem(Properties properties) {
        super(properties);
    }

    private void playSong(@NotNull Level world, @NotNull Player user, @NotNull Holder<@NotNull  SoundEvent> sound) {
        world.playSeededSound(user, user, sound, SoundSource.RECORDS, 1.0f, 1.0f, 0);
    }

    @Override
    public void appendHoverText(
            ItemStack jukebox,
            @NotNull TooltipContext tooltipContext,
            @NotNull TooltipDisplay tooltipDisplay,
            @NotNull Consumer<Component> consumer,
            @NotNull TooltipFlag tooltipFlag
    ) {
        ItemStack discItem = jukebox.get(ModComponents.ATTACHED_DISC_COMPONENT);

        if(discItem == null) {
            consumer.accept(Component.translatable("item.portable-jukebox-reloaded.portable_jukebox.song_none"));
        } else {
            if(!discItem.has(DataComponents.JUKEBOX_PLAYABLE)) {
                jukebox.remove(ModComponents.ATTACHED_DISC_COMPONENT);
                return;
            }

            HolderLookup.Provider registries = tooltipContext.registries();

            if(registries == null) {
                throw new RuntimeException("This workn't");
            }

            var song = JukeboxSong.fromStack(registries, discItem);
            if(song.isEmpty()) {
                jukebox.remove(ModComponents.ATTACHED_DISC_COMPONENT);
                return;
            }

            Component songDescription = song.get().value().description();
            consumer.accept(Component.translatable("item.portable-jukebox-reloaded.portable_jukebox.song_tooltip", songDescription.getString()));
        }
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level world, @NotNull Player user, @NotNull InteractionHand hand) {
        ItemStack jukebox = user.getItemInHand(hand);
        ItemStack discItem = jukebox.get(ModComponents.ATTACHED_DISC_COMPONENT);

        if(user.isCrouching()) {
            // remove component and drop disc
            if(discItem != null) {
                jukebox.remove(ModComponents.ATTACHED_DISC_COMPONENT);
                user.drop(discItem, false);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        } else {
            PortableJukeboxReloaded.LOGGER.debug("Doing things with {}", discItem);

            if (hand == InteractionHand.OFF_HAND) {
                // try to put disc in the player
                ItemStack musicDisc = user.getMainHandItem();

                // TODO: Use JukeboxPlayable to detect discs
                JukeboxPlayable playable = musicDisc.get(DataComponents.JUKEBOX_PLAYABLE);

                if(playable != null) {
                    ItemStack musicDisc2 = musicDisc.consumeAndReturn(1, user);
                    jukebox.set(ModComponents.ATTACHED_DISC_COMPONENT, musicDisc2);
                    return InteractionResult.SUCCESS.heldItemTransformedTo(jukebox);
                }
            }

            if (discItem == null) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }

            PortableJukeboxReloaded.LOGGER.debug("Found data: {}", discItem);

            // attach playing music on player
            if(!discItem.has(DataComponents.JUKEBOX_PLAYABLE)) {
                PortableJukeboxReloaded.LOGGER.error("Jukebox had a non-jukebox playable value attached: {}", discItem);
                jukebox.remove(ModComponents.ATTACHED_DISC_COMPONENT);
                return InteractionResult.FAIL;
            }

            var song = JukeboxSong.fromStack(world.registryAccess(), discItem);
            if(song.isEmpty()) {
                jukebox.remove(ModComponents.ATTACHED_DISC_COMPONENT);
                return InteractionResult.FAIL;
            }

            Holder<@NotNull SoundEvent> sound = song
                    .get()
                    .value()
                    .soundEvent();

            playSong(world, user, sound);

            return InteractionResult.SUCCESS;
        }
    }
}

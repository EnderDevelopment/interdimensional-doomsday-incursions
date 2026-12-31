package com.example.doomsdayinvasions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Nether Star Bomb: on use, triggers a massive doomsday blast that
 * permanently stops any incursion whose rally point is nearby, and
 * clears all hostile raiders in a wide radius.
 */
public class NetherStarBombItem extends Item {
    public static final int BLAST_RADIUS = 64;

    public NetherStarBombItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            BlockPos center = player.blockPosition();
            detonate(serverLevel, center);
            InvasionManager.onCounterstrike(serverLevel, center, "the Nether Star Bomb");
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void detonate(ServerLevel level, BlockPos center) {
        level.explode(null, null, null,
                center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5,
                6.0F, Level.ExplosionInteraction.MOB);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5, 3, 4.0, 2.0, 4.0, 0);
        level.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 3.0F, 0.8F);
        for (Player viewer : level.players()) {
            viewer.sendSystemMessage(Component.literal(
                    "The Nether Star Bomb detonated with the force of a dying star!"));
        }
    }
}

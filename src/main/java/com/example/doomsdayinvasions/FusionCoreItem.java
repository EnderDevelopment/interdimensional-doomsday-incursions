package com.example.doomsdayinvasions;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Dimensional Fusion Core: a rare endgame item. Using it fuses the attacking
 * dimensions with the Overworld: all active incursions are permanently ended,
 * all hostile raiders are removed, no further incursions can ever start, and
 * every player is given a beacon as a peace offering.
 */
public class FusionCoreItem extends Item {
    public FusionCoreItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        MinecraftServer server = level.getServer();
        if (server == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (DoomsdayConfig.fused) {
            player.sendSystemMessage(Component.literal(
                    "The dimensions are already fused. The war is over."));
            return InteractionResultHolder.fail(stack);
        }

        DoomsdayConfig.fused = true;
        for (ServerLevel dim : server.getAllLevels()) {
            for (var raiders : dim.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class,
                    new net.minecraft.world.phys.AABB(player.blockPosition()).inflate(256.0),
                    m -> m.isPersistenceRequired())) {
                dim.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL,
                        raiders.getX(), raiders.getY() + 1.0, raiders.getZ(), 30, 0.5, 1.0, 0.5, 0.5);
                raiders.discard();
            }
        }
        DoomsdayConfig.resetInvasions();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.sendSystemMessage(Component.literal(
                    "DIMENSIONAL FUSION COMPLETE. Nether, End and Overworld are now one world."));
            p.sendSystemMessage(Component.literal(
                    "No incursion can ever breach the merged dimensions again."));
            p.addItem(new ItemStack(net.minecraft.world.item.Items.BEACON));
            p.level().playSound(null, p.blockPosition(),
                    net.minecraft.sounds.SoundEvents.END_PORTAL_SPAWN,
                    net.minecraft.sounds.SoundSource.MASTER, 2.0F, 1.2F);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}

package com.example.doomsdayinvasions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Beacon Laser: right click any beacon beam while holding it (or right click
 * the beacon block) to fire a piercing laser along the beam direction. The
 * laser burns hostile raiders in the line and can shatter an incursion whose
 * rally point lies along the beam.
 */
public class BeaconLaserItem extends Item {
    public static final double BEAM_RANGE = 96.0;
    public static final double BEAM_WIDTH = 3.0;

    public BeaconLaserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        if (level.getBlockState(clicked).getBlock() instanceof BeaconBeamBlock
                || level.getBlockState(clicked).is(Blocks.BEACON)) {
            return fire(level, context.getPlayer(), clicked.above(), Direction.UP, context.getHand());
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return fire(level, player, player.blockPosition().above(), Direction.UP, hand);
    }

    private InteractionResult fire(Level level, Player player, BlockPos origin, Direction direction, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            Vec3 start = Vec3.atCenterOf(origin);
            Vec3 end = start.add(Vec3.atLowerCornerOf(direction.getNormal()).scale(BEAM_RANGE));
            AABB beamBox = new AABB(start, end).inflate(BEAM_WIDTH);

            int hits = 0;
            for (var mob : serverLevel.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, beamBox)) {
                hits++;
                mob.hurtServer(serverLevel, serverLevel.damageSources().magic(), 40.0F);
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        mob.getX(), mob.getY() + 1.0, mob.getZ(), 12, 0.4, 1.0, 0.4, 0.05);
            }
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    start.x, start.y, start.z, 60, 0.5, 2.0, 0.5, 0.3);
            serverLevel.playSound(null, origin, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0F, 1.6F);

            BlockPos ground = origin.below();
            InvasionManager.onCounterstrike(serverLevel, ground, "the Beacon Laser");
            if (hits > 0 && player != null) {
                player.sendSystemMessage(Component.literal(
                        "Beacon laser fired: " + hits + " raider(s) vaporized."));
            }
            ItemStack stack = player != null ? player.getItemInHand(hand) : ItemStack.EMPTY;
            if (player != null && !player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, serverLevel, player, p -> {
                });
            }
            player.getCooldowns().addCooldown(this, 40);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }
}

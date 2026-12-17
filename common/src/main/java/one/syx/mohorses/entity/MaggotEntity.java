package one.syx.mohorses.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import one.syx.mohorses.item.ModSpawnEggItem;
import one.syx.mohorses.registry.SoundRegistry;
import org.jetbrains.annotations.Nullable;

public class MaggotEntity extends Monster {
    private int wiggleTicks = 0;

    public MaggotEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);

        this.xpReward = 1 + getRandom().nextInt(3);
    }

    /// The ticks the current wiggle still runs, 0 when the maggot is not wiggling. Counted on both sides, so the client
    /// sees its own wiggles
    public int wiggleTicks() {
        return this.wiggleTicks;
    }

    /// Harmless, so it stays in peaceful mode too, as in the newer versions
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    /// The middle mouse button in creative mode picks the spawn egg
    @Override
    public @Nullable ItemStack getPickResult() {
        return ModSpawnEggItem.pick(getType());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.wiggleTicks > 0) {
            this.wiggleTicks--;
        }
        else if (getRandom().nextInt(20) == 0) {
            // On average once a second, wiggle for two seconds
            this.wiggleTicks = 40;
        }
    }

    /// Monsters sound like a hurt player by default; a maggot only squishes
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.MAGGOT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundRegistry.MAGGOT_DEATH.get();
    }

    /// Crawling makes no sound
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}

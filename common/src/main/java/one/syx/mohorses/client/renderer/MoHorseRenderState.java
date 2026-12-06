package one.syx.mohorses.client.renderer;

import net.minecraft.world.item.DyeColor;
import one.syx.mohorses.entity.HorseKind;
import org.jetbrains.annotations.Nullable;

/// What the horse renderer, model and layers need to know about a [one.syx.mohorses.entity.MoHorse] for one frame.
/// The renderer fills it in before it draws the horse.
public class MoHorseRenderState {
    public float ageInTicks;
    public boolean isBaby;
    public boolean isInvisible;
    public boolean hasChest;
    public float walkAnimationPos;
    public float walkAnimationSpeed;
    /// Where the horse is, in the world
    public double x;
    public double y;
    public double z;
    /// How much bigger than its model it is drawn
    public float scale = 1.0F;

    public HorseKind kind = HorseKind.ZEBRA;
    /// The kind whose model and texture are shown: the own kind, or while transforming sometimes the target kind
    public HorseKind displayedKind = HorseKind.ZEBRA;
    /// The colour a Fairy Horse was dyed, or null for its natural white
    public @Nullable DyeColor fairyColor;
    /// How far an undead kind has rotted
    public int decayStage;
    /// How opaque a ghost is drawn (1 for every other kind)
    public float ghostOpacity = 1.0F;
    /// How dark it is around it, from 0 (daylight, or light blocks) to 1
    public float darkness;
    /// Where the ground below it is
    public double groundY;
    /// Drawn hovering (ghosts)
    public boolean floating;
    /// How far the legs are swept back, 0 (normal) to 1 (ghosts always, winged horses in flight)
    public float legSweep;
    /// Flickering to the look of a vanilla zombie horse (Essence of Undead on a plain kind)
    public boolean showsZombieHorse;
    /// A whipped unicorn charging, head down
    public boolean charging;
    /// A Nightmare fed with redstone
    public boolean ablaze;
    /// So that the eyes of several horses don't sparkle in step
    public float sparkleOffset;
    /// A zebra dancing to the Shuffling song
    public boolean shuffling;
    /// In the air with wings out
    public boolean flying;
    /// Flying and gaining height, so the wings beat hard
    public boolean flapping;
    /// How far the feathered wings are spread, 0 (folded) to 1 (out)
    public float wingSpread;
    /// How hard the feathered wings beat, 0 (gliding) to 1 (climbing)
    public float wingBeat;
    /// How far along the egg nuzzling is, or -1
    public float nuzzle = -1.0F;
}

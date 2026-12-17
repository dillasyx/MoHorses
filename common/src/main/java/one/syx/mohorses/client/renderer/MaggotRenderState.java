package one.syx.mohorses.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/// What the maggot model needs to know: how much of its current wiggle is left
public class MaggotRenderState extends LivingEntityRenderState {
    /// The ticks the current wiggle still runs (with the partial tick), 0 or less when it is not wiggling
    public float wiggleTicks;
}

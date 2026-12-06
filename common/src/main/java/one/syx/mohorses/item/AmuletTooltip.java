package one.syx.mohorses.item;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.CustomData;

/// Tooltip image of a full amulet: the stored animal, drawn by the client as a small preview
public record AmuletTooltip(CustomData data) implements TooltipComponent {
}

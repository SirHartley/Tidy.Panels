package tidypanels.commodities;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.ui.UIComponentAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import patchlib.api.ref.MethodRef;

import java.util.List;

final class CourseRow implements Runnable {

    private final Runnable vanilla;
    private final TooltipMakerAPI tooltip;
    private final SectorEntityToken target;
    private final MethodRef labels;
    private CustomPanelAPI arrow;

    CourseRow(Runnable vanilla, TooltipMakerAPI tooltip, SectorEntityToken target, MethodRef labels) {
        this.vanilla = vanilla;
        this.tooltip = tooltip;
        this.target = target;
        this.labels = labels;
    }

    @Override
    public void run() {
        vanilla.run();
        List<?> cells = labels.call();
        if (cells.isEmpty() || !(cells.get(cells.size() - 1) instanceof UIComponentAPI last)) return;
        UIPanelAPI cell = last.getParent();
        if (cell == null) return;
        // tables in tooltips skip input, so the arrow sits on the tooltip itself and follows the cell
        if (arrow == null) {
            arrow = Global.getSettings().createCustom(CourseArrow.SIZE, cell.getPosition().getHeight(), new CourseArrow(target));
            tooltip.addCustomDoNotSetPosition(arrow);
        }
        arrow.getPosition().setSize(CourseArrow.SIZE, cell.getPosition().getHeight());
        arrow.getPosition().rightOfMid(cell, -(CourseArrow.SIZE + CourseArrow.INSET));
    }
}

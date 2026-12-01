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
    private final MethodRef labels;
    private final CourseArrow arrow;
    private CustomPanelAPI panel;

    CourseRow(Runnable vanilla, TooltipMakerAPI tooltip, SectorEntityToken target, MethodRef labels) {
        this.vanilla = vanilla;
        this.tooltip = tooltip;
        this.labels = labels;
        arrow = new CourseArrow(target);
    }

    @Override
    public void run() {
        vanilla.run();
        List<?> cells = labels.call();
        if (cells.isEmpty() || !(cells.get(cells.size() - 1) instanceof UIComponentAPI last)) return;
        UIPanelAPI cell = last.getParent();
        if (cell == null) return;
        // tables in tooltips skip input, so the arrow's panel sits on the tooltip and is never placed
        if (panel == null) {
            panel = Global.getSettings().createCustom(CourseArrow.SIZE, CourseArrow.SIZE, arrow);
            tooltip.addCustomDoNotSetPosition(panel);
        }
        arrow.follow(panel.getPosition().getParent(), cell.getPosition());
    }
}

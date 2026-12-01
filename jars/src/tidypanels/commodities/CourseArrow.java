package tidypanels.commodities;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.PositionAPI;
import com.fs.starfarer.api.util.Misc;

import java.awt.Color;
import java.util.List;

final class CourseArrow extends BaseCustomUIPanelPlugin {

    static final float SIZE = 16f;
    // the inset vanilla gives its direction arrows in the star system cell
    static final float INSET = 5f;
    static final float REST_ALPHA = 0.75f;

    private final SectorEntityToken target;
    private final SpriteAPI sprite = Global.getSettings().getSprite("codex", "nav_forward");
    private PositionAPI host;
    private PositionAPI cell;

    CourseArrow(SectorEntityToken target) {
        this.target = target;
    }

    void follow(PositionAPI host, PositionAPI cell) {
        this.host = host;
        this.cell = cell;
    }

    @Override
    public void render(float alphaMult) {
        if (!attached()) return;
        boolean onCourse = target == Global.getSector().getUIData().getCourseTarget();
        boolean hovered = contains(Global.getSettings().getMouseX(), Global.getSettings().getMouseY());
        Color color = onCourse ? Misc.getPositiveHighlightColor() : hovered ? Misc.getBrightPlayerColor() : Misc.getBasePlayerColor();
        sprite.setSize(SIZE, SIZE);
        sprite.setColor(color);
        sprite.setAlphaMult(alphaMult * (onCourse || hovered ? 1f : REST_ALPHA));
        sprite.render(Math.round(left()), Math.round(cell.getCenterY() - SIZE / 2f));
    }

    // an unconsumed click closes the tooltip
    @Override
    public void processInput(List<InputEventAPI> events) {
        if (!attached()) return;
        for (InputEventAPI event : events) {
            if (event.isConsumed() || !event.isLMBEvent() || !contains(event.getX(), event.getY())) continue;
            event.consume();
            if (!event.isLMBDownEvent()) continue;
            Global.getSector().layInCourseFor(target);
            Global.getSoundPlayer().playUISound("ui_button_pressed", 1f, 1f);
        }
    }

    // another mod can remove the table after the tooltip shows, its cells then no longer lead up to the host
    private boolean attached() {
        for (PositionAPI position = cell; position != null; position = position.getParent()) {
            if (position == host) return true;
        }
        return false;
    }

    private float left() {
        return cell.getX() + cell.getWidth() - SIZE - INSET;
    }

    private boolean contains(float x, float y) {
        return x >= left() && x < left() + SIZE && y >= cell.getY() && y < cell.getY() + cell.getHeight();
    }
}

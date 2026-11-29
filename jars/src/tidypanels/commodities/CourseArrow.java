package tidypanels.commodities;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.PositionAPI;
import com.fs.starfarer.api.ui.UIComponentAPI;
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
    private PositionAPI position;
    private UIComponentAPI cell;
    private boolean placed;

    CourseArrow(SectorEntityToken target) {
        this.target = target;
    }

    void follow(PositionAPI position, UIComponentAPI cell) {
        this.position = position;
        this.cell = cell;
        placed = false;
    }

    @Override
    public void render(float alphaMult) {
        place();
        boolean onCourse = target == Global.getSector().getUIData().getCourseTarget();
        boolean hovered = contains(Global.getSettings().getMouseX(), Global.getSettings().getMouseY());
        Color color = onCourse ? Misc.getPositiveHighlightColor() : hovered ? Misc.getBrightPlayerColor() : Misc.getBasePlayerColor();
        sprite.setSize(SIZE, SIZE);
        sprite.setColor(color);
        sprite.setAlphaMult(alphaMult * (onCourse || hovered ? 1f : REST_ALPHA));
        sprite.render(Math.round(position.getX()), Math.round(position.getCenterY() - SIZE / 2f));
    }

    // an unconsumed click closes the tooltip
    @Override
    public void processInput(List<InputEventAPI> events) {
        place();
        for (InputEventAPI event : events) {
            if (event.isConsumed() || !event.isLMBEvent() || !contains(event.getX(), event.getY())) continue;
            event.consume();
            if (!event.isLMBDownEvent()) continue;
            Global.getSector().layInCourseFor(target);
            Global.getSoundPlayer().playUISound("ui_button_pressed", 1f, 1f);
        }
    }

    // anchoring on the cell throws when the tooltip sorts its children, the cell is no sibling
    // rows run before their table is attached, so the offset is taken once the tooltip shows
    private void place() {
        if (placed) return;
        PositionAPI parent = position.getParent();
        PositionAPI box = cell.getPosition();
        position.setSize(SIZE, box.getHeight());
        position.inTL(box.getX() + box.getWidth() - SIZE - INSET - parent.getX(),
                parent.getY() + parent.getHeight() - box.getY() - box.getHeight());
        placed = true;
    }

    private boolean contains(float x, float y) {
        return x >= position.getX() && x < position.getX() + position.getWidth()
                && y >= position.getY() && y < position.getY() + position.getHeight();
    }
}

package tidypanels.submarkets;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SettingsAPI;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.PositionAPI;
import com.fs.starfarer.api.ui.UIComponentAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import org.lwjgl.opengl.GL11;
import patchlib.api.context.MethodCallContext;
import patchlib.api.match.ClassMatch;
import patchlib.api.match.MethodMatch;
import patchlib.api.match.MethodType;
import patchlib.api.patch.Patch;
import patchlib.api.patch.RedirectMethodCall;

import java.awt.Color;

// 0.98.5a-RC6: com.fs.starfarer.campaign.ui.C, the submarket button render panel; the only class in its package with this constructor
@Patch(target = @ClassMatch(subtype = UIPanelAPI.class, packageName = "com.fs.starfarer.campaign.ui",
        methodMatches = @MethodMatch(methodType = MethodType.CONSTRUCTOR,
                parameterTypes = {String.class, String.class, Color.class, Color.class, Color.class})))
public class LabelClipPatch {

    // the name is the only LabelAPI rendered in renderImpl, the icon renders through a class that is no LabelAPI
    @RedirectMethodCall(target = @MethodMatch(methodName = "renderImpl", parameterCount = 1),
            call = @MethodMatch(methodName = "render", parameterTypes = float.class),
            owner = @ClassMatch(subtype = LabelAPI.class))
    public static void clipName(MethodCallContext context) {
        if (RenderPanels.submarketButton(context) == null || !(context.getSelf() instanceof UIComponentAPI panel)) {
            context.call();
            return;
        }
        PositionAPI position = panel.getPosition();
        float left = position.getX() + SubmarketGrid.BORDER;
        float right = position.getX() + position.getWidth() - SubmarketGrid.BORDER;
        float bottom = position.getY();
        float top = position.getY() + position.getHeight();
        // no glGet here, it makes the cpu wait on the gpu; ancestor bounds stand in for active clips, zero size ones clip nothing
        for (UIPanelAPI parent = panel.getParent(); parent != null; parent = parent.getParent()) {
            PositionAPI bounds = parent.getPosition();
            if (bounds.getWidth() <= 0f || bounds.getHeight() <= 0f) continue;
            left = Math.max(left, bounds.getX());
            right = Math.min(right, bounds.getX() + bounds.getWidth());
            bottom = Math.max(bottom, bounds.getY());
            top = Math.min(top, bounds.getY() + bounds.getHeight());
        }
        SettingsAPI settings = Global.getSettings();
        // same virtual to framebuffer scale the vanilla clip stack uses
        float scaleX = settings.getScreenWidthPixels() / settings.getScreenWidth();
        float scaleY = settings.getScreenHeightPixels() / settings.getScreenHeight();
        int x0 = Math.round(left * scaleX);
        int x1 = Math.round(right * scaleX);
        int y0 = Math.round(bottom * scaleY);
        int y1 = Math.round(top * scaleY);
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x0, y0, Math.max(0, x1 - x0), Math.max(0, y1 - y0));
        try {
            context.call();
        } finally {
            GL11.glPopAttrib();
        }
    }
}

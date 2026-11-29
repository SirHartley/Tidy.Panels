package tidypanels.commodities;

import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import patchlib.api.context.MethodCallContext;
import patchlib.api.match.ClassMatch;
import patchlib.api.match.MethodMatch;
import patchlib.api.patch.Patch;
import patchlib.api.patch.RedirectMethodCall;
import patchlib.api.query.FieldQuery;
import patchlib.api.query.MethodQuery;
import patchlib.api.spec.FieldQuerySpec;
import patchlib.api.spec.MethodQuerySpec;

// 0.98.5a-RC6: the price tables are built in anonymous tooltips of com.fs.starfarer.ui.impl.CargoTooltipFactory,
// their rows are com.fs.starfarer.ui.impl.newsuper; only the class names will change
@Patch(target = @ClassMatch(subtype = TooltipMakerAPI.class, packageName = "com.fs.starfarer.ui.impl"))
public class CourseArrowPatch {

    // the row's after create runnable captures the market of its row
    private static final FieldQuerySpec MARKET = FieldQuery.create().subtype(MarketAPI.class).build();
    // one label per column, the last one sits in the dist (ly) cell
    private static final MethodQuerySpec LABELS = MethodQuery.create().methodName("getLabels").parameterCount(0).build();

    // vanilla places its direction arrows in this runnable, it runs each time the row lays out its cells
    @RedirectMethodCall(target = @MethodMatch(methodName = "createImpl", parameterCount = 1),
            call = @MethodMatch(methodName = "setAfterCreate", parameterTypes = Runnable.class))
    public static void wrapRow(MethodCallContext context) {
        Object vanilla = context.getCallArg(0);
        Object row = context.getCallReceiver();
        if (!CourseSettings.courseArrows() || !(context.getSelf() instanceof TooltipMakerAPI tooltip)
                || !(vanilla instanceof Runnable runnable) || !context.hasField(MARKET, vanilla)
                || !context.hasMethod(LABELS, row)) {
            context.call();
            return;
        }
        MarketAPI market = (MarketAPI) context.getField(MARKET, vanilla).get();
        context.call(new CourseRow(runnable, tooltip, market.getPrimaryEntity(), context.getMethod(LABELS, row)));
    }
}

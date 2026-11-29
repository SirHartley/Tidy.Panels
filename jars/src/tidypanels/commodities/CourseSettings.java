package tidypanels.commodities;

import lunalib.lunaSettings.LunaSettings;
import tidypanels.submarkets.LayoutSettings;

public final class CourseSettings {

    public static final String COURSE_ARROWS = "tidypanels_course_arrows";
    public static final boolean COURSE_ARROWS_DEFAULT = true;

    private CourseSettings() {
    }

    // read once per tooltip build, which happens when it shows or expands
    public static boolean courseArrows() {
        return courseArrows(LunaSettings.getBoolean(LayoutSettings.MOD_ID, COURSE_ARROWS));
    }

    public static boolean courseArrows(Boolean value) {
        return value != null ? value : COURSE_ARROWS_DEFAULT;
    }
}

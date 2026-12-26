package dev.bedanta.axis;

/** Settings are app-wide. Each instrument has its own independent help topics. */
enum SheetContent {
    SETTINGS("Settings"),
    COMPASS("How to use Compass",
        new Tip("Read a bearing", "Hold the phone flat and point the top edge ahead. The red needle points north. The four main bearings are N 000°, E 090°, W 270° and S 180°."),
        new Tip("Steady the needle", "Move away from magnets and metal. Slowly trace a figure eight with your phone until the bearing settles."),
        new Tip("Hold a direction", "Point at a landmark and tap Hold to freeze the bearing. Tap Resume to track your direction again.")),
    LEVELLER("How to use Leveller",
        new Tip("Find level", "Lay the phone face up. The bubble moves towards the higher edge. LEVEL appears within 0.5° of your reference."),
        new Tip("Compare two slopes", "Tap Set zero on the first surface, then move the phone to the second. Tap Reset to measure from horizontal again."),
        new Tip("Avoid a false tilt", "Keep the camera bump clear of the surface. Tap Hold before lifting the phone to read the result."));

    static final class Tip {
        final String title, text;
        Tip(String title,String text){this.title=title;this.text=text;}
    }
    final String title;
    final Tip[] tips;
    SheetContent(String title,Tip... tips){this.title=title;this.tips=tips;}
    static SheetContent helpFor(boolean level){return level?LEVELLER:COMPASS;}
}

package dev.bedanta.axis;

import dev.bedanta.axis.Face.Palette;

class SettingsTest {
    public static void main(String[] args){
        for(boolean night:new boolean[]{false,true}){
            assert Palette.resolve("System",night)==(night?Palette.DARK:Palette.LIGHT);
            assert Palette.resolve("Light",night)==Palette.LIGHT;
            assert Palette.resolve("Dark",night)==Palette.DARK;
            assert Palette.resolve("AMOLED",night)==Palette.AMOLED;
        }
        assert Palette.AMOLED.bg==0xff000000 && Palette.AMOLED.sheet==0xff000000;
        assert Palette.DARK.bg!=Palette.AMOLED.bg;
        assert SheetContent.SETTINGS.tips.length==0;
        assert SheetContent.helpFor(false)==SheetContent.COMPASS;
        assert SheetContent.helpFor(true)==SheetContent.LEVELLER;
        for(boolean level:new boolean[]{false,true}){
            SheetContent help=SheetContent.helpFor(level);
            assert help.title.equals(level?"How to use Leveller":"How to use Compass");
            assert help.tips.length>0;
            for(SheetContent.Tip tip:help.tips){
                assert !tip.title.isEmpty() && !tip.text.isEmpty();
                assert !tip.text.contains(level?"bearing":"bubble");
            }
        }
        System.out.println("Theme choices, system changes, AMOLED backgrounds and help topics passed");
    }
}

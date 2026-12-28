package scribe.client.compat;
import net.minecraft.client.gui.screens.Screen;
public final class Keys {
    private Keys() {}
    public static boolean shiftHeldNow(){ return Screen.hasShiftDown(); }
    public static boolean ctrlHeldNow(){ return Screen.hasControlDown(); }
    public static boolean fastModifierHeld(){ return Screen.hasControlDown(); }
    public static boolean slowModifierHeld(){ return Screen.hasAltDown(); }
    public static boolean isLeftClick(int button){ return button==0; }
    public static boolean isRightClick(int button){ return button==1; }
    public static boolean alt(int keyCode,int modifiers){ return (modifiers&4)!=0; }
    public static boolean ctrl(int keyCode,int modifiers){ return (modifiers&2)!=0; }
    public static boolean isUp(int keyCode){ return keyCode==265; }
    public static boolean isDown(int keyCode){ return keyCode==264; }
    public static String ctrlName(boolean mac){ return mac?"Cmd":"Ctrl"; }
    public static String altName(boolean mac){ return mac?"Option":"Alt"; }
}

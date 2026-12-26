# Lifecycle 2.8 looks this getter up by reflection when used with Compose 1.6. The rule it ships only
# applies if R8 has not already removed the getter, so without this the release build crashes on launch.
-keep public class androidx.compose.ui.platform.AndroidCompositionLocals_androidKt {
    public static *** getLocalLifecycleOwner();
}

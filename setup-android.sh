set -e
npx cap add android
P=android/app/src/main/java/app/kotofokus
mkdir -p $P/guard
cp native/FocusGuardPlugin.java $P/guard/
cat > $P/MainActivity.java <<'J'
package app.kotofokus;

import android.os.Bundle;
import app.kotofokus.guard.FocusGuardPlugin;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
  @Override
  public void onCreate(Bundle b) {
    registerPlugin(FocusGuardPlugin.class);
    super.onCreate(b);
  }
}
J
cp -r resources/res/* android/app/src/main/res/
sed -i 's#</manifest>#<queries><intent><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent></queries></manifest>#' android/app/src/main/AndroidManifest.xml

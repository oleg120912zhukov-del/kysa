set -e
mkdir -p www
if [ -f index.html ]; then cp index.html www/index.html; fi
test -f www/index.html
PLUGIN=native/FocusGuardPlugin.java
if [ ! -f "$PLUGIN" ]; then PLUGIN=FocusGuardPlugin.java; fi
test -f "$PLUGIN"
npx cap add android
P=android/app/src/main/java/app/kotofokus
mkdir -p $P/guard
cp "$PLUGIN" $P/guard/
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
if [ -d resources/res ]; then cp -r resources/res/* android/app/src/main/res/; fi
sed -i 's#</manifest>#<queries><intent><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent></queries></manifest>#' android/app/src/main/AndroidManifest.xml

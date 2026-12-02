package app.kotofokus.guard;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@CapacitorPlugin(name = "FocusGuard")
public class FocusGuardPlugin extends Plugin {
  @PluginMethod
  public void ping(PluginCall c) { c.resolve(); }

  @PluginMethod
  public void listApps(PluginCall c) {
    PackageManager pm = getContext().getPackageManager();
    Intent i = new Intent(Intent.ACTION_MAIN);
    i.addCategory(Intent.CATEGORY_LAUNCHER);
    List<JSObject> out = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (ResolveInfo r : pm.queryIntentActivities(i, 0)) {
      String p = r.activityInfo.packageName;
      if (p.equals(getContext().getPackageName()) || !seen.add(p)) continue;
      JSObject o = new JSObject();
      o.put("name", r.loadLabel(pm).toString());
      o.put("pkg", p);
      out.add(o);
    }
    Collections.sort(out, (a, b) -> a.getString("name").compareToIgnoreCase(b.getString("name")));
    JSArray arr = new JSArray();
    for (JSObject o : out) arr.put(o);
    JSObject res = new JSObject();
    res.put("apps", arr);
    c.resolve(res);
  }

  @PluginMethod
  public void openApp(PluginCall c) {
    String p = c.getString("package");
    Intent i = p == null ? null : getContext().getPackageManager().getLaunchIntentForPackage(p);
    if (i == null) { c.reject("not found"); return; }
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    getContext().startActivity(i);
    c.resolve();
  }

  @Override
  protected void handleOnPause() {
    super.handleOnPause();
    final long at = System.currentTimeMillis();
    new Handler(Looper.getMainLooper()).postDelayed(() -> {
      PowerManager pm = (PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
      JSObject o = new JSObject();
      o.put("at", at);
      o.put("screenOff", !pm.isInteractive());
      notifyListeners("leave", o);
    }, 250);
  }

  @Override
  protected void handleOnResume() {
    super.handleOnResume();
    notifyListeners("back", new JSObject());
  }
}

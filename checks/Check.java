package com.peeks.quotatile;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.Button;
import java.util.*;

public class Check {
  static int checks;
  static void test(boolean yes) {if(!yes)throw new AssertionError("Failed #"+(checks+1));checks++;}
  public static void main(String[] args) {
    for(int api=24;api<=37;api++) {
      Build.VERSION.SDK_INT=api;
      for(boolean locked:new boolean[]{false,true}) {
        UsageTile t=new UsageTile(); t.locked=locked; t.onStartListening();
        test(t.tile.updated && t.tile.state==1 && "GPT 额度".equals(t.tile.label));
        test((api>=29)==(t.tile.subtitle!=null));
        t.onClick();
        if(locked){test(t.started==null && t.pendingUnlock!=null);t.pendingUnlock.run();}
        test(t.started.cls==UsageActivity.class);
        test((t.started.flags&Intent.FLAG_ACTIVITY_NEW_TASK)!=0);
        test((api>=34)==(t.pending!=null));
        if(api>=34)test((t.pending.flags & android.app.PendingIntent.FLAG_IMMUTABLE)!=0);
      }
      SetupActivity setup=new SetupActivity();setup.onCreate(null);
      ViewGroup layout=(ViewGroup)((ViewGroup)setup.root).children.get(0);
      List<Button> actions=new ArrayList<>();
      for(View child:layout.children)if(child instanceof Button)actions.add((Button)child);
      test(actions.size()==(api>=33?2:1));
      for(Button button:actions) {
        if(button.getId()==102) {
          button.click.onClick(button);test(setup.started.cls==UsageActivity.class);
        } else {
          for(int n:new int[]{2,1,0,1001,-1}) {
            setup.manager.result=n;
            Toast.shown=null;
            button.click.onClick(button);
            test(setup.manager.component.cls==UsageTile.class);
            test(Toast.shown.startsWith(n==2?"已添加":n==1?"已在控制中心":"下拉"));
          }
        }
      }
    }
    for(String brows:new String[]{"a.browser","android",null})for(int fail=0;fail<=3;fail++) {
      Intent.defaultBrowser=brows;
      UsageActivity a=new UsageActivity();a.failures=fail;a.onCreate(null);
      int count="a.browser".equals(brows)?3:2;
      if(fail>=count) {test(a.finished && a.started==null && Toast.shown.startsWith("找不到浏览器")); continue;}
      test(!a.finished&&a.attempts==fail+1);
      test("https://chatgpt.com/codex/settings/usage".equals(a.started.uri.s));
      test(a.requestCode==5 && a.started.extras.vals.containsKey("android.support.customtabs.extra.SESSION"));
      test(a.started.extras.vals.get("androidx.browser.customtabs.extra.INITIAL_ACTIVITY_HEIGHT_PX").equals(1400));
      test(Objects.equals(a.started.pkg,fail==count-1?null:fail==count-2?"com.android.chrome":"a.browser"));
      a.onActivityResult(5,0,null);test(a.finished);
    }
    UsageActivity restored=new UsageActivity();restored.onCreate(new Bundle());test(restored.attempts==0);
    System.out.println("PASS "+checks+" stubbed Android behavior assertions, SDK 24..37.");
  }
}

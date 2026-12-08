package com.ncc.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.FrameLayout;
import com.ncc.engine.input.MobileMovePad;

public final class MainActivity extends Activity {
    private GameSurface game;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        FrameLayout root = new FrameLayout(this);
        game = new GameSurface(this);
        root.addView(game, new FrameLayout.LayoutParams(-1,-1));
        MobileMovePad pad = new MobileMovePad(this);
        pad.setListener(new MobileMovePad.Listener() {
            public void onMove(float x,float y) { game.setMovement(x,y); }
            public void onRelease() { game.setMovement(0,0); }
        });
        FrameLayout.LayoutParams controls = new FrameLayout.LayoutParams(230,230,Gravity.BOTTOM|Gravity.LEFT);
        controls.setMargins(28,0,0,24);
        root.addView(pad,controls);
        setContentView(root);
    }
    @Override protected void onPause(){super.onPause();if(game!=null)game.onPause();}
    @Override protected void onResume(){super.onResume();if(game!=null)game.onResume();}
}

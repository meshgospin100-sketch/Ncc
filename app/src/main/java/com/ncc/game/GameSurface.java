package com.ncc.game;
import android.content.Context;
import android.opengl.GLSurfaceView;
import java.util.concurrent.atomic.AtomicReference;

public final class GameSurface extends GLSurfaceView {
    private final AtomicReference<float[]> movement = new AtomicReference<>(new float[]{0,0});
    public GameSurface(Context c) {
        super(c);
        setEGLContextClientVersion(2);
        setPreserveEGLContextOnPause(true);
        setRenderer(new CityRenderer(movement));
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }
    public void setMovement(float x,float y){movement.set(new float[]{x,y});}
}

package com.ncc.game;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.*;
import java.util.concurrent.atomic.AtomicReference;

final class CityRenderer implements GLSurfaceView.Renderer {
    private final AtomicReference<float[]> input;
    private int program, posLoc, colorLoc, mvpLoc;
    private FloatBuffer vertices, playerVertices;
    private int vertexCount, playerVertexCount;
    private final float[] projection=new float[16], view=new float[16], model=new float[16], vp=new float[16], mvp=new float[16];
    private float px=0, pz=0, yaw=0, last;
    private static final String VS="attribute vec3 aPosition; uniform mat4 uMVP; void main(){gl_Position=uMVP*vec4(aPosition,1.0);}";
    private static final String FS="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
    CityRenderer(AtomicReference<float[]> input){this.input=input;}
    public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl,javax.microedition.khronos.egl.EGLConfig config){
        GLES20.glClearColor(0.48f,0.68f,0.82f,1); GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        int v=shader(GLES20.GL_VERTEX_SHADER,VS), f=shader(GLES20.GL_FRAGMENT_SHADER,FS);
        program=GLES20.glCreateProgram();GLES20.glAttachShader(program,v);GLES20.glAttachShader(program,f);GLES20.glLinkProgram(program);
        posLoc=GLES20.glGetAttribLocation(program,"aPosition");colorLoc=GLES20.glGetUniformLocation(program,"uColor");mvpLoc=GLES20.glGetUniformLocation(program,"uMVP");
        buildGeometry(); last=System.nanoTime()/1e9f;
    }
    private int shader(int type,String source){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,source);GLES20.glCompileShader(s);return s;}
    private void add(float[] a, java.util.ArrayList<Float> out){for(float x:a)out.add(x);}
    private void tri(java.util.ArrayList<Float> o,float[] a,float[] b,float[] c){add(a,o);add(b,o);add(c,o);}
    private void quad(java.util.ArrayList<Float> o,float x,float y,float z,float w,float h,float d){
        float x0=x-w/2,x1=x+w/2,y0=y,y1=y+h,z0=z-d/2,z1=z+d/2;
        float[][] p={{x0,y0,z0},{x1,y0,z0},{x1,y1,z0},{x0,y1,z0},{x0,y0,z1},{x1,y0,z1},{x1,y1,z1},{x0,y1,z1}};
        int[][] faces={{0,1,2,0,2,3},{5,4,7,5,7,6},{4,0,3,4,3,7},{1,5,6,1,6,2},{3,2,6,3,6,7},{4,5,1,4,1,0}};
        for(int[] face:faces)for(int i:face)add(p[i],o);
    }
    private void buildGeometry(){
        java.util.ArrayList<Float> o=new java.util.ArrayList<>();
        // Ground plane and Nairobi-style street grid.
        quad(o,0,-.12f,0,180,.2f,180);
        // Main paved roads crossing the district.
        quad(o,0,-.005f,0,12,.02f,180); quad(o,0,-.004f,0,180,.02f,12);
        // City blocks: varied building heights and setbacks.
        for(int ix=-4;ix<=4;ix++)for(int iz=-4;iz<=4;iz++){
            if(Math.abs(ix)<=1&&Math.abs(iz)<=1)continue;
            float x=ix*18f+(ix%2)*2f,z=iz*18f+(iz%2)*2f;
            float h=5f+((ix*13+iz*7+80)%5)*2.2f;
            quad(o,x,0,z,10,h,10);
        }
        // Meshy: torso, head, arms, legs and shoes, assembled as a visible 3D character.
        java.util.ArrayList<Float> player=new java.util.ArrayList<>();
        quad(player,0,.95f,0,.72f,.95f,.42f);
        quad(player,0,1.62f,0,.42f,.46f,.42f);
        quad(player,-.48f,1.02f,0,.22f,.82f,.24f);quad(player,.48f,1.02f,0,.22f,.82f,.24f);
        quad(player,-.2f,.08f,0,.25f,.78f,.3f);quad(player,.2f,.08f,0,.25f,.78f,.3f);
        quad(player,-.2f,0,.12f,.32f,.16f,.5f);quad(player,.2f,0,.12f,.32f,.16f,.5f);
        float[] data=new float[o.size()];for(int i=0;i<data.length;i++)data[i]=o.get(i);
        vertices=ByteBuffer.allocateDirect(data.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();vertices.put(data).position(0);vertexCount=data.length/3;
        float[] playerData=new float[player.size()];for(int i=0;i<playerData.length;i++)playerData[i]=player.get(i);
        playerVertices=ByteBuffer.allocateDirect(playerData.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();playerVertices.put(playerData).position(0);playerVertexCount=playerData.length/3;
    }
    private boolean blocked(float x,float z){
        for(int ix=-4;ix<=4;ix++)for(int iz=-4;iz<=4;iz++){
            if(Math.abs(ix)<=1&&Math.abs(iz)<=1)continue;
            float bx=ix*18f+(ix%2)*2f,bz=iz*18f+(iz%2)*2f;
            if(Math.abs(x-bx)<5.7f&&Math.abs(z-bz)<5.7f)return true;
        }
        return false;
    }
    public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0,62,(float)w/Math.max(1,h),.1f,350f);}
    public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl){
        float now=System.nanoTime()/1e9f,dt=Math.min(.05f,now-last);last=now;
        float[] m=input.get();float speed=6f;
        float forward=m[1],side=m[0];
        float len=(float)Math.sqrt(forward*forward+side*side);if(len>1){forward/=len;side/=len;}
        float nextX=px+(float)(Math.sin(yaw)*forward+Math.cos(yaw)*side)*speed*dt;
        float nextZ=pz+(float)(-Math.cos(yaw)*forward+Math.sin(yaw)*side)*speed*dt;
        if(!blocked(nextX,pz))px=nextX;
        if(!blocked(px,nextZ))pz=nextZ;
        float camX=px-(float)Math.sin(yaw)*8,camZ=pz+(float)Math.cos(yaw)*8;
        Matrix.setLookAtM(view,0,camX,5.3f,camZ,px,1.1f,pz,0,1,0);
        Matrix.multiplyMM(vp,0,projection,0,view,0);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(program);vertices.position(0);GLES20.glEnableVertexAttribArray(posLoc);GLES20.glVertexAttribPointer(posLoc,3,GLES20.GL_FLOAT,false,12,vertices);
        // Draw environment in warm concrete tones.
        Matrix.setIdentityM(model,0);Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES20.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES20.glUniform4f(colorLoc,.48f,.47f,.43f,1);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,vertexCount);
        // Draw all eight Meshy body parts in blue at the player's world position.
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,px,0,pz);Matrix.multiplyMM(mvp,0,vp,0,model,0);GLES20.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);
        playerVertices.position(0);GLES20.glVertexAttribPointer(posLoc,3,GLES20.GL_FLOAT,false,12,playerVertices);GLES20.glUniform4f(colorLoc,.12f,.28f,.72f,1);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,playerVertexCount);
        GLES20.glDisableVertexAttribArray(posLoc);
    }
}

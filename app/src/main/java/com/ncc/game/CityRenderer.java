package com.ncc.game;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

final class CityRenderer implements GLSurfaceView.Renderer {
    private final AtomicReference<float[]> input;
    private int program, posLoc, colorLoc, mvpLoc;
    private final LinkedHashMap<String,FloatBuffer> meshes=new LinkedHashMap<>();
    private final LinkedHashMap<String,Integer> counts=new LinkedHashMap<>();
    private final LinkedHashMap<String,float[]> colors=new LinkedHashMap<>();
    private FloatBuffer playerBuffer;
    private int playerCount;
    private final float[] projection=new float[16],view=new float[16],model=new float[16],vp=new float[16],mvp=new float[16];
    private float px=0,pz=0,yaw=0,last;
    private static final String VS="attribute vec3 aPosition; uniform mat4 uMVP; void main(){gl_Position=uMVP*vec4(aPosition,1.0);}";
    private static final String FS="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
    private static final String[] KEYS={"ground","asphalt","lane","curb","pavement","grass","wallA","wallB","roof","glass","frame","door","trunk","leaves","lamp","playerSkin","playerHair","playerShirt","playerPants","playerShoes","playerDetail","shadow"};
    private static final float[][] PALETTE={
        {.39f,.43f,.37f,1},{.105f,.12f,.13f,1},{.88f,.78f,.48f,1},{.68f,.65f,.57f,1},
        {.57f,.56f,.51f,1},{.20f,.34f,.17f,1},{.57f,.49f,.39f,1},{.68f,.62f,.52f,1},
        {.34f,.32f,.29f,1},{.12f,.29f,.39f,1},{.24f,.25f,.24f,1},{.28f,.18f,.12f,1},
        {.28f,.17f,.09f,1},{.12f,.32f,.16f,1},{.19f,.20f,.18f,1},{.55f,.34f,.23f,1},
        {.075f,.055f,.04f,1},{.12f,.30f,.62f,1},{.13f,.16f,.23f,1},{.075f,.08f,.10f,1},
        {.86f,.70f,.50f,1},{.10f,.10f,.10f,.28f}
    };
    CityRenderer(AtomicReference<float[]> input){this.input=input;}
    public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl,javax.microedition.khronos.egl.EGLConfig config){
        GLES20.glClearColor(.53f,.72f,.88f,1);GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        int v=shader(GLES20.GL_VERTEX_SHADER,VS),f=shader(GLES20.GL_FRAGMENT_SHADER,FS);
        program=GLES20.glCreateProgram();GLES20.glAttachShader(program,v);GLES20.glAttachShader(program,f);GLES20.glLinkProgram(program);
        posLoc=GLES20.glGetAttribLocation(program,"aPosition");colorLoc=GLES20.glGetUniformLocation(program,"uColor");mvpLoc=GLES20.glGetUniformLocation(program,"uMVP");
        for(int i=0;i<KEYS.length;i++)colors.put(KEYS[i],PALETTE[i]);
        buildCity();buildPlayer();last=System.nanoTime()/1e9f;
    }
    private int shader(int type,String source){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,source);GLES20.glCompileShader(s);return s;}
    private ArrayList<Float> bucket(String key){return buckets.computeIfAbsent(key,k->new ArrayList<Float>());}
    private final HashMap<String,ArrayList<Float>> buckets=new HashMap<>();
    private void vertex(ArrayList<Float> a,float x,float y,float z){a.add(x);a.add(y);a.add(z);}
    private void face(ArrayList<Float>a,float[]p,int i,int j,int k){vertex(a,p[i*3],p[i*3+1],p[i*3+2]);vertex(a,p[j*3],p[j*3+1],p[j*3+2]);vertex(a,p[k*3],p[k*3+1],p[k*3+2]);}
    private void box(String key,float x,float y,float z,float w,float h,float d){
        float x0=x-w/2,x1=x+w/2,y0=y,y1=y+h,z0=z-d/2,z1=z+d/2;
        float[]p={x0,y0,z0,x1,y0,z0,x1,y1,z0,x0,y1,z0,x0,y0,z1,x1,y0,z1,x1,y1,z1,x0,y1,z1};
        int[][]f={{0,1,2,0,2,3},{5,4,7,5,7,6},{4,0,3,4,3,7},{1,5,6,1,6,2},{3,2,6,3,6,7},{4,5,1,4,1,0}};
        ArrayList<Float>a=bucket(key);for(int[]q:f)for(int i=0;i<6;i+=3)face(a,p,q[i],q[i+1],q[i+2]);
    }
    private void sphere(String key,float x,float y,float z,float rx,float ry,float rz){
        ArrayList<Float>a=bucket(key);int rings=8,segs=12;
        for(int r=0;r<rings;r++){double p0=Math.PI*r/rings-Math.PI/2,p1=Math.PI*(r+1)/rings-Math.PI/2;
            for(int s=0;s<segs;s++){double t0=2*Math.PI*s/segs,t1=2*Math.PI*(s+1)/segs;
                float[]v={x+rx*(float)(Math.cos(p0)*Math.cos(t0)),y+ry*(float)Math.sin(p0),z+rz*(float)(Math.cos(p0)*Math.sin(t0)),
                    x+rx*(float)(Math.cos(p0)*Math.cos(t1)),y+ry*(float)Math.sin(p0),z+rz*(float)(Math.cos(p0)*Math.sin(t1)),
                    x+rx*(float)(Math.cos(p1)*Math.cos(t1)),y+ry*(float)Math.sin(p1),z+rz*(float)(Math.cos(p1)*Math.sin(t1)),
                    x+rx*(float)(Math.cos(p1)*Math.cos(t0)),y+ry*(float)Math.sin(p1),z+rz*(float)(Math.cos(p1)*Math.sin(t0))};
                vertex(a,v[0],v[1],v[2]);vertex(a,v[3],v[4],v[5]);vertex(a,v[6],v[7],v[8]);
                vertex(a,v[0],v[1],v[2]);vertex(a,v[6],v[7],v[8]);vertex(a,v[9],v[10],v[11]);
            }
        }
    }
    private void cylinder(String key,float x,float y,float z,float radius,float height){
        int n=10;for(int i=0;i<n;i++){double a=i*2*Math.PI/n,b=(i+1)*2*Math.PI/n;
            float x0=x+radius*(float)Math.cos(a),z0=z+radius*(float)Math.sin(a),x1=x+radius*(float)Math.cos(b),z1=z+radius*(float)Math.sin(b);
            ArrayList<Float>o=bucket(key);vertex(o,x0,y,z0);vertex(o,x1,y,z1);vertex(o,x1,y+height,z1);vertex(o,x0,y,z0);vertex(o,x1,y+height,z1);vertex(o,x0,y+height,z0);
        }
    }
    private void buildCity(){
        box("ground",0,-.24f,0,260,.35f,260);
        // Four-lane district roads with lane dividers and raised pedestrian edges.
        for(int i=-3;i<=3;i++){
            float c=i*32f;
            box("asphalt",c,-.045f,0,13,.08f,250);box("asphalt",0,-.044f,c,250,.08f,13);
            box("curb",c-7.1f,.02f,0,.35f,.22f,250);box("curb",c+7.1f,.02f,0,.35f,.22f,250);
            box("curb",0,.02f,c-7.1f,250,.22f,.35f);box("curb",0,.02f,c+7.1f,250,.22f,.35f);
            for(int z=-115;z<=115;z+=12){box("lane",c,.005f,z, .16f,.018f,5.5f);box("lane",z,.006f,c,5.5f,.018f,.16f);}
        }
        // Pavement and city blocks.
        for(int ix=-3;ix<=3;ix++)for(int iz=-3;iz<=3;iz++){
            float cx=ix*32f,cz=iz*32f;
            box("pavement",cx,-.015f,cz,17,.12f,17);
            if((ix+iz)%4==0){box("grass",cx,-.005f,cz,7,.08f,7);}
            if(Math.abs(ix)<=0&&Math.abs(iz)<=0)continue;
            int seed=Math.abs(ix*31+iz*17+91);
            int n=1+(seed%3);
            for(int b=0;b<n;b++){
                float bx=cx+(b-(n-1)*.5f)*5.2f,bz=cz+(b%2==0?-2.5f:2.5f);
                float w=4.4f+(seed%3),d=4.5f+((seed/3)%3),h=7+(seed%6)*2.2f;
                String wall=(b%2==0?"wallA":"wallB");
                box(wall,bx,0,bz,w,h,d);box("roof",bx,h,bz,w+.15f,.25f,d+.15f);
                box("door",bx,.05f,bz-d/2-.012f,.9f,2.1f,.05f);
                int floors=Math.max(2,(int)(h/2.6f));
                for(int floor=0;floor<floors;floor++)for(int col=0;col<Math.max(2,(int)(w/1.5f));col++){
                    float wx=bx-w/2+.8f+col*1.45f,wy=1.0f+floor*2.5f;
                    if(wx<bx+w/2-.35f&&wy<h-.6f){
                        box("frame",wx,wy,bz-d/2-.035f,.9f,1.15f,.08f);
                        box("glass",wx,wy,bz-d/2-.085f,.72f,.95f,.025f);
                    }
                }
                box("roof",bx,h+.25f,bz,.6f,.55f,.6f);
            }
            // Street trees and lamps on selected corners.
            if((seed%2)==0){float tx=cx-10,tz=cz-10;cylinder("trunk",tx,0,tz,.22f,2.2f);sphere("leaves",tx,2.9f,tz,1.45f,1.55f,1.45f);}
            cylinder("lamp",cx+10,0,cz+10,.08f,4.8f);box("lamp",cx+10,4.7f,cz+10,.7f,.16f,.35f);
        }
        // Park green spaces around the playable starting district.
        box("grass",22,-.02f,22,18,.12f,18);
        for(int i=0;i<5;i++){float x=16+(i%3)*5,z=16+(i/3)*7;cylinder("trunk",x,0,z,.18f,2);sphere("leaves",x,2.7f,z,1.2f,1.4f,1.2f);}
    }
    private void buildPlayer(){
        // Local character faces -Z. Layered geometry gives a human silhouette rather than a box figure.
        box("playerShirt",0,1.02f,0,.78f,.88f,.38f);
        box("playerShirt",0,1.75f,0,.48f,.16f,.34f);
        sphere("playerSkin",0,2.02f,-.005f,.245f,.29f,.235f);
        sphere("playerHair",0,2.22f,.015f,.25f,.13f,.245f);
        box("playerHair",0,2.12f,-.18f,.42f,.18f,.13f);
        box("playerDetail",-.095f,2.04f,-.218f,.045f,.045f,.025f);
        box("playerDetail",.095f,2.04f,-.218f,.045f,.045f,.025f);
        box("playerDetail",0,1.91f,-.225f,.09f,.025f,.02f);
        box("playerSkin",0,1.48f,0,.22f,.18f,.22f);
        // Upper arms and hands.
        box("playerShirt",-.51f,1.08f,0,.22f,.72f,.25f);box("playerShirt",.51f,1.08f,0,.22f,.72f,.25f);
        sphere("playerSkin",-.51f,.68f,0,.13f,.14f,.13f);sphere("playerSkin",.51f,.68f,0,.13f,.14f,.13f);
        // Trousers, separated legs, and shoes.
        box("playerPants",-.20f,.43f,0,.29f,.78f,.30f);box("playerPants",.20f,.43f,0,.29f,.78f,.30f);
        box("playerShoes",-.20f,.055f,-.07f,.34f,.16f,.48f);box("playerShoes",.20f,.055f,-.07f,.34f,.16f,.48f);
        box("playerDetail",0,.84f,-.205f,.12f,.12f,.025f);
        ArrayList<Float>a=new ArrayList<>();for(String k:KEYS){if(k.startsWith("player")){ArrayList<Float>b=buckets.get(k);if(b!=null)a.addAll(b);}}
        float[]data=new float[a.size()];for(int i=0;i<data.length;i++)data[i]=a.get(i);
        playerBuffer=ByteBuffer.allocateDirect(data.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();playerBuffer.put(data).position(0);playerCount=data.length/3;
        for(String k:KEYS)if(k.startsWith("player"))buckets.remove(k);
    }
    private void upload(){
        for(String k:KEYS){ArrayList<Float>a=buckets.get(k);if(a==null||a.isEmpty())continue;float[]d=new float[a.size()];for(int i=0;i<d.length;i++)d[i]=a.get(i);
            FloatBuffer b=ByteBuffer.allocateDirect(d.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();b.put(d).position(0);meshes.put(k,b);counts.put(k,d.length/3);}
    }
    private boolean blocked(float x,float z){
        for(int ix=-3;ix<=3;ix++)for(int iz=-3;iz<=3;iz++){
            float cx=ix*32f,cz=iz*32f;if(Math.abs(x-cx)<8.8f&&Math.abs(z-cz)<8.8f)return true;
        }return false;
    }
    public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0,62,(float)w/Math.max(1,h),.1f,420f);upload();}
    private void draw(String key,float[]matrix,FloatBuffer buffer,int count){
        GLES20.glUniformMatrix4fv(mvpLoc,1,false,matrix,0);GLES20.glUniform4fv(colorLoc,1,colors.get(key),0);
        buffer.position(0);GLES20.glVertexAttribPointer(posLoc,3,GLES20.GL_FLOAT,false,12,buffer);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,count);
    }
    public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl){
        float now=System.nanoTime()/1e9f,dt=Math.min(.05f,now-last);last=now;
        float[]m=input.get();float forward=m[1],side=m[0],len=(float)Math.sqrt(forward*forward+side*side);if(len>1){forward/=len;side/=len;}
        float speed=5.2f;
        float nx=px+(float)(Math.sin(yaw)*forward+Math.cos(yaw)*side)*speed*dt;
        float nz=pz+(float)(-Math.cos(yaw)*forward+Math.sin(yaw)*side)*speed*dt;
        if(!blocked(nx,pz))px=nx;if(!blocked(px,nz))pz=nz;
        float camX=px-(float)Math.sin(yaw)*8.5f,camZ=pz+(float)Math.cos(yaw)*8.5f;
        Matrix.setLookAtM(view,0,camX,5.2f,camZ,px,1.05f,pz,0,1,0);Matrix.multiplyMM(vp,0,projection,0,view,0);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);GLES20.glUseProgram(program);GLES20.glEnableVertexAttribArray(posLoc);
        Matrix.setIdentityM(model,0);Matrix.multiplyMM(mvp,0,vp,0,model,0);
        for(String k:KEYS){FloatBuffer b=meshes.get(k);Integer c=counts.get(k);if(b!=null&&c!=null)draw(k,mvp,b,c);}
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,px,0,pz);Matrix.rotateM(model,0,(float)Math.toDegrees(yaw),0,1,0);Matrix.multiplyMM(mvp,0,vp,0,model,0);
        GLES20.glUniformMatrix4fv(mvpLoc,1,false,mvp,0);GLES20.glUniform4fv(colorLoc,1,colors.get("playerShirt"),0);
        playerBuffer.position(0);GLES20.glVertexAttribPointer(posLoc,3,GLES20.GL_FLOAT,false,12,playerBuffer);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,playerCount);
        GLES20.glDisableVertexAttribArray(posLoc);
    }
}
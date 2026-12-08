#include "Terrain.h"
#include <algorithm>
#include <cmath>
namespace ncc { namespace {
float noise(int x,int z,std::uint32_t seed){std::uint32_t n=std::uint32_t(x)*374761393u+std::uint32_t(z)*668265263u+seed*1442695041u;n=(n^(n>>13u))*1274126177u;n^=n>>16u;return float(n&0x00ffffffu)/8388607.5f-1.0f;}
float sm(float t){return t*t*(3-2*t);} float mix(float a,float b,float t){return a+(b-a)*t;}
}
Terrain::Terrain(TerrainSettings s):settings_(s){settings_.widthSegments=std::max(1,s.widthSegments);settings_.depthSegments=std::max(1,s.depthSegments);settings_.width=std::max(1.0f,s.width);settings_.depth=std::max(1.0f,s.depth);}
float Terrain::sample(float x,float z)const{auto octave=[&](float k){float px=x*settings_.frequency*k,pz=z*settings_.frequency*k;int ix=int(std::floor(px)),iz=int(std::floor(pz));float tx=sm(px-ix),tz=sm(pz-iz);float a=mix(noise(ix,iz,settings_.seed),noise(ix+1,iz,settings_.seed),tx);float b=mix(noise(ix,iz+1,settings_.seed),noise(ix+1,iz+1,settings_.seed),tx);return mix(a,b,tz);};return settings_.amplitude*(.68f*octave(1)+.22f*octave(2.1f)+.10f*octave(4.3f));}
float Terrain::heightAt(float x,float z)const{return sample(x,z);}
TerrainMesh Terrain::generate()const{TerrainMesh m;m.widthSegments=settings_.widthSegments;m.depthSegments=settings_.depthSegments;int cols=m.widthSegments+1,rows=m.depthSegments+1;m.vertices.reserve(std::size_t(cols)*rows);for(int iz=0;iz<rows;++iz)for(int ix=0;ix<cols;++ix){float x=(float(ix)/m.widthSegments-.5f)*settings_.width,z=(float(iz)/m.depthSegments-.5f)*settings_.depth,y=sample(x,z),e=std::max(.05f,settings_.width/m.widthSegments*.5f);Vec3 n{sample(x-e,z)-sample(x+e,z),2*e,sample(x,z-e)-sample(x,z+e)};m.vertices.push_back({{x,y,z},n.normalized(),float(ix)/m.widthSegments,float(iz)/m.depthSegments});}m.indices.reserve(std::size_t(m.widthSegments)*m.depthSegments*6);for(int z=0;z<m.depthSegments;++z)for(int x=0;x<m.widthSegments;++x){std::uint32_t a=std::uint32_t(z*cols+x),b=a+1,c=a+std::uint32_t(cols),d=c+1;m.indices.insert(m.indices.end(),{a,c,b,b,c,d});}return m;}
}
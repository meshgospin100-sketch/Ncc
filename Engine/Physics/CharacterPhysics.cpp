#include "CharacterPhysics.h"
#include <algorithm>
#include <cmath>
namespace ncc {
CharacterPhysics::CharacterPhysics(PhysicsSettings s):settings_(s){}
void CharacterPhysics::step(CharacterBody&b,float dt,const std::vector<Aabb>&boxes)const{dt=std::max(0.0f,std::min(dt,settings_.maxDeltaTime));b.velocity+=settings_.gravity*dt;Vec3 next=b.position+b.velocity*dt;float floorY=settings_.groundHeight+b.halfHeight;if(next.y<floorY){next.y=floorY;if(b.velocity.y<0)b.velocity.y=0;b.grounded=true;}else b.grounded=false;float r=std::max(.01f,b.radius);for(const auto&box:boxes){float cx=std::max(box.minimum.x,std::min(next.x,box.maximum.x)),cz=std::max(box.minimum.z,std::min(next.z,box.maximum.z));float dx=next.x-cx,dz=next.z-cz;if(dx*dx+dz*dz<r*r&&next.y-b.halfHeight<box.maximum.y&&next.y+b.halfHeight>box.minimum.y){float px=r-std::fabs(dx),pz=r-std::fabs(dz);if(px<pz){next.x+=(dx>=0?px:-px);b.velocity.x=0;}else{next.z+=(dz>=0?pz:-pz);b.velocity.z=0;}}}b.position=next;}
}
#pragma once
#include <vector>
#include "../Math/Vec3.h"
namespace ncc {
struct Aabb{Vec3 minimum,maximum;};
struct CharacterBody{Vec3 position{0,0,0},velocity{0,0,0};float radius=.28f,halfHeight=.9f;bool grounded=false;};
struct PhysicsSettings{Vec3 gravity{0,-9.81f,0};float groundHeight=0,maxDeltaTime=.05f;};
class CharacterPhysics{public:explicit CharacterPhysics(PhysicsSettings s={});void step(CharacterBody&,float,const std::vector<Aabb>&)const;private:PhysicsSettings settings_;};
}
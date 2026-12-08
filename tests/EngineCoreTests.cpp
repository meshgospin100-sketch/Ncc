#include <cassert>
#include <cmath>
#include "../Engine/Terrain/Terrain.h"
#include "../Engine/Character/MeshyCharacter.h"
#include "../Engine/Physics/CharacterPhysics.h"
#include "../Engine/Animation/CharacterWalkAnimation.h"
#include "../Engine/Input/MobileMovementController.h"
int main(){ncc::Terrain terrain;auto g=terrain.generate();assert(g.vertices.size()==257u*257u);assert(g.indices.size()==256u*256u*6u);ncc::MeshyCharacter character;auto m=character.generate();assert(m.parts.size()>=18);ncc::CharacterBody b;b.position.y=1;ncc::CharacterPhysics physics;for(int i=0;i<120;++i)physics.step(b,1.0f/60.0f,{});assert(b.grounded);assert(std::fabs(b.position.y-.9f)<.02f);ncc::CharacterWalkAnimation walk;auto p=walk.evaluate(4.5f,.4f);assert(std::fabs(p.leftLeg+p.rightLeg)<.0001f);ncc::MobileMovementController move;move.setInput(1,1);assert(move.input().horizontal<1);move.release();assert(!move.isMoving());return 0;}
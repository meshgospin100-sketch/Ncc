#include "CharacterWalkAnimation.h"
#include <algorithm>
#include <cmath>
namespace ncc {CharacterPose CharacterWalkAnimation::evaluate(float speed,float t)const{float a=std::max(0.0f,std::min(1.0f,speed/4.5f)),phase=t*8.5f,swing=std::sin(phase)*.62f*a;CharacterPose p;p.leftLeg=swing;p.rightLeg=-swing;p.leftArm=-swing*.72f;p.rightArm=swing*.72f;p.bodyBob=std::fabs(std::sin(phase*2))*.035f*a;return p;}}
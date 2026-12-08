#pragma once
#include <string>
#include <vector>
#include "../Math/Vec3.h"
namespace ncc {
struct CharacterVertex{Vec3 position,normal;float u=0,v=0;};
struct CharacterPart{std::string name;Vec3 color;std::vector<CharacterVertex> vertices;std::vector<unsigned int> indices;};
struct CharacterMesh{std::vector<CharacterPart> parts;};
struct CharacterSettings{float height=1.8f;int latitudeSegments=16,longitudeSegments=24;};
class MeshyCharacter{public:explicit MeshyCharacter(CharacterSettings s={});CharacterMesh generate()const;private:void addEllipsoid(CharacterMesh&,const char*,Vec3,Vec3,Vec3)const;CharacterSettings settings_;};
}
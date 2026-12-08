#pragma once
#include <cstdint>
#include <vector>
#include "../Math/Vec3.h"
namespace ncc {
struct TerrainVertex{Vec3 position,normal;float u=0,v=0;};
struct TerrainMesh{std::vector<TerrainVertex> vertices;std::vector<std::uint32_t> indices;int widthSegments=0,depthSegments=0;};
struct TerrainSettings{float width=1000,depth=1000,amplitude=18;int widthSegments=256,depthSegments=256;float frequency=0.012f;std::uint32_t seed=1337;};
class Terrain{public:explicit Terrain(TerrainSettings s={});TerrainMesh generate()const;float heightAt(float x,float z)const;const TerrainSettings& settings()const{return settings_;}private:float sample(float x,float z)const;TerrainSettings settings_;};
}
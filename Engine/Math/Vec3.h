#pragma once
#include <cmath>
namespace ncc {
struct Vec3 { float x=0,y=0,z=0; Vec3()=default; Vec3(float a,float b,float c):x(a),y(b),z(c){}
Vec3 operator+(const Vec3&v)const{return{x+v.x,y+v.y,z+v.z};}
Vec3 operator-(const Vec3&v)const{return{x-v.x,y-v.y,z-v.z};}
Vec3 operator*(float s)const{return{x*s,y*s,z*s};}
Vec3& operator+=(const Vec3&v){x+=v.x;y+=v.y;z+=v.z;return *this;}
float length()const{return std::sqrt(x*x+y*y+z*z);}
Vec3 normalized()const{float l=length();return l>1e-7f?(*this)*(1.0f/l):Vec3{};}};
inline Vec3 cross(const Vec3&a,const Vec3&b){return{a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x};}
inline float dot(const Vec3&a,const Vec3&b){return a.x*b.x+a.y*b.y+a.z*b.z;}
}
#version 150
uniform sampler2D DepthSampler;
uniform mat4 InverseProjection;
uniform vec2 PixelSize;
in vec2 texCoord;
out vec4 fragColor;
vec3 point(vec2 uv){float d=texture(DepthSampler,uv).r;vec4 p=InverseProjection*vec4(uv*2.0-1.0,d*2.0-1.0,1);return p.xyz/p.w;}
void main(){
 float d=texture(DepthSampler,texCoord).r;if(d>=0.999999){fragColor=vec4(0);return;}
 vec3 p=point(texCoord),left=point(texCoord-vec2(PixelSize.x,0)),right=point(texCoord+vec2(PixelSize.x,0));
 vec3 down=point(texCoord-vec2(0,PixelSize.y)),up=point(texCoord+vec2(0,PixelSize.y));
 vec3 dx=abs(left.z-p.z)<abs(right.z-p.z)?p-left:right-p;
 vec3 dy=abs(down.z-p.z)<abs(up.z-p.z)?p-down:up-p;
 if(dot(dx,dx)<0.00000001)dx=p-left;
 if(dot(dy,dy)<0.00000001)dy=p-down;
 vec3 crossNormal=cross(dx,dy);
 vec3 n=dot(crossNormal,crossNormal)>0.00000001?normalize(crossNormal):vec3(0,0,1);if(dot(n,-p)<0)n=-n;
 fragColor=vec4(n,1);
}

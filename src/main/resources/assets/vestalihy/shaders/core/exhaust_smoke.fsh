#version 150
uniform vec4 ColorModulator;
in float vertexDistance;
in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}
void main(){
    vec2 p=texCoord0*2.-1.;
    float density=.60*noise(p*3.1+7.)+.28*noise(p*6.5-3.)+.12*noise(p*13.);
    float r=length(p);
    float edge=1.-smoothstep(.24+.14*density,.88+.08*density,r);
    float alpha=edge*(.38+.62*density)*vertexColor.a*ColorModulator.a;
    if(alpha<.001)discard;
    fragColor=vec4(vertexColor.rgb*ColorModulator.rgb*(.85+.15*density),alpha);
}

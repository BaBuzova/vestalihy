#version 150
uniform sampler2D MainDepth;
uniform sampler2D DhDepth;
uniform sampler2D AlbedoSampler;
uniform sampler2D ShadowGrid;
uniform mat4 InverseView;
uniform mat4 Projection;
uniform vec3 ShadowOrigin;
uniform float ShadowSize;
uniform mat4 InverseProjection;
uniform mat4 DhInverseProjection;
uniform mat4 DhToMainView;
uniform vec4 Light;
uniform vec4 Flash;
uniform vec4 Beam;
uniform float TailDepth;
uniform float FlameTime;
uniform vec4 Exhaust;
uniform float ExhaustRadius;
uniform vec4 Swirl;
uniform float VestalihyThermalVision;
uniform vec3 LightColor;
uniform float Energy;
uniform float HasDh;
uniform float HasAlbedo;
uniform float Aspect;
in vec2 texCoord;
out vec4 fragColor;
bool finite3(vec3 p){return !any(isnan(p)) && !any(isinf(p));}
vec3 unprojectAt(mat4 m,vec2 uv,float depth){
    vec4 p=m*vec4(uv*2.-1.,depth*2.-1.,1.);
    float w=p.w;if(abs(w)<1e-8)w=1e-8;return p.xyz/w;
}
vec3 safeNormal(vec3 p){float n=dot(p,p);if(n<1e-12 || !finite3(p))return vec3(0.,0.,1.);return p*inversesqrt(n);}
float blockVisibility(vec3 viewSurface,vec3 normal){
    if(ShadowSize<1.)return 1.;
    vec3 a=(InverseView*vec4(viewSurface+normal*.09,1.)).xyz-ShadowOrigin;
    vec3 b=(InverseView*vec4(Light.xyz,1.)).xyz-ShadowOrigin;
    vec3 delta=b-a;
    float distance=length(delta);if(distance<.01)return 1.;
    vec3 ray=delta/distance;
    vec3 safeRay=ray;
    if(abs(safeRay.x)<1e-6)safeRay.x=1e-6;
    if(abs(safeRay.y)<1e-6)safeRay.y=1e-6;
    if(abs(safeRay.z)<1e-6)safeRay.z=1e-6;
    vec3 inv=1./safeRay;
    vec3 t0=(vec3(0.)-a)*inv,t1=(vec3(ShadowSize)-a)*inv;
    vec3 lo=min(t0,t1),hi=max(t0,t1);
    float enter=max(0.,max(lo.x,max(lo.y,lo.z)));
    float leave=min(distance-.05,min(hi.x,min(hi.y,hi.z)));
    if(leave<=enter)return 1.;
    vec3 p=a+ray*(enter+.0001);
    ivec3 cell=ivec3(floor(p)),stepCell=ivec3(sign(safeRay));
    vec3 next=vec3(cell)+max(vec3(stepCell),vec3(0.));
    vec3 tMax=(next-p)*inv+enter;
    vec3 tDelta=abs(inv);
    for(int i=0;i<192;i++){
        if(any(lessThan(cell,ivec3(0))) || any(greaterThanEqual(cell,ivec3(int(ShadowSize)))))break;
        vec2 uv=vec2((float(cell.x)+float(cell.y)*ShadowSize+.5)/(ShadowSize*ShadowSize),(float(cell.z)+.5)/ShadowSize);
        int bits=int(texture(ShadowGrid,uv).r*255.+.5);
        // The receiver voxel may contain its own quantized collision surface.
        // Only skip that voxel, not subsequent blockers along the ray.
        if(enter==0. && all(equal(cell,ivec3(floor(a)))))bits=0;
        if(bits==255)return 0.;
        if(bits!=0)for(int bit=0;bit<8;bit++)if((bits & (1<<bit))!=0){
            vec3 minimum=vec3(cell)+vec3(bit & 1,(bit>>1) & 1,(bit>>2) & 1)*.5;
            vec3 v0=(minimum-a)*inv,v1=(minimum+vec3(.5)-a)*inv;
            vec3 vmin=min(v0,v1),vmax=max(v0,v1);
            float hitStart=max(enter,max(vmin.x,max(vmin.y,vmin.z)));
            float hitEnd=min(leave,min(vmax.x,min(vmax.y,vmax.z)));
            if(hitEnd>hitStart+.0001)return 0.;
        }
        float nextT=min(tMax.x,min(tMax.y,tMax.z));if(nextT>leave)break;
        if(tMax.x<=nextT+.00001){cell.x+=stepCell.x;tMax.x+=tDelta.x;}
        if(tMax.y<=nextT+.00001){cell.y+=stepCell.y;tMax.y+=tDelta.y;}
        if(tMax.z<=nextT+.00001){cell.z+=stepCell.z;tMax.z+=tDelta.z;}
    }
    return 1.;
}
// Full-resolution terrain owns covered pixels. LOD overlap is not a second surface.
vec3 surfaceAt(vec2 uv){
    float md=texture(MainDepth,uv).r,dd=texture(DhDepth,uv).r;
    vec3 nearP=unprojectAt(InverseProjection,uv,md);
    vec3 farP=(DhToMainView*vec4(unprojectAt(DhInverseProjection,uv,dd),1.)).xyz;
    bool nv=md<.9999999 && nearP.z<0. && finite3(nearP);
    bool fv=HasDh>.5 && dd<.9999999 && farP.z<0. && finite3(farP);
    if(fv && !nv)return farP;
    return nearP;
}
// Conservative contact shadows only where a coherent visible DH surface exists.
// A single depth discontinuity must never turn into a black stripe.
float distantVisibility(vec3 surface,vec3 normal){
    if(HasDh<.5)return 1.;
    vec3 start=surface+normal*1.0,delta=Light.xyz-start;
    float visibility=1.;int consecutive=0;
    for(int i=2;i<24;i++){
        vec3 point=start+delta*(float(i)/24.);
        vec4 clip=Projection*vec4(point,1.);
        if(clip.w<=0.){consecutive=0;continue;}
        vec2 uv=clip.xy/clip.w*.5+.5;
        if(any(lessThan(uv,vec2(.002)))||any(greaterThan(uv,vec2(.998)))){consecutive=0;continue;}
        float depth=texture(DhDepth,uv).r;
        if(depth>=.9999999||texture(MainDepth,uv).r<.9999999){consecutive=0;continue;}
        vec3 terrain=(DhToMainView*vec4(unprojectAt(DhInverseProjection,uv,depth),1.)).xyz;
        float separation=terrain.z-point.z;
        vec2 pixel=1./vec2(textureSize(DhDepth,0));
        vec3 neighbor=(DhToMainView*vec4(unprojectAt(DhInverseProjection,uv+pixel,texture(DhDepth,uv+pixel).r),1.)).xyz;
        float tolerance=max(1.,abs(terrain.z)*.002);
        bool blocked=finite3(terrain)&&finite3(neighbor)&&abs(neighbor.z-terrain.z)<tolerance&&separation>tolerance&&separation<6.;
        consecutive=blocked?consecutive+1:0;
        if(consecutive>=2)visibility=min(visibility,.4+.6*smoothstep(3.,6.,separation));
    }
    return visibility;
}
vec3 surfaceNormal(vec3 p){
    vec2 pixel=1./vec2(textureSize(MainDepth,0));
    vec3 l=surfaceAt(texCoord-vec2(pixel.x,0.)),r=surfaceAt(texCoord+vec2(pixel.x,0.));
    vec3 d=surfaceAt(texCoord-vec2(0.,pixel.y)),u=surfaceAt(texCoord+vec2(0.,pixel.y));
    vec3 dx=p-l;if(abs(r.z-p.z)<abs(l.z-p.z))dx=r-p;
    vec3 dy=p-d;if(abs(u.z-p.z)<abs(d.z-p.z))dy=u-p;
    vec3 n=safeNormal(cross(dx,dy));if(dot(n,-p)<0.)n=-n;return n;
}
void main(){
    float md=texture(MainDepth,texCoord).r,dd=texture(DhDepth,texCoord).r;
    vec3 nearP=unprojectAt(InverseProjection,texCoord,md);
    vec3 farP=(DhToMainView*vec4(unprojectAt(DhInverseProjection,texCoord,dd),1.)).xyz;
    bool nearValid=md<.9999999 && finite3(nearP) && nearP.z<0.;
    bool farValid=HasDh>.5 && dd<.9999999 && finite3(farP) && farP.z<0.;
    bool dhVisible=farValid && !nearValid;
    vec3 surface=dhVisible?farP:nearP;
    vec3 n=surfaceNormal(surface);
    vec3 lighting=vec3(0.);
    if((dhVisible || nearValid) && Energy>0.){
        vec3 delta=Light.xyz-surface;
        float s=length(delta)/max(.01,Light.w);
        float attenuation=pow(max(0.,1.-s),3.);
        float diffuse=(max(dot(n,safeNormal(delta)),0.)+.4)/1.4;
        vec3 albedo=vec3(.4);if(HasAlbedo>.5)albedo=clamp(texture(AlbedoSampler,texCoord).rgb,vec3(0.),vec3(1.));
        float visibility=1.;
        if(attenuation>0.)visibility=blockVisibility(surface,n)*distantVisibility(surface,n);
        lighting=(albedo*.95+.05)*LightColor*Energy*diffuse*attenuation*visibility;
    }
    // Analytic radial halo: zero alpha, no opaque quad, no rectangular clipping of buffered light.
    vec2 d=(texCoord-Flash.xy)*vec2(Aspect,1.)/max(Flash.w,.0001);
    float r2=dot(d,d),mask=1.-smoothstep(1.,2.5,sqrt(r2));
    // Hot compact core, amber middle and a broad soft orange scattering tail.
    float core=exp(-r2*6.5);
    float middle=exp(-r2*4.5);
    float halo=exp(-r2*.85);
    float surfaceZ=-1e20;
    if(nearValid)surfaceZ=nearP.z;
    if(dhVisible)surfaceZ=farP.z;
    float visible=1.;
    // Clip every halo pixel against its own receiver depth; do not leak through
    // nearby walls with a multi-block depth tolerance or hide the whole flare.
    float bias=max(.005,abs(Light.z)*.00001);
    visible=1.-smoothstep(Light.z+bias,Light.z+bias*2.,surfaceZ);
    // Факел/гало обрезаем ТОЛЬКО по ванильной поверхности: реконструкция
    // DH-поверхности у границы прогрузки даёт мусорную близкую глубину и
    // целиком съедает факел на фоне DH-чанков. Свет на DH-рельеф (energy)
    // это не затрагивает — он клиппируется по surfaceZ как раньше.
    float nearSurfaceZ=-1e20;
    if(nearValid)nearSurfaceZ=nearP.z;
    float opticalVisible=1.-smoothstep(Light.z+bias,Light.z+bias*2.,nearSurfaceZ);
    vec3 warm=mix(vec3(1.,.34,.07),LightColor,.35);
    // Источники без Energy (ИК-маячок) окрашиваются своим цветом; взрывы — как раньше.
    vec3 tint=Energy>0.001?vec3(1.):clamp(LightColor*1.2,vec3(0.),vec3(1.));
    vec3 emission=tint*(vec3(1.,.97,.80)*core*6.0
        +mix(vec3(1.,.72,.22),LightColor,.35)*middle*.85+warm*halo*.25);
    vec3 optical=(vec3(1.)-exp(-emission*clamp(Flash.z,0.,1.)))*mask*opticalVisible;
    // Integrate density through a three-dimensional exhaust volume in view space.
    // The ray interval ends at opaque vanilla/DH geometry, including partial cover.
    if(Beam.z>0. && Exhaust.w>0. && ExhaustRadius>0.){
        vec3 axis=safeNormal(Exhaust.xyz);
        vec3 ray=safeNormal(unprojectAt(InverseProjection,texCoord,.5));
        vec3 center=Light.xyz+axis*Exhaust.w*.5;
            float bound=sqrt(Exhaust.w*Exhaust.w*.25+ExhaustRadius*ExhaustRadius*9.0+dot(Swirl.xyz,Swirl.xyz)*4.0);
        float along=dot(ray,center);
        float discriminant=along*along-dot(center,center)+bound*bound;
        if(discriminant>0.){
            float root=sqrt(discriminant);
            float begin=max(.01,along-root),end=along+root;
            // Луч факела обрезается только ванильной поверхностью (nearSurfaceZ):
            // DH-глубина у границы прогрузки реконструируется мусорно и «съедает»
            // факел на фоне DH-чанков.
            if(nearSurfaceZ>-1e19)end=min(end,nearSurfaceZ/min(ray.z,-.00001));
            if(end>begin){
                float stepLength=(end-begin)/24.;
                vec3 accumulated=vec3(0.);
                for(int marchIndex=0;marchIndex<24;marchIndex++){
                    vec3 p=ray*(begin+(float(marchIndex)+.5)*stepLength)-Light.xyz;
                    float t=dot(p,axis)/Exhaust.w;
                    if(t<0. || t>1.)continue;
                    float ripple=sin(dot(p,vec3(7.,11.,5.))-FlameTime*15.)*sin(dot(p,vec3(13.,3.,9.))+FlameTime*9.);
                    float radius=ExhaustRadius*mix(.58,1.,pow(t,.7))*(1.+.07*ripple*t);
                    // Спин ракет: центральная линия луча загибается к кончику (Swirl*t*t),
                    // направление вектора вращается вместе с ракетой — выхлоп «отстаёт» от вращения.
                    float radial=length(p-axis*(t*Exhaust.w)-Swirl.xyz*t*t)/max(radius,.001);
                    float edge=1.-smoothstep(.65,1.05,radial);
                    float fade=1.-smoothstep(.48,1.,t);
                    float coreDensity=exp(-radial*radial*4.)*edge*fade;
                    float sheath=exp(-radial*radial*1.8)*edge*fade;
                    float wideGlow=1.+1.25*smoothstep(.12,.48,t);
                    float glow=exp(-radial*radial*.8)*(1.-smoothstep(2.,3.,radial))*fade*wideGlow;
                    accumulated+=(vec3(1.,.90,.48)*coreDensity*7.0+vec3(1.,.52,.008)*sheath*1.4+vec3(1.,.65,.01)*glow*.7)*stepLength/max(ExhaustRadius,.05);
                }
                optical=vec3(1.)-(vec3(1.)-optical)*exp(-accumulated*clamp(Beam.z,0.,1.));
            }
        }
    }
    // Тепловизор: факел белое свечение без жёлто-оранжевого оттенка.
    float optLum=max(optical.r,max(optical.g,optical.b));
    optical=mix(optical,vec3(optLum),clamp(VestalihyThermalVision,0.,1.));
    // Compress bright contributions smoothly, preserving gradients instead of clipping to flat white.
    lighting=vec3(.75)*(vec3(1.)-exp(-max(lighting,vec3(0.))/.75));
    vec3 combined=vec3(1.)-(vec3(1.)-lighting)*(vec3(1.)-optical);
    if(!finite3(combined))combined=vec3(0.);
    fragColor=vec4(clamp(combined,vec3(0.),vec3(.995)),0.);
}


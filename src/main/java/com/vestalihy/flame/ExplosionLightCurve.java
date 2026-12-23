package com.vestalihy.flame;

/** Deterministic timing shared by emissive explosion particles and terrain lighting. */
public final class ExplosionLightCurve {
    public static double duration(float strength) { return Math.clamp(.7 + Math.sqrt(Math.max(0, strength)) * .55, .8, 4.5); }
    public static float radius(float strength) { return Math.min(768,140*Math.max(.25F,strength/4F)*1.2F); }
    public static float energy(float strength, double age) {
        double duration = duration(strength);
        if (age < 0 || age >= duration) return 0;
        double power=Math.max(.25F,strength/4F)*1.2F;
        double fade=Math.clamp((duration-age)/.6,0,1);
        return (float)((24*power*Math.exp(-age/.65)+3*power*Math.exp(-age/1.6))*fade*fade);
    }
    public static float nightFactor(long dayTime) {
        long time = Math.floorMod(dayTime, 24000);
        if (time < 12000 || time >= 23500) return 0;
        return (float)Math.min(1, Math.min((time - 12000) / 1500.0, (23500 - time) / 1500.0));
    }
    public static float enginePulse(double ticks) { return (float)(1 + .08 * Math.sin(ticks * .7) + .035 * Math.sin(ticks * 1.93)); }
    public static double flashDuration(float strength) { return .65; }
    public static float flash(float strength,double age) {
        double end=flashDuration(strength);
        if(age<0 || age>=end)return 0;
        double t=Math.clamp((age-.3)/.35,0,1);
        return (float)((1-t)*(1-t)*(1+2*t));
    }
    private ExplosionLightCurve() {}
}

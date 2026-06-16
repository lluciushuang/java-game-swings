package model;

public class Samurai extends Champion {
    public Samurai(String name) { super(name, 95, 15, 32, 60, 5); } // Cost 5
    @Override public String getSkillName() { return "Quick Slash"; }
    @Override public String getUltName() { return "Iaijutsu"; }
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; return name + " Slashes!\n" + t.takeDamage(att + 10); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=6; return name + " IAIJUTSU (Ignore Def)!\n" + t.takeDamage(100); 
    }
}
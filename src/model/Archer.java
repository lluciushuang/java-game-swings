package model;

public class Archer extends Champion {
    public Archer(String name) { super(name, 85, 8, 35, 30, 3); } // Cost 3
    @Override public String getSkillName() { return "Power Shot"; }
    @Override public String getUltName() { return "Arrow Rain"; }
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=2; return name + " shoots Power Shot!\n" + t.takeDamage(40); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=4; return name + " rains arrows!\n" + t.takeDamage(70 - t.deff);
    }
}
package model;

public class Healer extends Champion {
    public Healer(String name) { super(name, 90, 10, 15, 5, 4); } // Cost 4
    @Override public String getSkillName() { return "Heal"; }
    @Override public String getUltName() { return "Divine Blessing"; }
    @Override public boolean isSkillSupport() { return true; } 
    @Override public boolean isUltSupport() { return true; }   
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; return name + " heals " + t.getName() + ".\n" + t.heal(30); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=5; return name + " FULL HEAL on " + t.getName() + "!\n" + t.heal(100);
    }
}
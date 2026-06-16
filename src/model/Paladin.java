package model;

public class Paladin extends Champion {
    public Paladin(String name) { super(name, 130, 25, 20, 5, 5); } // Cost 5
    @Override public String getSkillName() { return "Holy Bash"; }
    @Override public String getUltName() { return "Lay on Hands"; }
    @Override public boolean isUltSupport() { return true; } 
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; return name + " Holy Bash!\n" + t.takeDamage(20 + deff); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=5; return name + " heals " + t.getName() + ".\n" + t.heal(50);
    }
}
package model;

public class Necromancer extends Champion {
    public Necromancer(String name) { super(name, 80, 10, 35, 10, 5); } // Cost 5
    @Override public String getSkillName() { return "Life Drain"; }
    @Override public String getUltName() { return "Death Touch"; }
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; int dmg = 30; this.heal(dmg/2);
        return name + " Drains Life!\n" + t.takeDamage(dmg); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=5; return name + " Death Touch!\n" + t.takeDamage(80);
    }
}
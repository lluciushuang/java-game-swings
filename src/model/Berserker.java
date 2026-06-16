package model;

public class Berserker extends Champion {
    public Berserker(String name) { super(name, 120, 10, 25, 15, 4); } // Cost 4
    @Override public String getSkillName() { return "Sacrifice"; }
    @Override public String getUltName() { return "Rage"; }
    @Override public boolean isSkillSupport() { return true; } 
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; this.currentHP -= 10; this.att += 10;
        return name + " sacrifices HP for ATT! (Current Att: " + att + ")"; 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=5; return name + " RAGES!\n" + t.takeDamage(att * 3);
    }
}
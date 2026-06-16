package model;

public class Robot extends Champion {
    // Pastikan ada 6 parameter di super(...) -> Cost 6
    public Robot(String name) { super(name, 110, 20, 25, 10, 6); } 
    
    @Override public String getSkillName() { return "Laser Beam"; }
    @Override public String getUltName() { return "Self Destruct"; }
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; return name + " Beams!\n" + t.takeDamage(40); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=99; 
        this.currentHP = 1; 
        return name + " SELF DESTRUCTS!\n" + t.takeDamage(150);
    }
}
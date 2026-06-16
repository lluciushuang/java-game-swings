package model;

public class Ninja extends Champion {
    public Ninja(String name) { super(name, 75, 15, 38, 40, 3); } // Cost 3
    @Override public String getSkillName() { return "Shuriken"; }
    @Override public String getUltName() { return "Assassinate"; }
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=2; return name + " throws Shuriken!\n" + t.takeDamage(25); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=5; return name + " Critical Strike!\n" + t.takeDamage(att * 3);
    }
}
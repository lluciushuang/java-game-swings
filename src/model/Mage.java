package model;

public class Mage extends Champion {
    public Mage(String name) { super(name, 70, 5, 45, 10, 5); } // Cost 5
    @Override public String getSkillName() { return "Fireball"; }
    @Override public String getUltName() { return "Meteor Shower"; }
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; return name + " cast Fireball!\n" + t.takeDamage(50 - (t.deff/2)); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=5; return name + " cast METEOR!\n" + t.takeDamage(90); 
    }
}
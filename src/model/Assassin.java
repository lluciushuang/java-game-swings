package model;

public class Assassin extends Champion {
    public Assassin(String name) { super(name, 80, 5, 40, 50, 4); } // Cost 4
    @Override public String getSkillName() { return "Backstab"; }
    @Override public String getUltName() { return "Execute"; }
    
    @Override public String useSkill(Champion t) { 
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown=3; return name + " Backstabs!\n" + t.takeDamage(att * 2 - t.deff); 
    }
    @Override public String useUltimate(Champion t) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown=5; 
        int dmg = (t.getMaxHP() - t.getCurrentHP()); 
        return name + " Executes!\n" + t.takeDamage(dmg + 30);
    }
}
package model;
public class Fighter extends Champion {
    // Mana Cost: 3
    public Fighter(String name) { super(name, 100, 10, 30, 20, 3); }
    
    @Override public String getSkillName() { return "Double Strike"; }
    @Override public String getUltName() { return "Berserk Smash"; }
    @Override public String useSkill(Champion t) { 
        skillCooldown=3; return name + " Double Strike!\n" + t.takeDamage((int)(att*1.5) - t.deff); 
    }
    @Override public String useUltimate(Champion t) {
        ultCooldown=5; deff/=2; return name + " BERSERK!\n" + t.takeDamage((att*3) - t.deff);
    }
}
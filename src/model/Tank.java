package model;
public class Tank extends Champion {
    // Mana Cost: 4
    public Tank(String name) { super(name, 150, 20, 15, 5, 4); }

    @Override public String getSkillName() { return "Iron Shell"; }
    @Override public String getUltName() { return "Shield Bash"; }
    @Override public boolean isSkillSupport() { return true; }
    @Override public String useSkill(Champion target) {
        if (skillCooldown > 0) return "Cooldown!";
        skillCooldown = 3;
        target.isBuffActive = true; target.buffDuration = 2; target.deff *= 2;
        return name + " casts Iron Shell on " + target.getName() + "!\nDef doubled.";
    }
    @Override public String useUltimate(Champion target) {
        if (ultCooldown > 0) return "Cooldown!";
        ultCooldown = 5;
        int damage = this.att + (this.deff); 
        return name + " uses Shield Bash!\n" + target.takeDamage(damage);
    }
}
package model;

import java.util.Random;

public abstract class Champion {
    protected String name;
    protected int currentHP, maxHP;
    protected int deff, att, originalDeff;
    protected int skillCooldown = 0, ultCooldown = 3;
    protected int critChance;
    protected boolean isBuffActive = false;
    protected int buffDuration = 0;
    
    protected int manaCost; 
    
    // BARU: Status Siap Serang (Summoning Sickness)
    protected boolean isReady = false; 

    public Champion(String name, int maxHP, int deff, int att, int critChance, int manaCost) {
        this.name = name;
        this.maxHP = maxHP;
        this.currentHP = maxHP;
        this.deff = deff;
        this.att = att;
        this.originalDeff = deff;
        this.critChance = critChance;
        this.manaCost = manaCost;
    }

    // Getters & Setters
    public String getName() { return name; }
    public int getCurrentHP() { return Math.max(0, currentHP); }
    public int getMaxHP() { return maxHP; }
    public int getManaCost() { return manaCost; }
    public boolean isAlive() { return currentHP > 0; }
    public int getAtt() { return att; }
    public int getDeff() { return deff; }
    public int getSkillCooldown() { return skillCooldown; }
    public int getUltCooldown() { return ultCooldown; }
    
    // Logic Ready/Sleep
    public boolean isReady() { return isReady; }
    public void setReady(boolean ready) { this.isReady = ready; }

    public abstract String getSkillName();
    public abstract String getUltName();
    public boolean isSkillSupport() { return false; }
    public boolean isUltSupport() { return false; }

    public String takeDamage(int damage) {
        this.currentHP -= damage;
        if (currentHP < 0) currentHP = 0;
        return name + " took " + damage + " damage!";
    }
    
    public String heal(int amount) {
        this.currentHP += amount;
        if(currentHP > maxHP) currentHP = maxHP;
        return name + " healed for " + amount + " HP!";
    }

    public String basicAttack(Champion target) {
        int damage = Math.max(0, this.att - target.deff);
        boolean crit = (new Random().nextInt(100) + 1) < this.critChance;
        if (crit) damage = (int) (damage * 1.5);
        return this.name + " attacks " + target.getName() + (crit ? " (CRIT!)" : "") + ".\n" + target.takeDamage(damage);
    }

    public void tickTurn() {
        if (skillCooldown > 0) skillCooldown--;
        if (ultCooldown > 0) ultCooldown--;
        if (isBuffActive) {
            buffDuration--;
            if (buffDuration <= 0) {
                isBuffActive = false;
                this.deff = originalDeff;
            }
        }
    }

    public abstract String useSkill(Champion target);
    public abstract String useUltimate(Champion target);
}
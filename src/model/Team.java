package model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Team {
    private String name;
    private List<Champion> deck = new ArrayList<>();
    private List<Champion> hand = new ArrayList<>();
    private List<Champion> board = new ArrayList<>();
    
    private int maxMana = 0; 
    private int currentMana = 0;
    private int roundsPassed = 0;
    private int leaderHP = 30;

    public Team(String name) { this.name = name; }
    
    public void startNewRound() {
        roundsPassed++;
        if (roundsPassed == 1) maxMana = 5; 
        else if (maxMana < 15) maxMana++;
        
        currentMana = maxMana; 
        
        // Bangunkan semua unit di board untuk ronde ini
        for(Champion c : board) {
            c.setReady(true);
            c.tickTurn(); // Update cooldown
        }
        
        // Update cooldown di tangan juga
        for(Champion c : hand) {
            c.tickTurn();
        }
    }
    
    // Leader Logic
    public int getLeaderHP() { return leaderHP; }
    public String takeLeaderDamage(int dmg) {
        this.leaderHP -= dmg;
        if(leaderHP < 0) leaderHP = 0;
        return name + " Leader took " + dmg + " damage!";
    }
    public boolean isLeaderAlive() { return leaderHP > 0; }

    // Mana Logic
    public void addMana(int amount) { this.currentMana += amount; }
    public boolean spendMana(int amount) {
        if (currentMana >= amount) {
            currentMana -= amount;
            return true;
        }
        return false;
    }
    public int getCurrentMana() { return currentMana; }
    public int getMaxMana() { return maxMana; }
    public int getRounds() { return roundsPassed; }

    // Card Logic
    public void addToDeck(Champion c) { deck.add(c); }
    public void shuffleDeck() { Collections.shuffle(deck); }
    
    public String drawCard() {
        if (deck.isEmpty()) return "Fatigue! (No Cards)";
        if (hand.size() >= 7) return "Hand Full!"; 
        Champion drawn = deck.remove(0);
        hand.add(drawn);
        return "Drew: " + drawn.getName();
    }
    
    public boolean summonUnit(Champion c) {
        if (board.size() >= 5) return false;
        
        // Unit baru summon -> TIDAK SIAP (Sleeping)
        c.setReady(false); 
        
        board.add(c);
        hand.remove(c);
        return true;
    }
    
    public void removeDeadUnits() { board.removeIf(c -> !c.isAlive()); }
    public void sellCard(Champion c) { hand.remove(c); this.currentMana += 1; }

    public String getName() { return name; }
    public List<Champion> getHand() { return hand; }
    public List<Champion> getBoard() { return board; }
}
package controller;

import model.*;
import view.GameView;
import view.HeroCard;
import view.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public class GameController {
    private GameView view;
    private Team playerTeam, enemyTeam;
    private boolean isPlayerTurn = true;
    private boolean isDiscardMode = false;
    private Champion pendingCard = null;
    private Champion selectedAttacker = null;
    private ActionType pendingAction = ActionType.NONE;
    private enum ActionType { ATTACK, SKILL, ULT, NONE }
    private List<Supplier<Champion>> heroPool = new ArrayList<>();

    private HeroCard draggingCard = null;
    private Point dragOffset;

    public GameController() {}

    public void init() {
        view = new GameView(this);
        initMenuListeners();
        initTeamSelectListeners();
        initGameOverListeners();
        view.setVisible(true);
    }

    private void initMenuListeners() {
        view.menuPanel.btnStart.addActionListener(e -> {
            playerTeam = new Team("Player");
            view.teamSelectPanel.listModel.clear();
            view.teamSelectPanel.btnConfirm.setEnabled(false);
            view.teamSelectPanel.btnConfirm.setText("Start Battle (Pick 3)");
            view.showCard("SELECT");
        });
        view.menuPanel.btnExit.addActionListener(e -> System.exit(0));
    }

    private void initTeamSelectListeners() {
        registerHero("Fighter (3)", () -> new Fighter("Fighter " + getNextId()));
        registerHero("Tank (4)",    () -> new Tank("Tank " + getNextId()));
        registerHero("Mage (5)",    () -> new Mage("Mage " + getNextId()));
        registerHero("Assassin (4)",() -> new Assassin("Assassin " + getNextId()));
        registerHero("Healer (4)",  () -> new Healer("Healer " + getNextId()));
        registerHero("Archer (3)",  () -> new Archer("Archer " + getNextId()));
        registerHero("Paladin (5)", () -> new Paladin("Paladin " + getNextId()));
        registerHero("Berserker (4)",() -> new Berserker("Berserker " + getNextId()));
        registerHero("Necro (5)",   () -> new Necromancer("Necro " + getNextId()));
        registerHero("Ninja (3)",   () -> new Ninja("Ninja " + getNextId()));
        registerHero("Samurai (5)", () -> new Samurai("Samurai " + getNextId()));
        registerHero("Robot (6)",   () -> new model.Robot("Robot " + getNextId()));
        
        view.teamSelectPanel.btnConfirm.addActionListener(e -> setupBattle());
    }

    private void registerHero(String label, Supplier<Champion> supplier) {
        heroPool.add(supplier);
        JButton btn = Theme.createButton(label, Theme.PANEL_COLOR);
        btn.addActionListener(e -> {
            if (playerTeam.getHand().size() < 3) {
                try {
                    Champion c = supplier.get();
                    playerTeam.getHand().add(c);
                    view.teamSelectPanel.listModel.addElement("Starter: " + c.getName());
                    if(playerTeam.getHand().size() == 3) {
                        view.teamSelectPanel.btnConfirm.setEnabled(true);
                        view.teamSelectPanel.btnConfirm.setText("Start Battle!");
                    }
                } catch (Exception ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        });
        view.teamSelectPanel.addHeroBtn(btn);
    }
    private int getNextId() { return (int)(Math.random() * 1000); }

    private void initGameOverListeners() {
        view.gameOverPanel.setRestartCallback(e -> restartGame());
        view.gameOverPanel.setMenuCallback(e -> view.showCard("MENU"));
    }

    // --- BATTLE LOGIC ---
    private void setupBattle() {
        enemyTeam = new Team("Enemy Lord");
        Random r = new Random();
        for(int i=0; i<15; i++) enemyTeam.addToDeck(heroPool.get(r.nextInt(heroPool.size())).get());
        
        // Enemy Setup (3 cards in hand, 1 on board)
        enemyTeam.shuffleDeck();
        enemyTeam.drawCard(); enemyTeam.drawCard(); enemyTeam.drawCard();
        enemyTeam.summonUnit(new Fighter("Guard"));

        view.battlePanel.toggleControls(false); 
        view.showCard("BATTLE");
        startPlayerTurn();
    }

    private void refresh() {
        view.battlePanel.refreshUI(playerTeam, enemyTeam);
        attachListeners();
    }

    private void startPlayerTurn() {
        isPlayerTurn = true;
        isDiscardMode = false;
        playerTeam.startNewRound();
        refresh();
        view.battlePanel.log("Your Turn! Mana: " + playerTeam.getCurrentMana() + " | Drag cards to summon");
        SwingUtilities.invokeLater(this::showDiscoveryPopup);
    }

    private void showDiscoveryPopup() {
        List<Champion> choices = new ArrayList<>();
        Random r = new Random();
        for(int i=0; i<3; i++) choices.add(heroPool.get(r.nextInt(heroPool.size())).get());
        view.battlePanel.showDiscovery(choices, e -> handleCardPick((Champion) e.getSource()));
    }

    private void handleCardPick(Champion picked) {
        if (playerTeam.getHand().size() < 7) {
            playerTeam.getHand().add(picked);
            view.battlePanel.hideDiscovery();
            refresh();
        } else {
            pendingCard = picked;
            isDiscardMode = true;
            view.battlePanel.hideDiscovery(); 
            view.battlePanel.log("HAND FULL! Click card to DISCARD.");
            refresh();
        }
    }

    // --- LISTENERS ---
    private void attachListeners() {
        // 1. DRAG HAND
        for (HeroCard card : view.battlePanel.playerHandCards) {
            MouseAdapter dragListener = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    if (!isPlayerTurn || isDiscardMode) return;
                    draggingCard = card;
                    dragOffset = e.getPoint();
                    
                    Point p = SwingUtilities.convertPoint(card, e.getPoint(), view.glassPane);
                    view.glassPane.removeAll();
                    JLabel ghost = new JLabel(card.getChampion().getName());
                    ghost.setOpaque(true); ghost.setBackground(new Color(0, 123, 255, 150));
                    ghost.setForeground(Color.WHITE); ghost.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    ghost.setHorizontalAlignment(SwingConstants.CENTER);
                    ghost.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                    ghost.setBounds(p.x - 50, p.y - 65, 100, 130);
                    view.glassPane.add(ghost); view.glassPane.repaint();
                }
                @Override public void mouseDragged(MouseEvent e) {
                    if (draggingCard == null) return;
                    Point p = SwingUtilities.convertPoint(card, e.getPoint(), view.glassPane);
                    Component ghost = view.glassPane.getComponent(0);
                    if(ghost != null) ghost.setLocation(p.x - 50, p.y - 65);
                    view.glassPane.repaint();
                }
                @Override public void mouseReleased(MouseEvent e) {
                    if (draggingCard == null) return;
                    view.glassPane.removeAll(); view.glassPane.repaint();
                    Point dropPoint = SwingUtilities.convertPoint(card, e.getPoint(), view.battlePanel.playerBoard);
                    if (view.battlePanel.playerBoard.contains(dropPoint)) trySummon(draggingCard.getChampion());
                    draggingCard = null;
                }
                @Override public void mouseClicked(MouseEvent e) {
                    if(isDiscardMode) {
                        playerTeam.getHand().remove(card.getChampion());
                        playerTeam.getHand().add(pendingCard);
                        isDiscardMode = false;
                        view.battlePanel.log("Discarded " + card.getChampion().getName());
                        refresh();
                    }
                }
            };
            card.addMouseListener(dragListener); card.addMouseMotionListener(dragListener);
        }

        // 2. PLAYER BOARD (CLICK TO ATTACK)
        for (HeroCard card : view.battlePanel.playerBoardCards) {
            card.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (!isPlayerTurn || isDiscardMode) return;
                    if (pendingAction != ActionType.NONE && isSupportSkill()) {
                        executeAction(card.getChampion());
                    } else {
                        // CEK SUMMONING SICKNESS
                        Champion c = card.getChampion();
                        if (!c.isReady()) {
                            view.battlePanel.log(c.getName() + " is sleeping! (Wait 1 turn)");
                            return;
                        }

selectedAttacker = c;
                         view.battlePanel.toggleControls(true);
                         view.battlePanel.log("Selected: " + c.getName());
                         view.battlePanel.btnSkill.setText(c.getSkillName() + " (" + c.getSkillCooldown() + ")");
                         view.battlePanel.btnUlt.setText(c.getUltName() + " (" + c.getUltCooldown() + ")");
                         card.setHighlight(true);
                    }
                }
            });
        }

        // 3. ENEMY BOARD
        for (HeroCard card : view.battlePanel.enemyCards) {
            card.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (pendingAction != ActionType.NONE && !isSupportSkill()) executeAction(card.getChampion());
                }
            });
        }

        // 4. LEADER
        view.battlePanel.enemyLeader.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (pendingAction != ActionType.NONE && !isSupportSkill()) {
                    if (enemyTeam.getBoard().isEmpty()) executeLeaderAttack();
                    else view.battlePanel.log("Must clear minions first!");
                }
            }
        });

        // Clean Listeners
        for(ActionListener al : view.battlePanel.btnEndTurn.getActionListeners()) view.battlePanel.btnEndTurn.removeActionListener(al);
        for(ActionListener al : view.battlePanel.btnAttack.getActionListeners()) view.battlePanel.btnAttack.removeActionListener(al);
        for(ActionListener al : view.battlePanel.btnSkill.getActionListeners()) view.battlePanel.btnSkill.removeActionListener(al);
        for(ActionListener al : view.battlePanel.btnUlt.getActionListeners()) view.battlePanel.btnUlt.removeActionListener(al);

        view.battlePanel.btnEndTurn.addActionListener(e -> endTurn());
        view.battlePanel.btnAttack.addActionListener(e -> prepAction(ActionType.ATTACK));
        view.battlePanel.btnSkill.addActionListener(e -> prepAction(ActionType.SKILL));
        view.battlePanel.btnUlt.addActionListener(e -> prepAction(ActionType.ULT));
    }

    private void trySummon(Champion c) {
        if (playerTeam.spendMana(c.getManaCost())) {
            if (playerTeam.summonUnit(c)) {
                view.battlePanel.log("Summoned " + c.getName());
                refresh();
            } else {
                playerTeam.addMana(c.getManaCost());
                JOptionPane.showMessageDialog(view, "Board Full!");
            }
        } else {
            JOptionPane.showMessageDialog(view, "Not enough Mana! Need " + c.getManaCost());
        }
    }

    private void prepAction(ActionType type) {
        pendingAction = type;
        boolean isSupport = isSupportSkill();
        view.battlePanel.setTargetingMode(true, isSupport);
        if(!isSupport && enemyTeam.getBoard().isEmpty()) view.battlePanel.log("Enemy open! Attack Leader!");
    }
    
    private boolean isSupportSkill() {
        if(selectedAttacker == null) return false;
        if (pendingAction == ActionType.SKILL && selectedAttacker.isSkillSupport()) return true;
        if (pendingAction == ActionType.ULT && selectedAttacker.isUltSupport()) return true;
        return false;
    }

    private void executeAction(Champion target) {
        String res = "";
        switch (pendingAction) {
            case ATTACK -> res = selectedAttacker.basicAttack(target);
            case SKILL -> res = selectedAttacker.useSkill(target);
            case ULT -> res = selectedAttacker.useUltimate(target);
        }
        // Setelah menyerang, unit dianggap lelah (tidak bisa serang lagi turn ini)
        selectedAttacker.setReady(false);
        finishAction(res);
    }

    private void executeLeaderAttack() {
        int dmg = selectedAttacker.getAtt();
        if(pendingAction == ActionType.SKILL) dmg = (int)(dmg * 1.5); 
        if(pendingAction == ActionType.ULT) dmg = (int)(dmg * 2.5); 
        String res = enemyTeam.takeLeaderDamage(dmg);
        selectedAttacker.setReady(false); // Exhaust unit
        finishAction(res);
    }

    private void finishAction(String logText) {
        view.battlePanel.log(logText);
        playerTeam.removeDeadUnits();
        enemyTeam.removeDeadUnits();
        pendingAction = ActionType.NONE;
        selectedAttacker = null;
        view.battlePanel.toggleControls(false);
        view.battlePanel.setTargetingMode(false, false);
        refresh();
        checkWin();
    }

    private void endTurn() {
        isPlayerTurn = false;
        view.battlePanel.log("Enemy Turn...");
        
        // Reset mana untuk enemy turn
        enemyTeam.startNewRound();
        enemyTeam.drawCard();
        
        Timer t = new Timer(1500, e -> {
            // 1. AI SUMMON
            List<Champion> aiHand = new ArrayList<>(enemyTeam.getHand());
            for (Champion c : aiHand) {
                if (enemyTeam.getBoard().size() >= 5) break;
                if (enemyTeam.spendMana(c.getManaCost())) {
                    enemyTeam.summonUnit(c);
                    System.out.println("AI Summoned: " + c.getName());
                }
            }
            
            // 2. AI ATTACK
            Timer attackTimer = new Timer(1000, evt -> {
                for(Champion enemy : enemyTeam.getBoard()) {
                    if(enemy.isReady()) {
                        if(!playerTeam.getBoard().isEmpty()) {
                            enemy.basicAttack(playerTeam.getBoard().get(0));
                        } else {
                            playerTeam.takeLeaderDamage(enemy.getAtt());
                        }
                    }
                }
                playerTeam.removeDeadUnits();
                refresh();
                checkWin();
                if(playerTeam.isLeaderAlive()) {
                    startPlayerTurn();
                }
            });
            attackTimer.setRepeats(false);
            attackTimer.start();
        });
        t.setRepeats(false); t.start();
    }
    
    private void checkWin() {
        if(!enemyTeam.isLeaderAlive()) {
            view.showGameOver("VICTORY! Enemy Leader Defeated!", true);
        }
        if(!playerTeam.isLeaderAlive()) {
            view.showGameOver("DEFEAT! Your Leader Died!", false);
        }
    }

    public void restartGame() {
        playerTeam = null;
        enemyTeam = null;
        isPlayerTurn = true;
        isDiscardMode = false;
        pendingCard = null;
        selectedAttacker = null;
        pendingAction = ActionType.NONE;
        view.showCard("MENU");
    }
}
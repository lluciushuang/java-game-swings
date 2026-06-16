package view;

import model.Champion;
import model.Team;
import controller.GameController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GameView extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    
    private GameController controller;

    public MenuPanel menuPanel = new MenuPanel();
    public TeamSelectPanel teamSelectPanel = new TeamSelectPanel();
    public BattlePanel battlePanel;
    public GameOverPanel gameOverPanel;

    public JLayeredPane layeredPane;
    public JPanel glassPane; 

    public GameView(GameController controller) {
        this.controller = controller;
        setTitle("Java Legends: Card Battle");
        setSize(1280, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        layeredPane = new JLayeredPane();
        layeredPane.setLayout(new OverlayLayout(layeredPane));
        
        glassPane = new JPanel(null);
        glassPane.setOpaque(false);
        glassPane.setVisible(true);

        battlePanel = new BattlePanel();
        gameOverPanel = new GameOverPanel();
        
        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(teamSelectPanel, "SELECT");
        mainPanel.add(battlePanel, "BATTLE");
        mainPanel.add(gameOverPanel, "GAMEOVER");

        layeredPane.add(glassPane, JLayeredPane.DRAG_LAYER); 
        layeredPane.add(mainPanel, JLayeredPane.DEFAULT_LAYER); 

        add(layeredPane);
    }

    public void showCard(String cardName) { 
        cardLayout.show(mainPanel, cardName); 
    }

    public void showGameOver(String message, boolean playerWon) {
        gameOverPanel.setResult(message, playerWon);
        showCard("GAMEOVER");
    }

    public static class MenuPanel extends JPanel {
        public JButton btnStart = Theme.createButton("Play Game", Theme.ACCENT_COLOR);
        public JButton btnExit = Theme.createButton("Exit", Theme.DANGER_COLOR);
        public MenuPanel() {
            setBackground(Theme.BG_COLOR); setLayout(new GridBagLayout());
            JLabel title = new JLabel("JAVA CARD LEGENDS");
            title.setFont(new Font("Segoe UI", Font.BOLD, 60)); title.setForeground(Theme.TEXT_COLOR);
            
            JLabel subtitle = new JLabel("<html><div style='text-align:center;'>Card Battle Arena<br>Drag cards to summon • Click units to attack • End turn to finish</div></html>");
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            subtitle.setForeground(new Color(180, 180, 180));
            
            JPanel btnPanel = new JPanel(new GridLayout(2, 1, 15, 15)); btnPanel.setOpaque(false);
            btnPanel.add(btnStart); btnPanel.add(btnExit);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 40, 0); add(title, gbc);
            gbc.gridy = 1; gbc.insets = new Insets(0, 0, 30, 0); add(subtitle, gbc);
            gbc.gridy = 2; add(btnPanel, gbc);
        }
    }

    public static class TeamSelectPanel extends JPanel {
        public JButton btnConfirm = Theme.createButton("Start Battle (Pick 3)", new Color(40, 167, 69));
        public DefaultListModel<String> listModel = new DefaultListModel<>();
        public JPanel heroGrid = new JPanel(new GridLayout(4, 3, 10, 10));
        public TeamSelectPanel() {
            setBackground(Theme.BG_COLOR); setLayout(new BorderLayout()); setBorder(new EmptyBorder(20,20,20,20));
            heroGrid.setOpaque(false);
            
            JLabel hintLabel = new JLabel("<html><div style='text-align:center;'>Pick 3 Starter Heroes<br>Click cards to select, then Start Battle</div></html>");
            hintLabel.setHorizontalAlignment(SwingConstants.CENTER);
            hintLabel.setForeground(new Color(180, 180, 180));
            hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            
            add(hintLabel, BorderLayout.NORTH);
            add(new JScrollPane(heroGrid), BorderLayout.CENTER);
            JPanel rightPanel = new JPanel(new BorderLayout()); rightPanel.setOpaque(false);
            rightPanel.setPreferredSize(new Dimension(250,0));
            JList<String> list = new JList<>(listModel);
            list.setBackground(Theme.PANEL_COLOR); list.setForeground(Theme.TEXT_COLOR);
            rightPanel.add(new JLabel("Your Hand:", SwingConstants.CENTER), BorderLayout.NORTH);
            rightPanel.add(new JScrollPane(list), BorderLayout.CENTER);
            rightPanel.add(btnConfirm, BorderLayout.SOUTH);
            add(rightPanel, BorderLayout.EAST);
            btnConfirm.setEnabled(false);
        }
        public void addHeroBtn(JButton btn) { heroGrid.add(btn); }
    }

    // --- BATTLE PANEL ---
    public static class BattlePanel extends JPanel {
        public JLabel topInfo = new JLabel("Battle Start");
        public JLabel manaLabel = new JLabel("Mana: 0/0");
        public JLabel turnLabel = new JLabel("Round: 1");
        
        public LeaderPanel enemyLeader = new LeaderPanel(false);
        public LeaderPanel playerLeader = new LeaderPanel(true);

        public JPanel enemyBoard = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        public JPanel playerBoard = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        public JPanel playerHand = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        
        public JButton btnEndTurn = Theme.createButton("End Turn", Theme.DANGER_COLOR);
        
        public JButton btnAttack = Theme.createButton("Attack", Theme.ACCENT_COLOR);
        public JButton btnSkill = Theme.createButton("Skill", new Color(111, 66, 193));
        public JButton btnUlt = Theme.createButton("Ultimate", new Color(255, 193, 7));
        public JPanel actionPanel = new JPanel();
        
        public List<HeroCard> enemyCards = new ArrayList<>();
        public List<HeroCard> playerBoardCards = new ArrayList<>();
        public List<HeroCard> playerHandCards = new ArrayList<>();
        
        public JDialog discoveryDialog;
        public JPanel discoveryCardsPanel = new JPanel(); // Panel isi kartu

        public BattlePanel() {
            setBackground(Theme.BG_COLOR);
            setLayout(new BorderLayout());

            // TOP AREA
            JPanel topContainer = new JPanel(new BorderLayout());
            topContainer.setOpaque(false);
            
            // Status bar at very top
            JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 5));
            statusBar.setOpaque(false);
            turnLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            turnLabel.setForeground(new Color(255, 215, 0));
            statusBar.add(turnLabel);
            
            topContainer.add(statusBar, BorderLayout.NORTH);
            topContainer.add(enemyLeader, BorderLayout.CENTER);
            topInfo.setFont(Theme.HEADER_FONT); topInfo.setForeground(Color.WHITE);
            topInfo.setHorizontalAlignment(SwingConstants.CENTER);
            topContainer.add(topInfo, BorderLayout.SOUTH);
            add(topContainer, BorderLayout.NORTH);

            // CENTER AREA
            JPanel arenaPanel = new JPanel(new GridLayout(2, 1));
            arenaPanel.setOpaque(false);
            enemyBoard.setOpaque(false); 
            enemyBoard.setBorder(BorderFactory.createTitledBorder(null, "Enemy Zone", 0,0,Theme.CARD_FONT, Color.RED));
            playerBoard.setOpaque(false); 
            playerBoard.setBorder(BorderFactory.createTitledBorder(null, "Your Zone", 0,0,Theme.CARD_FONT, Color.GREEN));
            arenaPanel.add(enemyBoard);
            arenaPanel.add(playerBoard);
            add(arenaPanel, BorderLayout.CENTER);

            // BOTTOM AREA
            JPanel bottomContainer = new JPanel(new BorderLayout());
            bottomContainer.setOpaque(false);
            bottomContainer.add(playerLeader, BorderLayout.WEST);
            JPanel handControlPanel = new JPanel(new BorderLayout());
            handControlPanel.setBackground(Theme.PANEL_COLOR);
            handControlPanel.setPreferredSize(new Dimension(800, 220));
            JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
            statusPanel.setOpaque(false);
            manaLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            manaLabel.setForeground(new Color(0, 200, 255));
            statusPanel.add(manaLabel);
            statusPanel.add(btnEndTurn);
            actionPanel.setOpaque(false);
            actionPanel.add(btnAttack); actionPanel.add(btnSkill); actionPanel.add(btnUlt);
            statusPanel.add(actionPanel);
            playerHand.setOpaque(false);
            JScrollPane handScroll = new JScrollPane(playerHand);
            handScroll.setOpaque(false); handScroll.getViewport().setOpaque(false);
            handControlPanel.add(statusPanel, BorderLayout.NORTH);
            handControlPanel.add(handScroll, BorderLayout.CENTER);
            bottomContainer.add(handControlPanel, BorderLayout.CENTER);
            add(bottomContainer, BorderLayout.SOUTH);
        }
        
        public void refreshUI(Team player, Team enemy) {
            enemyLeader.updateHP(enemy.getLeaderHP());
            playerLeader.updateHP(player.getLeaderHP());
            
            enemyBoard.removeAll(); enemyCards.clear();
            for(Champion c : enemy.getBoard()) {
                HeroCard card = new HeroCard(c, false, false);
                enemyBoard.add(card); enemyCards.add(card);
            }

            playerBoard.removeAll(); playerBoardCards.clear();
            for(Champion c : player.getBoard()) {
                HeroCard card = new HeroCard(c, true, false);
                playerBoard.add(card); playerBoardCards.add(card);
            }

            playerHand.removeAll(); playerHandCards.clear();
            for(Champion c : player.getHand()) {
                HeroCard card = new HeroCard(c, true, true);
                playerHand.add(card); playerHandCards.add(card);
            }

            manaLabel.setText("Mana: " + player.getCurrentMana() + "/" + player.getMaxMana());
            turnLabel.setText("Round: " + player.getRounds());
            revalidate(); repaint();
        }
        
        public void setTargetingMode(boolean active, boolean allyTarget) {
            for(HeroCard c : enemyCards) c.setTargetable(active && !allyTarget);
            if(active && !allyTarget && enemyCards.isEmpty()) enemyLeader.setTargetable(true);
            else enemyLeader.setTargetable(false);
            topInfo.setText(active ? "SELECT TARGET!" : "");
        }
        
        public void log(String txt) { topInfo.setText(txt); }
        public void toggleControls(boolean show) { actionPanel.setVisible(show); }

        // --- DISCOVERY & POPUP FIX ---
        public void showDiscovery(List<Champion> options, java.awt.event.ActionListener onSelect) {
            if(discoveryDialog == null) {
                discoveryDialog = new JDialog((JFrame)SwingUtilities.getWindowAncestor(this), "Choose 1 Card", true);
                discoveryDialog.setSize(700, 350); // Lebarkan sedikit
                discoveryDialog.setLayout(new BorderLayout());
                discoveryDialog.setLocationRelativeTo(this);
                discoveryDialog.setUndecorated(true);
                
                JPanel content = (JPanel)discoveryDialog.getContentPane();
                content.setBorder(BorderFactory.createLineBorder(Theme.ACCENT_COLOR, 5));
                content.setBackground(Theme.BG_COLOR);
                
                // Gunakan GridLayout 1 baris 3 kolom agar rapi ke samping
                discoveryCardsPanel.setLayout(new GridLayout(1, 3, 20, 20)); 
                discoveryCardsPanel.setBackground(Theme.BG_COLOR);
                discoveryCardsPanel.setBorder(new EmptyBorder(20,20,20,20));
                discoveryDialog.add(discoveryCardsPanel, BorderLayout.CENTER);
                
                JLabel lbl = new JLabel("DISCOVER A CARD (CLICK TO PICK)", SwingConstants.CENTER);
                lbl.setFont(Theme.HEADER_FONT); lbl.setForeground(Color.WHITE); 
                lbl.setBorder(new EmptyBorder(10,0,10,0));
                discoveryDialog.add(lbl, BorderLayout.NORTH);
            }
            
            discoveryCardsPanel.removeAll();
            
            for(int i=0; i<options.size(); i++) {
                Champion c = options.get(i);
                
                // Wrapper panel sederhana agar MouseListener bekerja
                JPanel wrapper = new JPanel(new BorderLayout());
                wrapper.setOpaque(false);
                HeroCard card = new HeroCard(c, true, false);
                
                // Trik: Tambahkan MouseListener langsung ke Card
                int idx = i;
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
                card.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) {
                        onSelect.actionPerformed(new ActionEvent(c, idx, "SELECTED"));
                    }
                });
                
                wrapper.add(card, BorderLayout.CENTER);
                discoveryCardsPanel.add(wrapper);
            }
            
discoveryDialog.revalidate();
             discoveryDialog.repaint();
             discoveryDialog.setVisible(true);
         }
         
         public void hideDiscovery() { if(discoveryDialog != null) discoveryDialog.setVisible(false); }
     }

     public static class GameOverPanel extends JPanel {
        private JLabel resultLabel;
        private JButton btnRestart, btnMenu;
        
        public GameOverPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(0, 0, 0, 180));
            
            JPanel panel = new JPanel();
            panel.setLayout(new GridLayout(3, 1, 15, 15));
            panel.setOpaque(false);
            panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
            
            resultLabel = new JLabel("", SwingConstants.CENTER);
            resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
            resultLabel.setForeground(Color.WHITE);
            
            btnRestart = Theme.createButton("Play Again", Theme.ACCENT_COLOR);
            btnMenu = Theme.createButton("Main Menu", Theme.PANEL_COLOR);
            
            panel.add(resultLabel);
            panel.add(btnRestart);
            panel.add(btnMenu);
            
            add(panel);
        }
        
        public void setResult(String message, boolean playerWon) {
            resultLabel.setText(message);
            resultLabel.setForeground(playerWon ? Theme.ACCENT_COLOR : Theme.DANGER_COLOR);
        }
        
        public void setRestartCallback(ActionListener e) { btnRestart.addActionListener(e); }
        public void setMenuCallback(ActionListener e) { btnMenu.addActionListener(e); }
    }

    public static class LeaderPanel extends JPanel {
        private JLabel hpLabel;
        
        public LeaderPanel(boolean isPlayer) {
            setLayout(new BorderLayout());
            setBackground(isPlayer ? new Color(0, 50, 0) : new Color(50, 0, 0));
            setPreferredSize(new Dimension(100, 100));
            setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            JLabel icon = new JLabel(isPlayer ? "🤴" : "😈", SwingConstants.CENTER);
            icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
            icon.setForeground(Color.WHITE);
            hpLabel = new JLabel("30 HP", SwingConstants.CENTER);
            hpLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            hpLabel.setForeground(Color.WHITE);
            add(icon, BorderLayout.CENTER);
            add(hpLabel, BorderLayout.SOUTH);
        }
        public void updateHP(int hp) {
            hpLabel.setText(hp + " HP");
            if(hp <= 0) setBackground(Color.GRAY);
        }
        public void setTargetable(boolean active) {
            if(active) {
                setBorder(BorderFactory.createDashedBorder(Color.RED, 3, 5, 2, true));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            } else {
                setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                setCursor(Cursor.getDefaultCursor());
            }
        }
    }
}
package view;

import model.Champion;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class HeroCard extends JPanel {
    private Champion champion;
    private JProgressBar hpBar;
    private JLabel nameLabel, manaLabel, attLabel, deffLabel, readyLabel;
    private boolean isTargetMode = false;
    private static final Map<String, String> CLASS_ICONS = new HashMap<>();
    
    static {
        CLASS_ICONS.put("Fighter", "⚔️");
        CLASS_ICONS.put("Tank", "🛡️");
        CLASS_ICONS.put("Mage", "🔮");
        CLASS_ICONS.put("Assassin", "🗡️");
        CLASS_ICONS.put("Healer", "💚");
        CLASS_ICONS.put("Archer", "🏹");
        CLASS_ICONS.put("Paladin", "⚜️");
        CLASS_ICONS.put("Berserker", "💢");
        CLASS_ICONS.put("Necromancer", "💀");
        CLASS_ICONS.put("Ninja", "🥷");
        CLASS_ICONS.put("Samurai", "🗾");
        CLASS_ICONS.put("Robot", "🤖");
    }

    public HeroCard(Champion champion, boolean isAlly, boolean isInHand) {
        this.champion = champion;
        setLayout(new BorderLayout());
        setOpaque(true);
        
        if(isInHand) setPreferredSize(new Dimension(110, 150));
        else setPreferredSize(new Dimension(150, 200));

        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 90), 2),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        Color bgColor = isAlly ? new Color(45, 50, 55) : new Color(55, 45, 50);
        setBackground(bgColor);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        manaLabel = new JLabel(String.valueOf(champion.getManaCost()), SwingConstants.CENTER);
        manaLabel.setOpaque(true);
        manaLabel.setBackground(new Color(0, 123, 255));
        manaLabel.setForeground(Color.WHITE);
        manaLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        manaLabel.setPreferredSize(new Dimension(25, 25));
        manaLabel.setToolTipText("Mana Cost");
        
        readyLabel = new JLabel("", SwingConstants.CENTER);
        readyLabel.setOpaque(true);
        readyLabel.setBackground(new Color(30, 144, 255));
        readyLabel.setForeground(Color.WHITE);
        readyLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        readyLabel.setPreferredSize(new Dimension(25, 25));
        readyLabel.setVisible(false);

        topPanel.add(manaLabel, BorderLayout.WEST);
        topPanel.add(readyLabel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String icon = CLASS_ICONS.getOrDefault(champion.getClass().getSimpleName(), isAlly ? "⚔️" : "👾");
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, isInHand ? 36 : 48));
        add(iconLabel, BorderLayout.CENTER);

        JPanel statsPanel = new JPanel(new GridLayout(5, 1, 2, 2));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel roleLabel = new JLabel(champion.getClass().getSimpleName());
        roleLabel.setForeground(Color.LIGHT_GRAY);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, isInHand ? 10 : 11));

        nameLabel = new JLabel(champion.getName(), SwingConstants.CENTER);
        nameLabel.setForeground(isAlly ? Theme.ACCENT_COLOR : Theme.DANGER_COLOR);
        nameLabel.setFont(Theme.CARD_FONT.deriveFont(isInHand ? 13f : 15f));

        attLabel = new JLabel("ATT: " + champion.getAtt(), SwingConstants.CENTER);
        attLabel.setForeground(new Color(255, 100, 100));
        attLabel.setFont(new Font("Segoe UI", Font.BOLD, isInHand ? 11 : 12));

        deffLabel = new JLabel("DEF: " + champion.getDeff(), SwingConstants.CENTER);
        deffLabel.setForeground(new Color(100, 200, 255));
        deffLabel.setFont(new Font("Segoe UI", Font.PLAIN, isInHand ? 10 : 11));

        hpBar = new JProgressBar(0, champion.getMaxHP());
        hpBar.setValue(champion.getCurrentHP());
        hpBar.setForeground(isAlly ? new Color(40, 167, 69) : Theme.DANGER_COLOR);
        hpBar.setPreferredSize(new Dimension(120, 8));
        hpBar.setStringPainted(!isInHand);
        hpBar.setString(champion.getCurrentHP() + "/" + champion.getMaxHP());

        statsPanel.add(roleLabel);
        statsPanel.add(nameLabel);
        statsPanel.add(attLabel);
        statsPanel.add(deffLabel);
        statsPanel.add(hpBar);

        add(statsPanel, BorderLayout.SOUTH);
    }

    public void updateUI() {
        if (champion == null) return;
        hpBar.setValue(champion.getCurrentHP());
        hpBar.setString(champion.getCurrentHP() + "/" + champion.getMaxHP());
        attLabel.setText("ATT: " + champion.getAtt());
        deffLabel.setText("DEF: " + champion.getDeff());
        
        if (!champion.isReady()) {
            readyLabel.setText("💤");
            readyLabel.setToolTipText("Summoning Sickness - Wait 1 turn");
            readyLabel.setVisible(true);
            if (!isTargetMode) {
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(150, 150, 150), 2),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }
        } else {
            readyLabel.setVisible(false);
            if (!isTargetMode) {
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(60, 180, 60), 2),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }
        }
        
        if (!champion.isAlive()) {
            nameLabel.setText("<html><strike>" + champion.getName() + "</strike></html>");
            setBackground(new Color(30, 30, 30));
            setEnabled(false);
        }
    }

    public void setHighlight(boolean active) {
        if (active) {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.YELLOW, 3),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
            setBackground(new Color(70, 65, 50));
        } else {
            updateUI();
        }
    }

    public void setTargetable(boolean targetable) {
        this.isTargetMode = targetable;
        if (targetable && champion != null && champion.isAlive()) {
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createDashedBorder(Theme.DANGER_COLOR, 3, 5, 2, true),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            updateUI();
        }
    }

    public Champion getChampion() { return champion; }
}
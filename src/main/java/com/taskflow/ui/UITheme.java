package com.taskflow.ui;

import com.taskflow.model.Role;
import com.taskflow.model.Session;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * Centralized Tracky Design System for TaskFlow Swing UI.
 * Defines colors, typography, spacing, radii, and reusable custom components.
 */
public final class UITheme {

    private UITheme() {}

    // --- Tracky Color Palette ---
    public static final Color INKWELL_NAVY   = new Color(0x15, 0x1B, 0x31); // #151b31
    public static final Color CORAL_EMPHASIS = new Color(0xFF, 0x58, 0x58); // #ff5858
    public static final Color MINT_PULSE     = new Color(0x86, 0xE0, 0xC1); // #86e0c1
    public static final Color BUTTER_YELLOW  = new Color(0xFE, 0xDF, 0x89); // #fedf89
    public static final Color SLATE          = new Color(0x6D, 0x6F, 0x75); // #6d6f75
    public static final Color GRAPHITE       = new Color(0x33, 0x33, 0x33); // #333333
    public static final Color ASH_CANVAS     = new Color(0xF2, 0xF2, 0xF2); // #f2f2f2
    public static final Color PAPER_WHITE    = new Color(0xFF, 0xFF, 0xFF); // #ffffff
    public static final Color WARM_STONE     = new Color(0xE8, 0xE7, 0xE5); // #e8e7e5
    public static final Color WARM_SHADOW    = new Color(138, 133, 125, 45);

    // --- Spacing & Radii ---
    public static final int UNIT             = 4;
    public static final int GAP              = 16;
    public static final int CARD_PADDING     = 20;
    public static final int SECTION_GAP      = 32;
    public static final int CARD_RADIUS      = 16;
    public static final int HIGHLIGHT_RADIUS = 24;
    public static final int BUTTON_RADIUS    = 8;
    public static final int BADGE_RADIUS     = 8;
    public static final int INPUT_RADIUS     = 8;

    // --- Typography ---
    private static final String DISPLAY_FAMILY = resolveFontFamily("GRIFTER", "Segoe UI", "SansSerif");
    private static final String BODY_FAMILY    = resolveFontFamily("Inter", "Segoe UI", "SansSerif");

    public static Font displayFont(int size) {
        return new Font(DISPLAY_FAMILY, Font.BOLD, size);
    }

    public static Font bodyFont(int size, int style) {
        return new Font(BODY_FAMILY, style, size);
    }

    public static Font bodyRegular(int size) {
        return bodyFont(size, Font.PLAIN);
    }

    public static Font bodySemiBold(int size) {
        return bodyFont(size, Font.BOLD);
    }

    private static String resolveFontFamily(String... candidates) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String candidate : candidates) {
            for (String font : available) {
                if (font.equalsIgnoreCase(candidate)) {
                    return font;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    // --- Reusable Rounded Card ---
    public static class RoundedCardPanel extends JPanel {
        private final int radius;
        private Color cardBackground;
        private Color borderColor;

        public RoundedCardPanel() {
            this(CARD_RADIUS, PAPER_WHITE, null);
        }

        public RoundedCardPanel(int radius, Color cardBackground, Color borderColor) {
            this.radius = radius;
            this.cardBackground = cardBackground;
            this.borderColor = borderColor;
            setOpaque(false);
            setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
        }

        public void setCardBackground(Color bg) {
            this.cardBackground = bg;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Subtle warm shadow (0 1px 4px rgba(138, 133, 125, 0.2))
            g2.setColor(WARM_SHADOW);
            g2.fill(new RoundRectangle2D.Float(1, 2, w - 2, h - 3, radius, radius));

            // Card fill
            g2.setColor(cardBackground);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 2, h - 3, radius, radius));

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 3, h - 4, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Reusable Rounded Button ---
    public enum ButtonVariant {
        PRIMARY, SECONDARY, DANGER, GHOST
    }

    public static class RoundedButton extends JButton {
        private final ButtonVariant variant;
        private boolean hovered = false;

        public RoundedButton(String text, ButtonVariant variant) {
            super(text);
            this.variant = variant;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(bodySemiBold(14));
            setBorder(new EmptyBorder(10, 18, 10, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color bg;
            Color fg;
            Color border = null;

            switch (variant) {
                case PRIMARY -> {
                    bg = hovered ? new Color(0x23, 0x2C, 0x4E) : INKWELL_NAVY;
                    fg = PAPER_WHITE;
                }
                case DANGER -> {
                    bg = hovered ? new Color(0xE6, 0x45, 0x45) : CORAL_EMPHASIS;
                    fg = PAPER_WHITE;
                }
                case GHOST -> {
                    bg = hovered ? ASH_CANVAS : new Color(0, 0, 0, 0);
                    fg = INKWELL_NAVY;
                }
                default -> { // SECONDARY
                    bg = hovered ? ASH_CANVAS : PAPER_WHITE;
                    fg = INKWELL_NAVY;
                    border = WARM_STONE;
                }
            }

            if (!isEnabled()) {
                bg = WARM_STONE;
                fg = SLATE;
            }

            if (variant == ButtonVariant.PRIMARY && isEnabled()) {
                g2.setColor(WARM_SHADOW);
                g2.fill(new RoundRectangle2D.Float(0, 2, w, h - 2, BUTTON_RADIUS, BUTTON_RADIUS));
            }

            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h - 1, BUTTON_RADIUS, BUTTON_RADIUS));

            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 2, BUTTON_RADIUS, BUTTON_RADIUS));
            }

            setForeground(fg);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Rounded TextField with Placeholder ---
    public static class RoundedTextField extends JTextField {
        private final String placeholder;

        public RoundedTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(bodyRegular(14));
            setForeground(GRAPHITE);
            setCaretColor(INKWELL_NAVY);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) { repaint(); }
                @Override
                public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(PAPER_WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, INPUT_RADIUS, INPUT_RADIUS));

            g2.setColor(isFocusOwner() ? INKWELL_NAVY : WARM_STONE);
            g2.setStroke(new BasicStroke(isFocusOwner() ? 1.5f : 1.2f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, INPUT_RADIUS, INPUT_RADIUS));

            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setColor(SLATE);
                gp.setFont(getFont());
                FontMetrics fm = gp.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, 14, y);
                gp.dispose();
            }
        }
    }

    // --- Status Badge ---
    public static class StatusBadge extends JLabel {
        private final Color bgColor;

        public StatusBadge(String text, Color bgColor, Color fgColor) {
            super(text, SwingConstants.CENTER);
            this.bgColor = bgColor;
            setForeground(fgColor);
            setFont(bodySemiBold(12));
            setOpaque(false);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), BADGE_RADIUS, BADGE_RADIUS));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Rounded Progress Bar ---
    public static class RoundedProgressBar extends JPanel {
        private int value; // 0..100
        private Color fillColor = MINT_PULSE;

        public RoundedProgressBar(int value) {
            this.value = Math.max(0, Math.min(100, value));
            setOpaque(false);
            setPreferredSize(new Dimension(120, 10));
        }

        public void setValue(int value) {
            this.value = Math.max(0, Math.min(100, value));
            repaint();
        }

        public void setFillColor(Color fillColor) {
            this.fillColor = fillColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = Math.min(getHeight(), 10);
            int y = (getHeight() - h) / 2;

            g2.setColor(ASH_CANVAS);
            g2.fill(new RoundRectangle2D.Float(0, y, w, h, h, h));

            int fillW = (int) (w * (value / 100.0));
            if (fillW > 0) {
                g2.setColor(fillColor);
                g2.fill(new RoundRectangle2D.Float(0, y, Math.max(h, fillW), h, h, h));
            }
            g2.dispose();
        }
    }

    // --- Shared Sidebar Component ---
    public static class SidebarPanel extends JPanel {
        public SidebarPanel(Session session, String activeItem, Consumer<String> onNavigate) {
            setLayout(new BorderLayout());
            setBackground(PAPER_WHITE);
            setPreferredSize(new Dimension(230, 0));
            setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, WARM_STONE));

            // Top: Logo
            JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 20));
            logoPanel.setOpaque(false);
            logoPanel.setBorder(new EmptyBorder(4, 8, 12, 8));

            JPanel logoMark = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(INKWELL_NAVY);
                    g2.fillRoundRect(0, 0, 32, 32, 10, 10);
                    g2.setColor(MINT_PULSE);
                    g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(9, 16, 14, 21);
                    g2.drawLine(14, 21, 23, 11);
                    g2.dispose();
                }
            };
            logoMark.setPreferredSize(new Dimension(32, 32));
            logoMark.setOpaque(false);

            JLabel logoText = new JLabel("TaskFlow");
            logoText.setFont(displayFont(20));
            logoText.setForeground(INKWELL_NAVY);

            logoPanel.add(logoMark);
            logoPanel.add(logoText);

            // Center: Navigation items
            JPanel navPanel = new JPanel();
            navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
            navPanel.setOpaque(false);
            navPanel.setBorder(new EmptyBorder(8, 14, 8, 14));

            String[] items = {"Dashboard", "Projets", "Membres", "Tâches"};
            for (String item : items) {
                boolean isActive = item.equals(activeItem);
                JButton navBtn = createNavButton(item, isActive, onNavigate);
                navPanel.add(navBtn);
                navPanel.add(Box.createVerticalStrut(6));
            }

            // Bottom: User info + Logout
            JPanel bottomPanel = new JPanel();
            bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
            bottomPanel.setOpaque(false);
            bottomPanel.setBorder(new EmptyBorder(12, 14, 20, 14));

            if (session != null) {
                JLabel userLabel = new JLabel(session.getFullName());
                userLabel.setFont(bodySemiBold(13));
                userLabel.setForeground(INKWELL_NAVY);
                userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                String roleText = session.getRole() == Role.ADMIN ? "Administrateur" : "Membre";
                JLabel roleLabel = new JLabel(roleText);
                roleLabel.setFont(bodyRegular(11));
                roleLabel.setForeground(SLATE);
                roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                bottomPanel.add(userLabel);
                bottomPanel.add(Box.createVerticalStrut(2));
                bottomPanel.add(roleLabel);
                bottomPanel.add(Box.createVerticalStrut(12));
            }

            JButton logoutBtn = createNavButton("Déconnexion", false, onNavigate);
            logoutBtn.setForeground(CORAL_EMPHASIS);
            bottomPanel.add(logoutBtn);

            add(logoPanel, BorderLayout.NORTH);
            add(navPanel, BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);
        }

        private JButton createNavButton(String label, boolean active, Consumer<String> onNavigate) {
            JButton btn = new JButton(label) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (active) {
                        g2.setColor(INKWELL_NAVY);
                        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), BUTTON_RADIUS, BUTTON_RADIUS));
                    } else if (getModel().isRollover()) {
                        g2.setColor(ASH_CANVAS);
                        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), BUTTON_RADIUS, BUTTON_RADIUS));
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setFont(active ? bodySemiBold(14) : bodyRegular(14));
            btn.setForeground(active ? PAPER_WHITE : GRAPHITE);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            btn.setPreferredSize(new Dimension(190, 40));
            btn.setBorder(new EmptyBorder(8, 14, 8, 14));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.addActionListener(e -> {
                if (onNavigate != null) {
                    onNavigate.accept(label);
                }
            });
            return btn;
        }
    }

    // --- Rounded Border Helper ---
    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, width - 2, height - 2, radius, radius));
            g2.dispose();
        }
    }
}

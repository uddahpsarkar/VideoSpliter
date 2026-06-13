import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import javax.swing.border.*;

class VideoSplitterGUI extends JFrame {


    // ── Palette ────────────────────────────────────────────────────────
    private static final Color BG_DEEP    = new Color(0x232F72);
    private static final Color BG_PANEL   = new Color(0xFFF7C5);
    private static final Color BG_INPUT   = new Color(0x2F578A);
    private static final Color ACCENT     = new Color(0xFF6060);
    private static final Color ACCENT_DIM = new Color(0xFF62BB);
    private static final Color TEXT_PRI   = new Color(0xFFF0E4);
    private static final Color TEXT_SEC   = new Color(0xFFF0E4);
    private static final Color BORDER_COL = new Color(0x2A3045);
    private static final Color SUCCESS    = new Color(0xF5F5F5);
    private static final Color WARNING    = new Color(0xFFB800);
    private static final Color ERROR_COL  = new Color(0xFF4D6A);

    // ── Fonts ──────────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD, 22);
    private static final Font FONT_LABEL  = new Font("SansSerif", Font.BOLD, 11);
    private static final Font FONT_BODY   = new Font("Monospaced", Font.PLAIN, 12);
    private static final Font FONT_BTN    = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_STATUS = new Font("SansSerif", Font.PLAIN, 11);

    private JTextField fileField;
    private JTextField durationField;
    private JLabel     statusLabel;
    private JLabel     statusIcon;
    private JProgressBar progressBar;
    private JTextField outputFolderField;

    // ── Construction ───────────────────────────────────────────────────
    public VideoSplitterGUI() {
        setTitle("Video Splitter");
        ImageIcon icon = new ImageIcon("../icon.png");
        setIconImage(icon.getImage());
        setSize(900, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DEEP);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        setContentPane(root);

        root.add(buildHeader(),    BorderLayout.NORTH);
        root.add(buildForm(),      BorderLayout.CENTER);
        root.add(buildFooter(),    BorderLayout.SOUTH);


        setMinimumSize(new Dimension(620, 380));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Header ─────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setBackground(BG_DEEP);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Glowing circle icon
        JLabel icon = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                // Outer glow
                g2.setColor(new Color(0x00E5FF, true));
                for (int i = 6; i > 0; i--) {
                    int alpha = 15 * i;
                    g2.setColor(new Color(0, 229, 255, alpha));
                    g2.fillOval(i, i, s - 2*i, s - 2*i);
                }
                // Core circle
                g2.setColor(BG_PANEL);
                g2.fillOval(6, 6, s - 12, s - 12);
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(6, 6, s - 12, s - 12);
                // Play/cut symbol
                g2.setColor(ACCENT);
                int cx = s / 2, cy = s / 2;
                // Draw scissors-like cut lines
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 7, cy - 5, cx + 7, cy + 5);
                g2.drawLine(cx - 7, cy + 5, cx + 7, cy - 5);
                // Small circles at scissors ends
                g2.fillOval(cx - 10, cy - 7, 6, 6);
                g2.fillOval(cx - 10, cy + 2, 6, 6);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(44, 44); }
        };

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(BG_DEEP);

        JLabel title = new JLabel("VIDEO SPLITTER");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRI);

        JLabel sub = new JLabel("Precision segment export · FFmpeg powered");
        sub.setFont(FONT_STATUS);
        sub.setForeground(TEXT_SEC);

        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(sub);

        // Version badge
        JLabel badge = new JLabel("v2.0");
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setForeground(ACCENT);
        badge.setBorder(new CompoundBorder(
                new RoundedLineBorder(ACCENT_DIM, 1, 6),
                BorderFactory.createEmptyBorder(2, 7, 2, 7)
        ));

        p.add(icon,   BorderLayout.WEST);
        p.add(titles, BorderLayout.CENTER);
        p.add(badge,  BorderLayout.EAST);

        // Separator line
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DEEP);
        wrapper.add(p, BorderLayout.CENTER);
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COL);
        sep.setBackground(BORDER_COL);
        wrapper.add(sep, BorderLayout.SOUTH);

        return wrapper;
    }

    // ── Form ───────────────────────────────────────────────────────────
    private JPanel buildForm() {

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_DEEP);
        p.setBorder(BorderFactory.createEmptyBorder(20, 0, 16, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 14, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 0;

        // ───────── SOURCE FILE ─────────

        c.gridy = 0;
        p.add(makeLabel(
                "SOURCE FILE",
                "Select the video file you want to split"
        ), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 20, 0);
        p.add(buildFileRow(), c);

        // ───────── OUTPUT FOLDER ─────────

        c.gridy = 2;
        c.insets = new Insets(0, 0, 6, 0);
        p.add(makeLabel(
                "OUTPUT FOLDER",
                "Choose where split videos will be saved"
        ), c);

        c.gridy = 3;

        JPanel outputPanel = new JPanel(new BorderLayout(8,0));
        outputPanel.setBackground(BG_DEEP);

        outputFolderField = new JTextField();
        outputFolderField.setEditable(false);
        styleTextField(outputFolderField);

        JButton outputBrowseBtn =
                makeBtn("Browse", ACCENT, BG_PANEL);

        outputBrowseBtn.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(
                    JFileChooser.DIRECTORIES_ONLY
            );

            int result = chooser.showOpenDialog(this);

            if(result == JFileChooser.APPROVE_OPTION){

                outputFolderField.setText(
                        chooser.getSelectedFile()
                                .getAbsolutePath()
                );
            }
        });

        outputPanel.add(outputFolderField, BorderLayout.CENTER);
        outputPanel.add(outputBrowseBtn, BorderLayout.EAST);

        p.add(outputPanel, c);

        // ───────── DURATION ─────────

        c.gridy = 4;
        c.insets = new Insets(20, 0, 6, 0);

        p.add(makeLabel(
                "SEGMENT DURATION",
                "Length of each output clip in seconds"
        ), c);

        c.gridy = 5;
        c.insets = new Insets(0, 0, 0, 0);

        p.add(buildDurationRow(), c);

        return p;
    }

    private JPanel buildFileRow() {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(BG_DEEP);

        fileField = new JTextField();
        fileField.setEditable(false);
        fileField.setFont(FONT_BODY);
        styleTextField(fileField);
        fileField.setText("No file selected…");
        fileField.setForeground(TEXT_SEC);

        JButton browse = makeBtn("  Browse", ACCENT, BG_PANEL);
        browse.setPreferredSize(new Dimension(100, 38));
        browse.addActionListener(e -> chooseFile());

        row.add(fileField, BorderLayout.CENTER);
        row.add(browse,    BorderLayout.EAST);
        return row;
    }

    private JPanel buildDurationRow() {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(BG_DEEP);

        durationField = new JTextField();
        durationField.setFont(FONT_BODY);
        styleTextField(durationField);
        durationField.putClientProperty("placeholder", "e.g. 60");

        // Preset buttons
        JPanel presets = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        presets.setBackground(BG_DEEP);
        for (String[] pair : new String[][]{{"30s","30"},{"1m","60"},{"5m","300"},{"10m","600"}}) {
            JButton b = makeBtn(pair[0], TEXT_SEC, BG_INPUT);
            b.setFont(new Font("SansSerif", Font.BOLD, 10));
            b.setPreferredSize(new Dimension(46, 28));
            String val = pair[1];
            b.addActionListener(e -> {
                durationField.setText(val);
                durationField.setForeground(TEXT_PRI);
            });
            presets.add(b);
        }

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setBackground(BG_DEEP);
        wrapper.add(durationField, BorderLayout.CENTER);
        wrapper.add(presets,       BorderLayout.SOUTH);

        row.add(wrapper, BorderLayout.CENTER);
        return row;
    }

    // ── Footer ─────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG_DEEP);
        p.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        // Progress area
        JPanel progressArea = new JPanel(new BorderLayout(0, 6));
        progressArea.setBackground(BG_DEEP);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setBackground(BG_INPUT);
        progressBar.setForeground(ACCENT);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(0, 6));
        progressBar.setUI(new RoundedProgressBarUI());

        // Status row
        JPanel statusRow = new JPanel(new BorderLayout(6, 0));
        statusRow.setBackground(BG_DEEP);

        statusIcon = new JLabel("●");
        statusIcon.setFont(new Font("SansSerif", Font.PLAIN, 10));
        statusIcon.setForeground(TEXT_SEC);

        statusLabel = new JLabel("Ready to split");
        statusLabel.setFont(FONT_STATUS);
        statusLabel.setForeground(TEXT_SEC);

        statusRow.add(statusIcon,  BorderLayout.WEST);
        statusRow.add(statusLabel, BorderLayout.CENTER);

        progressArea.add(progressBar, BorderLayout.CENTER);
        progressArea.add(statusRow,   BorderLayout.SOUTH);

        // Start button
        JButton startBtn = makeBtn("⚡  START SPLITTING", ACCENT, new Color(0x003844));
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        startBtn.setPreferredSize(new Dimension(0, 46));
        startBtn.addActionListener(e -> startSplitting());

        p.add(progressArea, BorderLayout.CENTER);
        p.add(startBtn,     BorderLayout.SOUTH);
        return p;
    }

    // ── Helpers ────────────────────────────────────────────────────────
    private JPanel makeLabel(String title, String hint) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setBackground(BG_DEEP);

        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(ACCENT_DIM);

        JLabel hintLbl = new JLabel("  —  " + hint);
        hintLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        hintLbl.setForeground(TEXT_SEC);

        wrapper.add(lbl);
        wrapper.add(hintLbl);

        // Wrap in a label-like panel
        JLabel dummy = new JLabel();
        dummy.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        return wrapper; // we'll return the panel below
    }

    // Overloaded helper that returns a panel
    private JPanel makeLabelPanel(String title, String hint) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setBackground(BG_DEEP);

        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(ACCENT_DIM);

        JLabel hintLbl = new JLabel("  ·  " + hint);
        hintLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        hintLbl.setForeground(TEXT_SEC);

        wrapper.add(lbl);
        wrapper.add(hintLbl);
        return wrapper;
    }

    private void styleTextField(JTextField f) {
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRI);
        f.setCaretColor(ACCENT);
        f.setSelectionColor(ACCENT_DIM);
        f.setFont(FONT_BODY);
        f.setBorder(new CompoundBorder(
                new RoundedLineBorder(BORDER_COL, 1, 8),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                        new RoundedLineBorder(ACCENT_DIM, 1, 8),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                        new RoundedLineBorder(BORDER_COL, 1, 8),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }

    private JButton makeBtn(String text, Color fg, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = bg;
                if (getModel().isPressed())       base = base.darker();
                else if (getModel().isRollover()) base = base.brighter();
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                // Border
                g2.setColor(fg.darker());
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        b.setForeground(fg);
        b.setFont(FONT_BTN);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return b;
    }

    private void setStatus(String msg, Color col, String dot) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(msg);
            statusLabel.setForeground(col);
            statusIcon.setForeground(col);
            statusIcon.setText(dot);
        });
    }

    // ── File picker ────────────────────────────────────────────────────
    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            fileField.setText(file.getAbsolutePath());
            fileField.setForeground(TEXT_PRI);
        }
    }

    // ── Splitting logic (unchanged connection to python) ───────────────
    private void startSplitting() {

        String videoPath = fileField.getText().trim();
        String duration = durationField.getText().trim();

        if (videoPath.isEmpty() ||
                videoPath.equals("No file selected…")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a video file."
            );
            return;
        }

        if (outputFolderField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an output folder."
            );
            return;
        }

        if (duration.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter segment duration."
            );
            return;
        }

        String outputFolder =
                outputFolderField.getText()
                        + "\\Job_"
                        + System.currentTimeMillis();

        progressBar.setIndeterminate(true);

        setStatus(
                "Processing video...",
                SUCCESS,
                "●"
        );

        new Thread(() -> {

            try {
                String pythonScript =
                        "U:\\VideoSpliter\\src\\splitter.py";
                ProcessBuilder pb = new ProcessBuilder(
                        "python",
                        pythonScript,
                        videoPath,
                        outputFolder,
                        duration
                );

                pb.redirectErrorStream(true);

                Process process = pb.start();

                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        process.getInputStream()
                                )
                        );

                String line;

                while ((line = reader.readLine()) != null) {
                    System.out.println(line);

                    String msg = line;

                    SwingUtilities.invokeLater(() ->
                            statusLabel.setText(msg)
                    );
                }

                int exitCode = process.waitFor();

                SwingUtilities.invokeLater(() -> {

                    progressBar.setIndeterminate(false);

                    if (exitCode == 0) {

                        progressBar.setValue(100);

                        setStatus(
                                "Completed Successfully",
                                SUCCESS,
                                "✔"
                        );

                        JOptionPane.showMessageDialog(
                                this,
                                "Video split completed!"
                                        + "\n\nSaved To:\n"
                                        + outputFolder
                        );

                    } else {

                        setStatus(
                                "Processing Failed",
                                ERROR_COL,
                                "✖"
                        );

                        JOptionPane.showMessageDialog(
                                this,
                                "Error while splitting video."
                        );
                    }
                });

            } catch (Exception ex) {

                ex.printStackTrace();

                SwingUtilities.invokeLater(() -> {

                    progressBar.setIndeterminate(false);

                    setStatus(
                            "Error Occurred",
                            ERROR_COL,
                            "✖"
                    );

                    JOptionPane.showMessageDialog(
                            this,
                            ex.getMessage()
                    );
                });
            }

        }).start();
    }
        private void showStyledDialog(String title, String msg, int type) {
            UIManager.put("OptionPane.background",       BG_PANEL);
            UIManager.put("Panel.background",            BG_PANEL);
            UIManager.put("OptionPane.messageForeground", TEXT_PRI);
            UIManager.put("Button.background",           BG_INPUT);
            UIManager.put("Button.foreground",           TEXT_PRI);
            JOptionPane.showMessageDialog(this, msg, title, type);
        }

        private void shakeWindow() {
            Point orig = getLocation();
            new Thread(() -> {
                try {
                    int[] offsets = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
                    for (int dx : offsets) {
                        final int d = dx;
                        SwingUtilities.invokeLater(() -> setLocation(orig.x + d, orig.y));
                        Thread.sleep(30);
                    }
                } catch (InterruptedException ignored) {}
            }).start();
        }

        // ── Custom UI components ───────────────────────────────────────────

        /** Rounded border */
        static class RoundedLineBorder extends AbstractBorder {
            private final Color color;
            private final int   thickness, radius;
            RoundedLineBorder(Color color, int thickness, int radius) {
                this.color = color; this.thickness = thickness; this.radius = radius;
            }
            @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(thickness));
                g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
                g2.dispose();
            }
            @Override public Insets getBorderInsets(Component c) { return new Insets(thickness+2, thickness+2, thickness+2, thickness+2); }
        }

        /** Rounded progress bar UI */
        static class RoundedProgressBarUI extends javax.swing.plaf.basic.BasicProgressBarUI {
            @Override public void paint(Graphics g, JComponent c) {
                JProgressBar pb = (JProgressBar) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth(), h = c.getHeight(), r = h;
                // Track
                g2.setColor(pb.getBackground());
                g2.fillRoundRect(0, 0, w, h, r, r);
                // Fill
                double pct = (double)(pb.getValue() - pb.getMinimum()) / (pb.getMaximum() - pb.getMinimum());
                int fill = (int)(pct * w);
                if (fill > 0) {
                    GradientPaint gp = new GradientPaint(0, 0, ACCENT, fill, 0, new Color(0x0099AA));
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, fill, h, r, r);
                    // Shimmer dot
                    g2.setColor(new Color(255, 255, 255, 60));
                    g2.fillOval(fill - h, 0, h, h);
                }
                g2.dispose();
            }
            @Override protected void paintIndeterminate(Graphics g, JComponent c) { paint(g, c); }
        }

        // ── Entry point ────────────────────────────────────────────────────
        public static void main(String[] args) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}

            // Global dark defaults
            UIManager.put("ToolTip.background",  BG_PANEL);
            UIManager.put("ToolTip.foreground",  TEXT_PRI);
            UIManager.put("ToolTip.border",      BorderFactory.createLineBorder(BORDER_COL));

            SwingUtilities.invokeLater(VideoSplitterGUI::new);
        }
    }

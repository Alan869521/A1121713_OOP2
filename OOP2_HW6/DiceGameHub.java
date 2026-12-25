import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** 可愛卡通風格骰子遊戲中心。單人模式與雙人私密對戰共用同一視窗。 */
public class DiceGameHub extends JFrame {
    private static final Color INK = new Color(75, 61, 83);
    private static final Color BLUE = new Color(100, 166, 236);
    private static final Color PINK = new Color(242, 131, 162);
    private static final Color MINT = new Color(93, 192, 164);
    private static final Color CREAM = new Color(255, 251, 241);
    private static final Color GOLD = new Color(246, 186, 85);
    private static final Font FONT = new Font("Microsoft JhengHei", Font.PLAIN, 15);
    private static final Font BOLD = FONT.deriveFont(Font.BOLD);
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final SingleDicePanel singlePanel = new SingleDicePanel();
    private final BattlePanel battlePanel = new BattlePanel();

    public DiceGameHub() {
        super("骰子遊戲中心 - 可愛卡通版");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1010, 850);
        setMinimumSize(new Dimension(900, 790));
        setLocationRelativeTo(null);
        pages.add(makeMenu(), "menu");
        pages.add(wrapPage(singlePanel, "單人骰子模擬器"), "single");
        pages.add(wrapPage(battlePanel, "雙人連線・豹子大對決"), "battle");
        add(pages);
        cards.show(pages, "menu");
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { battlePanel.closeConnection(); }
        });
    }

    private JPanel makeMenu() {
        SkyPanel background = new SkyPanel();
        background.setLayout(new GridBagLayout());
        JPanel column = transparentPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBorder(new EmptyBorder(45, 55, 45, 55));
        JLabel mascot = label("⚄  ✦  ⚀", 57, BLUE);
        JLabel heading = label("骰子遊戲中心", 39, INK);
        JLabel caption = label("今天想玩哪一種骰子遊戲呢？", 18, INK);
        for (JLabel l : new JLabel[]{mascot, heading, caption}) l.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(mascot);
        column.add(Box.createVerticalStrut(12));
        column.add(heading);
        column.add(Box.createVerticalStrut(10));
        column.add(caption);
        column.add(Box.createVerticalStrut(37));
        CandyButton solo = new CandyButton("單人骰子模擬器  🎲", BLUE);
        CandyButton versus = new CandyButton("雙人連線豹子對戰  ★", PINK);
        solo.setAlignmentX(Component.CENTER_ALIGNMENT);
        versus.setAlignmentX(Component.CENTER_ALIGNMENT);
        solo.setMaximumSize(new Dimension(420, 65));
        versus.setMaximumSize(new Dimension(420, 65));
        column.add(solo);
        column.add(Box.createVerticalStrut(22));
        column.add(versus);
        column.add(Box.createVerticalStrut(23));
        JLabel hint = label("雙人模式：先啟動 Server，再開啟兩個遊戲視窗", 14, INK);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(hint);
        background.add(column);
        solo.addActionListener(e -> cards.show(pages, "single"));
        versus.addActionListener(e -> {
            cards.show(pages, "battle");
            battlePanel.connectIfNeeded();
        });
        return background;
    }

    private JPanel wrapPage(JPanel content, String titleText) {
        SkyPanel page = new SkyPanel();
        page.setLayout(new BorderLayout(12, 10));
        page.setBorder(new EmptyBorder(14, 22, 20, 22));
        JPanel top = transparentPanel(new BorderLayout());
        CandyButton back = new CandyButton("← 返回模式選單", BLUE);
        back.setPreferredSize(new Dimension(185, 43));
        back.addActionListener(e -> cards.show(pages, "menu"));
        top.add(back, BorderLayout.WEST);
        JLabel heading = label(titleText, 26, INK);
        top.add(heading, BorderLayout.CENTER);
        page.add(top, BorderLayout.NORTH);
        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private static JLabel label(String text, int size, Color color) {
        JLabel result = new JLabel(text, SwingConstants.CENTER);
        result.setFont(FONT.deriveFont(Font.BOLD, (float) size));
        result.setForeground(color);
        return result;
    }
    private static JPanel transparentPanel() { JPanel p = new JPanel(); p.setOpaque(false); return p; }
    private static JPanel transparentPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout); p.setOpaque(false); return p;
    }
    private static void styleHistory(JTextArea area) {
        area.setEditable(false);
        area.setFont(FONT.deriveFont(15f));
        area.setForeground(INK);
        area.setBackground(CREAM);
        area.setMargin(new Insets(12, 14, 12, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
    }

    /** 圓角、立體效果的按鈕：不需要外部圖片套件。 */
    private static class CandyButton extends JButton {
        private final Color color;
        CandyButton(String text, Color color) {
            super(text);
            this.color = color;
            setFont(BOLD.deriveFont(16f));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(190, 47));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D d = (Graphics2D)g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            d.setColor(new Color(99, 85, 101, 38));
            d.fillRoundRect(4, 6, w-8, h-9, 28, 28);
            Color fill = !isEnabled() ? new Color(188, 189, 196) :
                    getModel().isPressed() ? color.darker() : getModel().isRollover() ? color.brighter() : color;
            d.setColor(fill);
            d.fillRoundRect(3, 2, w-8, h-9, 28, 28);
            d.setColor(new Color(255,255,255,145));
            d.setStroke(new BasicStroke(2f));
            d.drawRoundRect(5, 4, w-12, h-13, 25, 25);
            d.dispose();
            super.paintComponent(g);
        }
    }

    /** 粉彩天空、雲朵和青草；純 Java2D 繪製。 */
    private static class SkyPanel extends JPanel {
        SkyPanel() { setOpaque(true); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D d = (Graphics2D) g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();
            d.setPaint(new GradientPaint(0,0,new Color(222,242,255),0,h,new Color(249,253,232)));
            d.fillRect(0,0,w,h);
            d.setColor(new Color(255,255,255,170));
            for(int x=65; x<w; x+=280) {
                d.fillOval(x,45,90,38); d.fillOval(x+35,25,82,58); d.fillOval(x+78,46,72,35);
            }
            d.setColor(new Color(173,224,170,115));
            d.fillOval(-80,h-90,w/2+130,155);
            d.fillOval(w/2-60,h-68,w/2+160,147);
            d.setColor(new Color(255,199,87,165));
            for(int i=0; i<13; i++) {
                int x=(i*137+73)%Math.max(w,1), y=(i*67+115)%Math.max(h-60,1);
                d.fillOval(x,y,5,5);
            }
            d.dispose();
        }
    }

    /** 帶圓角、細邊框的資訊卡片。 */
    private static class RoundCard extends JPanel {
        private final Color fill;
        RoundCard(Color fill, LayoutManager layout) {
            super(layout);
            this.fill=fill;
            setOpaque(false);
            setBorder(new EmptyBorder(13,15,13,15));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D d=(Graphics2D)g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            d.setColor(new Color(98,88,110,28));
            d.fillRoundRect(3,5,getWidth()-7,getHeight()-9,26,26);
            d.setColor(fill);
            d.fillRoundRect(1,1,getWidth()-6,getHeight()-9,26,26);
            d.setColor(new Color(255,255,255,200));
            d.setStroke(new BasicStroke(2f));
            d.drawRoundRect(3,3,getWidth()-10,getHeight()-13,24,24);
            d.dispose();
            super.paintComponent(g);
        }
    }

    /** 可畫出 1~6 點數的骰子，0 則顯示問號；不依賴字型骰子符號。 */
    private static class DiceFace extends JComponent {
        private int value;
        private final Color tint;
        DiceFace(Color tint) { this.tint=tint; setPreferredSize(new Dimension(78,78)); }
        void setValue(int v) { value=v; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D d=(Graphics2D)g.create();
            d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int s=Math.min(getWidth()-12,getHeight()-12), x=(getWidth()-s)/2,y=(getHeight()-s)/2;
            d.setColor(new Color(98,88,110,45)); d.fillRoundRect(x+4,y+5,s,s,18,18);
            d.setColor(Color.WHITE); d.fillRoundRect(x,y,s,s,18,18);
            d.setStroke(new BasicStroke(3)); d.setColor(tint.darker()); d.drawRoundRect(x,y,s,s,18,18);
            if(value==0) {
                d.setColor(tint.darker()); d.setFont(BOLD.deriveFont((float)(s*.52)));
                FontMetrics fm=d.getFontMetrics(); d.drawString("?",x+(s-fm.stringWidth("?"))/2,y+(s+fm.getAscent())/2-5);
            } else {
                float[] pos={.25f,.50f,.75f};
                int[][] marks;
                switch(value) {
                    case 1: marks=new int[][]{{1,1}}; break;
                    case 2: marks=new int[][]{{0,0},{2,2}}; break;
                    case 3: marks=new int[][]{{0,0},{1,1},{2,2}}; break;
                    case 4: marks=new int[][]{{0,0},{2,0},{0,2},{2,2}}; break;
                    case 5: marks=new int[][]{{0,0},{2,0},{1,1},{0,2},{2,2}}; break;
                    default: marks=new int[][]{{0,0},{2,0},{0,1},{2,1},{0,2},{2,2}};
                }
                d.setColor(INK);
                int dot=Math.max(6,s/9);
                for(int[] p:marks) d.fillOval(Math.round(x+s*pos[p[0]]-dot/2f),Math.round(y+s*pos[p[1]]-dot/2f),dot,dot);
            }
            d.dispose();
        }
    }

    /** 原本的單人骰子功能完整保留，僅調整外觀。 */
    private static class SingleDicePanel extends JPanel {
        private int count=0, sum=0;
        private final int[] counts=new int[6];
        private final JLabel info=label("已擲 0 次  ✦  總和 0  ✦  平均 0.00",18,INK);
        private final JLabel stats=label("1點:0次  2點:0次  3點:0次  4點:0次  5點:0次  6點:0次",13,INK);
        private final JLabel diceNumber=label("按下按鈕，看看你的手氣！",19,INK);
        private final DiceFace die=new DiceFace(BLUE);
        private final JTextArea history=new JTextArea(6,32);
        SingleDicePanel() {
            setOpaque(false);
            setLayout(new BorderLayout(12,12));
            RoundCard summary=new RoundCard(new Color(255,249,233),new GridLayout(2,1));
            summary.add(info);summary.add(stats);
            add(summary,BorderLayout.NORTH);
            RoundCard center=new RoundCard(new Color(228,242,255),new BorderLayout(8,7));
            JPanel diceRow=transparentPanel(new FlowLayout(FlowLayout.CENTER,0,15));
            die.setPreferredSize(new Dimension(145,145)); diceRow.add(die);
            center.add(diceRow,BorderLayout.CENTER);
            center.add(diceNumber,BorderLayout.SOUTH);
            add(center,BorderLayout.CENTER);
            RoundCard bottom=new RoundCard(new Color(255,251,242),new BorderLayout(8,10));
            JPanel buttons=transparentPanel(new FlowLayout(FlowLayout.CENTER,13,4));
            CandyButton roll=new CandyButton("擲骰子！",BLUE);
            CandyButton ten=new CandyButton("連擲 10 次",PINK);
            CandyButton reset=new CandyButton("重置紀錄",MINT);
            buttons.add(roll);buttons.add(ten);buttons.add(reset);
            bottom.add(buttons,BorderLayout.NORTH);
            styleHistory(history);
            JPanel logPanel=transparentPanel(new BorderLayout(5,6));
            logPanel.add(label("✦ 我的投擲歷史 ✦",16,INK),BorderLayout.NORTH);
            logPanel.add(new JScrollPane(history),BorderLayout.CENTER);
            bottom.add(logPanel,BorderLayout.CENTER);
            bottom.setPreferredSize(new Dimension(650,240));
            add(bottom,BorderLayout.SOUTH);
            roll.addActionListener(e -> rollDice());
            ten.addActionListener(e -> { for(int i=0;i<10;i++)rollDice(); });
            reset.addActionListener(e -> resetDice());
        }
        private void rollDice() {
            int number=(int)(Math.random()*6)+1;
            die.setValue(number);
            diceNumber.setText(number==6?"超幸運！擲出 6 點 ✨":number==1?"小小的 1 點，再試一次！":"這次擲出 "+number+" 點！");
            count++;sum+=number;counts[number-1]++;
            info.setText(String.format("已擲 %d 次  ✦  總和 %d  ✦  平均 %.2f",count,sum,(double)sum/count));
            stats.setText(String.format("1點:%d次  2點:%d次  3點:%d次  4點:%d次  5點:%d次  6點:%d次",counts[0],counts[1],counts[2],counts[3],counts[4],counts[5]));
            history.append(number+"  ");
            history.setCaretPosition(history.getDocument().getLength());
        }
        private void resetDice() {
            count=0;sum=0;Arrays.fill(counts,0);die.setValue(0);
            diceNumber.setText("按下按鈕，看看你的手氣！");
            info.setText("已擲 0 次  ✦  總和 0  ✦  平均 0.00");
            stats.setText("1點:0次  2點:0次  3點:0次  4點:0次  5點:0次  6點:0次");
            history.setText("");
        }
    }

    /** 雙人豹子對戰：UI 美化，但仍使用原有的私密擲骰與 Socket 協定。 */
    private static class BattlePanel extends JPanel {
        private final JLabel connectionLabel=label("尚未連線",15,INK);
        private final JLabel identityLabel=label("等待配對",16,INK);
        private final JLabel playerOneLabel=label("等待玩家一...",15,INK);
        private final JLabel playerTwoLabel=label("等待玩家二...",15,INK);
        private final JLabel resultLabel=label("等待兩位玩家就位！",21,INK);
        private final JTextArea history=new JTextArea();
        // 聊天室：聊天紀錄只讀，輸入框讓玩家輸入文字。
        private final JTextPane chatHistory=new JTextPane();
        private final JTextField chatInput=new JTextField();
        private final CandyButton sendChatButton=new CandyButton("送出訊息",MINT);
        private final CandyButton rollButton=new CandyButton("🎲 我要擲骰子！",PINK);
        private final CandyButton reconnectButton=new CandyButton("連線 / 重新連線",MINT);
        private final DiceFace p1a=new DiceFace(BLUE),p1b=new DiceFace(BLUE);
        private final DiceFace p2a=new DiceFace(PINK),p2b=new DiceFace(PINK);
        private volatile Socket socket;
        private volatile PrintWriter out;
        private volatile int generation;
        private int myNumber=0;
        private boolean myRolled=false,bothReady=false,connecting=false;
        private int currentRound=0;
        BattlePanel() {
            setOpaque(false);
            setLayout(new BorderLayout(12,12));
            RoundCard status=new RoundCard(new Color(224,252,240),new GridLayout(2,1));
            status.add(connectionLabel);status.add(identityLabel);
            add(status,BorderLayout.NORTH);
            JPanel center=transparentPanel(new BorderLayout(12,10));
            JPanel playerRow=transparentPanel(new GridLayout(1,2,14,0));
            playerRow.add(playerCard("★ 玩家一 ★",BLUE,p1a,p1b,playerOneLabel));
            playerRow.add(playerCard("★ 玩家二 ★",PINK,p2a,p2b,playerTwoLabel));
            center.add(playerRow,BorderLayout.CENTER);
            RoundCard outcome=new RoundCard(new Color(255,244,206),new BorderLayout());
            outcome.add(label("🏆 本局結果 🏆",17,INK),BorderLayout.NORTH);
            outcome.add(resultLabel,BorderLayout.CENTER);
            outcome.setPreferredSize(new Dimension(700,80));
            center.add(outcome,BorderLayout.SOUTH);
            add(center,BorderLayout.CENTER);
            RoundCard bottom=new RoundCard(new Color(255,251,239),new BorderLayout(6,9));
            JPanel actions=transparentPanel(new FlowLayout(FlowLayout.CENTER,16,3));
            rollButton.setPreferredSize(new Dimension(220,52));
            reconnectButton.setPreferredSize(new Dimension(200,52));
            actions.add(rollButton);actions.add(reconnectButton);
            bottom.add(actions,BorderLayout.SOUTH);
            styleHistory(history);
            JScrollPane scroll=new JScrollPane(history);
            JPanel logs=transparentPanel(new BorderLayout(4,5));
            logs.add(label("✦ 對戰回合紀錄 ✦",16,INK),BorderLayout.NORTH);
            logs.add(scroll,BorderLayout.CENTER);
            // 左邊保留對戰紀錄，右邊新增聊天室。
            JPanel chat=transparentPanel(new BorderLayout(4,5));
            chat.add(label("✦ 雙人聊天室 ✦",16,INK),BorderLayout.NORTH);
            chatHistory.setEditable(false);
            chatHistory.setFont(FONT);
            chatHistory.setForeground(INK);
            chatHistory.setBackground(CREAM);
            chatHistory.setMargin(new Insets(10,12,10,12));
            chat.add(new JScrollPane(chatHistory),BorderLayout.CENTER);
            JPanel chatControls=transparentPanel(new BorderLayout(7,0));
            chatInput.setFont(FONT);
            chatInput.setToolTipText("輸入 1～200 字，按 Enter 送出");
            chatControls.add(chatInput,BorderLayout.CENTER);
            sendChatButton.setPreferredSize(new Dimension(118,42));
            chatControls.add(sendChatButton,BorderLayout.EAST);
            chat.add(chatControls,BorderLayout.SOUTH);
            JPanel logAndChat=transparentPanel(new GridLayout(1,2,12,0));
            logAndChat.add(logs);
            logAndChat.add(chat);
            bottom.add(logAndChat,BorderLayout.CENTER);
            bottom.setPreferredSize(new Dimension(700,265));
            add(bottom,BorderLayout.SOUTH);
            rollButton.setEnabled(false);
            chatInput.setEnabled(false);
            sendChatButton.setEnabled(false);
            rollButton.addActionListener(e -> sendRoll());
            reconnectButton.addActionListener(e -> connectIfNeeded());
            sendChatButton.addActionListener(e -> sendChat());
            chatInput.addActionListener(e -> sendChat());
        }
        private JPanel playerCard(String name,Color accent,DiceFace d1,DiceFace d2,JLabel status) {
            RoundCard card=new RoundCard(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),52),new BorderLayout(6,8));
            card.add(label(name,23,INK),BorderLayout.NORTH);
            JPanel dice=transparentPanel(new FlowLayout(FlowLayout.CENTER,15,5));
            // 骰子保留固定高度，避免被 BorderLayout 擠到只剩半張。
            dice.setPreferredSize(new Dimension(230,124));
            d1.setPreferredSize(new Dimension(104,104));d2.setPreferredSize(new Dimension(104,104));
            dice.add(d1);dice.add(d2);
            card.add(dice,BorderLayout.CENTER);
            card.add(status,BorderLayout.SOUTH);
            return card;
        }
        private void clearFaces() { p1a.setValue(0);p1b.setValue(0);p2a.setValue(0);p2b.setValue(0); }
        private void setFaces(int which,int a,int b) {
            if(which==1){p1a.setValue(a);p1b.setValue(b);}else if(which==2){p2a.setValue(a);p2b.setValue(b);}
        }
        void connectIfNeeded() {
            if (connecting || isConnected()) return;
            connecting = true;
            bothReady = false;
            myRolled = false;
            rollButton.setEnabled(false);
            chatInput.setEnabled(false);
            sendChatButton.setEnabled(false);
            reconnectButton.setEnabled(false);
            clearFaces();
            connectionLabel.setText("連線中：127.0.0.1:5000 ...");
            final int token = ++generation;
            new Thread(() -> {
                Socket newSocket = new Socket();
                try {
                    newSocket.connect(new InetSocketAddress("127.0.0.1", 5000), 3000);
                    BufferedReader newIn = new BufferedReader(new InputStreamReader(
                            newSocket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                    PrintWriter newOut = new PrintWriter(new OutputStreamWriter(
                            newSocket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8), true);
                    if (token != generation) { newSocket.close(); return; }
                    socket = newSocket;
                    out = newOut;
                    SwingUtilities.invokeLater(() -> {
                        if (token != generation) return;
                        connecting = false;
                        reconnectButton.setEnabled(true);
                        connectionLabel.setText("已連線至 Server（Port 5000）");
                    });
                    String line;
                    while ((line = newIn.readLine()) != null && token == generation) {
                        final String message = line;
                        SwingUtilities.invokeLater(() -> receive(message, token));
                    }
                    if (token == generation) throw new IOException("Server 已關閉連線");
                } catch (IOException ex) {
                    if (token == generation) {
                        SwingUtilities.invokeLater(() -> onDisconnected(token, ex.getMessage()));
                    }
                } finally {
                    try { newSocket.close(); } catch (IOException ignored) { }
                }
            }, "dice-network-receiver").start();
        }

        private boolean isConnected() {
            Socket current = socket;
            return current != null && current.isConnected() && !current.isClosed();
        }

        private void sendRoll() {
            if (!bothReady || myRolled || !isConnected() || out == null) return;
            myRolled = true;
            rollButton.setEnabled(false);
            playerOneLabel.setText("玩家一：未投擲");
            playerTwoLabel.setText("玩家二：未投擲");
            clearFaces();
            resultLabel.setText("第 " + currentRound + " 局：擲骰中，等待 Server 傳回你的點數...");
            out.println("ROLL");
            if (out.checkError()) onDisconnected(generation, "送出擲骰指令失敗");
        }

        // 玩家送出 SAY 指令；Server 負責決定發話者是誰，並廣播給兩端。
        private void sendChat() {
            if (!isConnected() || out == null || myNumber == 0) return;
            String text = chatInput.getText().trim();
            if (text.isEmpty()) return;
            if (text.length() > 200) {
                JOptionPane.showMessageDialog(this, "每則訊息最多 200 字。", "訊息太長", JOptionPane.WARNING_MESSAGE);
                return;
            }
            text = text.replace('\n', ' ').replace('\r', ' ').replace('|', '／');
            out.println("SAY|" + text);
            if (out.checkError()) {
                onDisconnected(generation, "聊天訊息傳送失敗");
            } else {
                chatInput.setText("");
            }
        }

        private void receive(String message, int token) {
            if (token != generation) return;
            String[] fields = message.split("\\|", -1);
            if (fields.length < 2) return;
            switch (fields[0]) {
                case "WELCOME":
                    try { myNumber = Integer.parseInt(fields[1]); }
                    catch (NumberFormatException ex) { return; }
                    identityLabel.setText("你的身分：玩家" + (myNumber == 1 ? "一" : "二"));
                    chatInput.setEnabled(true);
                    sendChatButton.setEnabled(true);
                    appendChat("【系統】你已進入聊天室。", new Color(115, 116, 132));
                    break;
                case "WAITING":
                    bothReady = false;
                    rollButton.setEnabled(false);
                    resultLabel.setText(fields[1]);
                    break;
                case "READY":
                    try { currentRound = Integer.parseInt(fields[1]); }
                    catch (NumberFormatException ex) { return; }
                    bothReady = true;
                    myRolled = false;
                    rollButton.setEnabled(true);
                    // 下一局準備完成時，保留上一局結果，直到有人開始新一局。
                    if (currentRound == 1) {
                        playerOneLabel.setText("玩家一：未投擲");
                        playerTwoLabel.setText("玩家二：未投擲");
                        clearFaces();
                        resultLabel.setText("第 1 局：請兩位玩家各按一次擲骰子");
                    }
                    break;
                case "MY_ROLL":
                    if (fields.length != 4) return;
                    try {
                        int rolledRound = Integer.parseInt(fields[1]);
                        int firstDie = Integer.parseInt(fields[2]);
                        int secondDie = Integer.parseInt(fields[3]);
                        if (rolledRound != currentRound || firstDie < 1 || firstDie > 6
                                || secondDie < 1 || secondDie > 6) return;
                    } catch (NumberFormatException ex) { return; }
                    // 只更新自己的點數；對手的點數保持隱藏直到 RESULT。
                    setFaces(myNumber, Integer.parseInt(fields[2]), Integer.parseInt(fields[3]));
                    if (myNumber == 1) playerOneLabel.setText("玩家一：" + fields[2] + "、" + fields[3]);
                    else if (myNumber == 2) playerTwoLabel.setText("玩家二：" + fields[2] + "、" + fields[3]);
                    resultLabel.setText("第 " + currentRound + " 局：你已擲出 "
                            + fields[2] + "、" + fields[3] + "，等待對手...");
                    break;
                case "ROLLED":
                    int who;
                    try { who = Integer.parseInt(fields[1]); }
                    catch (NumberFormatException ex) { return; }
                    if (who != myNumber) {
                        if (!myRolled) {
                            playerOneLabel.setText("玩家一：未投擲");
                            playerTwoLabel.setText("玩家二：未投擲");
                        }
                        if (who == 1) playerOneLabel.setText("玩家一：已投擲（點數隱藏）");
                        else if (who == 2) playerTwoLabel.setText("玩家二：已投擲（點數隱藏）");
                        resultLabel.setText("對手已投擲，請按下你的擲骰按鈕...");
                    }
                    break;
                case "CHAT":
                    if (fields.length != 3) return;
                    if (!fields[1].equals("1") && !fields[1].equals("2")) return;
                    appendChat("玩家" + (fields[1].equals("1") ? "一" : "二")
                            + "：" + fields[2], fields[1].equals("1")
                            ? new Color(35, 104, 187) : new Color(183, 59, 112));
                    break;
                case "RESULT":
                    if (fields.length != 7) return;
                    String winner = fields[6];
                    try {
                        setFaces(1, Integer.parseInt(fields[2]), Integer.parseInt(fields[3]));
                        setFaces(2, Integer.parseInt(fields[4]), Integer.parseInt(fields[5]));
                    } catch (NumberFormatException ex) { return; }
                    playerOneLabel.setText("玩家一：" + fields[2] + "、" + fields[3]);
                    playerTwoLabel.setText("玩家二：" + fields[4] + "、" + fields[5]);
                    String verdict = winner.equals("TIE") ? "平手" :
                            ((winner.equals("WIN") && myNumber == 1) ||
                             (winner.equals("LOSE") && myNumber == 2)) ? "你贏了！" : "你輸了！";
                    resultLabel.setText("第 " + fields[1] + " 局結果：" + verdict);
                    history.append("第" + fields[1] + "局｜玩家一 [" + fields[2] + ", " + fields[3]
                            + "]｜玩家二 [" + fields[4] + ", " + fields[5]
                            + "]｜" + verdict + "\n");
                    history.setCaretPosition(history.getDocument().getLength());
                    break;
                case "PEER_LEFT":
                    bothReady = false;
                    myRolled = false;
                    rollButton.setEnabled(false);
                    playerOneLabel.setText("玩家一：未投擲");
                    playerTwoLabel.setText("玩家二：未投擲");
                    clearFaces();
                    resultLabel.setText(fields[1]);
                    break;
                case "ERROR":
                    bothReady = false;
                    rollButton.setEnabled(false);
                    resultLabel.setText(fields[1]);
                    if (fields[1].contains("房間已滿")) closeConnection();
                    break;
                default:
                    break;
            }
        }

        // 同一個聊天室內依照發話者使用不同文字顏色。
        // 使用 StyledDocument 而非 JTextArea，才能讓每一則訊息有獨立顏色。
        private void appendChat(String text, Color color) {
            StyledDocument document = chatHistory.getStyledDocument();
            SimpleAttributeSet style = new SimpleAttributeSet();
            StyleConstants.setForeground(style, color);
            StyleConstants.setFontFamily(style, FONT.getFamily());
            StyleConstants.setFontSize(style, 15);
            try {
                document.insertString(document.getLength(), text + "\n", style);
                chatHistory.setCaretPosition(document.getLength());
            } catch (BadLocationException ex) {
                System.err.println("無法更新聊天視窗：" + ex.getMessage());
            }
        }

        private void onDisconnected(int token, String reason) {
            if (token != generation) return;
            closeConnection();
            connecting = false;
            bothReady = false;
            myRolled = false;
            rollButton.setEnabled(false);
            chatInput.setEnabled(false);
            sendChatButton.setEnabled(false);
            reconnectButton.setEnabled(true);
            appendChat("【系統】已斷線：" + reason, new Color(115, 116, 132));
            connectionLabel.setText("已斷線：" + reason);
        }

        void closeConnection() {
            generation++;
            Socket old = socket;
            socket = null;
            out = null;
            bothReady = false;
            myRolled = false;
            myNumber = 0;
            chatInput.setEnabled(false);
            sendChatButton.setEnabled(false);
            if (old != null) {
                try { old.close(); } catch (IOException ignored) { }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DiceGameHub().setVisible(true));
    }
}

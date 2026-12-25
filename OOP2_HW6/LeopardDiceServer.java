import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/** 兩位玩家配對；每位各按一次 ROLL，各自先看到自己的點數；兩人都完成後公開結果。 */
public class LeopardDiceServer {
    private static final int PORT = 5000;
    private static final Random RANDOM = new Random();
    private static final Object LOCK = new Object();
    private static final Player[] PLAYERS = new Player[2];
    private static final int[][] ROLLS = new int[2][];
    private static int round = 1;

    private static class Player {
        final Socket socket;
        final PrintWriter out;
        final int index;
        Player(Socket socket, PrintWriter out, int index) {
            this.socket = socket;
            this.out = out;
            this.index = index;
        }
        void send(String message) { out.println(message); }
    }

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("雙人豹子對戰 Server 已啟動，Port " + PORT);
            while (true) {
                Socket socket = server.accept();
                new Thread(() -> handleClient(socket), "dice-player").start();
            }
        } catch (IOException e) {
            System.err.println("Server 錯誤：" + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        Player player = null;
        try (Socket client = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true)) {
            synchronized (LOCK) {
                int slot = PLAYERS[0] == null ? 0 : PLAYERS[1] == null ? 1 : -1;
                if (slot == -1) {
                    out.println("ERROR|房間已滿（最多兩人），請稍後再連線");
                    return;
                }
                player = new Player(client, out, slot);
                PLAYERS[slot] = player;
                player.send("WELCOME|" + (slot + 1));
                if (PLAYERS[0] != null && PLAYERS[1] != null) {
                    broadcast("READY|" + round);
                } else {
                    player.send("WAITING|等待另一位玩家加入");
                }
                System.out.println("玩家 " + (slot + 1) + " 已加入");
            }
            String command;
            while ((command = in.readLine()) != null) {
                if (command.equals("BYE")) break;
                synchronized (LOCK) {
                    if (PLAYERS[player.index] != player) break;
                    if (command.startsWith("SAY|")) {
                        // 聊天不需要等雙方擲骰；但使用者身分由 Server 決定。
                        String text = command.substring(4).trim();
                        if (text.isEmpty() || text.length() > 200) {
                            player.send("CHAT|" + (player.index + 1) + "|【訊息須為 1～200 字】");
                        } else {
                            text = text.replace('\r', ' ').replace('\n', ' ').replace('|', '／');
                            broadcast("CHAT|" + (player.index + 1) + "|" + text);
                        }
                    } else if (!command.equals("ROLL")) {
                        player.send("ERROR|未知指令");
                    } else if (PLAYERS[0] == null || PLAYERS[1] == null) {
                        player.send("WAITING|等待另一位玩家加入");
                    } else if (ROLLS[player.index] != null) {
                        player.send("ERROR|本回合已擲過，請等待對手");
                    } else {
                        // 點數只在 Server 產生，Client 無法指定或竄改骰子結果。
                        int a = RANDOM.nextInt(6) + 1;
                        int b = RANDOM.nextInt(6) + 1;
                        ROLLS[player.index] = new int[]{a, b};
                        // 私人結果只傳給擲骰的玩家，另一位只能知道對手已經擲骰。
                        player.send("MY_ROLL|" + round + "|" + a + "|" + b);
                        Player opponent = PLAYERS[1 - player.index];
                        if (opponent != null) opponent.send("ROLLED|" + (player.index + 1));
                        if (ROLLS[0] != null && ROLLS[1] != null) {
                            int[] p1 = ROLLS[0], p2 = ROLLS[1];
                            String result = decideWinner(p1[0], p1[1], p2[0], p2[1]);
                            broadcast("RESULT|" + round + "|" + p1[0] + "|" + p1[1]
                                    + "|" + p2[0] + "|" + p2[1] + "|" + result);
                            round++;
                            ROLLS[0] = null;
                            ROLLS[1] = null;
                            broadcast("READY|" + round);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("連線結束：" + e.getMessage());
        } finally {
            if (player != null) {
                synchronized (LOCK) {
                    if (PLAYERS[player.index] == player) {
                        PLAYERS[player.index] = null;
                        ROLLS[0] = null;
                        ROLLS[1] = null;
                        round = 1;
                        broadcast("PEER_LEFT|對手離線，等待新玩家加入");
                        System.out.println("玩家 " + (player.index + 1) + " 離線");
                    }
                }
            }
        }
    }

    /** 僅於 LOCK 內呼叫；兩個 Client 都收到同一份回合資料。 */
    private static void broadcast(String message) {
        for (Player player : PLAYERS) {
            if (player != null) player.send(message);
        }
    }

    /** 玩家一為 WIN/LOSE/TIE；兩人都為豹子時仍比較兩顆總和。 */
    static String decideWinner(int a, int b, int c, int d) {
        boolean firstLeopard = a == b;
        boolean secondLeopard = c == d;
        if (firstLeopard && !secondLeopard) return "WIN";
        if (!firstLeopard && secondLeopard) return "LOSE";
        int firstTotal = a + b;
        int secondTotal = c + d;
        return firstTotal > secondTotal ? "WIN" : firstTotal < secondTotal ? "LOSE" : "TIE";
    }
}

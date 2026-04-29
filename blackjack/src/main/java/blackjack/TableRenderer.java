package blackjack;

import java.awt.Color;
import java.awt.Graphics2D;

public final class TableRenderer {

    private TableRenderer() {}

    public static void draw(Graphics2D g, int w, int h, GameState game, int tick) {
        // Felt table background
        g.setColor(RetroTheme.FELT_DARK);
        g.fillRect(0, 0, w, h);
        g.setColor(RetroTheme.FELT);
        g.fillRect(20, 20, w - 40, h - 40);
        g.setColor(RetroTheme.YELLOW);
        for (int i = 0; i < 3; i++) {
            g.drawRect(20 + i, 20 + i, w - 41 - i * 2, h - 41 - i * 2);
        }

        drawDealer(g, w, game);
        drawPlayers(g, w, game, tick);
        drawMessage(g, w, game);
    }

    private static void drawDealer(Graphics2D g, int w, GameState game) {
        RetroTheme.drawTextCentered(g, "DEALER", w / 2, 50,
                RetroTheme.YELLOW, RetroTheme.BG_DARK, 22);

        boolean hide = game.phase() == GameState.Phase.PLAYER_TURN
                || game.phase() == GameState.Phase.BETTING;
        if (game.dealer().size() > 0) {
            CardRenderer.drawHand(g, w / 2, 65, game.dealer(), hide);
        }

        if (game.dealer().size() > 0) {
            String val = hide ? "?" : String.valueOf(game.dealer().value());
            RetroTheme.drawTextCentered(g, "TOTAL: " + val,
                    w / 2, 185, RetroTheme.WHITE, RetroTheme.BG_DARK, 18);
        }

        // Divider
        g.setColor(RetroTheme.YELLOW);
        g.fillRect(40, 205, w - 80, 2);
    }

    private static void drawPlayers(Graphics2D g, int w, GameState game, int tick) {
        Player[] ps = game.players();
        int colW = (w - 40) / ps.length;
        for (int i = 0; i < ps.length; i++) {
            int cx = 20 + colW * i + colW / 2;
            drawPlayer(g, ps[i], cx, game, tick);
        }
    }

    private static void drawPlayer(Graphics2D g, Player p, int cx,
                                   GameState game, int tick) {
        boolean active = game.players()[game.activeIndex()] == p
                && (game.phase() == GameState.Phase.BETTING
                 || game.phase() == GameState.Phase.PLAYER_TURN);

        // Active glow box
        int boxX = cx - 110, boxY = 220, boxW = 220, boxH = 280;
        if (active) {
            Color glow = (tick / 4) % 2 == 0 ? RetroTheme.CYAN : RetroTheme.YELLOW;
            RetroTheme.drawPanel(g, boxX, boxY, boxW, boxH,
                    new Color(0, 0, 0, 80), glow);
        } else if (p.isOut()) {
            RetroTheme.drawPanel(g, boxX, boxY, boxW, boxH,
                    new Color(0, 0, 0, 120), RetroTheme.GREY);
        }

        // Name
        Color nameColor = p.isOut() ? RetroTheme.GREY : RetroTheme.WHITE;
        RetroTheme.drawTextCentered(g, p.name, cx, 245,
                nameColor, RetroTheme.BG_DARK, 18);

        // Bankroll
        RetroTheme.drawTextCentered(g, "$" + p.bankroll(), cx, 270,
                RetroTheme.GREEN, RetroTheme.BG_DARK, 16);

        // Bet
        if (p.bet() > 0 || active) {
            RetroTheme.drawTextCentered(g, "BET $" + p.bet(), cx, 292,
                    RetroTheme.YELLOW, RetroTheme.BG_DARK, 16);
        }

        // Cards
        if (p.hand().size() > 0) {
            CardRenderer.drawHand(g, cx, 310, p.hand(), false);
            int hv = p.hand().value();
            RetroTheme.drawTextCentered(g, "= " + hv, cx, 425,
                    RetroTheme.WHITE, RetroTheme.BG_DARK, 16);
        }

        // Status
        Color sc = statusColor(p.status());
        String statusLabel = statusLabel(p);
        if (statusLabel != null) {
            RetroTheme.drawTextCentered(g, statusLabel, cx, 450,
                    sc, RetroTheme.BG_DARK, 16);
        }

        // Result text after round
        if (game.phase() == GameState.Phase.ROUND_END
                && !p.roundResult().isEmpty()) {
            Color rc = p.roundResult().contains("WIN") || p.roundResult().contains("BLACKJACK")
                    ? RetroTheme.GREEN
                    : (p.roundResult().contains("PUSH") ? RetroTheme.CYAN : RetroTheme.RED);
            RetroTheme.drawTextCentered(g, p.roundResult(), cx, 478,
                    rc, RetroTheme.BG_DARK, 14);
        }
    }

    private static Color statusColor(Player.Status s) {
        return switch (s) {
            case BUST      -> RetroTheme.RED;
            case BLACKJACK -> RetroTheme.YELLOW;
            case STAND     -> RetroTheme.CYAN;
            case PLAYING   -> RetroTheme.GREEN;
            case OUT       -> RetroTheme.GREY;
            default        -> RetroTheme.WHITE;
        };
    }

    private static String statusLabel(Player p) {
        return switch (p.status()) {
            case BUST      -> "BUST!";
            case BLACKJACK -> "BLACKJACK!";
            case STAND     -> "STAND";
            case OUT       -> "OUT";
            default        -> null;
        };
    }

    private static void drawMessage(Graphics2D g, int w, GameState game) {
        // Message bar
        int my = 510, mh = 40;
        RetroTheme.drawPanel(g, 60, my, w - 120, mh,
                RetroTheme.BG_DARK, RetroTheme.MAGENTA);
        RetroTheme.drawTextCentered(g, game.message(), w / 2, my + 27,
                RetroTheme.YELLOW, null, 18);
    }
}


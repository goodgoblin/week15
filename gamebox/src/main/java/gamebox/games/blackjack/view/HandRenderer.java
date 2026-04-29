package gamebox.games.blackjack.view;

import java.awt.Graphics2D;
import gamebox.games.blackjack.model.Hand;

public final class HandRenderer {
    private static final int OVERLAP = 26;
    private final CardRenderer cr = new CardRenderer();

    public void paint(Graphics2D g, Hand hand, int x, int y, int hideIndex) {
        for (int i = 0; i < hand.size(); i++) {
            int cx = x + i * OVERLAP;
            if (i == hideIndex) {
                cr.paintFaceDown(g, cx, y);
            } else {
                cr.paint(g, hand.cards().get(i), cx, y);
            }
        }
    }
}


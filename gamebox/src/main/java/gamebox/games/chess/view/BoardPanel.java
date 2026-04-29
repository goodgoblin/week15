package gamebox.games.chess.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import gamebox.games.chess.model.Board;
import gamebox.games.chess.model.Move;
import gamebox.games.chess.model.Piece;
import gamebox.games.chess.model.Side;
import gamebox.games.chess.model.Square;
import gamebox.ui.RetroPanel;
import gamebox.ui.RetroTheme;

public class BoardPanel extends RetroPanel {
    public interface SquareListener {
        void onSquareClicked(int square);
    }

    private static final Color LIGHT     = new Color(0xEAD7B0);
    private static final Color DARK      = new Color(0x6B4A2B);
    private static final Color SELECTED  = new Color(0xF7E36B, true);
    private static final Color HINT      = new Color(0x29F1FF, true);
    private static final Color CHECK     = new Color(0xFF3DC4, true);
    private static final Font  PIECE_FONT = new Font("Dialog", Font.PLAIN, 56);
    private static final Font  COORD_FONT = new Font(Font.MONOSPACED, Font.BOLD, 11);

    private final Board board;
    private SquareListener listener;
    private int selected = -1;
    private final Set<Integer> hints = new HashSet<>();
    private boolean flipped = false;
    private boolean inputEnabled = true;

    public BoardPanel(Board board) {
        this.board = board;
        setPreferredSize(new Dimension(560, 560));
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (!inputEnabled || listener == null) return;
                int sq = screenToSquare(e.getX(), e.getY());
                if (sq >= 0) listener.onSquareClicked(sq);
            }
        });
    }

    public void setListener(SquareListener l)      { this.listener = l; }
    public void setInputEnabled(boolean e)         { this.inputEnabled = e; }
    public void setFlipped(boolean f)              { this.flipped = f; repaint(); }

    public void setSelection(int square, List<Move> legalFromSquare) {
        this.selected = square;
        hints.clear();
        if (legalFromSquare != null) {
            for (Move m : legalFromSquare) hints.add(m.to());
        }
        repaint();
    }

    public void clearSelection() {
        selected = -1;
        hints.clear();
        repaint();
    }

    private int cellSize() {
        return Math.min(getWidth(), getHeight()) / 8;
    }

    private int originX() { return (getWidth()  - cellSize() * 8) / 2; }
    private int originY() { return (getHeight() - cellSize() * 8) / 2; }

    private int screenToSquare(int x, int y) {
        int cs = cellSize();
        int ox = originX(), oy = originY();
        int cx = (x - ox) / cs;
        int cy = (y - oy) / cs;
        if (cx < 0 || cx > 7 || cy < 0 || cy > 7) return -1;
        int file = flipped ? 7 - cx : cx;
        int rank = flipped ? cy : 7 - cy;
        return Square.of(file, rank);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int cs = cellSize();
        int ox = originX(), oy = originY();

        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                int file = flipped ? 7 - f : f;
                int rank = flipped ? r : 7 - r;
                int sq = Square.of(file, rank);
                int x = ox + f * cs, y = oy + r * cs;
                g2.setColor(((file + rank) & 1) == 0 ? DARK : LIGHT);
                g2.fillRect(x, y, cs, cs);

                if (sq == selected)              overlay(g2, x, y, cs, SELECTED, 110);
                if (hints.contains(sq))          overlay(g2, x, y, cs, HINT, 90);

                Piece p = board.pieceAt(sq);
                if (p != null) drawPiece(g2, p, x, y, cs);
            }
        }
        Side toMove = board.toMove();
        int kSq = board.kingSquare(toMove);
        if (kSq >= 0 && board.inCheck(toMove)) {
            int[] xy = squareTopLeft(kSq);
            overlay(g2, xy[0], xy[1], cs, CHECK, 120);
        }

        g2.setFont(COORD_FONT);
        g2.setColor(RetroTheme.FG);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < 8; i++) {
            int file = flipped ? 7 - i : i;
            int rank = flipped ? i : 7 - i;
            String fl = String.valueOf((char) ('a' + file));
            String rk = String.valueOf((char) ('1' + rank));
            g2.drawString(fl, ox + i * cs + 4, oy + 8 * cs - 4);
            g2.drawString(rk, ox + 4, oy + i * cs + fm.getAscent() + 2);
        }
        g2.dispose();
    }

    private int[] squareTopLeft(int sq) {
        int file = Square.file(sq), rank = Square.rank(sq);
        int cx = flipped ? 7 - file : file;
        int cy = flipped ? rank : 7 - rank;
        return new int[]{originX() + cx * cellSize(), originY() + cy * cellSize()};
    }

    private void overlay(Graphics2D g, int x, int y, int cs, Color base, int alpha) {
        g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha));
        g.fillRect(x, y, cs, cs);
    }

    private void drawPiece(Graphics2D g, Piece p, int x, int y, int cs) {
        Font f = PIECE_FONT.deriveFont((float) (cs * 0.78));
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        String glyph = glyphFor(p);
        int gw = fm.stringWidth(glyph);
        int gx = x + (cs - gw) / 2;
        int gy = y + (cs + fm.getAscent()) / 2 - fm.getDescent() / 2;
        g.setColor(new Color(0, 0, 0, 90));
        g.drawString(glyph, gx + 2, gy + 2);
        g.setColor(p.side() == Side.WHITE ? Color.WHITE : new Color(0x101018));
        g.drawString(glyph, gx, gy);
    }

    private static String glyphFor(Piece p) {
        switch (p.type()) {
            case KING:   return "\u265A";
            case QUEEN:  return "\u265B";
            case ROOK:   return "\u265C";
            case BISHOP: return "\u265D";
            case KNIGHT: return "\u265E";
            case PAWN:   return "\u265F";
            default:     return "?";
        }
    }
}


package gamebox.games.chess.model;

public final class Square {
    private Square() {}

    public static int of(int file, int rank) {
        return rank * 8 + file;
    }

    public static int file(int sq) {
        return sq & 7;
    }

    public static int rank(int sq) {
        return sq >>> 3;
    }

    public static boolean inBounds(int file, int rank) {
        return file >= 0 && file < 8 && rank >= 0 && rank < 8;
    }

    public static String name(int sq) {
        return "" + (char) ('a' + file(sq)) + (char) ('1' + rank(sq));
    }

    public static int parse(String name) {
        if (name == null || name.length() != 2) {
            throw new IllegalArgumentException("bad square: " + name);
        }
        int f = name.charAt(0) - 'a';
        int r = name.charAt(1) - '1';
        if (!inBounds(f, r)) throw new IllegalArgumentException("bad square: " + name);
        return of(f, r);
    }
}


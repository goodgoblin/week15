package gamebox.games.chess.ai;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ApiKeyLoader {
    private ApiKeyLoader() {}

    public static String loadAnthropicKey() {
        String env = System.getenv("ANTHROPIC_API_KEY");
        if (env != null && !env.isBlank()) return env.trim();

        Path here = Paths.get("").toAbsolutePath();
        for (Path p = here; p != null; p = p.getParent()) {
            String found = readIfExists(p.resolve("anthropic"));
            if (found != null) return found;
        }
        String home = System.getProperty("user.home");
        if (home != null) {
            String found = readIfExists(Paths.get(home, "anthropic"));
            if (found != null) return found;
            found = readIfExists(Paths.get(home, ".anthropic"));
            if (found != null) return found;
        }
        return null;
    }

    private static String readIfExists(Path p) {
        try {
            if (!Files.isRegularFile(p)) return null;
            String s = Files.readString(p).trim();
            return s.isEmpty() ? null : s;
        } catch (IOException e) {
            return null;
        }
    }
}


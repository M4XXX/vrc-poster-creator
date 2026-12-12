package dev.vrcposter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assumptions.abort;

/** Finds a serif TrueType font installed on this machine, so no font file has to live in the repo. */
public final class TestFonts {
    private static final List<String> NAMES =
        List.of("DejaVuSerif.ttf", "times.ttf", "LiberationSerif-Regular.ttf", "georgia.ttf");
    private static final List<Path> ROOTS =
        List.of(Path.of("/usr/share/fonts"), Path.of("C:\\Windows\\Fonts"));

    private TestFonts() {}

    public static Path serif() {
        for (Path root : ROOTS) {
            if (!Files.isDirectory(root)) continue;
            try (Stream<Path> files = Files.walk(root)) {
                var hit = files.filter(p -> NAMES.contains(p.getFileName().toString())).findFirst();
                if (hit.isPresent()) return hit.get();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return abort("No serif TrueType font installed");
    }
}

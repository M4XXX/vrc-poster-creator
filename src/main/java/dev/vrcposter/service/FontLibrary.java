package dev.vrcposter.service;

import dev.vrcposter.model.PosterFont;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/** The fonts the user has imported, kept as files in one directory. */
public class FontLibrary {
    private static final Logger log = LoggerFactory.getLogger(FontLibrary.class);

    private final Path directory;

    public FontLibrary(Path directory) {
        this.directory = directory;
    }

    /** Validates the file as a font and copies it into the library, replacing a same-named one. */
    public PosterFont importFont(Path source) throws IOException {
        String fileName = source.getFileName().toString();
        if (!isFontFile(fileName)) {
            throw new IOException("Not a .ttf or .otf file: " + fileName);
        }
        Font font = read(source);
        Files.createDirectories(directory);
        Path target = directory.resolve(fileName);
        if (!Files.exists(target) || !Files.isSameFile(source, target)) {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return new PosterFont(fileName, font);
    }

    /** File names of all imported fonts, sorted. */
    public List<String> list() {
        if (!Files.isDirectory(directory)) return List.of();
        try (Stream<Path> files = Files.list(directory)) {
            return files.map(p -> p.getFileName().toString())
                .filter(FontLibrary::isFontFile)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        } catch (IOException e) {
            log.warn("Could not list fonts in {}", directory, e);
            return List.of();
        }
    }

    /** Loads an imported font; empty if it is missing or unreadable. */
    public Optional<PosterFont> load(String fileName) {
        try {
            return Optional.of(new PosterFont(fileName, read(directory.resolve(fileName))));
        } catch (IOException e) {
            log.warn("Could not load font {}", fileName, e);
            return Optional.empty();
        }
    }

    private static boolean isFontFile(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(".ttf") || lower.endsWith(".otf");
    }

    /** Reads through a stream so the source file is not left locked on Windows. */
    private static Font read(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (FontFormatException e) {
            throw new IOException("Not a readable font: " + path.getFileName(), e);
        }
    }
}

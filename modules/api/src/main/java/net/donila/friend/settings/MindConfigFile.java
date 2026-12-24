package net.donila.friend.settings;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class MindConfigFile {
    private MindConfigFile() {
    }

    public static Path replace(Path path, String json, boolean preserveOriginal) throws IOException {
        Path directory = path.getParent();
        Files.createDirectories(directory);
        String prefix = path.getFileName().toString() + "-";
        Path temporary = Files.createTempFile(directory, prefix, ".tmp");
        try {
            Files.write(temporary, json.getBytes(StandardCharsets.UTF_8));
            // После сбоя чтения первая явная запись сохраняет исходные байты рядом.
            Path backup = null;
            if (preserveOriginal && !Files.notExists(path, LinkOption.NOFOLLOW_LINKS)) {
                backup = Files.createTempFile(directory, prefix + "corrupt-", ".bak");
                try (OutputStream out = Files.newOutputStream(backup)) {
                    Files.copy(path, out);
                } catch (IOException e) {
                    Files.deleteIfExists(backup);
                    throw e;
                }
            }

            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return backup;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}

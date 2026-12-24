import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.donila.friend.mind.Settings;
import net.donila.friend.platform.Platform;

class SettingsAcceptance {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory(Path.of(args[0]), "settings-");
        Platform.install((Platform) Proxy.newProxyInstance(Platform.class.getClassLoader(),
            new Class<?>[]{Platform.class}, (proxy, method, parameters) -> switch (method.getName()) {
                case "configDir" -> directory;
                default -> throw new UnsupportedOperationException(method.getName());
            }));
        Path file = directory.resolve("mcfriend.json");
        Settings defaults = Settings.get();
        require(Files.isRegularFile(file), "first run created defaults");
        require(reload().hearingRange == defaults.hearingRange, "defaults round trip");

        boolean legacy = args[1].equals("fabric-1.16.5");
        String old = legacy ? "{\"hearingRange\":24}" : "{\"hearingRange\":24,\"apiKey\":\"synthetic-fixture\"}";
        Files.writeString(file, old);
        Settings migrated = reload();
        require(migrated.hearingRange == 24 && migrated.reactToHits, "old values and missing defaults");
        require(Files.readString(file).equals(old), "old file left in place until save");
        migrated.save();
        if (!legacy) {
            require(Files.readString(file).contains("synthetic-fixture"), "synthetic key survived migration");
        }
        require(reload().hearingRange == 24, "old value survived save");

        byte[] damaged = {'{', '"', 'x', '"', ':', (byte) 0xC3};
        Files.write(file, damaged);
        Settings recovered = reload();
        require(recovered.hearingRange == defaults.hearingRange, "damaged file gives in-memory defaults");
        require(Arrays.equals(Files.readAllBytes(file), damaged), "read failure preserved exact bytes");
        recovered.hearingRange = 31;
        recovered.save();
        try (var files = Files.list(directory)) {
            var backups = files.filter(path -> path.getFileName().toString().endsWith(".bak")).toList();
            require(backups.size() == 1, "one recovery copy created");
            require(Arrays.equals(Files.readAllBytes(backups.get(0)), damaged), "recovery copy has exact bytes");
        }
        require(reload().hearingRange == 31, "explicit save writes valid settings");

        Files.delete(file);
        Files.createDirectory(file);
        Path marker = Files.writeString(file.resolve("keep"), "existing data");
        recovered.save();
        require(Files.readString(marker).equals("existing data"), "failed replacement left destination intact");
        try (var files = Files.list(directory)) {
            require(files.noneMatch(path -> path.getFileName().toString().endsWith(".tmp")), "temporary file cleaned after write failure");
        }
        System.out.println("CI_SETTINGS_MIGRATION_RECOVERY_OK");
    }

    private static Settings reload() throws ReflectiveOperationException {
        Field current = Settings.class.getDeclaredField("current");
        current.setAccessible(true);
        current.set(null, null);
        return Settings.get();
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}

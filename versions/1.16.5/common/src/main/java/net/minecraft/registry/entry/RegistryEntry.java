package net.minecraft.registry.entry;
import net.minecraft.world.event.GameEvent;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;

/**
 * 1.16.5 compatibility shim.  Vanilla here exposes plain values, so the
 * wrapper only carries value + optional key around; it is used by the
 * GameEvent port.
 */
public class RegistryEntry<T> {
    private final T value;
    private final RegistryKey<T> key;

    protected RegistryEntry(T value, RegistryKey<T> key) {
        this.value = value;
        this.key = key;
    }

    public T value() {
        return this.value;
    }

    public Optional<RegistryKey<T>> getKey() {
        return Optional.ofNullable(this.key);
    }

    public boolean hasKeyAndValue() {
        return this.key != null;
    }

    public boolean matchesId(Identifier id) {
        return this.key != null && this.key.getValue().equals(id);
    }

    public boolean matchesKey(RegistryKey<T> key) {
        return this.key != null && this.key.equals(key);
    }

    public boolean matches(RegistryEntry<T> other) {
        return this == other || (this.key != null && other.key != null && this.key.equals(other.key));
    }

    public static <T> RegistryEntry<T> of(T value) {
        return new RegistryEntry<T>(value, null);
    }

    public static <T> Reference<T> of(RegistryKey<T> key, T value) {
        return new Reference<T>(value, key);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RegistryEntry && Objects.equals(((RegistryEntry<?>) other).value, this.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.value);
    }

    @Override
    public String toString() {
        return "RegistryEntry[" + this.value + "]";
    }

    public static final class Reference<T> extends RegistryEntry<T> {
        private Reference(T value, RegistryKey<T> key) {
            super(value, key);
        }

        public RegistryKey<T> registryKey() {
            return this.getKey().orElseThrow(() -> new IllegalStateException("entry has no key"));
        }
    }
}

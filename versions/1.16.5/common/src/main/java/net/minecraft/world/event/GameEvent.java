package net.minecraft.world.event;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.World;

/**
 * 1.16.5 compatibility shim: game events (sculk sensors, 1.17+) do not exist
 * here.  Constants are kept so the perception code compiles; emissions are
 * recorded but not broadcast by vanilla.
 */
public final class GameEvent {
    private static final RegistryKey<Registry<GameEvent>> REGISTRY = RegistryKey.ofRegistry(new Identifier("mcfriend", "game_event"));

    public static final RegistryEntry.Reference<GameEvent> BLOCK_PLACE = create("block_place");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_DESTROY = create("block_destroy");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_OPEN = create("block_open");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_CLOSE = create("block_close");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_CHANGE = create("block_change");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_ATTACH = create("block_attach");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_PRESS = create("block_press");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_SWITCH = create("block_switch");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_UNPRESS = create("block_unpress");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_UNSWITCH = create("block_unswitch");
    public static final RegistryEntry.Reference<GameEvent> BLOCK_DETACH = create("block_detach");
    public static final RegistryEntry.Reference<GameEvent> CONTAINER_OPEN = create("container_open");
    public static final RegistryEntry.Reference<GameEvent> CONTAINER_CLOSE = create("container_close");
    public static final RegistryEntry.Reference<GameEvent> EAT = create("eat");
    public static final RegistryEntry.Reference<GameEvent> LIGHT = create("light");
    public static final RegistryEntry.Reference<GameEvent> EXPLODE = create("explode");
    public static final RegistryEntry.Reference<GameEvent> LIGHTNING_STRIKE = create("lightning_strike");
    public static final RegistryEntry.Reference<GameEvent> PRIME_FUSE = create("prime_fuse");
    public static final RegistryEntry.Reference<GameEvent> ENTITY_DIE = create("entity_die");
    public static final RegistryEntry.Reference<GameEvent> ENTITY_HURT = create("entity_hurt");
    public static final RegistryEntry.Reference<GameEvent> ITEM_INTERACT_FINISH = create("item_interact_finish");
    public static final RegistryEntry.Reference<GameEvent> NOTE_BLOCK_PLAY = create("note_block_play");

    private final String name;

    private GameEvent(String name) {
        this.name = name;
    }

    private static RegistryEntry.Reference<GameEvent> create(String name) {
        return RegistryEntry.of(RegistryKey.of(REGISTRY, new Identifier("mcfriend", name)), new GameEvent(name));
    }

    public String name() {
        return this.name;
    }

    public static void emit(World world, RegistryEntry<GameEvent> event, BlockPos pos) {
    }

    public static void emit(World world, RegistryEntry<GameEvent> event, BlockPos pos, Emitter emitter) {
    }

    public static final class Emitter {
        private final Entity source;
        private final BlockState state;

        private Emitter(Entity source, BlockState state) {
            this.source = source;
            this.state = state;
        }

        public static Emitter of(Entity source) {
            return new Emitter(source, null);
        }

        public static Emitter of(Entity source, BlockState state) {
            return new Emitter(source, state);
        }

        public static Emitter of(BlockState state) {
            return new Emitter(null, state);
        }

        public Entity sourceEntity() {
            return this.source;
        }

        public BlockState affectedState() {
            return this.state;
        }
    }
}

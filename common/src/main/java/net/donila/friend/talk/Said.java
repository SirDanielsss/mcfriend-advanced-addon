package net.donila.friend.talk;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public final class Said {
    public static final long SILENT = 36000L;
    public static final long SILENT_WITH_FEAR_N = 1200L;
    public static final long SILENT_ON_PREP_GAZE = 1200L;
    public static final long SILENT_BY_WATER = 6000L;
    public static final long SILENT_RAIN_BEGAN = 6000L;
    public static final long SILENT_RAIN = 2400L;
    public static final long SILENT_RAIN_ENDED = 1200L;
    public static final long SILENT_SNOW = 6000L;
    public static final long SILENT_NIGHTS = 6000L;
    public static final long PAUSE_FEAR = 200L;
    public static final long PAUSE_BRAWL = 100L;
    private final Map<ResourceLocation, Long> whenName = new LinkedHashMap<>();
    private long fight = -4611686018427387904L;
    private boolean silent;

    public static long term(ResourceLocation kind) {
        if (Lines.FIGHT.contains(kind)) {
            if (Lines.FIGHT_BEHIND_US.equals(kind) || Lines.FIGHT_CREEPER.equals(kind)) {
                return 200L;
            } else if (Lines.FIGHT_NOTICED.equals(kind)) {
                return 3600L;
            } else if (Lines.FIGHT_WOUNDED.equals(kind) || Lines.FIGHT_ON_PREP_PILLAR.equals(kind)) {
                return 1200L;
            } else if (Lines.FIGHT_NOT_LIE_DOWN.equals(kind)) {
                return 6000L;
            } else if (Lines.FIGHT_ALONG_ROAD.equals(kind)) {
                return 1800L;
            } else {
                return !Lines.FIGHT_DANGEROUS.equals(kind)
                        && !Lines.FIGHT_CONDUCT.equals(kind)
                        && !Lines.FIGHT_NOT_CONDUCT.equals(kind)
                        && !Lines.FIGHT_I_WILL_GO.equals(kind)
                        && !Lines.FIGHT_STEPPED_TO.equals(kind)
                        && !Lines.FIGHT_NOT_THERE_TO.equals(kind)
                        && !Lines.FIGHT_MORNING.equals(kind)
                        && !Lines.FIGHT_WITH_BY_YOU.equals(kind)
                        && !Lines.FIGHT_CONDUCT_AGAIN.equals(kind)
                        && !Lines.FIGHT_THROW2.equals(kind)
                        && !Lines.FIGHT_WITH_BY_YOU_AGAIN.equals(kind)
                        && !Lines.FIGHT_FAR_SELF.equals(kind)
                        && !Lines.FIGHT_I_THERE.equals(kind)
                        && !Lines.FIGHT_HE_THERE.equals(kind)
                        && !Lines.FIGHT_NOT_LEAVE.equals(kind)
                        && !Lines.FIGHT_CLIMBED_OUT.equals(kind)
                    ? 600L
                    : 20L;
            }
        } else {
            if (Lines.SHOVEL_NOT_CAN.equals(kind)) {
                return 600L;
            }

            if (Lines.FOOD.contains(kind)) {
                return 20L;
            }

            if (Lines.FOUND.contains(kind) || Lines.FOOD_YOU_FOOD.equals(kind) || Lines.FOOD_GOLD_IN_PLACE.equals(kind)) {
                return 20L;
            }

            if (Lines.FOOD_WITHOUT_REQUEST_WORD.equals(kind) || Lines.FOOD_WITHOUT_REQUEST_WORD_MANY.equals(kind)) {
                return 600L;
            }

            if (Lines.FLOWERS.contains(kind)) {
                return 20L;
            }

            if (Lines.GIFT.contains(kind)) {
                return 20L;
            }

            if (Lines.MINE_WITHOUT_STRENGTH.equals(kind) || Lines.MINE_TIRED.equals(kind)) {
                return 2400L;
            }

            if (Lines.MINE.contains(kind)) {
                return 20L;
            }

            if (Lines.HURT_STARVE.equals(kind)) {
                return 1200L;
            }

            if (Lines.HURT.contains(kind)) {
                return 600L;
            }

            if (Lines.BURNS.equals(kind)) {
                return 200L;
            }

            if (Lines.BLOCK.contains(kind)) {
                return 20L;
            }

            if (Lines.SAPLING_THANKS.equals(kind) || Lines.SAPLING_MANY.equals(kind)) {
                return 20L;
            }

            if (Lines.TOOL_SHORT_MADE.equals(kind) || Lines.STONE_MADE.equals(kind) || Lines.IRON_MADE.equals(kind)) {
                return 1200L;
            }

            if (Lines.TOOL_SELF.contains(kind) || Lines.STONE_SELF.contains(kind) || Lines.IRON_SELF.contains(kind)) {
                return 20L;
            }

            if (Lines.INVENTORY.contains(kind)) {
                return 20L;
            }

            if (Lines.FIREWOOD.contains(kind)) {
                return Lines.FIREWOOD_NIGHTS.equals(kind) ? 6000L : 20L;
            }

            if (Lines.rain(kind)) {
                if (Lines.RAIN_BEGAN.equals(kind)) {
                    return 6000L;
                } else if (Lines.RAIN_ENDED.equals(kind)) {
                    return 1200L;
                } else {
                    return Lines.SNOW.equals(kind) ? 6000L : 2400L;
                }
            } else if (Lines.STARED.equals(kind) || kind.getPath().startsWith("potion_") || Lines.MUSIC.equals(kind) || Lines.MUSIC_CREEPY.equals(kind) || Lines.MUSIC_SPECIAL.equals(kind) || Lines.STARE_YES.equals(kind) || Lines.STARE_NO.equals(kind)) {
                return 1200L;
            } else if (Lines.TIRED2.equals(kind)) {
                return 3600L;
            } else if (Lines.WAIT_NIGHTS.equals(kind) || Lines.TIRED_BEHIND_BY_YOU.equals(kind)) {
                return 6000L;
            } else if (Lines.WITHOUT_STRENGTH.equals(kind)) {
                return 2400L;
            } else if (Lines.HIT_DREAM.equals(kind)
                || Lines.GAVE_CHANGE_DUE.equals(kind)
                || Lines.NOT_CAUGHT_UP.equals(kind)
                || Lines.LAGGED.equals(kind)
                || Lines.WALLED_WHY.equals(kind)
                || Lines.WALLED_BREAKS.equals(kind)
                || Lines.WALLED_SHELTERED.equals(kind)
                || Lines.WALLED_WARNED.equals(kind)
                || Lines.WALLED_LEAVE.equals(kind)
                || Lines.WATER_PUSHED.equals(kind)
                || Lines.VALUABLE.equals(kind)
                || Lines.LONG_RUN.equals(kind)) {
                return 20L;
            } else if (Lines.NOT_I_WILL_GO.equals(kind)
                || Lines.WOKE_HIM.equals(kind)
                || Lines.WAKE_UP.equals(kind)
                || Lines.FALLS.equals(kind)
                || Lines.BED_OCCUPIED.equals(kind)
                || Lines.YIELDS.equals(kind)
                || Lines.GO_BEHIND_BY_YOU.equals(kind)
                || Lines.ANGRY.equals(kind)
                || Lines.WALLED_ANGRY.equals(kind)
                || Lines.WALLED_FIREWOOD_ANGRY.equals(kind)
                || Lines.MINES_ANGRY.equals(kind)
                || Lines.MINES_FIREWOOD_ANGRY.equals(kind)
                || Lines.WATER_ANGRY.equals(kind)
                || Lines.WATER_FIREWOOD_ANGRY.equals(kind)
                || Lines.FURNACE_ANGRY.equals(kind)
                || Lines.FURNACE_FIREWOOD_ANGRY.equals(kind)
                || Lines.NEW_BED.equals(kind)
                || Lines.BED_SHIFT_N_IN_PATH.equals(kind)
                || Lines.BED_ALREADY_NOT_MY.equals(kind)
                || Lines.CARRY_A_YOU_CALLED.equals(kind)) {
                return 600L;
            } else if (Lines.SLEEP_DAY.equals(kind)
                || Lines.NO_BED.equals(kind)
                || Lines.NO_HOME.equals(kind)
                || Lines.SLEEP_UNDER_RAIN.equals(kind)
                || Lines.BED_BROKE.equals(kind)
                || Lines.WET.equals(kind)
                || Lines.WET_WITHOUT_STRENGTH.equals(kind)
                || Lines.BED_NOT_PASSED.equals(kind)
                || Lines.CARRY_BED.equals(kind)) {
                return 6000L;
            } else if (Lines.IN_WATER_WITHOUT_STRENGTH.equals(kind)) {
                return 1200L;
            } else if (Lines.FIGHT_ASKED_NIGHTS.equals(kind) || Lines.FIGHT_WANTED_BRAWL.equals(kind)) {
                return 6000L;
            } else if (Lines.CALM_NIGHTS.equals(kind)
                || Lines.GETTING_UP_BEHIND_BY_YOU.equals(kind)
                || Lines.STORM_DAY.equals(kind)
                || Lines.DOUBLE.equals(kind)
                || Lines.GO_SLEEP.equals(kind)
                || Lines.MORNING.equals(kind)
                || Lines.NOT_SLEPT_WELL.equals(kind)
                || Lines.ABOUT_WET_IN_SLEEP.equals(kind)) {
                return 6000L;
            } else if (Lines.water(kind)) {
                return 6000L;
            } else if (Lines.TNT_PLACED.equals(kind)) {
                return 200L;
            } else if (Lines.thunder(kind)) {
                return 1200L;
            } else {
                return Lines.afraid(kind) ? 1200L : 36000L;
            }
        }
    }

    public boolean pauseFear(long now2) {
        return now2 - this.fight < 200L;
    }

    public boolean pauseBrawl(long now2) {
        return now2 - this.fight < 100L;
    }

    public void willSayBorya(long now2) {
        this.fight = now2;
    }

    public boolean may(ResourceLocation kind, long now2) {
        Long was = this.whenName.get(kind);
        return was == null || now2 - was >= term(kind);
    }

    public void silent(boolean yes) {
        this.silent = yes;
    }

    public void willSay(ResourceLocation kind, long now2) {
        if (!this.silent) {
            this.whenName.put(kind, now2);
        }
    }

    public void was(ResourceLocation kind, long now2) {
        this.whenName.put(kind, now2);
    }

    public long wait2(ResourceLocation kind, long now2) {
        Long was = this.whenName.get(kind);
        return was == null ? 0L : Math.max(0L, term(kind) - (now2 - was));
    }

    public void forgets(ResourceLocation kind) {
        this.whenName.remove(kind);
    }

    public void forgets() {
        this.whenName.clear();
        this.fight = -4611686018427387904L;
    }

    public void save(CompoundTag tag) {
        CompoundTag whenName = new CompoundTag();

        for (Entry<ResourceLocation, Long> one : this.whenName.entrySet()) {
            whenName.putLong(one.getKey().toString(), one.getValue());
        }

        tag.put("Молчание", whenName);
    }

    public void load(CompoundTag tag, long now2) {
        this.whenName.clear();
        CompoundTag whenName = tag.getCompound("Молчание");

        for (String kind : whenName.getAllKeys()) {
            ResourceLocation who2 = ResourceLocation.tryParse(kind);
            if (who2 != null) {
                this.whenName.put(who2, Math.min(whenName.getLong(kind), now2));
            }
        }
    }
}

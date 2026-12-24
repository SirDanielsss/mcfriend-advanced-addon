/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Trick;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Structures;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.Enemies;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import java.util.Random;
import net.minecraft.world.biome.Biome;

public final class Lines {
    private static final String PURR = "мурчит";
    private static final String PURR_WORD = "(мурчит)";
    private static final Pattern PAUSE = Pattern.compile("^пауза\\s+(\\d+(?:[.,]\\d+)?)$");
    private static final String YOU_DAT = "тебе";
    private static final String ACTS_BRAVE = "храбрится";
    private static final String HID = "прячется";
    private static final String UNDER_BED = "под кровать";
    private static final String ON_PREP_THING = "смотрит на вещи";
    private static final String VEIN = "вена";
    private static final String ON_PREP_RAILS = "на рельсы";
    private static final Set<String> HABITS = Set.of("пятится", "не моргает", "тебе", "храбрится", "прячется", "под кровать", "смотрит на вещи", "вена", "на рельсы");
    private static final Set<String> SITUATION = Lines.situation();
    private static final String BLINK = "моргнуть";
    private static final Set<String> CONDITION = Set.of("нет других", "впервые", "уже видел", "один раз", "есть шерсть", "стриженая", "ручной", "дикий", "сидит", "не сидит", "с торговцем", "без торговца", "встречал торговца", "не встречал торговца", "первой", "летает", "висит", "в снегу", "не в снегу", "высоко", "полнолуние", "близко", "рядом", "видел", "у реки", "есть кровать", "нет кровати", "есть укрытие", "под крышей", "не под крышей", "нарочно", "случайно");
    private static final Identifier TRADER = new Identifier((String)"wandering_trader");
    public static final Identifier SUN = McFriend.id("sun");
    public static final Identifier MOON = McFriend.id("moon");
    public static final Identifier THOUGHT = McFriend.id("thought");
    public static final Identifier CARRY_PICKUP = McFriend.id("carry_pickup");
    public static final Identifier CARRY_SAFE = McFriend.id("carry_safe");
    public static final Identifier MUSIC = McFriend.id("music");
    public static final Identifier MUSIC_CREEPY = McFriend.id("music_creepy");
    public static final Identifier MUSIC_SPECIAL = McFriend.id("music_special");
    public static final Identifier POTION_HEAL = McFriend.id("potion_heal");
    public static final Identifier POTION_HARM = McFriend.id("potion_harm");
    public static final Identifier POTION_POISON = McFriend.id("potion_poison");
    public static final Identifier POTION_SLOW = McFriend.id("potion_slow");
    public static final Identifier POTION_INVISIBILITY = McFriend.id("potion_invisibility");
    public static final Identifier POTION_GOOD = McFriend.id("potion_good");
    public static final Identifier STARE_YES = McFriend.id("stare_yes");
    public static final Identifier STARE_NO = McFriend.id("stare_no");
    public static final Identifier STARED = McFriend.id("stare");
    public static final Identifier FISH_IN_DOES = McFriend.id("fish_in");
    public static final Identifier BLAST = McFriend.id("boom");
    public static final Identifier LIGHTNING = McFriend.id("lightning");
    public static final Identifier HID2 = McFriend.id("lightning_hid");
    public static final Identifier BED = McFriend.id("lightning_bed");
    public static final Identifier FUSE = McFriend.id("fuse");
    public static final Identifier AFTER_FUSE = McFriend.id("fuse_after");
    public static final Identifier BEFORE_WATER = McFriend.id("water_before");
    public static final Identifier SPLASH_IN = McFriend.id("water_in");
    public static final Identifier CLIMBED_OUT = McFriend.id("water_out");
    public static final Identifier HOME_BEGAN = McFriend.id("home_start");
    public static final Identifier HOME_GO = McFriend.id("go_home");
    public static final Identifier HOME_ANGRY = McFriend.id("go_home_angry");
    public static final Identifier HOME_WITHOUT_STRENGTH = McFriend.id("go_home_tired");
    public static final Identifier FIRST_PHRASE = McFriend.id("first_meet");
    public static final Identifier HOME_ALMOST = McFriend.id("home_almost");
    public static final Identifier HOME_BECAME = McFriend.id("home_done");
    public static final Identifier RAIN_BEGAN = McFriend.id("rain_start");
    public static final Identifier RAIN_RUN = McFriend.id("rain_run");
    public static final Identifier RAIN_SHELTERED = McFriend.id("rain_hid");
    public static final Identifier RAIN_HOME = McFriend.id("rain_home");
    public static final Identifier RAIN_NOWHERE = McFriend.id("rain_none");
    public static final Identifier RAIN_WAIT = McFriend.id("rain_wait");
    public static final Identifier RAIN_ENDED = McFriend.id("rain_end");
    public static final Identifier SNOW = McFriend.id("snow");
    public static final Identifier CALM_NIGHTS = McFriend.id("goodnight");
    public static final Identifier VILLAGER_IN_BED = McFriend.id("bed_villager");
    public static final Identifier VILLAGER_IN_FOREIGN = McFriend.id("bed_villager_other");
    public static final Identifier GETTING_UP_BEHIND_BY_YOU = McFriend.id("bed_follow_up");
    public static final Identifier TIRED2 = McFriend.id("tired");
    public static final Identifier WAIT_NIGHTS = McFriend.id("tired_wait");
    public static final Identifier WITHOUT_STRENGTH = McFriend.id("no_strength");
    public static final Identifier NOT_I_WILL_GO = McFriend.id("refuse_order");
    public static final Identifier WAKE_UP = McFriend.id("woke_faint");
    public static final Identifier WOKE_HIM = McFriend.id("woke_by_you");
    public static final Identifier SLEEP_DAY = McFriend.id("sleep_day");
    public static final Identifier NO_BED = McFriend.id("no_bed");
    public static final Identifier NO_HOME = McFriend.id("no_home");
    public static final Identifier SLEEP_UNDER_RAIN = McFriend.id("sleep_rain");
    public static final Identifier HIT_DREAM = McFriend.id("woke_hit");
    public static final Identifier IN_WATER_WITHOUT_STRENGTH = McFriend.id("water_weak");
    public static final Identifier BED_BROKE = McFriend.id("bed_broken");
    public static final Identifier WET = McFriend.id("bed_wet");
    public static final Identifier WET_WITHOUT_STRENGTH = McFriend.id("bed_wet_tired");
    public static final Identifier BED_OCCUPIED = McFriend.id("bed_taken");
    public static final Identifier YIELDS = McFriend.id("bed_yield");
    public static final Identifier GO_BEHIND_BY_YOU = McFriend.id("follow_me");
    public static final Identifier BEHIND_ME_GRIP = McFriend.id("follow_release");
    public static final Identifier GAVE_CHANGE_DUE = McFriend.id("hit_back");
    public static final Identifier ANGRY = McFriend.id("angry_refuse");
    public static final Identifier MINE_NOT_USEFUL = McFriend.id("follow_mine_stop");
    public static final Identifier MINE_HOME = McFriend.id("follow_mine_home");
    public static final Identifier MINE_LEFT_PLACE = McFriend.id("follow_mine_out");
    public static final Identifier NOT_CAUGHT_UP = McFriend.id("hit_back_missed");
    public static final Identifier LAGGED = McFriend.id("left_behind");
    public static final Identifier NEW_BED = McFriend.id("bed_new");
    public static final String WHEEL = "колесом";
    public static final String SELF = "сам";
    public static final Identifier BED_SHIFT_N_IN_PATH = McFriend.id("bed_changed_way");
    public static final Identifier BED_ALREADY_NOT_MY = McFriend.id("bed_changed_here");
    public static final Identifier BED_NOT_PASSED = McFriend.id("bed_unreachable");
    public static final Identifier GO_SLEEP = McFriend.id("bed_go");
    public static final Identifier MORNING = McFriend.id("morning");
    public static final Identifier NOT_SLEPT_WELL = McFriend.id("woke_tired");
    public static final Identifier ABOUT_WET_IN_SLEEP = McFriend.id("woke_wet");
    public static final Identifier DOUBLE = McFriend.id("bed_double");
    public static final Identifier CARRY_BED = McFriend.id("bed_carry");
    public static final Identifier CARRY_A_YOU_CALLED = McFriend.id("bed_carry_follow");
    public static final Identifier FIREWOOD_GO = McFriend.id("wood_start");
    public static final Identifier FIREWOOD_NO_AXE = McFriend.id("wood_no_axe");
    public static final Identifier FIREWOOD_TAKE_AXE = McFriend.id("wood_axe_got");
    public static final Identifier FIREWOOD_THANKS_A_AXE = McFriend.id("wood_thanks_more");
    public static final Identifier FIREWOOD_HAND = McFriend.id("wood_by_hand");
    public static final Identifier FIREWOOD_OTHER_SPECIES = McFriend.id("wood_other_kind");
    public static final Identifier FIREWOOD_MAY_YOUR = McFriend.id("wood_ask_yours");
    public static final Identifier FIREWOOD_MAY = McFriend.id("wood_ask_yes");
    public static final Identifier FIREWOOD_CANNOT = McFriend.id("wood_ask_no");
    public static final Identifier FIREWOOD_HOLD = McFriend.id("wood_give");
    public static final Identifier FIREWOOD_APPLE = McFriend.id("wood_apple");
    public static final Identifier FIREWOOD_IN_CHEST = McFriend.id("wood_in_chest");
    public static final Identifier FIREWOOD_FROM_CHEST = McFriend.id("wood_from_chest");
    public static final Identifier FIREWOOD_AT_MET = McFriend.id("wood_met_give");
    public static final Identifier FIREWOOD_SEARCH_FAR = McFriend.id("wood_search_far");
    public static final Identifier FIREWOOD_NOT_FOUND = McFriend.id("wood_none");
    public static final Identifier FIREWOOD_AXE_BROKE = McFriend.id("wood_axe_broke");
    public static final Identifier FIREWOOD_WITHOUT_STRENGTH = McFriend.id("wood_tired_refuse");
    public static final Identifier FIREWOOD_TIRED = McFriend.id("wood_tired_stop");
    public static final Identifier FIREWOOD_SLEPT_WELL = McFriend.id("wood_rested_give");
    public static final Identifier FIREWOOD_RAIN = McFriend.id("wood_rain_refuse");
    public static final Identifier FIREWOOD_RAIN_I_WILL_GO = McFriend.id("wood_rain_stop");
    public static final Identifier FIREWOOD_HID = McFriend.id("wood_rain_hide");
    public static final Identifier FIREWOOD_SHELTERED_HOLD = McFriend.id("wood_rain_shelter_give");
    public static final Identifier FIREWOOD_RAIN_HOLD = McFriend.id("wood_rain_near_give");
    public static final Identifier FIREWOOD_NIGHTS = McFriend.id("wood_night");
    public static final Identifier FIREWOOD_HELP = McFriend.id("wood_help_offer");
    public static final Identifier FIREWOOD_TAKE_NEARBY = McFriend.id("wood_help_start");
    public static final Identifier FIREWOOD_HELP_HOLD = McFriend.id("wood_help_give");
    public static final Identifier FIREWOOD_ANGRY = McFriend.id("wood_angry");
    public static final Identifier FIREWOOD_NOT_LIFTS = McFriend.id("wood_bag_full");
    public static final Identifier FIREWOOD_ALREADY = McFriend.id("wood_already");
    public static final Identifier FIREWOOD_ALREADY_HELP = McFriend.id("wood_help_already");
    public static final Identifier FIREWOOD_GIVING_AGAIN = McFriend.id("wood_give_again");
    public static final Identifier FIREWOOD_THROW_FROM_BELOW = McFriend.id("wood_toss_from");
    public static final Identifier FIREWOOD_THROW_FROM_HERE = McFriend.id("wood_toss_level");
    public static final Identifier FIREWOOD_DESCENT = McFriend.id("wood_come_down");
    public static final Identifier FIREWOOD_PLACE_EXISTS = McFriend.id("wood_bag_free");
    public static final Identifier FIREWOOD_STILL_A_IN_CHEST = McFriend.id("wood_more_chest");
    public static final Identifier FIREWOOD_MORE_NO = McFriend.id("wood_ran_out");
    public static final Identifier FIREWOOD_NOT_CAN = McFriend.id("wood_axe_too_good");
    public static final Identifier FIREWOOD_WAIT_A_BIT = McFriend.id("wood_help_wait");
    public static final Identifier FIREWOOD_TREE_NO = McFriend.id("wood_help_no_trees");
    public static final Identifier FIREWOOD_FAR = McFriend.id("wood_help_far");
    public static final Identifier FIREWOOD_YOU_BY_RUN = McFriend.id("wood_help_ran_off");
    public static final Identifier FIREWOOD_YOU_LEAVE = McFriend.id("wood_help_follow_give");
    public static final Identifier FIREWOOD_YOU_TOOK_AWAY = McFriend.id("wood_chest_taken");
    public static final Identifier WALLED_WHY = McFriend.id("walled_why");
    public static final Identifier WALLED_BREAKS = McFriend.id("walled_break");
    public static final Identifier WALLED_ANGRY = McFriend.id("walled_refuse");
    public static final Identifier WALLED_FIREWOOD_ANGRY = McFriend.id("walled_wood_refuse");
    public static final Identifier WALLED_SHELTERED = McFriend.id("walled_shelter");
    public static final Identifier WALLED_WARNED = McFriend.id("walled_warn");
    public static final Identifier WALLED_LEAVE = McFriend.id("walled_leave");
    public static final Identifier WATER_PUSHED = McFriend.id("push_water");
    public static final Identifier WATER_ANGRY = McFriend.id("push_refuse");
    public static final Identifier WATER_FIREWOOD_ANGRY = McFriend.id("push_wood_refuse");
    public static final Identifier VALUABLE = McFriend.id("gift_valuable");
    public static final Identifier FIREWOOD_NOT_WILL_MANAGE = McFriend.id("wood_help_follow_empty");
    public static final Identifier FIREWOOD_WILL_CHOP = McFriend.id("wood_resume");
    public static final Identifier FIREWOOD_GRIP = McFriend.id("wood_enough");
    public static final Set<Identifier> FIREWOOD = Set.of(FIREWOOD_GO, FIREWOOD_NO_AXE, FIREWOOD_TAKE_AXE, FIREWOOD_THANKS_A_AXE, FIREWOOD_HAND, FIREWOOD_OTHER_SPECIES, FIREWOOD_MAY_YOUR, FIREWOOD_MAY, FIREWOOD_CANNOT, FIREWOOD_HOLD, FIREWOOD_APPLE, FIREWOOD_IN_CHEST, FIREWOOD_FROM_CHEST, FIREWOOD_AT_MET, FIREWOOD_SEARCH_FAR, FIREWOOD_NOT_FOUND, FIREWOOD_AXE_BROKE, FIREWOOD_WITHOUT_STRENGTH, FIREWOOD_TIRED, FIREWOOD_SLEPT_WELL, FIREWOOD_RAIN, FIREWOOD_RAIN_I_WILL_GO, FIREWOOD_HID, FIREWOOD_SHELTERED_HOLD, FIREWOOD_RAIN_HOLD, FIREWOOD_NIGHTS, FIREWOOD_HELP, FIREWOOD_TAKE_NEARBY, FIREWOOD_HELP_HOLD, FIREWOOD_ANGRY, FIREWOOD_NOT_LIFTS, FIREWOOD_ALREADY, FIREWOOD_WILL_CHOP, FIREWOOD_GRIP, FIREWOOD_ALREADY_HELP, FIREWOOD_GIVING_AGAIN, FIREWOOD_THROW_FROM_BELOW, FIREWOOD_THROW_FROM_HERE, FIREWOOD_DESCENT, FIREWOOD_PLACE_EXISTS, FIREWOOD_STILL_A_IN_CHEST, FIREWOOD_MORE_NO, FIREWOOD_NOT_CAN, FIREWOOD_WAIT_A_BIT, FIREWOOD_TREE_NO, FIREWOOD_FAR, FIREWOOD_YOU_BY_RUN, FIREWOOD_YOU_LEAVE, FIREWOOD_NOT_WILL_MANAGE, FIREWOOD_YOU_TOOK_AWAY);
    public static final Identifier TIRED_BEHIND_BY_YOU = McFriend.id("tired_follow");
    public static final String BRISK = "бодрый";
    public static final String TIRED = "уставший";
    public static final String WITHOUT_STRENGTH_MARK = "без сил";
    public static final String LAY_DOWN_WITH_BY_YOU = "лёг с тобой";
    public static final String IN_FAINT = "в обмороке";
    public static final String HOME_FAR = "дом далеко";
    public static final String BED_NO = "кровати нет";
    public static final String OWN = "своя";
    public static final String YOUR = "твоя";
    public static final String TIE = "ничья";
    public static final Identifier FALLS = McFriend.id("faint_fall");
    public static final Identifier STORM_DAY = McFriend.id("sleep_storm");
    public static final List<String> ENERGY_MARK = List.of("энергия 0-3", "энергия 3-5", "энергия 5-7", "энергия 7-9", "энергия 9-10");
    public static final Identifier FIGHT_NOTICED = McFriend.id("foe_seen");
    public static final Identifier FIGHT_TOWARD_YOU_DAT = McFriend.id("foe_to_you");
    public static final Identifier FIGHT_BEHIND_BACK_N = McFriend.id("foe_behind");
    public static final Identifier FIGHT_HOME = McFriend.id("foe_home");
    public static final Identifier FIGHT_ESCAPED = McFriend.id("foe_safe");
    public static final Identifier FIGHT_BEHIND_US = McFriend.id("foe_warn");
    public static final Identifier FIGHT_HOLD = McFriend.id("foe_cheer");
    public static final Identifier FIGHT_WOUNDED = McFriend.id("foe_hurt");
    public static final Identifier FIGHT_ON_PREP_PILLAR = McFriend.id("foe_pillar");
    public static final Identifier FIGHT_IN_HOME = McFriend.id("foe_in_house");
    public static final Identifier FIGHT_BURROW = McFriend.id("foe_burrow");
    public static final Identifier FIGHT_CREEPER = McFriend.id("foe_creeper");
    public static final Identifier FIGHT_NOT_LIE_DOWN = McFriend.id("foe_no_sleep");
    public static final Identifier FIGHT_DANGEROUS = McFriend.id("foe_refuse");
    public static final Identifier FIGHT_CONDUCT = McFriend.id("foe_escort");
    public static final Identifier FIGHT_NOT_CONDUCT = McFriend.id("foe_escort_no");
    public static final Identifier FIGHT_I_WILL_GO = McFriend.id("foe_escort_yes");
    public static final Identifier FIGHT_STEPPED_TO = McFriend.id("foe_escort_home");
    public static final Identifier FIGHT_ARROW = McFriend.id("foe_arrows");
    public static final Identifier FIGHT_NOT_THERE_TO = McFriend.id("foe_escort_wrong");
    public static final Identifier FIGHT_ALONG_ROAD = McFriend.id("foe_escort_talk");
    public static final Identifier FIGHT_MORNING = McFriend.id("foe_escort_morning");
    public static final Identifier FIGHT_WITH_BY_YOU = McFriend.id("foe_with_you");
    public static final Identifier FIGHT_CONDUCT_AGAIN = McFriend.id("foe_escort_again");
    public static final Identifier FIGHT_FIGHT_HIM = McFriend.id("fight_start");
    public static final Identifier FIGHT_HELP = McFriend.id("fight_help");
    public static final Identifier FIGHT_VICTORY = McFriend.id("fight_won");
    public static final Identifier FIGHT_THROW = McFriend.id("fight_quit");
    public static final Identifier FIGHT_SORRY = McFriend.id("fight_sorry");
    public static final Identifier FIGHT_TAKE = McFriend.id("fight_gear_got");
    public static final Identifier FIGHT_NOT_CAN = McFriend.id("fight_gear_too_good");
    public static final Identifier SHOVEL_NOT_CAN = McFriend.id("shovel_too_good");
    public static final Identifier GIFT_ROD_N = McFriend.id("gift_rod");
    public static final Identifier GIFT_OCCUPIED = McFriend.id("gift_busy");
    public static final Identifier GIFT_ALMOST = McFriend.id("gift_worn");
    public static final Identifier GIFT_NOWHERE = McFriend.id("gift_full");
    public static final Identifier GIFT_MANY = McFriend.id("gift_many");
    public static final Set<Identifier> GIFT = Lines.gift();
    public static final Identifier BLOCK_GO = McFriend.id("blocks_go");
    public static final Identifier BLOCK_NEARBY = McFriend.id("blocks_dig_near");
    public static final Identifier BLOCK_THANKS = McFriend.id("blocks_thanks");
    public static final Identifier BLOCK_MOVE_HOUSE = McFriend.id("blocks_spot_moved");
    public static final Identifier BLOCK_BY_RUN = McFriend.id("blocks_ran_off");
    public static final Identifier BLOCK_MANY = McFriend.id("blocks_too_many");
    public static final Identifier BLOCK_GIVE = McFriend.id("blocks_ask");
    public static final Set<Identifier> BLOCK = Set.of(BLOCK_GO, BLOCK_NEARBY, BLOCK_THANKS, BLOCK_MOVE_HOUSE, BLOCK_BY_RUN, BLOCK_MANY, BLOCK_GIVE);
    public static final Identifier SAPLING_GO = McFriend.id("sapling_go");
    public static final Identifier GROVE_GO = McFriend.id("grove_go");
    public static final Identifier SAPLING_THANKS = McFriend.id("gift_sapling");
    public static final Identifier SAPLING_MANY = McFriend.id("gift_sapling_many");
    public static final Identifier TOOL_SHORT_SELF_AXE = McFriend.id("tools_axe_myself");
    public static final Identifier TOOL_SHORT_AXE_IN_FOREST = McFriend.id("tools_axe_forest");
    public static final Identifier TOOL_SHORT_THANKS = McFriend.id("tools_thanks");
    public static final Identifier TOOL_SHORT_TREE_NO = McFriend.id("tools_no_trees");
    public static final Identifier TOOL_SHORT_MADE = McFriend.id("tools_made");
    public static final Identifier TOOL_SHORT_GO = McFriend.id("tools_go");
    public static final Identifier CRAFTING_TABLE_WHERE = McFriend.id("table_where");
    public static final Identifier CRAFTING_TABLE_SHOW = McFriend.id("table_show");
    public static final Identifier CRAFTING_TABLE_WHERE_WANTED = McFriend.id("table_anywhere");
    public static final Identifier CRAFTING_TABLE_SET_DOWN = McFriend.id("table_placed");
    public static final Set<Identifier> TOOL_SELF = Set.of(TOOL_SHORT_SELF_AXE, TOOL_SHORT_AXE_IN_FOREST, TOOL_SHORT_THANKS, TOOL_SHORT_TREE_NO, TOOL_SHORT_GO, CRAFTING_TABLE_WHERE, CRAFTING_TABLE_SHOW, CRAFTING_TABLE_WHERE_WANTED, CRAFTING_TABLE_SET_DOWN);
    public static final Identifier STONE_GO = McFriend.id("stone_go");
    public static final Identifier STONE_NEARBY = McFriend.id("stone_dig_near");
    public static final Identifier STONE_BY_RUN = McFriend.id("stone_ran_off");
    public static final Identifier STONE_GIVE = McFriend.id("stone_ask");
    public static final Identifier STONE_THANKS = McFriend.id("stone_thanks");
    public static final Identifier STONE_PICKAXE_THERE = McFriend.id("stone_pickaxe_here");
    public static final Identifier STONE_MADE = McFriend.id("stone_made");
    public static final Set<Identifier> STONE_SELF = Set.of(STONE_GO, STONE_NEARBY, STONE_BY_RUN, STONE_GIVE, STONE_THANKS, STONE_PICKAXE_THERE);
    public static final Identifier IRON_GIVE = McFriend.id("iron_ask");
    public static final String IRON_NO = "железа нет";
    public static final Identifier IRON_THANKS = McFriend.id("iron_thanks");
    public static final Identifier IRON_WITHOUT_REQUEST_WORD = McFriend.id("iron_thanks_unasked");
    public static final Identifier FURNACE_WHERE = McFriend.id("furnace_where");
    public static final Identifier FURNACE_SHOW = McFriend.id("furnace_show");
    public static final Identifier FURNACE_WHERE_WANTED = McFriend.id("furnace_anywhere");
    public static final Identifier FURNACE_SET_DOWN = McFriend.id("furnace_placed");
    public static final Identifier FURNACE_STONE_GIVE = McFriend.id("furnace_stone_ask");
    public static final Identifier FURNACE_STONE_THANKS = McFriend.id("furnace_stone_thanks");
    public static final Identifier FURNACE_STONE_FEW = McFriend.id("furnace_stone_few");
    public static final Identifier FURNACE_WAIT = McFriend.id("furnace_wait");
    public static final Identifier FURNACE_RETURN_INGOT = McFriend.id("furnace_give_ingots");
    public static final Identifier FURNACE_RETURN_ORE = McFriend.id("furnace_give_ore");
    public static final Identifier FURNACE_RETURN_FUEL = McFriend.id("furnace_give_fuel");
    public static final Identifier FURNACE_FUEL = McFriend.id("furnace_fuel_taken");
    public static final Identifier FURNACE_RETURN = McFriend.id("furnace_returned");
    public static final Identifier FURNACE_ANGRY = McFriend.id("furnace_refuse");
    public static final Identifier FURNACE_FIREWOOD_ANGRY = McFriend.id("furnace_wood_refuse");
    public static final Identifier FOUND_ANGRY_FURNACE = McFriend.id("hunger_fetch_refuse_furnace");
    public static final Identifier FURNACE_BROKE = McFriend.id("furnace_broken");
    public static final Identifier MINE_LEFT_BEHIND_ONESELF = McFriend.id("mine_ore_keep");
    public static final Identifier IRON_MADE = McFriend.id("iron_made");
    public static final Set<Identifier> IRON_SELF = Set.of(IRON_GIVE, IRON_THANKS, IRON_WITHOUT_REQUEST_WORD, FURNACE_WHERE, FURNACE_SHOW, FURNACE_WHERE_WANTED, FURNACE_SET_DOWN, FURNACE_STONE_GIVE, FURNACE_STONE_THANKS, FURNACE_STONE_FEW, FURNACE_WAIT, FURNACE_RETURN_INGOT, FURNACE_RETURN_ORE, FURNACE_RETURN_FUEL, FURNACE_FUEL, FURNACE_RETURN, FURNACE_BROKE, MINE_LEFT_BEHIND_ONESELF);
    public static final Identifier INV_HOME = McFriend.id("inv_go_unload");
    public static final Identifier INV_PACKED = McFriend.id("inv_follow_full");
    public static final Identifier INV_TOSSED = McFriend.id("inv_drop");
    public static final Identifier INV_CAUGHT_UP = McFriend.id("inv_follow_unload");
    public static final Set<Identifier> INVENTORY = Set.of(INV_HOME, INV_PACKED, INV_TOSSED, INV_CAUGHT_UP);
    public static final Identifier MINE_OPENED = McFriend.id("mine_ore_opened");
    public static final Identifier MINE_NOTICED = McFriend.id("mine_ore_seen");
    public static final Identifier MINE_LISTEN_AFRAID = McFriend.id("mine_heard_scared");
    public static final Identifier MINE_LISTEN_NOT_AFRAID = McFriend.id("mine_heard_brave");
    public static final Identifier MINE_GIVING = McFriend.id("mine_ore_return");
    public static final Identifier MINE_LANDMARK = McFriend.id("mine_danger_signs");
    public static final Identifier MINE_LUSH = McFriend.id("mine_lush_first");
    public static final Identifier MINE_BERRY_WHAT = McFriend.id("mine_berries_ask");
    public static final Identifier MINE_BERRY_ATE = McFriend.id("mine_berries_ate");
    public static final Identifier MINE_KARST = McFriend.id("mine_dripstone_first");
    public static final Identifier MINE_RECALL = McFriend.id("mine_first_meet_recall");
    public static final Identifier MINE_ASKED = McFriend.id("mine_ask_along");
    public static final Identifier MINE_I_WILL_GO = McFriend.id("mine_ask_yes");
    public static final Identifier MINE_NOT_TAKE = McFriend.id("mine_ask_no");
    public static final Identifier MINE_DAY_ASKED = McFriend.id("ask_mine_day");
    public static final Identifier MINE_DAY_I_WILL_GO = McFriend.id("ask_mine_day_yes");
    public static final Identifier MINE_DAY_NO = McFriend.id("ask_mine_day_no");
    public static final Identifier FIGHT_ASKED_NIGHTS = McFriend.id("ask_fight_night");
    public static final Identifier FIGHT_WANTED_BRAWL = McFriend.id("ask_bed_wanted");
    public static final Identifier LONG_PATH = McFriend.id("follow_long_way");
    public static final Identifier LONG_RUN = McFriend.id("follow_run_long");
    public static final Identifier MINE_ABANDONED = McFriend.id("mine_mineshaft_first");
    public static final Identifier MINE_MINECART = McFriend.id("mine_cart_chest");
    public static final Identifier MINE_SPIDER = McFriend.id("mine_web_stuck");
    public static final Identifier MINE_RAILS = McFriend.id("mine_rails");
    public static final Identifier MINE_SPAWNER_SPIDER = McFriend.id("mine_spawner_spiders");
    public static final Identifier MINE_DUNGEON = McFriend.id("mine_dungeon_after");
    public static final Identifier MINE_SPAWNER = McFriend.id("mine_dungeon_spawner");
    public static final Identifier MINE_SPAWNER_BROKE = McFriend.id("mine_spawner_broken");
    public static final Identifier MINE_TORCH = McFriend.id("mine_spawner_torch");
    public static final Identifier MINE_STRONG = McFriend.id("mine_stronghold_first");
    public static final Identifier MINE_LIBRARY = McFriend.id("mine_library");
    public static final Identifier MINE_FRAME_BOX = McFriend.id("mine_end_portal_room");
    public static final Identifier MINE_SILVERFISH = McFriend.id("mine_silverfish");
    public static final Identifier MINE_PORTAL_EDGE = McFriend.id("mine_end_portal_open");
    public static final Identifier MINE_CITY = McFriend.id("mine_ancient_city_first");
    public static final Identifier MINE_SCREAMER = McFriend.id("mine_shrieker");
    public static final Identifier MINE_WARDEN = McFriend.id("mine_warden");
    public static final Identifier MINE_HALL = McFriend.id("mine_trial_first");
    public static final Identifier MINE_TRIAL = McFriend.id("mine_trial_start");
    public static final Identifier MINE_BREEZE = McFriend.id("mine_breeze_first");
    public static final Identifier MINE_STORAGE = McFriend.id("mine_vault_open");
    public static final Identifier MINE_RUINED_PORTAL = McFriend.id("mine_ruined_portal");
    public static final Identifier MINE_PORTAL_HELL = McFriend.id("mine_nether_portal_lit");
    public static final Identifier MINE_DARKNESS = McFriend.id("mine_deep_dark_first");
    public static final Identifier MINE_GEODE = McFriend.id("mine_geode_first");
    public static final Identifier MINE_GEODE_PLAYS = McFriend.id("mine_geode_play");
    public static final Identifier MINE_BONES = McFriend.id("mine_fossil_first");
    public static final Identifier MINE_CANYON = McFriend.id("mine_canyon_first");
    public static final Identifier MINE_CANYON_LAVA = McFriend.id("mine_canyon_lava");
    public static final Identifier MINE_HUGE = McFriend.id("mine_huge_cave_first");
    public static final Identifier MINE_SLIME = McFriend.id("mine_slime_first");
    public static final Identifier MINE_RETURN = McFriend.id("mine_nether_return");
    public static final Identifier MINE_DRAGON = McFriend.id("mine_end_dragon_won");
    public static final Identifier BURNS = McFriend.id("on_fire");
    public static final Identifier HURT_CACTUS = McFriend.id("hurt_cactus");
    public static final Identifier HURT_MAGMA = McFriend.id("hurt_magma");
    public static final Identifier HURT_FALL = McFriend.id("hurt_fall");
    public static final Identifier HURT_DROWN = McFriend.id("hurt_drown");
    public static final Identifier HURT_BERRY_BUSH = McFriend.id("hurt_berry_bush");
    public static final Identifier HURT_SUFFOCATE = McFriend.id("hurt_suffocate");
    public static final Identifier HURT_STARVE = McFriend.id("hurt_starve");
    /** Реплики на разные виды урона: говорит Боря, когда урон действительно прошёл (#72). */
    public static final Set<Identifier> HURT = Set.of(HURT_CACTUS, HURT_MAGMA, HURT_FALL, HURT_DROWN, HURT_BERRY_BUSH, HURT_SUFFOCATE, HURT_STARVE);
    public static final Identifier MINE_LEARNED = McFriend.id("mine_pickaxe_learned");
    public static final Identifier MINE_FIRST_COAL = McFriend.id("mine_first_coal");
    public static final Identifier MINE_FIRST_IRON = McFriend.id("mine_first_iron");
    public static final Identifier MINE_FIRST_LAPIS = McFriend.id("mine_first_lapis");
    public static final Identifier MINE_FIRST_GOLD = McFriend.id("mine_first_gold");
    public static final Identifier MINE_FIRST_RED = McFriend.id("mine_first_redstone");
    public static final Identifier MINE_FIRST_DIAMOND = McFriend.id("mine_first_diamond");
    public static final Identifier MINE_FIRST_EMERALD = McFriend.id("mine_first_emerald");
    public static final Identifier MINE_FROM_GAVE_ORE = McFriend.id("mine_ore_give");
    public static final Identifier SELF_IN_MINE_GO = McFriend.id("mine_solo_go");
    public static final Identifier SELF_IN_MINE_AFTER_RAIN = McFriend.id("mine_solo_rain");
    public static final Identifier SELF_IN_MINE_YOU_ARRIVED_HE = McFriend.id("mine_solo_guest");
    public static final Identifier SELF_IN_MINE_I_WITH_BY_YOU = McFriend.id("mine_solo_with_you");
    public static final Identifier MINE_PICKAXE_CRACKLE = McFriend.id("mine_old_pickaxe_worn");
    public static final Identifier MINE_PICKAXE_OWNER_ALL = McFriend.id("mine_old_pickaxe_broke");
    public static final Identifier MINE_GIVE_PICKAXE = McFriend.id("mine_pickaxe_ask");
    public static final Identifier MINE_PICKAXE_ALL = McFriend.id("mine_pickaxe_broke");
    public static final Identifier MINE_NOT_TAKE2 = McFriend.id("mine_ore_cant_pickaxe");
    public static final Identifier MINE_LAVA_BEHIND = McFriend.id("mine_ore_lava_behind");
    public static final Identifier MINE_LAVA_BY = McFriend.id("mine_ore_lava_near");
    public static final Identifier MINE_TIRED = McFriend.id("mine_tired_stop");
    public static final Identifier MINE_WITHOUT_STRENGTH = McFriend.id("mine_exhausted_home");
    public static final Identifier DREAM_NO_SECOND = McFriend.id("sleep_no_bed_near_you");
    public static final Identifier DREAM_YOU_SET_DOWN = McFriend.id("sleep_bed_you_placed");
    public static final Identifier DREAM_ONE_FAR = McFriend.id("sleep_woke_alone_far");
    public static final Identifier DREAM_YOU_NOT_FAR = McFriend.id("sleep_woke_you_near");
    public static final Identifier DREAM_YOU_THERE = McFriend.id("sleep_woke_you_here");
    public static final Set<Identifier> MINE_PLACE = Set.of(MINE_ABANDONED, MINE_MINECART, MINE_SPIDER, MINE_RAILS, MINE_SPAWNER_SPIDER, MINE_DUNGEON, MINE_SPAWNER, MINE_SPAWNER_BROKE, MINE_TORCH, MINE_STRONG, MINE_LIBRARY, MINE_FRAME_BOX, MINE_SILVERFISH, MINE_PORTAL_EDGE, MINE_CITY, MINE_SCREAMER, MINE_WARDEN, MINE_HALL, MINE_TRIAL, MINE_BREEZE, MINE_STORAGE, MINE_RUINED_PORTAL, MINE_PORTAL_HELL, MINE_DARKNESS, MINE_GEODE, MINE_GEODE_PLAYS, MINE_BONES, MINE_CANYON, MINE_CANYON_LAVA, MINE_HUGE, MINE_SLIME, MINE_RETURN, MINE_DRAGON);
    public static final Set<Identifier> MINE = Lines.inPlace(MINE_PLACE, MINE_OPENED, MINE_NOTICED, MINE_LISTEN_AFRAID, MINE_LISTEN_NOT_AFRAID, MINE_GIVING, MINE_LANDMARK, MINE_LUSH, MINE_BERRY_WHAT, MINE_BERRY_ATE, MINE_KARST, MINE_RECALL, MINE_ASKED, MINE_I_WILL_GO, MINE_NOT_TAKE, MINE_DAY_ASKED, MINE_DAY_I_WILL_GO, MINE_DAY_NO, MINE_FIRST_IRON, MINE_FIRST_LAPIS, MINE_FIRST_GOLD, MINE_FIRST_RED, MINE_FIRST_DIAMOND, MINE_FIRST_EMERALD, MINE_LEARNED, MINE_FIRST_COAL, MINE_FROM_GAVE_ORE, SELF_IN_MINE_GO, SELF_IN_MINE_AFTER_RAIN, SELF_IN_MINE_YOU_ARRIVED_HE, SELF_IN_MINE_I_WITH_BY_YOU, MINE_PICKAXE_CRACKLE, MINE_PICKAXE_OWNER_ALL, MINE_GIVE_PICKAXE, MINE_PICKAXE_ALL, MINE_NOT_TAKE2, MINE_LAVA_BEHIND, MINE_LAVA_BY, MINE_TIRED, MINE_WITHOUT_STRENGTH, DREAM_NO_SECOND, DREAM_YOU_SET_DOWN, DREAM_ONE_FAR, DREAM_YOU_NOT_FAR, DREAM_YOU_THERE);
    public static final Identifier FIGHT_GIVE = McFriend.id("fight_gear_ask");
    public static final Identifier FIGHT_FIST = McFriend.id("fight_gear_fists");
    public static final Identifier FIGHT_BROKE = McFriend.id("fight_gear_broke");
    public static final Identifier FIGHT_ARROW_NO = McFriend.id("fight_arrows_out");
    public static final Identifier FIGHT_PAST = McFriend.id("fight_dodge");
    public static final Identifier FIGHT_IN_SHIELD = McFriend.id("fight_shield_arrow");
    public static final Identifier FIGHT_CREEPER_BOUNCE = McFriend.id("fight_creeper_hop");
    public static final Identifier FIGHT_CREEPER_WHOLE = McFriend.id("fight_creeper_safe");
    public static final Identifier FIGHT_CREEPER_GRAZES = McFriend.id("fight_creeper_hurt");
    public static final Identifier FIGHT_CREEPER_SHIELD = McFriend.id("fight_creeper_pit");
    public static final Identifier FIGHT_THROW2 = McFriend.id("foe_escort_left");
    public static final Identifier FIGHT_WITH_BY_YOU_AGAIN = McFriend.id("foe_with_you_again");
    public static final Identifier FIGHT_FAR_SELF = McFriend.id("foe_escort_self");
    public static final Identifier FIGHT_FROM_BURROW_HOME = McFriend.id("foe_burrow_self");
    public static final Identifier FIGHT_I_THERE = McFriend.id("foe_burrow_here");
    public static final Identifier FIGHT_HE_THERE = McFriend.id("foe_burrow_still");
    public static final Identifier FIGHT_NOT_LEAVE = McFriend.id("foe_burrow_dontgo");
    public static final Identifier FIGHT_CLIMBED_OUT = McFriend.id("foe_burrow_out");
    public static final Identifier FIGHT_BOX = McFriend.id("foe_box");
    public static final Identifier FIGHT_OTHER = McFriend.id("fight_gear_more");
    public static final Set<Identifier> FIGHT = Set.of(FIGHT_NOTICED, FIGHT_TOWARD_YOU_DAT, FIGHT_BEHIND_BACK_N, FIGHT_HOME, FIGHT_ESCAPED, FIGHT_BEHIND_US, FIGHT_HOLD, FIGHT_WOUNDED, FIGHT_ON_PREP_PILLAR, FIGHT_IN_HOME, FIGHT_BURROW, FIGHT_CREEPER, FIGHT_NOT_LIE_DOWN, FIGHT_DANGEROUS, FIGHT_CONDUCT, FIGHT_NOT_CONDUCT, FIGHT_I_WILL_GO, FIGHT_STEPPED_TO, FIGHT_ARROW, FIGHT_NOT_THERE_TO, FIGHT_ALONG_ROAD, FIGHT_MORNING, FIGHT_WITH_BY_YOU, FIGHT_CONDUCT_AGAIN, FIGHT_THROW2, FIGHT_FIGHT_HIM, FIGHT_HELP, FIGHT_VICTORY, FIGHT_THROW, FIGHT_SORRY, FIGHT_TAKE, FIGHT_NOT_CAN, FIGHT_GIVE, FIGHT_FIST, FIGHT_BROKE, FIGHT_WITH_BY_YOU_AGAIN, FIGHT_FAR_SELF, FIGHT_FROM_BURROW_HOME, FIGHT_I_THERE, FIGHT_HE_THERE, FIGHT_NOT_LEAVE, FIGHT_CLIMBED_OUT, FIGHT_BOX, FIGHT_OTHER, FIGHT_ARROW_NO, FIGHT_PAST, FIGHT_IN_SHIELD, FIGHT_CREEPER_BOUNCE, FIGHT_CREEPER_WHOLE, FIGHT_CREEPER_GRAZES, FIGHT_CREEPER_SHIELD);
    public static final List<String> FLOWERS_USUALLY = List.of("dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley", "sunflower", "lilac", "peony", "rose_bush");
    public static final List<String> FLOWERS_SPECIAL = List.of("wither_rose", "torchflower", "pitcher_plant");
    public static final Identifier FLOWERS_VARIOUS = McFriend.id("flower_many");
    public static final Identifier FARMING = McFriend.id("farm_help");
    public static final Identifier FARMING_NO = McFriend.id("farm_need");
    public static final Identifier HUSBANDRY = McFriend.id("breed_help");
    public static final Identifier HUSBANDRY_NO = McFriend.id("breed_need");
    public static final Identifier GARDEN_OPENS = McFriend.id("garden_unlock");
    public static final Identifier HERD_OPENS = McFriend.id("herd_unlock");
    public static final Identifier GARDEN_TIER = McFriend.id("garden_perk");
    public static final Identifier HERD_TIER = McFriend.id("herd_perk");
    public static final Set<Identifier> FLOWERS = Lines.flowers();
    public static final Identifier FOOD_ASKED = McFriend.id("hunger_ask");
    public static final Identifier FOOD_REMINDED = McFriend.id("hunger_remind");
    public static final Identifier FOOD_THANKS = McFriend.id("hunger_thanks");
    public static final Identifier FOOD_NOT_FOOD = McFriend.id("hunger_not_food");
    public static final Identifier FOOD_WELL_THEN_ALRIGHT = McFriend.id("hunger_never_mind");
    public static final Identifier FOOD_DESCENTS = McFriend.id("hunger_go");
    public static final Identifier FOOD_ATE = McFriend.id("hunger_back");
    public static final Identifier FOOD_MY = McFriend.id("hunger_mine");
    public static final Identifier FOOD_MY_THANKS = McFriend.id("hunger_mine_thanks");
    public static final Identifier FOOD_MY_NO = McFriend.id("hunger_mine_no");
    public static final Identifier MINES_ANGRY = McFriend.id("hunger_mine_refuse");
    public static final Identifier MINES_FIREWOOD_ANGRY = McFriend.id("hunger_mine_wood_refuse");
    public static final Identifier FOOD_GIVES_OWN = McFriend.id("hunger_give_own");
    public static final Identifier FOOD_HUNT = McFriend.id("hunger_hunt");
    public static final Identifier FOOD_MINES = McFriend.id("hunger_got");
    public static final Identifier FOOD_RAW = McFriend.id("hunger_raw");
    public static final Identifier FOOD_LAZY = McFriend.id("hunger_lazy_ask");
    public static final Identifier FOOD_HUNT_NOT_LEFT_PLACE = McFriend.id("hunger_hunt_fail");
    public static final Identifier FOOD_BEAST_IN_WATER = McFriend.id("hunger_animal_water");
    public static final Identifier FOOD_MEAT_IN_WATER = McFriend.id("hunger_meat_water");
    public static final Identifier FOOD_NOT_TOOK_OUT_COW = McFriend.id("hunger_cant_reach_cow");
    public static final Identifier FOOD_NOT_TOOK_OUT_PIG = McFriend.id("hunger_cant_reach_pig");
    public static final Identifier FOOD_NOT_TOOK_OUT_SHEEP = McFriend.id("hunger_cant_reach_sheep");
    public static final Identifier FOOD_NOT_TOOK_OUT_CHICKEN = McFriend.id("hunger_cant_reach_chicken");
    public static final Identifier FOOD_NOTICED = McFriend.id("hunger_spotted");
    public static final Identifier FOOD_GO_AROUND = McFriend.id("hunger_around_empty");
    public static final Identifier FOOD_HOME = McFriend.id("hunger_go_home");
    public static final Identifier FOOD_ARRIVED_HE = McFriend.id("hunger_came_to_you");
    public static final Identifier FOOD_BY_RUN = McFriend.id("hunger_escaped");
    public static final Identifier FOUND_GO = McFriend.id("hunger_fetch_ok");
    public static final Identifier FOUND_RAIN = McFriend.id("hunger_fetch_rain");
    public static final Identifier FOUND_TIRED = McFriend.id("hunger_fetch_tired");
    public static final Identifier FOUND_UNDER_GROUND = McFriend.id("hunger_fetch_underground");
    public static final Identifier FOUND_HOLD = McFriend.id("hunger_fetch_give");
    public static final Identifier FOUND_NOTHING = McFriend.id("hunger_fetch_none");
    public static final Identifier FOUND_ATE = McFriend.id("hunger_fetch_eat_own");
    public static final Identifier FOUND_FOUND_YOU_DAT = McFriend.id("hunger_fetch_found_you");
    public static final Identifier FOUND_FULL = McFriend.id("hunger_fetch_full");
    public static final Identifier FOUND_ANGRY_HIT = McFriend.id("hunger_fetch_refuse_hit");
    public static final Identifier FOUND_ANGRY_WALL = McFriend.id("hunger_fetch_refuse_wall");
    public static final Identifier FOUND_ANGRY_MINES = McFriend.id("hunger_fetch_refuse_loot");
    public static final Identifier FOUND_ANGRY_WATER = McFriend.id("hunger_fetch_refuse_push");
    public static final Identifier FOUND_BEHIND_ME_HOLD = McFriend.id("hunger_fetch_follow_give");
    public static final Identifier FOUND_BEHIND_ME_EMPTY = McFriend.id("hunger_fetch_follow_empty");
    public static final Identifier FOOD_GRUMBLE = McFriend.id("hunger_follow_grumble");
    public static final Identifier FOOD_YOU_FOOD = McFriend.id("hunger_you_eat");
    public static final Identifier FOOD_WAIT = McFriend.id("hunger_long_waited");
    public static final Identifier FOOD_VILLAGER = McFriend.id("hunger_village_house");
    public static final Identifier FOOD_GOLD = McFriend.id("hunger_golden_given");
    public static final Identifier FOOD_GOLD_ATE = McFriend.id("hunger_golden_eaten");
    public static final Identifier FOOD_WITHOUT_REQUEST_WORD = McFriend.id("hunger_unasked_thanks");
    public static final Identifier FOOD_WITHOUT_REQUEST_WORD_MANY = McFriend.id("hunger_unasked_plenty");
    public static final Identifier FOOD_GOLD_IN_PLACE = McFriend.id("hunger_golden_instead");
    public static final Set<Identifier> FOUND = Set.of(FOUND_GO, FOUND_RAIN, FOUND_TIRED, FOUND_UNDER_GROUND, FOUND_ANGRY_HIT, FOUND_ANGRY_WALL, FOUND_ANGRY_MINES, FOUND_ANGRY_WATER, FOUND_ANGRY_FURNACE, FOUND_BEHIND_ME_HOLD, FOUND_BEHIND_ME_EMPTY);
    public static final Set<Identifier> FOOD = Set.of(FOOD_ASKED, FOOD_REMINDED, FOOD_THANKS, FOOD_NOT_FOOD, FOOD_WELL_THEN_ALRIGHT, FOOD_DESCENTS, FOOD_ATE, FOOD_MY, FOOD_MY_THANKS, FOOD_MY_NO);
    private static final List<Identifier> NOT_BEAST = List.of(McFriend.id("season_spring"), McFriend.id("season_summer"), McFriend.id("season_autumn"), McFriend.id("season_winter"), McFriend.id("season_dry"), McFriend.id("season_wet"), McFriend.id("season_low_supplies"), McFriend.id("season_low_wood"), McFriend.id("player_hit_first"),
        McFriend.id("player_hit_warning"),
        McFriend.id("player_hit_refuse"),
        McFriend.id("inventory_overflow"),
        McFriend.id("build_offer"),
        McFriend.id("tan_player_thirst"),
        McFriend.id("tan_player_hot"),
        McFriend.id("tan_player_cold"),
        McFriend.id("tan_ambient_hot"),
        McFriend.id("tan_ambient_cold"),
        McFriend.id("season_low_food"), McFriend.id("patpat_admire"), McFriend.id("emotecraft_notice"), McFriend.id("securitycraft_trap"), McFriend.id("patpat_enough"), McFriend.id("handlight_torch"), THOUGHT, IRON_GIVE, IRON_THANKS, IRON_WITHOUT_REQUEST_WORD, FURNACE_WHERE, FURNACE_SHOW, FURNACE_WHERE_WANTED, FURNACE_SET_DOWN, FURNACE_STONE_GIVE, FURNACE_STONE_THANKS, FURNACE_STONE_FEW, FURNACE_WAIT, FURNACE_RETURN_INGOT, FURNACE_RETURN_ORE, FURNACE_RETURN_FUEL, FURNACE_FUEL, FURNACE_RETURN, FURNACE_ANGRY, FURNACE_FIREWOOD_ANGRY, FOUND_ANGRY_FURNACE, FURNACE_BROKE, MINE_LEFT_BEHIND_ONESELF, IRON_MADE, FIREWOOD_YOU_TOOK_AWAY, WALLED_SHELTERED, WALLED_WARNED, WALLED_LEAVE, WATER_PUSHED, WATER_ANGRY, WATER_FIREWOOD_ANGRY, VALUABLE, FOUND_ANGRY_WATER, FOUND_BEHIND_ME_HOLD, FOUND_BEHIND_ME_EMPTY, SUN, MOON, POTION_HEAL, POTION_HARM, POTION_POISON, POTION_SLOW, POTION_INVISIBILITY, POTION_GOOD, MUSIC, MUSIC_CREEPY, MUSIC_SPECIAL, McFriend.id("dynamic_tree_planted"), McFriend.id("dynamic_tree_falls"), McFriend.id("dynamic_tree_blocked"), CARRY_BED, CARRY_A_YOU_CALLED, CARRY_PICKUP, CARRY_SAFE, CARRY_BED, CARRY_A_YOU_CALLED, STARE_YES, STARE_NO, STARED, BLAST, LIGHTNING, HID2, BED, FUSE, AFTER_FUSE, BEFORE_WATER, SPLASH_IN, CLIMBED_OUT, HOME_BEGAN, HOME_ALMOST, HOME_BECAME, RAIN_BEGAN, RAIN_RUN, RAIN_SHELTERED, RAIN_HOME, RAIN_NOWHERE, RAIN_WAIT, RAIN_ENDED, SNOW, CALM_NIGHTS, VILLAGER_IN_BED, VILLAGER_IN_FOREIGN, GETTING_UP_BEHIND_BY_YOU, TIRED2, WAIT_NIGHTS, WITHOUT_STRENGTH, NOT_I_WILL_GO, WAKE_UP, WOKE_HIM, SLEEP_DAY, NO_BED, NO_HOME, SLEEP_UNDER_RAIN, HIT_DREAM, IN_WATER_WITHOUT_STRENGTH, BED_BROKE, WET, WET_WITHOUT_STRENGTH, STORM_DAY, FALLS, BED_OCCUPIED, YIELDS, GO_BEHIND_BY_YOU, BEHIND_ME_GRIP, MINE_NOT_USEFUL, MINE_HOME, MINE_LEFT_PLACE, TIRED_BEHIND_BY_YOU, GAVE_CHANGE_DUE, ANGRY, WALLED_ANGRY, WALLED_FIREWOOD_ANGRY, MINES_ANGRY, MINES_FIREWOOD_ANGRY, FOOD_GIVES_OWN, FOOD_HUNT, FOOD_MINES, FOOD_RAW, FOOD_LAZY, FOOD_HUNT_NOT_LEFT_PLACE, FOOD_BEAST_IN_WATER, FOOD_MEAT_IN_WATER, FOOD_NOT_TOOK_OUT_COW, FOOD_NOT_TOOK_OUT_PIG, FOOD_NOT_TOOK_OUT_SHEEP, FOOD_NOT_TOOK_OUT_CHICKEN, FOOD_NOTICED, FOOD_GO_AROUND, FOOD_HOME, FOOD_ARRIVED_HE, FOOD_BY_RUN, FOUND_GO, FOUND_RAIN, FOUND_TIRED, FOUND_UNDER_GROUND, FOUND_HOLD, FOUND_NOTHING, FOUND_ATE, FOUND_FOUND_YOU_DAT, FOUND_FULL, FOUND_ANGRY_HIT, FOUND_ANGRY_WALL, FOUND_ANGRY_MINES, FOOD_GRUMBLE, FOOD_YOU_FOOD, FOOD_WAIT, FOOD_VILLAGER, FOOD_GOLD, FOOD_GOLD_ATE, FOOD_WITHOUT_REQUEST_WORD, FOOD_WITHOUT_REQUEST_WORD_MANY, FOOD_GOLD_IN_PLACE, NOT_CAUGHT_UP, LAGGED, NEW_BED, BED_SHIFT_N_IN_PATH, BED_ALREADY_NOT_MY, BED_NOT_PASSED, GO_SLEEP, MORNING, NOT_SLEPT_WELL, ABOUT_WET_IN_SLEEP, DOUBLE, CARRY_BED, CARRY_A_YOU_CALLED, FIREWOOD_GO, FIREWOOD_NO_AXE, FIREWOOD_TAKE_AXE, FIREWOOD_THANKS_A_AXE, FIREWOOD_HAND, FIREWOOD_OTHER_SPECIES, FIREWOOD_MAY_YOUR, FIREWOOD_MAY, FIREWOOD_CANNOT, FIREWOOD_HOLD, FIREWOOD_APPLE, FIREWOOD_IN_CHEST, FIREWOOD_FROM_CHEST, FIREWOOD_AT_MET, FIREWOOD_SEARCH_FAR, FIREWOOD_NOT_FOUND, FIREWOOD_AXE_BROKE, FIREWOOD_WITHOUT_STRENGTH, FIREWOOD_TIRED, FIREWOOD_SLEPT_WELL, FIREWOOD_RAIN, FIREWOOD_RAIN_I_WILL_GO, FIREWOOD_HID, FIREWOOD_SHELTERED_HOLD, FIREWOOD_RAIN_HOLD, FIREWOOD_NIGHTS, FIREWOOD_HELP, FIREWOOD_TAKE_NEARBY, FIREWOOD_HELP_HOLD, FIREWOOD_ANGRY, FIREWOOD_NOT_LIFTS, FIREWOOD_ALREADY, FIREWOOD_WILL_CHOP, FIREWOOD_GRIP, FIREWOOD_ALREADY_HELP, FIREWOOD_GIVING_AGAIN, FIREWOOD_THROW_FROM_BELOW, FIREWOOD_THROW_FROM_HERE, FIREWOOD_DESCENT, FIREWOOD_PLACE_EXISTS, FIREWOOD_STILL_A_IN_CHEST, FIREWOOD_MORE_NO, FIREWOOD_NOT_CAN, FIREWOOD_WAIT_A_BIT, FIREWOOD_TREE_NO, FIREWOOD_FAR, FIREWOOD_YOU_BY_RUN, FIREWOOD_YOU_LEAVE, FIREWOOD_NOT_WILL_MANAGE, WALLED_WHY, WALLED_BREAKS, FIGHT_NOTICED, FIGHT_TOWARD_YOU_DAT, FIGHT_BEHIND_BACK_N, FIGHT_HOME, FIGHT_ESCAPED, FIGHT_BEHIND_US, FIGHT_HOLD, FIGHT_WOUNDED, FIGHT_ON_PREP_PILLAR, FIGHT_IN_HOME, FIGHT_BURROW, FIGHT_CREEPER, FIGHT_NOT_LIE_DOWN, FIGHT_DANGEROUS, FIGHT_CONDUCT, FIGHT_NOT_CONDUCT, FIGHT_I_WILL_GO, FIGHT_STEPPED_TO, FIGHT_ARROW, FIGHT_NOT_THERE_TO, FIGHT_ALONG_ROAD, FIGHT_MORNING, FIGHT_WITH_BY_YOU, FIGHT_CONDUCT_AGAIN, FIGHT_THROW2, FIGHT_FIGHT_HIM, FIGHT_HELP, FIGHT_VICTORY, FIGHT_THROW, FIGHT_SORRY, FIGHT_TAKE, FIGHT_NOT_CAN, FIGHT_GIVE, FIGHT_FIST, FIGHT_BROKE, FIGHT_WITH_BY_YOU_AGAIN, FIGHT_FAR_SELF, FIGHT_FROM_BURROW_HOME, FIGHT_I_THERE, FIGHT_HE_THERE, FIGHT_NOT_LEAVE, FIGHT_CLIMBED_OUT, FIGHT_BOX, FIGHT_OTHER, FIGHT_ARROW_NO, FIGHT_PAST, FIGHT_IN_SHIELD, FIGHT_CREEPER_BOUNCE, FIGHT_CREEPER_WHOLE, FIGHT_CREEPER_GRAZES, FIGHT_CREEPER_SHIELD, SHOVEL_NOT_CAN, FISH_IN_DOES, BLOCK_GO, BLOCK_NEARBY, BLOCK_THANKS, BLOCK_MOVE_HOUSE, BLOCK_BY_RUN, BLOCK_MANY, BLOCK_GIVE, SAPLING_GO, GROVE_GO, FARMING, FARMING_NO, HUSBANDRY, HUSBANDRY_NO, GARDEN_OPENS, HERD_OPENS, GARDEN_TIER, HERD_TIER, SAPLING_THANKS, SAPLING_MANY, TOOL_SHORT_SELF_AXE, TOOL_SHORT_AXE_IN_FOREST, TOOL_SHORT_THANKS, TOOL_SHORT_TREE_NO, TOOL_SHORT_MADE, TOOL_SHORT_GO, CRAFTING_TABLE_WHERE, CRAFTING_TABLE_SHOW, CRAFTING_TABLE_WHERE_WANTED, CRAFTING_TABLE_SET_DOWN, STONE_GO, STONE_NEARBY, STONE_BY_RUN, STONE_GIVE, STONE_THANKS, STONE_PICKAXE_THERE, STONE_MADE, MINE_OPENED, MINE_NOTICED, MINE_LISTEN_AFRAID, MINE_LISTEN_NOT_AFRAID, MINE_GIVING, MINE_LANDMARK, MINE_LUSH, MINE_BERRY_WHAT, MINE_BERRY_ATE, MINE_KARST, MINE_RECALL, MINE_ASKED, MINE_I_WILL_GO, MINE_NOT_TAKE, MINE_DAY_ASKED, MINE_DAY_I_WILL_GO, MINE_DAY_NO, FIGHT_ASKED_NIGHTS, FIGHT_WANTED_BRAWL, LONG_PATH, LONG_RUN, MINE_ABANDONED, MINE_MINECART, MINE_SPIDER, MINE_RAILS, MINE_SPAWNER_SPIDER, MINE_DUNGEON, MINE_SPAWNER, MINE_SPAWNER_BROKE, MINE_TORCH, MINE_STRONG, MINE_LIBRARY, MINE_FRAME_BOX, MINE_SILVERFISH, MINE_PORTAL_EDGE, MINE_CITY, MINE_SCREAMER, MINE_WARDEN, MINE_HALL, MINE_TRIAL, MINE_BREEZE, MINE_STORAGE, MINE_RUINED_PORTAL, MINE_PORTAL_HELL, MINE_DARKNESS, MINE_GEODE, MINE_GEODE_PLAYS, MINE_BONES, MINE_CANYON, MINE_CANYON_LAVA, MINE_HUGE, MINE_SLIME, MINE_RETURN, MINE_DRAGON, INV_HOME, INV_PACKED, INV_TOSSED, INV_CAUGHT_UP, HOME_GO, HOME_ANGRY, HOME_WITHOUT_STRENGTH, FIRST_PHRASE, BURNS, HURT_CACTUS, HURT_MAGMA, HURT_FALL, HURT_DROWN, HURT_BERRY_BUSH, HURT_SUFFOCATE, HURT_STARVE, MINE_FIRST_IRON, MINE_FIRST_LAPIS, MINE_FIRST_GOLD, MINE_FIRST_RED, MINE_FIRST_DIAMOND, MINE_FIRST_EMERALD, MINE_LEARNED, MINE_FIRST_COAL, MINE_FROM_GAVE_ORE, SELF_IN_MINE_GO, SELF_IN_MINE_AFTER_RAIN, SELF_IN_MINE_YOU_ARRIVED_HE, SELF_IN_MINE_I_WITH_BY_YOU, MINE_PICKAXE_CRACKLE, MINE_PICKAXE_OWNER_ALL, MINE_GIVE_PICKAXE, MINE_PICKAXE_ALL, MINE_NOT_TAKE2, MINE_LAVA_BEHIND, MINE_LAVA_BY, MINE_TIRED, MINE_WITHOUT_STRENGTH, DREAM_NO_SECOND, DREAM_YOU_SET_DOWN, DREAM_ONE_FAR, DREAM_YOU_NOT_FAR, DREAM_YOU_THERE);
    private static final Map<Identifier, Integer> PRIORITY = new LinkedHashMap<Identifier, Integer>();
    private static final double NEARBY = 16.0;
    private static final Pattern MARK = Pattern.compile("\\[([^\\]]+)\\]");
    private static final Pattern TAIL = Pattern.compile("\\s*\\[([^\\]]+)\\]\\s*$");
    private static final Map<Identifier, List<SpokenLine>> ABOUT_IT = new LinkedHashMap<Identifier, List<SpokenLine>>();
    private static final Map<Identifier, String> CALLED = new LinkedHashMap<Identifier, String>();
    private static int deferred2;
    private static final String FOLDER = "assets/mcfriend/lines/";
    /** Папка переводов реплик: {@code lines_<код>/}, код — из {@link Язык#LANGUAGES}. */
    private static final String TRANSLATED_FOLDER = "assets/mcfriend/lines_%s/";
    private static final Map<String, String> ENGLISH_MARK = Map.of("где", "where", "вещь", "item", "руда", "ore", "кирка", "pickaxe");
    private static final Pattern WITH_NUMBER;
    private static final Pattern PRIORITY_LINES;
    private static final Pattern GAZE_LINES;
    private static final Pattern VOICE_LINES;
    private static final String THEN = ", потом ";
    private static final Map<String, Integer> GAZE2;
    static final double YOU_DAT_LISTEN = 16.0;
    private static final Map<Identifier, Integer> GAZE;
    private static final Map<Identifier, String> VOICE;
    private static final Map<Identifier, String> VOICE_WITH_BEGAN;
    private static final Map<Identifier, Identifier> GROUP;
    private static final Pattern GROUP_LINES;
    private static final Set<Identifier> AFRAID;
    private static final Set<Identifier> VEIN2;
    private static final Map<Identifier, Double> FROM_AFAR;
    private static final Pattern FROM_AFAR_LINES;
    private static final double FROM_AFAR_USUALLY = 16.0;
    private static final double HEIGHT;

    private Lines() {
    }

    private static Set<String> situation() {
        LinkedHashSet<String> all = new LinkedHashSet<String>(List.of("близко", "рядом", "видел", "у реки", "есть кровать", "нет кровати", "есть укрытие", "под крышей", "не под крышей", "нарочно", "случайно", "сухой", "ты под дождём", "не дома", "есть печка", "печка горит", "под деревом", "не под деревом", "мокрый", "энергия 0-3", "энергия 3-5", "энергия 5-7", "энергия 7-9", "энергия 9-10", BRISK, TIRED, WITHOUT_STRENGTH_MARK, LAY_DOWN_WITH_BY_YOU, IN_FAINT, HOME_FAR, OWN, YOUR, TIE, WHEEL, SELF, BED_NO));
        all.addAll(Enemies.GROUP);
        all.addAll(Enemies.LANDMARK);
        all.addAll(List.of("ясно", "у дома", "на меня"));
        all.addAll(List.of("один злой", "много злых"));
        all.addAll(List.of("неуверенный", "нейтральный", "уверенный", "кулаки", "много", "разные", "ранен", "ещё", "вместе", "меч", "броня", "лук", "стрелы", "щит", "умеет алмазный", "деревянный", "каменный", "железный", "золотой", "алмазный", "незеритовый", "кожаная", "кольчужная", "железная", "золотая", "алмазная", "незеритовая", "в воде", "на суше", "в деревне"));
        all.addAll(List.of("деревянная", "каменная"));
        all.add("ты пришёл");
        all.add("под");
        all.addAll(List.of("первый такой", "раз 1", "раз 2", "раз 3"));
        all.addAll(List.of("охота", "выше", "ниже", "за преградой", "сырое", "ел сам"));
        all.addAll(List.of("уголь", "железо", "золото", "красная пыль", "лазурит", "алмаз", "изумруд", "в темноте", "кто-то", "за стеной", "лава сверху", "лава звук", "гравий", "вода сверху", "пышная", "карстовая", "летучая мышь", "спрут", "аксолотль", "общее", "снова", "засвечусь"));
        all.add("туда");
        all.addAll(List.of("зачарованное яблоко", "незерит", "тотем", "элитры", "свой в деревне"));
        all.addAll(List.of("дом", "первый взгляд", "зазвенел"));
        all.addAll(List.of("роща есть", "рощи нет"));
        all.add(IRON_NO);
        // Ad Astra: климат планеты. Модуля на 1.16.5 нет, метки нужны, чтобы общий файл реплик читался без предупреждений.
        all.addAll(List.of("холод", "жара", "легко"));
        all.addAll(Structures.mark2());
        for (HomeGuess.Tier tier : HomeGuess.Tier.values()) {
            all.add(tier.word2);
        }
        for (Enum enum_ : HomeEvents.Manner.values()) {
            all.add(((HomeEvents.Manner)enum_).word2);
        }
        return Collections.unmodifiableSet(all);
    }

    public static String markEnergy(double strength) {
        return strength < 3.0 ? ENERGY_MARK.get(0) : (strength < 5.0 ? ENERGY_MARK.get(1) : (strength < 7.0 ? ENERGY_MARK.get(2) : (strength < 9.0 ? ENERGY_MARK.get(3) : ENERGY_MARK.get(4))));
    }

    public static Identifier gift2(String genus, String place3) {
        return McFriend.id("gift_" + genus + "_" + place3);
    }

    private static Set<Identifier> gift() {
        LinkedHashSet<Identifier> all = new LinkedHashSet<Identifier>();
        for (String genus : List.of("pickaxe", "axe", "shovel", "hoe")) {
            for (String place3 : List.of("thanks", "spare", "third", "better_spare", "better_main")) {
                all.add(Lines.gift2(genus, place3));
            }
        }
        all.add(Lines.gift2("axe", "too_good"));
        all.add(Lines.gift2("hoe", "too_good"));
        all.add(Lines.gift2("pickaxe", "too_good"));
        all.addAll(List.of(GIFT_ROD_N, GIFT_OCCUPIED, GIFT_ALMOST, GIFT_NOWHERE, GIFT_MANY));
        return Collections.unmodifiableSet(all);
    }

    private static Set<Identifier> inPlace(Set<Identifier> was, Identifier ... more) {
        HashSet<Identifier> all = new HashSet<Identifier>(was);
        Collections.addAll(all, more);
        return Set.copyOf(all);
    }

    public static Identifier flower(String name) {
        return McFriend.id("flower_" + name);
    }

    private static Set<Identifier> flowers() {
        LinkedHashSet<Identifier> all = new LinkedHashSet<Identifier>();
        for (String name : FLOWERS_USUALLY) {
            all.add(Lines.flower(name));
        }
        for (String name : FLOWERS_SPECIAL) {
            all.add(Lines.flower(name));
        }
        all.add(FLOWERS_VARIOUS);
        return Collections.unmodifiableSet(all);
    }

    public static boolean rain(Identifier kind) {
        return RAIN_BEGAN.equals(kind) || RAIN_RUN.equals(kind) || RAIN_SHELTERED.equals(kind) || RAIN_HOME.equals(kind) || RAIN_NOWHERE.equals(kind) || RAIN_WAIT.equals(kind) || RAIN_ENDED.equals(kind) || SNOW.equals(kind);
    }

    public static boolean thunder(Identifier kind) {
        return BLAST.equals(kind) || LIGHTNING.equals(kind) || HID2.equals(kind) || BED.equals(kind) || FUSE.equals(kind) || AFTER_FUSE.equals(kind);
    }

    public static boolean water(Identifier kind) {
        return BEFORE_WATER.equals(kind) || SPLASH_IN.equals(kind) || CLIMBED_OUT.equals(kind);
    }

    private static Integer gaze(String word2) {
        Integer builtIn = GAZE2.get(word2);
        return builtIn != null ? builtIn : Trick.own(word2);
    }

    private static boolean youNearby(Entity who2) {
        return who2.getEntityWorld().getClosestPlayer(who2.getX(), who2.getY(), who2.getZ(), 16.0, you -> !you.isSpectator() && you.isAlive()) != null;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static List<String> readIt(String name) {
        return Lines.readItFrom(FOLDER, name);
    }

    /** Переводы файла реплик: язык → строки файла {@code lines_<код>/<имя>.md}. Нет файла — языка нет в карте. */
    private static Map<String, List<String>> readTranslations(String name) {
        Map<String, List<String>> found = new LinkedHashMap<>();
        for (String lang : Language.LANGUAGES) {
            List<String> read = Lines.readItFrom(String.format(Locale.ROOT, TRANSLATED_FOLDER, lang), name);
            if (read != null) {
                found.put(lang, read);
            }
        }
        return found;
    }

    private static List<String> readItFrom(String folder, String name) {
        String file = folder + name + ".md";
        try (InputStream in = Lines.class.getClassLoader().getResourceAsStream(file);){
            if (in == null) {
                List<String> list2 = null;
                return list2;
            }
            List<String> list = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList();
            return list;
        }
        catch (Exception trouble) {
            McFriend.LOGGER.warn("Реплики: {} не прочитался — {}", file, trouble.toString());
            return null;
        }
    }

    private static String group(List<String> lines2) {
        for (String lines : lines2) {
            Matcher m = GROUP_LINES.matcher(lines.trim().toLowerCase(Locale.ROOT));
            if (!m.matches()) continue;
            return m.group(1);
        }
        return null;
    }

    public static void load() {
        List<String> lines2;
        ABOUT_IT.clear();
        CALLED.clear();
        PRIORITY.clear();
        GAZE.clear();
        VOICE.clear();
        VOICE_WITH_BEGAN.clear();
        AFRAID.clear();
        VEIN2.clear();
        FROM_AFAR.clear();
        deferred2 = 0;
        GROUP.clear();
        for (Identifier kind : Registry.ENTITY_TYPE.getIds()) {
            String file = "minecraft".equals(kind.getNamespace()) ? kind.getPath() : kind.getNamespace() + "_" + kind.getPath();
            lines2 = Lines.readIt(file);
            if (lines2 == null) continue;
            String group = Lines.group(lines2);
            if (group != null) {
                GROUP.put(kind, McFriend.id(group));
                continue;
            }
            Lines.takesApart(kind, lines2, Lines.readTranslations(file));
        }
        for (Identifier group : new LinkedHashSet<Identifier>(GROUP.values())) {
            lines2 = Lines.readIt(group.getPath());
            if (lines2 == null) {
                McFriend.LOGGER.warn("Реплики: группы «{}» нет — файла {}{}.md не нашлось", new Object[]{group.getPath(), FOLDER, group.getPath()});
                continue;
            }
            Lines.takesApart(group, lines2, Lines.readTranslations(group.getPath()));
        }
        for (Identifier what : inPlace(new LinkedHashSet<>(NOT_BEAST), McFriend.id("wildlife_spotted"),
                McFriend.id("wildlife_danger"), McFriend.id("za_night_work"), McFriend.id("za_blood"), McFriend.id("za_crowd"),
                McFriend.id("weather2_storm"), McFriend.id("weather2_tornado"), McFriend.id("weather2_shelter"))) {
            lines2 = Lines.readIt(what.getPath());
            if (lines2 == null) continue;
            Lines.takesApart(what, lines2, Lines.readTranslations(what.getPath()));
        }
        for (Identifier what : FLOWERS) {
            lines2 = Lines.readIt(what.getPath());
            if (lines2 == null) continue;
            Lines.takesApart(what, lines2, Lines.readTranslations(what.getPath()));
        }
        for (Identifier what : FOOD) {
            lines2 = Lines.readIt(what.getPath());
            if (lines2 == null) continue;
            Lines.takesApart(what, lines2, Lines.readTranslations(what.getPath()));
        }
        for (Identifier what : GIFT) {
            lines2 = Lines.readIt(what.getPath());
            if (lines2 != null) {
                Lines.takesApart(what, lines2, Lines.readTranslations(what.getPath()));
                continue;
            }
            McFriend.LOGGER.warn("Реплики: нет файла {}{}.md (инструменты, список беты п. 22)", FOLDER, what.getPath());
        }
        int all2 = ABOUT_IT.values().stream().mapToInt(List::size).sum();
        McFriend.LOGGER.info("Реплики: {} зверей, {} фраз; ещё {} ждут условий и пока молчат", new Object[]{ABOUT_IT.size(), all2, deferred2});
    }

    /**
     * Разобрать файл реплик.
     *
     * <p>Русский файл главный: он задаёт условия, метки и порядок, по нему Боря выбирает реплику и ведёт
     * учёт сказанного (русский текст остаётся ключом в сохранении). Файл перевода ({@code lines_<код>/})
     * только даёт текст той же реплики: он берётся по номеру строки и не влияет на выбор, поэтому один
     * и тот же жребий годится для игроков с любым языком. Нет строки перевода — клиент покажет
     * английскую, нет и её — русскую.
     */
    private static void takesApart(Identifier kind, List<String> lines2, Map<String, List<String>> translations) {
        CALLED.put(kind, kind.getPath());
        PRIORITY.put(kind, 1);
        Map<String, List<String>> numbered = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> translation : translations.entrySet()) {
            numbered.put(translation.getKey(), Lines.number2(translation.getValue()));
        }
        int orderly = 0;
        for (String raw2 : lines2) {
            String lines = raw2.trim();
            if (lines.startsWith("# ")) {
                CALLED.put(kind, lines.substring(2).trim());
                continue;
            }
            if ("боится".equals(lines.toLowerCase(Locale.ROOT))) {
                AFRAID.add(kind);
                continue;
            }
            if ("значок вена".equals(lines.toLowerCase(Locale.ROOT))) {
                VEIN2.add(kind);
                continue;
            }
            Matcher fromAfar = FROM_AFAR_LINES.matcher(lines.toLowerCase(Locale.ROOT));
            if (fromAfar.matches()) {
                FROM_AFAR.put(kind, fromAfar.group(1) == null ? 16.0 : Double.parseDouble(fromAfar.group(1)));
                continue;
            }
            Matcher priority = PRIORITY_LINES.matcher(lines.toLowerCase(Locale.ROOT));
            if (priority.matches()) {
                PRIORITY.put(kind, Integer.parseInt(priority.group(1)));
                continue;
            }
            Matcher gaze = GAZE_LINES.matcher(lines.toLowerCase(Locale.ROOT));
            if (gaze.matches()) {
                Integer which2 = Lines.gaze(gaze.group(1).trim());
                if (which2 != null) {
                    GAZE.put(kind, which2);
                    continue;
                }
                McFriend.LOGGER.warn("Реплики: у «{}» взгляд «{}» мод не знает — знает {}", new Object[]{kind, gaze.group(1).trim(), GAZE2.keySet()});
                continue;
            }
            Matcher voice = VOICE_LINES.matcher(lines.toLowerCase(Locale.ROOT));
            if (voice.matches()) {
                String which2 = voice.group(1).trim();
                String withBegan = null;
                int then = which2.indexOf(THEN);
                if (then >= 0) {
                    withBegan = which2.substring(0, then).trim();
                    which2 = which2.substring(then + THEN.length()).trim();
                }
                if (Sounds.know(which2) && (withBegan == null || Sounds.know(withBegan))) {
                    VOICE.put(kind, which2);
                    if (withBegan == null) continue;
                    VOICE_WITH_BEGAN.put(kind, withBegan);
                    continue;
                }
                McFriend.LOGGER.warn("Реплики: у «{}» голос «{}» мод не знает", kind, voice.group(1).trim());
                continue;
            }
            Matcher number = WITH_NUMBER.matcher(lines);
            if (!number.matches()) continue;
            String text = number.group(1).trim();
            int thisName = orderly++;
            if (text.contains("(")) {
                ++deferred2;
                continue;
            }
            SpokenLine line = Lines.line(text);
            if (line == null) {
                ++deferred2;
                continue;
            }
            if (line.text().isEmpty()) continue;
            ABOUT_IT.computeIfAbsent(kind, any -> new ArrayList()).add(Lines.withTranslations(line, numbered, thisName));
        }
    }

    private static List<String> number2(List<String> lines2) {
        ArrayList<String> number2 = new ArrayList<String>();
        for (String raw2 : lines2) {
            Matcher number = WITH_NUMBER.matcher(raw2.trim());
            if (!number.matches()) continue;
            number2.add(number.group(1).trim());
        }
        return number2;
    }

    /** Русская реплика с переводами той же строки (по номеру) из каждого языка, где строка есть. */
    private static SpokenLine withTranslations(SpokenLine russian, Map<String, List<String>> numbered, int number) {
        Map<String, SpokenLine> found = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> translation : numbered.entrySet()) {
            if (number < translation.getValue().size()) {
                SpokenLine translated = Lines.line(translation.getValue().get(number));
                if (translated != null && !translated.text().isEmpty()) {
                    found.put(translation.getKey(), translated);
                }
            }
        }
        return found.isEmpty() ? russian : new SpokenLine(russian.text(), russian.condition(), russian.parts(), found);
    }

    private static SpokenLine line(String lines) {
        ArrayList<String> condition = new ArrayList<String>();
        ArrayList<Part> parts = new ArrayList<Part>();
        Integer gaze = null;
        String voice = null;
        int pause = 0;
        boolean blink2 = false;
        Integer gazeWhole = null;
        String voiceWhole = null;
        String body = lines.trim();
        ArrayList<String> tail = new ArrayList<String>();
        Matcher end = TAIL.matcher(body);
        while (end.find()) {
            tail.add(0, end.group(1));
            body = body.substring(0, end.start()).trim();
            end = TAIL.matcher(body);
        }
        boolean purrInEnd = false;
        for (String raw2 : tail) {
            if (PURR.equals(raw2.trim().toLowerCase(Locale.ROOT))) {
                purrInEnd = true;
                continue;
            }
            What what = Lines.takesApart(raw2, lines);
            if (what == null) {
                return null;
            }
            gazeWhole = what.gaze() != null ? what.gaze() : gazeWhole;
            String string = voiceWhole = what.voice() != null ? what.voice() : voiceWhole;
            if (what.condition() == null) continue;
            condition.add(what.condition());
        }
        for (String raw : Bubble.slice(body)) {
            Matcher m = MARK.matcher(raw);
            while (m.find()) {
                Matcher howPause = PAUSE.matcher(m.group(1).trim().toLowerCase(Locale.ROOT));
                if (howPause.matches()) {
                    pause = Math.round(Float.parseFloat(howPause.group(1).replace(',', '.')) * 20.0f);
                    continue;
                }
                if (BLINK.equals(m.group(1).trim().toLowerCase(Locale.ROOT))) {
                    blink2 = true;
                    continue;
                }
                if (PURR.equals(m.group(1).trim().toLowerCase(Locale.ROOT))) {
                    parts.add(new Part("", gaze, PURR, pause, blink2));
                    pause = 0;
                    blink2 = false;
                    continue;
                }
                What what = Lines.takesApart(m.group(1), lines);
                if (what == null) {
                    return null;
                }
                gaze = what.gaze() != null ? what.gaze() : gaze;
                String string = voice = what.voice() != null ? what.voice() : voice;
                if (what.condition() == null) continue;
                condition.add(what.condition());
            }
            String text = MARK.matcher(raw).replaceAll("").trim();
            if (text.isEmpty()) continue;
            parts.add(new Part(text, gaze, voice, pause, blink2));
            pause = 0;
            blink2 = false;
        }
        if (purrInEnd) {
            parts.add(new Part("", gaze, PURR, pause, blink2));
        }
        if (gazeWhole != null || voiceWhole != null) {
            for (int i = 0; i < parts.size(); ++i) {
                Part ch = (Part)parts.get(i);
                parts.set(i, new Part(ch.text(), ch.gaze() != null ? ch.gaze() : gazeWhole, ch.voice() != null ? ch.voice() : voiceWhole, ch.pause(), ch.blink2()));
            }
        }
        StringBuilder text = new StringBuilder();
        for (Part ch : parts) {
            text.append(text.isEmpty() ? "" : " ").append(ch.text().isEmpty() && PURR.equals(ch.voice()) ? PURR_WORD : ch.text());
        }
        return new SpokenLine(text.toString(), List.copyOf(condition), List.copyOf(parts), Map.of());
    }

    private static What takesApart(String raw2, String lines) {
        String mark = raw2.trim().toLowerCase(Locale.ROOT);
        Matcher howGaze = GAZE_LINES.matcher(mark);
        if (howGaze.matches()) {
            Integer gaze = Lines.gaze(howGaze.group(1).trim());
            if (gaze == null) {
                McFriend.LOGGER.warn("Реплики: [{}] — такого взгляда мод не знает, знает {}; «{}» пока молчит", new Object[]{mark, GAZE2.keySet(), lines});
                return null;
            }
            return new What(gaze, null, null);
        }
        Matcher howVoice = VOICE_LINES.matcher(mark);
        if (howVoice.matches()) {
            String voice = howVoice.group(1).trim();
            if (!Sounds.know(voice)) {
                McFriend.LOGGER.warn("Реплики: [{}] — такого голоса мод не знает; «{}» пока молчит", mark, lines);
                return null;
            }
            return new What(null, voice, null);
        }
        if (HABITS.contains(mark)) {
            return new What(null, null, mark);
        }
        if (!CONDITION.contains(mark) && !SITUATION.contains(mark)) {
            McFriend.LOGGER.warn("Реплики: метку [{}] мод не знает — «{}» пока молчит", mark, lines);
            return null;
        }
        return new What(null, null, mark);
    }

    public static boolean know(Entity who2) {
        return Lines.know(Lines.name(who2));
    }

    public static boolean know(Identifier kind) {
        return !ABOUT_IT.getOrDefault(kind, List.of()).isEmpty();
    }

    public static boolean withMark(Identifier kind, Set<String> mark2) {
        for (SpokenLine r2 : ABOUT_IT.getOrDefault(kind, List.of())) {
            if (!r2.condition().containsAll(mark2)) continue;
            return true;
        }
        return false;
    }

    public static boolean withMark2(Identifier kind, String mark) {
        for (SpokenLine r2 : ABOUT_IT.getOrDefault(kind, List.of())) {
            if (!r2.condition().contains(mark)) continue;
            return true;
        }
        return false;
    }

    public static Phrase aboutIt(Entity who2, Met MET, Random lot) {
        return Lines.aboutIt(Lines.name(who2), who2, MET, lot);
    }

    public static Phrase aboutIt(Identifier kind, Entity who2, Met MET, Random lot) {
        return Lines.aboutIt(kind, who2, MET, lot, Set.of());
    }

    public static Phrase aboutIt(Identifier kind, Entity who2, Met MET, Random lot, Set<String> exists) {
        return Lines.aboutIt(kind, who2, MET, lot, exists, Set.of());
    }

    public static Phrase aboutIt(Identifier kind, Entity who2, Met MET, Random lot, Set<String> exists, Set<String> need) {
        BoryaEntity borya;
        ArrayList<SpokenLine> may = new ArrayList<SpokenLine>();
        for (SpokenLine r22 : ABOUT_IT.getOrDefault(kind, List.of())) {
            if (!r22.condition().containsAll(need) || !Lines.done(r22, kind, who2, MET, exists)) continue;
            may.add(r22);
        }
        if (may.isEmpty()) {
            return new Phrase(List.of(), Lines.gaze(kind), Lines.voice(kind));
        }
        if (who2 != null && may.stream().anyMatch(r2 -> r2.condition().contains(YOU_DAT)) && (!Lines.youNearby(who2) || who2 instanceof BoryaEntity && (borya = (BoryaEntity)who2).youDatNotSaw(null))) {
            ArrayList<SpokenLine> withoutYouDat = new ArrayList<SpokenLine>();
            for (SpokenLine r22 : may) {
                if (r22.condition().contains(YOU_DAT)) continue;
                withoutYouDat.add(r22);
            }
            if (!withoutYouDat.isEmpty()) {
                may = withoutYouDat;
            }
        }
        ArrayList<SpokenLine> firstTime = new ArrayList<SpokenLine>();
        boolean firstMet = MET.met2(kind) == 0;
        for (SpokenLine r3 : may) {
            if (!r3.condition().contains("впервые") && (!firstMet || !r3.condition().contains("первой"))) continue;
            firstTime.add(r3);
        }
        if (!firstTime.isEmpty()) {
            may = firstTime;
        }
        Set<String> was = MET.deck(kind);
        ArrayList<SpokenLine> fresh = new ArrayList<SpokenLine>();
        for (SpokenLine line : may) {
            if (was.contains(line.text())) continue;
            fresh.add(line);
        }
        if (fresh.isEmpty()) {
            was.clear();
            String pastTense = MET.pastTense(kind);
            for (SpokenLine r5 : may) {
                if (r5.text().equals(pastTense)) continue;
                fresh.add(r5);
            }
            if (fresh.isEmpty()) {
                fresh.addAll(may);
            }
        }
        SpokenLine chosen = (SpokenLine)fresh.get(lot.nextInt(fresh.size()));
        String string = chosen.text();
        was.add(string);
        MET.pastTense(kind, string);
        if (chosen.condition().contains("один раз")) {
            MET.willSayTimeN(kind, string);
        }
        return Lines.withTake(chosen, kind);
    }

    public static List<Phrase> all(Identifier kind) {
        ArrayList<Phrase> all = new ArrayList<Phrase>();
        for (SpokenLine r2 : ABOUT_IT.getOrDefault(kind, List.of())) {
            all.add(Lines.withTake(r2, kind));
        }
        return all;
    }

    private static Phrase withTake(SpokenLine chosen, Identifier kind) {
        int gazeBeast = Lines.gaze(kind);
        String voiceBeast = Lines.voice(kind);
        String voiceWithBegan = VOICE_WITH_BEGAN.get(kind);
        ArrayList<Piece> piece2 = new ArrayList<Piece>();
        Map<String, List<String>> translated = new LinkedHashMap<>();
        for (Map.Entry<String, SpokenLine> translation : chosen.translations().entrySet()) {
            translated.put(translation.getKey(), Lines.englishText(chosen, translation.getValue()));
        }
        for (Part ch : chosen.parts()) {
            String voicePiece = ch.voice() != null ? ch.voice() : (piece2.isEmpty() && voiceWithBegan != null ? voiceWithBegan : voiceBeast);
            piece2.add(new Piece(ch.text(), ch.gaze() != null ? ch.gaze() : gazeBeast, voicePiece, ch.pause(), ch.blink2(), Lines.chunkTranslations(translated, piece2.size())));
        }
        HashSet<String> habits = new HashSet<String>(chosen.condition());
        habits.retainAll(HABITS);
        if (VEIN2.contains(kind)) {
            habits.add(VEIN);
        }
        return new Phrase(List.copyOf(piece2), gazeBeast, voiceBeast, Set.copyOf(habits));
    }

    /** Тексты одного куска на всех языках, где у реплики есть перевод. */
    private static Map<String, String> chunkTranslations(Map<String, List<String>> translated, int index) {
        Map<String, String> chunk = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> translation : translated.entrySet()) {
            chunk.put(translation.getKey(), translation.getValue().get(index));
        }
        return chunk;
    }

    /**
     * Текст перевода для каждого куска русской реплики.
     *
     * <p>Время, лицо и голос ведут русские куски, а перевод лишь подменяет текст. Предложений
     * в переводе обычно столько же, сколько по-русски. Если больше, лишние идут в последний кусок,
     * если меньше, у хвоста русской реплики текста перевода нет и он остаётся пустым.
     */
    private static List<String> englishText(SpokenLine russian, SpokenLine translation) {
        ArrayList<String> english = new ArrayList<String>();
        for (Part ch : translation.parts()) {
            if (ch.text().isEmpty()) continue;
            english.add(ch.text());
        }
        ArrayList<String> cameOut = new ArrayList<String>();
        int slot = 0;
        int slots = 0;
        for (Part ch : russian.parts()) {
            if (!ch.text().isEmpty()) {
                slots++;
            }
        }
        for (Part ch : russian.parts()) {
            if (ch.text().isEmpty()) {
                cameOut.add("");
                continue;
            }
            String text = "";
            if (slot < english.size()) {
                text = slot == slots - 1 ? String.join(" ", english.subList(slot, english.size())) : english.get(slot);
            }
            cameOut.add(text);
            slot++;
        }
        return cameOut;
    }

    public static Set<String> text(Identifier kind, String condition) {
        HashSet<String> all = new HashSet<String>();
        for (SpokenLine r2 : ABOUT_IT.getOrDefault(kind, List.of())) {
            if (!r2.condition().contains(condition)) continue;
            all.add(r2.text());
        }
        return all;
    }

    private static boolean done(SpokenLine r2, Identifier kind, Entity who2, Met MET, Set<String> exists) {
        int met2 = MET.met2(kind);
        Iterator<String> iterator = r2.condition().iterator();
        while (iterator.hasNext()) {
            boolean yes;
            String condition;
            if (yes = (switch (condition = iterator.next()) {
                case "нет других" -> {
                    if (!Lines.existsSuchSame(who2)) {
                        yield true;
                    }
                    yield false;
                }
                case "впервые" -> {
                    if (met2 == 0) {
                        yield true;
                    }
                    yield false;
                }
                case "уже видел" -> {
                    if (met2 > 0) {
                        yield true;
                    }
                    yield false;
                }
                case "один раз" -> {
                    if (!MET.willSayTimeN2(kind, r2.text())) {
                        yield true;
                    }
                    yield false;
                }
                case "есть шерсть" -> {
                    SheepEntity sheep;
                    if (who2 instanceof SheepEntity && !(sheep = (SheepEntity)who2).isSheared()) {
                        yield true;
                    }
                    yield false;
                }
                case "стриженая" -> {
                    SheepEntity sheep;
                    if (who2 instanceof SheepEntity && (sheep = (SheepEntity)who2).isSheared()) {
                        yield true;
                    }
                    yield false;
                }
                case "ручной" -> manual(who2);
                case "дикий" -> {
                    if (!Lines.manual(who2)) {
                        yield true;
                    }
                    yield false;
                }
                case "сидит" -> sid(who2);
                case "не сидит" -> {
                    if (!Lines.sid(who2)) {
                        yield true;
                    }
                    yield false;
                }
                case "с торговцем" -> withTrader(who2);
                case "без торговца" -> {
                    if (!Lines.withTrader(who2)) {
                        yield true;
                    }
                    yield false;
                }
                case "встречал торговца" -> {
                    if (MET.met2(TRADER) > 0) {
                        yield true;
                    }
                    yield false;
                }
                case "не встречал торговца" -> {
                    if (MET.met2(TRADER) == 0) {
                        yield true;
                    }
                    yield false;
                }
                case "пятится", "не моргает", YOU_DAT, ACTS_BRAVE, HID, UNDER_BED, ON_PREP_THING, VEIN, ON_PREP_RAILS -> true;
                case "близко", "рядом", "видел", "у реки", "есть кровать", "нет кровати", "есть укрытие", "под крышей", "не под крышей", "нарочно", "случайно" -> exists.contains(condition);
                case "первой" -> true;
                case "летает" -> flies(who2);
                case "висит" -> {
                    BatEntity mouse;
                    if (who2 instanceof BatEntity && (mouse = (BatEntity)who2).isRoosting()) {
                        yield true;
                    }
                    yield false;
                }
                case "в снегу" -> inSnow(who2);
                case "не в снегу" -> {
                    if (!Lines.inSnow(who2)) {
                        yield true;
                    }
                    yield false;
                }
                case "высоко" -> sunHeight(who2);
                case "полнолуние" -> {
                    if (who2.getEntityWorld().getMoonPhase() == 0) {
                        yield true;
                    }
                    yield false;
                }
                default -> SITUATION.contains(condition) && exists.contains(condition);
            })) continue;
            return false;
        }
        return true;
    }

    public static boolean manual(Entity who2) {
        HorseBaseEntity horse;
        if (who2 instanceof TameableEntity) {
            TameableEntity beast = (TameableEntity)who2;
            return beast.isTamed();
        }
        return who2 instanceof HorseBaseEntity && (horse = (HorseBaseEntity)who2).isTame();
    }

    private static boolean sid(Entity who2) {
        TameableEntity beast;
        return who2 instanceof TameableEntity && (beast = (TameableEntity)who2).isInSittingPose();
    }

    public static boolean afraid(Entity who2) {
        return AFRAID.contains(Lines.name(who2));
    }

    public static boolean afraid(Identifier kind) {
        return AFRAID.contains(kind);
    }

    public static boolean fromAfar(Entity who2) {
        return FROM_AFAR.containsKey(Lines.name(who2));
    }

    public static double fromAfarFar(Entity who2) {
        return FROM_AFAR.getOrDefault(Lines.name(who2), 0.0);
    }

    private static boolean flies(Entity who2) {
        BatEntity mouse;
        return who2 instanceof BatEntity && !(mouse = (BatEntity)who2).isRoosting();
    }

    private static boolean withTrader(Entity who2) {
        return !who2.getEntityWorld().getEntitiesByClass(WanderingTraderEntity.class, who2.getBoundingBox().expand(16.0), Entity::isAlive).isEmpty();
    }

    public static int priority(Entity who2) {
        return PRIORITY.getOrDefault(Lines.name(who2), 1);
    }

    public static int gaze(Identifier kind) {
        return GAZE.getOrDefault(kind, 6);
    }

    private static String voice(Identifier kind) {
        return VOICE.getOrDefault(kind, "спокойно");
    }

    private static boolean inSnow(Entity who2) {
        BlockPos where = who2.getBlockPos();
        return ((Biome)who2.getEntityWorld().getBiome(where)).getTemperature(where) < 0.15f;
    }

    private static boolean sunHeight(Entity who2) {
        return Math.cos(who2.getEntityWorld().getSkyAngleRadians(1.0f)) >= HEIGHT;
    }

    private static boolean existsSuchSame(Entity who2) {
        EntityType kind = who2.getType();
        return !who2.getEntityWorld().getOtherEntities(who2, who2.getBoundingBox().expand(16.0), nearby -> nearby.getType() == kind && nearby.isAlive()).isEmpty();
    }

    public static Identifier name(Entity who2) {
        Identifier kind = Registry.ENTITY_TYPE.getId(who2.getType());
        return GROUP.getOrDefault(kind, kind);
    }

    public static String called(Identifier kind) {
        return CALLED.getOrDefault(kind, kind.getPath());
    }

    public static Map<Identifier, String> beast() {
        return Collections.unmodifiableMap(CALLED);
    }

    public static boolean notBeast(Identifier kind) {
        return NOT_BEAST.contains(kind) || GIFT.contains(kind);
    }

    public static int howMany(Identifier kind) {
        return ABOUT_IT.getOrDefault(kind, List.of()).size();
    }

    public static EntityType<?> kind(Identifier name) {
        return Registry.ENTITY_TYPE.getOrEmpty(name).orElse(null);
    }

    static {
        WITH_NUMBER = Pattern.compile("^\\d+\\.\\s*(.*)$");
        PRIORITY_LINES = Pattern.compile("^приоритет\\s+(-?\\d+)$");
        GAZE_LINES = Pattern.compile("^взгляд\\s+(.+)$");
        VOICE_LINES = Pattern.compile("^голос\\s+(.+)$");
        GAZE2 = Map.ofEntries(Map.entry("удивление", 6), Map.entry("прищур", 3), Map.entry("испуг", 5), Map.entry("обычный", 0), Map.entry("сильный прищур", 7), Map.entry("вопрос", 8), Map.entry("радость", 9), Map.entry("не испугался", 10), Map.entry("злость", 11), Map.entry("грусть", 12), Map.entry("обида", 13), Map.entry("недовольный", 14), Map.entry("настороженный", 15), Map.entry("страх", 16));
        GAZE = new LinkedHashMap<Identifier, Integer>();
        VOICE = new LinkedHashMap<Identifier, String>();
        VOICE_WITH_BEGAN = new LinkedHashMap<Identifier, String>();
        GROUP = new LinkedHashMap<Identifier, Identifier>();
        GROUP_LINES = Pattern.compile("^группа\\s+([a-z0-9_]+)$");
        AFRAID = new HashSet<Identifier>();
        VEIN2 = new HashSet<Identifier>();
        FROM_AFAR = new LinkedHashMap<Identifier, Double>();
        FROM_AFAR_LINES = Pattern.compile("^издалека(?:\\s+(\\d+))?$");
        HEIGHT = Math.sin(Math.toRadians(60.0));
    }

    private record SpokenLine(String text, List<String> condition, List<Part> parts, Map<String, SpokenLine> translations) {
    }

    private record What(Integer gaze, String voice, String condition) {
    }

    private record Part(String text, Integer gaze, String voice, int pause, boolean blink2) {
    }

    public record Phrase(List<Piece> piece2, int gaze, String voice, Set<String> habits) {
        public Phrase(List<Piece> piece2, int gaze, String voice) {
            this(piece2, gaze, voice, Set.of());
        }

        public boolean empty() {
            return this.piece2.isEmpty();
        }

        public boolean backsAway() {
            return this.habits.contains("пятится");
        }

        public boolean notBlink() {
            return this.habits.contains("не моргает");
        }

        public boolean vein() {
            return this.habits.contains(Lines.VEIN);
        }

        public boolean youDat() {
            return this.habits.contains(Lines.YOU_DAT);
        }

        public boolean actsBrave() {
            return this.habits.contains(Lines.ACTS_BRAVE);
        }

        public boolean hid() {
            return this.habits.contains(Lines.HID);
        }

        public boolean underBed() {
            return this.habits.contains(Lines.UNDER_BED);
        }

        public boolean onPrepRails() {
            return this.habits.contains(Lines.ON_PREP_RAILS);
        }

        public boolean onPrepThing() {
            return this.habits.contains(Lines.ON_PREP_THING);
        }

        public Phrase tone(String gaze, String voice) {
            Integer faceSkin = gaze == null ? null : Lines.gaze(gaze);
            ArrayList<Piece> cameOut = new ArrayList<Piece>();
            for (Piece toward : this.piece2) {
                cameOut.add(new Piece(toward.text(), faceSkin != null ? faceSkin.intValue() : toward.gaze(), voice != null ? voice : toward.voice(), toward.pause(), toward.blink2(), toward.translations()));
            }
            return new Phrase(List.copyOf(cameOut), faceSkin != null ? faceSkin : this.gaze, voice != null ? voice : this.voice, this.habits);
        }

        public Phrase withoutFright() {
            ArrayList<Piece> quiet = new ArrayList<Piece>();
            for (Piece toward : this.piece2) {
                quiet.add(new Piece(toward.text(), toward.gaze() == 5 ? 15 : toward.gaze(), "урон".equals(toward.voice()) ? "ворчит" : toward.voice(), toward.pause(), toward.blink2(), toward.translations()));
            }
            return new Phrase(List.copyOf(quiet), this.gaze == 5 ? 15 : this.gaze, "урон".equals(this.voice) ? "ворчит" : this.voice, this.habits);
        }

        public Phrase putUnder(Map<String, String> word) {
            if (word.isEmpty()) {
                return this;
            }
            ArrayList<Piece> cameOut = new ArrayList<Piece>();
            for (Piece toward : this.piece2) {
                Map<String, String> translated = new LinkedHashMap<>();
                for (Map.Entry<String, String> translation : toward.translations().entrySet()) {
                    translated.put(translation.getKey(), Phrase.insert(translation.getValue(), word, translation.getKey()));
                }
                cameOut.add(toward.withText(Phrase.insert(toward.text(), word, null), translated));
            }
            return new Phrase(List.copyOf(cameOut), this.gaze, this.voice, this.habits);
        }

        /**
         * Подставить слова в метки {@code {где}}. В переводах ({@code lang} — код языка, {@code null} —
         * русский текст) метки названы по-английски ({@code {where}}), а сами слова берутся из словаря
         * {@code ui_<код>.json} с запасным английским: русское слово из кода остаётся ключом, как и
         * у остальных строк интерфейса. Артикль a/an правится только в английском.
         */
        private static String insert(String text, Map<String, String> word, String lang) {
            boolean translated = lang != null;
            String tr = text;
            for (Map.Entry<String, String> with : word.entrySet()) {
                String mark = "{" + (translated ? ENGLISH_MARK.getOrDefault(with.getKey(), with.getKey()) : with.getKey()) + "}";
                int i;
                while ((i = tr.indexOf(mark)) >= 0) {
                    String to = tr.substring(0, i).stripTrailing();
                    boolean withBIG = to.isEmpty() || to.endsWith(".") || to.endsWith("!") || to.endsWith("?");
                    String word2 = translated ? Language.translate(lang, with.getValue()) : with.getValue();
                    if (withBIG && !word2.isEmpty()) {
                        word2 = Character.toUpperCase(word2.charAt(0)) + word2.substring(1);
                    }
                    String BEFORE = tr.substring(0, i);
                    if (Language.FALLBACK.equals(lang) && !word2.isEmpty() && "aeiouAEIOU".indexOf(word2.charAt(0)) >= 0) {
                        BEFORE = BEFORE.replaceFirst("(^|[^A-Za-z])([Aa]) $", "$1$2n ");
                    }
                    tr = BEFORE + word2 + tr.substring(i + mark.length());
                }
            }
            return tr;
        }

        public String text() {
            StringBuilder all = new StringBuilder();
            for (Piece toward : this.piece2) {
                all.append(all.isEmpty() ? "" : " ").append(toward.word2());
            }
            return all.toString();
        }

        public int gazeBegan() {
            return this.piece2.isEmpty() ? this.gaze : this.piece2.get(0).gaze();
        }

        public int gazePiece(int with) {
            return with < 0 || with >= this.piece2.size() ? this.gaze : this.piece2.get(with).gaze();
        }

        public float runThrough(int with) {
            if (with < 0 || with >= this.piece2.size()) {
                return 0.0f;
            }
            int faceSkin = this.piece2.get(with).gaze();
            int tick2 = 0;
            for (int i = with; i < this.piece2.size() && this.piece2.get(i).gaze() == faceSkin; ++i) {
                tick2 += Bubble.hang(this.piece2.get(i));
            }
            return (float)tick2 / 20.0f;
        }

        public float hold(int with) {
            if (with < 0 || with >= this.piece2.size()) {
                return 0.0f;
            }
            int faceSkin = this.piece2.get(with).gaze();
            int tick2 = 0;
            for (int i = with; i < this.piece2.size() && this.piece2.get(i).gaze() == faceSkin; ++i) {
                tick2 += Bubble.hang(this.piece2.get(i)) + this.piece2.get(i).pause();
            }
            return (float)tick2 / 20.0f;
        }

        public float lasts() {
            int tick2 = 0;
            for (Piece toward : this.piece2) {
                tick2 += Bubble.hang(toward) + toward.pause();
            }
            return (float)tick2 / 20.0f;
        }
    }

    /**
     * Кусок реплики. {@code translations} — тот же кусок на других языках (код языка мода → текст);
     * пусто, если перевода нет (динамический текст, нет файла перевода). Сервер всегда работает
     * с {@code текст} (русским), а какой показать, решает клиент по языку своего игрока.
     */
    public record Piece(String text, int gaze, String voice, int pause, boolean blink2, Map<String, String> translations) {
        public Piece(String text, int gaze, String voice) {
            this(text, gaze, voice, 0, false, Map.of());
        }

        public Piece(String text, int gaze, String voice, int pause) {
            this(text, gaze, voice, pause, false, Map.of());
        }

        public Piece(String text, int gaze, String voice, int pause, boolean blink2) {
            this(text, gaze, voice, pause, blink2, Map.of());
        }

        /** Тот же кусок по-английски или {@code null}, если английского перевода нет. */
        public String english() {
            return this.translations.get(Language.FALLBACK);
        }

        /** Тот же кусок с другим текстом и его переводами. */
        Piece withText(String newName, Map<String, String> newTranslations) {
            return new Piece(newName, this.gaze, this.voice, this.pause, this.blink2, newTranslations);
        }

        /** Что увидит игрок с локалью {@code locale}: свой перевод, иначе английский, иначе русский. */
        public String textFor(String locale) {
            return Bubble.pick(this.text, this.translations, locale);
        }

        public boolean purr() {
            return this.text.isEmpty() && Lines.PURR.equals(this.voice);
        }

        String word2() {
            return this.purr() ? Lines.PURR_WORD : this.text;
        }
    }
}


package net.donila.friend.wheel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.recovery.RecoveryModule;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.entity.Appearance;
import net.donila.friend.glow.ActiveSearch;
import net.donila.friend.glow.TrackPayload;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.okno.BoryaWindowServer;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Wood;
import net.donila.friend.task.LeadHome;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.OreForYou;
import net.donila.friend.task.OwnMine;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Request;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public final class Wheel {
    public static final String GO = "иди";
    public static final String NOT_MOVE = "не_ходи";
    public static final String HOME2 = "домой";
    public static final String LEAD_HOME = "вести_домой";
    public static final String STOP_GUIDING = "хватит_вести";
    public static final String OUR_HOME = "наш_дом";
    public static final String BED = "кровать";
    private static final int CRAFTING_TABLE_RADIUS = 20;
    private static final float HOME_HALF_WIDTH = 10.0F;
    private static final String[] HOME_RECOGNIZED = new String[]{
        "Ага, понял. Значит, тут наш дом.",
        "Запомнил. Теперь буду знать, куда всё таскать.",
        "О, наконец-то. Тут наш дом, ясно.",
        "Хорошо, запомнил. Дом тут.",
        "Ладно, понял. Буду считать это нашим домом."
    };
    private static final String[] WALLLESS_HOME = new String[]{
        "Как так? Вообще что это значит? Тут же даже стен нет...",
        "Дом? А стены где? Ну... ладно, запомнил.",
        "Вообще что это значит... Верстак в поле — и это дом? Ладно, пусть будет.",
        "Как так-то, ни стен, ни крыши... Но раз ты сказал дом — значит дом.",
        "Серьёзно? Вот это — наш дом? Ну ок, буду носить сюда.",
        "Я стен не вижу, если честно. Но ладно, запомнил где верстак."
    };
    public static final String WOKE_HIM = "разбудить";
    public static final String TREE = "дерево";
    public static final String FOOD = "еды";
    public static final String HELP_BED = "грядки";
    public static final String HELP_BEAST = "звери";
    public static final String CONDUCT = "провожу";
    public static final String NOT_CONDUCT = "не_провожу";
    public static final String MINE_I_WILL_GO = "шахта_пошли";
    public static final String MINE_NO = "шахта_нет";
    public static final String GIVING_ORE = "отдай_руду";
    public static final String IN_MINE = "в_шахту";
    public static final String INTERACTION = "Действие…";
    public static final String ASKED = "Поручения…";
    public static final String HOME_FOLDER = "Дом…";
    public static final double WOKE_HIM_NEARBY = 4.0;
    public static final double BORYA_FAR = 128.0;
    public static final double HAND = 6.0;
    static final String SHOW_PLACE = "Сначала покажи место";
    public static final String CRAFTING_TABLE_SHOW = "верстак_покажу";
    public static final String CRAFTING_TABLE_WHERE_WANTED = "верстак_где_хочешь";
    public static final String FOR_NOW_SO = "снаряжение_пока";
    public static final String FOOD_NO = "еда_нет";
    public static final String THIS_YOU_DAT = "это_тебе";
    public static final String GRIP = "дрова_хватит";
    public static final String HAND2 = "дрова_руками";
    public static final String MAY = "дрова_можно";
    public static final String CANNOT = "дрова_нельзя";
    public static final String GIVING = "дрова_отдай";
    public static final String LET = "дрова_пусть";
    public static final String NOT_MUST = "дрова_не_надо";
    static final String IN_MINE_ALREADY = "Боря и так уже это делает";
    static final String IN_MINE_AFTER_RAIN = "Пойдёт после дождя";
    static final String IN_MINE_WOUNDED = "Боря ранен";
    static final String FOOD_ALREADY = "Боря и так уже это делает";
    private static final String CONDUCT_ANSWER = "Сначала ответь Боре";
    static final String MINE_LOCKED = "Сначала выйдите из шахты";
    static final String FAR_OFF_FROM_HOME = "Сначала вернитесь к дому";
    static final long REQUEST_WORD_AFTER = 3600L;
    static final String[] REQUEST_WORD_EARLY = new String[]{
        "Сначала сам хоть что-нибудь сделай",
        "Только пришёл, а уже просишь?",
        "Пару минут поиграй сам",
        "Начни сам, просьбы подождут",
        "Боря пока посмотрит, как ты сам",
        "Ты тут главный, вот и начни",
        "Руки есть? Вот и начни",
        "Сначала покажи, как ты умеешь",
        "Сначала докажи, что ты не лентяй",
        "Хоть пару минут без просьб",
        "Сначала ты, потом Боря"
    };
    public static boolean firstMinuteOnPrepWall;
    private static final boolean ON_PREP_WALL = System.getProperty("fabric-api.gametest") != null;
    static final String DEEPER_IN_MINE = "Мы глубоко в шахте";

    private Wheel() {
    }

    public static BoryaEntity nearest2(ServerPlayer player) {
        return player.serverLevel()
            .getEntities(ModEntities.BORYA, b -> b.isAlive() && b.distanceToSqr(player) <= 16384.0)
            .stream()
            .min(Comparator.comparingDouble(player::distanceToSqr))
            .orElse(null);
    }

    public static BlockPos bed(ServerPlayer player, long look) {
        if (look == Long.MIN_VALUE) {
            return null;
        }

        BlockPos where = BlockPos.of(look);
        ServerLevel world3 = player.serverLevel();
        if (world3.isLoaded(where) && !(player.getEyePosition().distanceTo(where.getCenter()) > 6.0)) {
            BlockState s = world3.getBlockState(where);
            if (!(s.getBlock() instanceof BedBlock)) {
                return null;
            } else {
                return s.getValue(BedBlock.PART) == BedPart.HEAD ? where : where.relative((Direction)s.getValue(BedBlock.FACING));
            }
        } else {
            return null;
        }
    }

    public static List<WheelShow.Answer> answer(ServerPlayer player, BoryaEntity borya, BlockPos bed) {
        List<WheelShow.Answer> answer = new ArrayList<>();
        if (borya.perished()) {
            String cannot = RecoveryModule.revivalBlock(player);
            if (cannot.isEmpty()) {
                cannot = player.distanceTo(borya) > 4.5
                    ? "Подойди к нему"
                    : (!player.getAbilities().instabuild && player.getHealth() <= 2.0F ? "Нужно больше 1 сердца" : "");
            }
            answer.add(new WheelShow.Answer("оживить", "Воскресить", cannot.isEmpty(), cannot));
            return answer;
        }
        String wait = wait(borya);
        net.donila.friend.module.AeronauticsModule.Offer ship = net.donila.friend.module.AeronauticsModule.offer(borya, player);
        if (ship != null) {
            answer.add(new WheelShow.Answer("поехали", "Поехали со мной", ship.may(), ship.why(), INTERACTION));
        }
        if (net.donila.friend.module.AeronauticsModule.riding(borya)) {
            answer.add(new WheelShow.Answer("слезь", "Встань", true, "", INTERACTION));
        }
        if (borya.switched("ходить за мной")) {
            boolean locked = borya.mine().locked();
            boolean far = borya.behindMeFar();
            if (far) {
                boolean sleep = borya.isSleeping();
                boolean FAINT = borya.inFaint();
                boolean WALLED = borya.walled() != null;
                answer.add(
                    new WheelShow.Answer(
                        "домой",
                        "Иди домой",
                        !locked && !sleep && !FAINT && !WALLED && wait.isEmpty(),
                        locked ? "Сначала выйдите из шахты" : (WALLED ? "Боря замурован" : (FAINT ? "Боря в обмороке" : (sleep ? "Боря спит" : wait))),
                        INTERACTION
                    )
                );
            } else {
                answer.add(
                    new WheelShow.Answer("не_ходи", "Можешь не ходить за мной", !locked && wait.isEmpty(), locked ? "Сначала выйдите из шахты" : wait, INTERACTION)
                );
            }
        } else if (!Appearance.firstBottom(borya.level())) {
            boolean sleep = borya.isSleeping();
            boolean FAINT = borya.inFaint();
            boolean refused = Tiredness.rested(borya) && borya.tired().refusalBehindMe() && Sleep.existsWhereLieDown(borya);
            boolean angry = borya.angry() && borya.angryRefusal();
            boolean conduct = borya.conduct() == BoryaEntity.SeeOff.CONDUCT;
            boolean asked3 = !wait.isEmpty();
            boolean WALLED = borya.walled() != null;
            answer.add(
                new WheelShow.Answer(
                    "иди",
                    "Иди за мной",
                    !sleep && !FAINT && !refused && !angry && !conduct && !asked3 && !WALLED,
                    WALLED
                        ? "Боря замурован"
                        : (
                            FAINT
                                ? "Боря в обмороке"
                                : (sleep ? "Боря спит" : (angry ? "Боря злится" : (refused ? "Боря без сил" : (conduct ? "Боря и так рядом" : wait))))
                        ),
                    INTERACTION
                )
            );
        }

        if (borya.guidingHome()) {
            answer.add(new WheelShow.Answer(STOP_GUIDING, "Хватит вести", true, ""));
        } else {
            HomeMemory.Home homeTarget = LeadHome.homeTarget(borya);
            if (homeTarget != null) {
                boolean farOffFromHome = Math.hypot(player.getX() - homeTarget.x(), player.getZ() - homeTarget.z()) > 16.0
                    || !WalkerEntity.choice(player.level(), player.blockPosition());
                if (farOffFromHome) {
                    boolean sleep = borya.isSleeping();
                    boolean FAINT = borya.inFaint();
                    boolean WALLED = borya.walled() != null;
                    answer.add(
                        new WheelShow.Answer(
                            LEAD_HOME,
                            "Выведи нас домой",
                            !sleep && !FAINT && !WALLED && wait.isEmpty(),
                            WALLED ? "Боря замурован" : (FAINT ? "Боря в обмороке" : (sleep ? "Боря спит" : wait)),
                            INTERACTION
                        )
                    );
                }
            }
        }

        if (borya.ownMine().inTrip()) {
            OwnMine.Expedition trip = borya.ownMine().trip();
            if (trip != null && trip.step2 != OwnMine.Step.FROM_GIVE && trip.step2 != OwnMine.Step.AT_MET) {
                answer.add(new WheelShow.Answer("шахта_хватит", "Хватит копать", true, ""));
            }
        } else if (borya.ownMine().awaitingPickaxe()) {
            answer.add(new WheelShow.Answer("шахта_отмена_кирки", "Не надо за алмазами", true, ""));
        } else if (borya.ownMine().waitRain()) {
            answer.add(new WheelShow.Answer("шахта_отмена_дождя", "Не надо в шахту", true, ""));
        } else if (borya.ownMine().requestingTorches()) {
            boolean hasTorches = player.getInventory().countItem(net.minecraft.world.item.Items.TORCH) > 0;
            answer.add(new WheelShow.Answer("шахта_факелы_дам", "Держи факелы", hasTorches, hasTorches ? "" : "У тебя нет факелов"));
            answer.add(new WheelShow.Answer("шахта_факелы_нет", "Нет факелов", true, ""));
        }

        if (Pickaxe.can() && borya.mine().locked()) {
            boolean exists = !borya.pickaxe().own2(borya).isEmpty();
            boolean sleep = borya.isSleeping();
            boolean FAINT = borya.inFaint();
            answer.add(
                new WheelShow.Answer(
                    "отдай_руду",
                    "Отдай мне руду",
                    exists && !sleep && !FAINT && wait.isEmpty(),
                    FAINT ? "Боря в обмороке" : (sleep ? "Боря спит" : (!exists ? "У Бори нет руды" : wait)),
                    INTERACTION
                )
            );
        }

        if (borya.isSleeping()) {
            String cannot = player.distanceTo(borya) > 4.0 ? "Подойди к нему" : wait;
            answer.add(new WheelShow.Answer("разбудить", "Разбудить Борю", cannot.isEmpty(), cannot, INTERACTION));
        }

        if (bed != null) {
            HomeMemory.Home home = borya.home().home();
            String cannot = "";
            boolean nearHome = home != null
                && Math.hypot(bed.getX() + 0.5 - home.x(), bed.getZ() + 0.5 - home.z()) <= 28.0;
            if (home == null) {
                cannot = "Дома нет";
            } else if (!BoryaBed.inHome(home, bed) && !nearHome) {
                cannot = "Кровать не в доме";
            } else if (bed.equals(borya.bed().where())) {
                cannot = "Она и так его";
            } else {
                cannot = wait;
            }

            answer.add(new WheelShow.Answer("кровать", "Это твоя кровать", cannot.isEmpty(), cannot, HOME_FOLDER));
        }

        HomeMemory.Question homeQuestion = borya.home().question(player.serverLevel().getGameTime());
        if (homeQuestion != HomeMemory.Question.NO) {
            boolean relocation = homeQuestion == HomeMemory.Question.MOVE_HOUSE;
            answer.add(new WheelShow.Answer("дом_да", relocation ? "Да, теперь живём тут" : "Насовсем, это наш дом", true, ""));
            answer.add(new WheelShow.Answer("дом_времянка", relocation ? "Нет, это времянка" : "Просто времянка", true, ""));
        } else {
            BlockPos craftingTable = craftingTableNearby(player);
            if (craftingTable != null) {
                HomeMemory.Home currentHome = borya.home().primaryHome();
                boolean alreadyHome = currentHome != null
                    && BoryaBed.inHome(currentHome, craftingTable)
                    && BoryaBed.inHome(currentHome, player.blockPosition())
                    && (bed == null || BoryaBed.inHome(currentHome, bed));
                if (!alreadyHome) {
                    answer.add(new WheelShow.Answer("наш_дом", "Это наш дом", wait.isEmpty(), wait, HOME_FOLDER));
                }
            }
        }

        int skillPoints = (BoryaProgress.existsOnPrepWhatSpend() ? BoryaProgress.points() : 0)
            + (FightProgress.existsOnPrepWhatSpend() ? FightProgress.points() : 0)
            + (MineProgress.existsOnPrepWhatSpend() ? MineProgress.points() : 0)
            + (BranchPoints.existsOnPrepWhatSpend(OpenSkills.GARDEN) ? BranchPoints.points(OpenSkills.GARDEN) : 0)
            + (BranchPoints.existsOnPrepWhatSpend(OpenSkills.HERD) ? BranchPoints.points(OpenSkills.HERD) : 0);
        answer.add(new WheelShow.Answer("навыки", skillText(player, skillPoints), true, ""));

        String iWillGo = borya.home().home() != null ? "Провожу" : "Пошли";
        if (net.donila.friend.module.pingwheel.PingWheelModule.hasOreOffer(borya, player)) {
            answer.add(new WheelShow.Answer("pingwheel_ore_yes", net.donila.friend.talk.PlayerLanguage.tr(player, "Пойдём к руде"), true, ""));
            answer.add(new WheelShow.Answer("pingwheel_ore_no", net.donila.friend.talk.PlayerLanguage.tr(player, "Пропустим руду"), true, ""));
        }
        if (borya.mine().waitAnswer()) {
            answer.add(new WheelShow.Answer("шахта_пошли", "Пошли", true, ""));
            answer.add(new WheelShow.Answer("шахта_нет", "Нет", true, ""));
        }

        if (borya.conduct() == BoryaEntity.SeeOff.ASKED) {
            answer.add(new WheelShow.Answer("провожу", iWillGo, true, ""));
            answer.add(new WheelShow.Answer("не_провожу", "Нет", true, ""));
        } else if (Foe.inBurrow(borya) && player.level().isNight() && player.distanceTo(borya) <= 6.0) {
            answer.add(new WheelShow.Answer("провожу", iWillGo, wait.isEmpty(), wait));
        }

        if (borya.gear().wait2()) {
            answer.add(new WheelShow.Answer("снаряжение_пока", borya.gear().waitArmor() ? "Пока так" : "Пока кулаками", true, ""));
        }

        if (borya.hunger().waitAnswer()) {
            answer.add(new WheelShow.Answer("еда_нет", "Нет", true, ""));
        }

        if (borya.stockTree().waitYourAnswer()) {
            answer.add(new WheelShow.Answer("верстак_покажу", "Сейчас покажу", true, ""));
            answer.add(new WheelShow.Answer("верстак_где_хочешь", "Ставь где хочешь", true, ""));
        }

        if (borya.throwName2().trashNearby(player, borya)) {
            answer.add(new WheelShow.Answer("это_тебе", "Это тебе", wait.isEmpty(), wait, INTERACTION));
        }

        firewood(borya, answer, wait);
        RecoveryModule.answers(player, borya, answer);
        return answer;
    }

    static String wait(BoryaEntity borya) {
        return waitAnswer(borya) ? "Сначала ответь Боре" : (borya.stockTree().showWait() ? "Сначала покажи место" : "");
    }

    public static boolean waitAnswer(BoryaEntity borya) {
        Request r2 = borya.firewood();
        if (r2 != null && !r2.question.isEmpty() && r2.answer.isEmpty() && r2.waitTo > 0L && borya.level().getGameTime() >= r2.waitTo) {
            r2.question = "";
            r2.waitTo = -1L;
        }
        return borya.conduct() == BoryaEntity.SeeOff.ASKED
            || r2 != null && !r2.question.isEmpty() && r2.answer.isEmpty()
            || borya.gear().wait2()
            || borya.hunger().waitAnswer()
            || borya.mine().waitAnswer()
            || borya.stockTree().waitYourAnswer();
    }

    private static void firewood(BoryaEntity borya, List<WheelShow.Answer> answer, String wait) {
        Request r2 = borya.firewood();
        if (r2 != null && r2.go2() && !r2.oneself) {
            answer.add(
                new WheelShow.Answer(
                    "дерево",
                    "Добудь дерева",
                    !r2.alreadySay && wait.isEmpty(),
                    r2.alreadySay ? "Отстань от Бори, он и так уже это делает" : wait,
                    "Поручения…"
                )
            );
            answer.add(r2.help ? new WheelShow.Answer("дрова_не_надо", "Не надо", true, "") : new WheelShow.Answer("дрова_хватит", "Хватит", true, ""));
            if ("топор".equals(r2.question)) {
                answer.add(new WheelShow.Answer("дрова_руками", "Руби руками", true, ""));
            }

            if ("твоё".equals(r2.question)) {
                answer.add(new WheelShow.Answer("дрова_можно", "Можно рубить", true, ""));
                answer.add(new WheelShow.Answer("дрова_нельзя", "Не трогай", true, ""));
            }

            inMine(borya, answer, conduct(borya), wait);
            household(borya, answer, conduct(borya), wait);
        } else {
            String refusal = borya.firewoodRefusal();
            String conduct = conduct(borya);
            String cannot = !early(borya, 0).isEmpty()
                ? early(borya, 0)
                : (
                    !conduct.isEmpty()
                        ? conduct
                        : (
                            borya.mine().deeper(borya)
                                ? "Мы глубоко в шахте"
                                : (
                                    borya.mine().locked()
                                        ? "Сначала выйдите из шахты"
                                        : (
                                            borya.walled() != null
                                                ? "Боря замурован"
                                                : (
                                                    borya.inFaint()
                                                        ? "Боря в обмороке"
                                                        : (
                                                            borya.isSleeping()
                                                                ? "Боря спит"
                                                                : (
                                                                    borya.angry() && borya.angryRefusal()
                                                                        ? "Боря злится"
                                                                        : (
                                                                            "дождь".equals(refusal)
                                                                                ? "Идёт дождь"
                                                                                : ("устал".equals(refusal) ? "Боря устал" : wait)
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                );
            int tier = Axes.tierBy(borya);
            if (cannot.isEmpty() && tier >= 4) {
                for (int howMany : tier >= 5 ? new int[]{16, 32, 64, 128} : new int[]{16, 32, 64}) {
                    answer.add(new WheelShow.Answer("дерево:" + howMany, String.valueOf(howMany), true, "", "Поручения…/Добудь дерева"));
                }

                answer.add(food2(borya, conduct, wait));
                inMine(borya, answer, conduct, wait);
                household(borya, answer, conduct, wait);
            } else {
                answer.add(new WheelShow.Answer("дерево", "Добудь дерева", cannot.isEmpty(), cannot, "Поручения…"));
                answer.add(food2(borya, conduct, wait));
                inMine(borya, answer, conduct, wait);
                household(borya, answer, conduct, wait);
            }
        }
    }

    private static void household(BoryaEntity borya, List<WheelShow.Answer> answer, String conduct, String wait) {
        String occupied = !conduct.isEmpty()
            ? conduct
            : (borya.walled() != null
                ? "Боря замурован"
                : (borya.inFaint()
                    ? "Боря в обмороке"
                    : (borya.isSleeping()
                        ? "Боря спит"
                        : (borya.angry() && borya.angryRefusal() ? "Боря злится" : wait))));
        String cannotGardenBeds = !OpenSkills.garden() ? "Открой навык «Грядки»" : occupied;
        String cannotBeast = !OpenSkills.husbandry() ? "Открой навык «Звери»" : occupied;
        answer.add(new WheelShow.Answer(HELP_BED, "Поработай на грядках", cannotGardenBeds.isEmpty(), cannotGardenBeds, ASKED));
        answer.add(new WheelShow.Answer(HELP_BEAST, "Покорми зверей", cannotBeast.isEmpty(), cannotBeast, ASKED));
    }

    private static void inMine(BoryaEntity borya, List<WheelShow.Answer> answer, String conduct, String wait) {
        if (MineProgress.take("сам")) {
            String cannot = !conduct.isEmpty() ? conduct : inMineCannot(borya);
            if (cannot.isEmpty()) {
                cannot = borya.ownMine().waitRain() ? "Пойдёт после дождя" : wait;
            }

            if (cannot.isEmpty()) {
                String folder = "Поручения…/Сходи в шахту";
                answer.add(new WheelShow.Answer("в_шахту:все", "За разной рудой", true, "", folder));
                answer.add(new WheelShow.Answer("в_шахту:верх", "За углём и железом", true, "", folder));
                String cannotMineDiamonds = "";
                if (Pickaxe.tierPickaxe() < 3) {
                    cannotMineDiamonds = "Нужен навык железной кирки";
                } else if (!OwnMine.hasDiamondMiningPick(borya) && !OwnMine.canCraftIronPickaxe(borya)) {
                    cannotMineDiamonds = "Нужна железная кирка или 3 слитка дома";
                }
                answer.add(new WheelShow.Answer("в_шахту:алмазы", "За алмазами", cannotMineDiamonds.isEmpty(), cannotMineDiamonds, folder));
            } else {
                answer.add(new WheelShow.Answer("в_шахту", "Сходи в шахту", false, cannot, "Поручения…"));
            }
        }
    }

    public static String inMineCannot(BoryaEntity borya) {
        String conduct = conduct(borya);
        return !conduct.isEmpty()
            ? conduct
            : (
                borya.mine().locked()
                    ? "Сначала выйдите из шахты"
                    : (
                        borya.walled() != null
                            ? "Боря замурован"
                            : (
                                borya.inFaint()
                                    ? "Боря в обмороке"
                                    : (
                                        borya.isSleeping()
                                            ? "Боря спит"
                                            : (
                                                borya.angry()
                                                    ? "Боря злится"
                                                    : (
                                                        borya.ownMine().inTrip()
                                                            ? "Боря и так уже это делает"
                                                            : (
                                                                !borya.existsPickaxe()
                                                                    ? "У Бори нет кирки"
                                                                    : (
                                                                        Tiredness.tired(borya)
                                                                            ? "Боря устал"
                                                                            : (borya.getHealth() <= borya.getMaxHealth() / 2.0F ? "Боря ранен" : "")
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            );
    }

    private static boolean inMineBegan(ServerPlayer player, BoryaEntity borya, OwnMine.Goal goals2) {
        ServerLevel world3 = player.serverLevel();
        if (goals2 == OwnMine.Goal.DIAMOND && !OwnMine.hasDiamondMiningPick(borya)) {
            if (OwnMine.canCraftIronPickaxe(borya)) {
                borya.flip("ходить за мной", false);
                borya.ownMine().waitForPickaxe(player.getUUID(), world3.getGameTime(), goals2);
                borya.bubble().say2("Сейчас сделаю железную кирку и пойду за алмазами!");
                McFriend.LOGGER.info("Боря: колесо — «За алмазами» без железной кирки, но дома/в сумке есть слитки: скрафчу и пойду");
                return true;
            }
            borya.bubble().say2("Для алмазов нужна железная кирка или хотя бы 3 слитка железа дома.");
            return true;
        }
        if (Wood.rain(world3, borya)) {
            borya.ownMine().afterRain(player.getUUID(), world3.getGameTime(), goals2);
            borya.answer2(Lines.SELF_IN_MINE_AFTER_RAIN, player);
            McFriend.LOGGER.info("Боря: колесо — «Сходи в шахту» в дождь: подожду и пойду сам, когда кончится");
            return true;
        } else if (!OwnMine.prepareTorchesFromBag(borya)) {
            BlockPos chest = OwnMine.findTorchChest(borya);
            if (chest != null) {
                borya.ownMine().fetchTorches(player.getUUID(), world3.getGameTime(), chest, goals2);
                borya.bubble().say2("Сейчас возьму факелы из сундука и пойду в шахту!");
                McFriend.LOGGER.info("Боря: колесо — иду к сундуку {} за факелами перед шахтой", chest.toShortString());
                return true;
            }
            if (player.distanceTo(borya) <= 24.0) {
                borya.ownMine().requestTorches(borya, player, goals2);
                return true;
            }
            inMineIWillGo(borya, player.getUUID(), world3.getGameTime(), goals2);
            borya.answer2(Lines.SELF_IN_MINE_GO, player);
            return true;
        } else {
            inMineIWillGo(borya, player.getUUID(), world3.getGameTime(), goals2);
            borya.answer2(Lines.SELF_IN_MINE_GO, player);
            return true;
        }
    }

    public static void inMineIWillGo(BoryaEntity borya, UUID whose, long now2) {
        inMineIWillGo(borya, whose, now2, OwnMine.Goal.ALL);
    }

    public static void inMineIWillGo(BoryaEntity borya, UUID whose, long now2, OwnMine.Goal goals2) {
        boolean behindMe = borya.switched("ходить за мной");
        if (behindMe) {
            borya.flip("ходить за мной", false);
        }

        OwnMine sh = borya.ownMine();
        if (sh.exists()) {
            double to = Math.hypot(sh.entrance().getX() + 0.5 - borya.getX(), sh.entrance().getZ() + 0.5 - borya.getZ());
            if (to > 200.0) {
                McFriend.LOGGER.info("Боря: своя шахта осталась далеко ({} бл, вход {}): выкопаю новую", (int)to, sh.entrance().toShortString());
                sh.forgets();
            }
        }

        int norm = OwnMine.norm(MineProgress.levelN(), MineProgress.LAST);
        sh.began2(whose, now2, norm, behindMe, goals2);
        McFriend.LOGGER.info("Боря: колесо — «Сходи в шахту» ({}): норма {} блоков руды, своя шахта {}", goals2, norm, sh.exists() ? "есть" : "ещё не выкопана");
    }

    private static WheelShow.Answer food2(BoryaEntity borya, String conduct, String wait) {
        String cannot = !early(borya, 1).isEmpty()
            ? early(borya, 1)
            : (
                !conduct.isEmpty()
                    ? conduct
                    : (
                        borya.mine().deeper(borya)
                            ? "Мы глубоко в шахте"
                            : (
                                borya.mine().locked()
                                    ? "Сначала выйдите из шахты"
                                    : (
                                        borya.walled() != null
                                            ? "Боря замурован"
                                            : (
                                                borya.inFaint()
                                                    ? "Боря в обмороке"
                                                    : (
                                                        borya.isSleeping()
                                                            ? "Боря спит"
                                                            : (
                                                                borya.angry() && borya.angryRefusal()
                                                                    ? "Боря злится"
                                                                    : (
                                                                        "дождь".equals(borya.foodRefusal())
                                                                            ? "Идёт дождь"
                                                                            : (
                                                                                "устал".equals(borya.foodRefusal())
                                                                                    ? "Боря устал"
                                                                                    : (borya.foundFood() != null ? "Боря и так уже это делает" : wait)
                                                                            )
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            );
        return new WheelShow.Answer("еды", "Найди еды", cannot.isEmpty(), cannot, "Поручения…");
    }

    private static String conduct(BoryaEntity borya) {
        return borya.conduct() != BoryaEntity.SeeOff.ASKED && !borya.mine().waitAnswer()
            ? (borya.conduct() == BoryaEntity.SeeOff.CONDUCT ? "Сначала проводи Борю" : "")
            : "Сначала ответь Боре";
    }

    static String early(BoryaEntity borya, int which) {
        return (!ON_PREP_WALL || firstMinuteOnPrepWall) && borya.level() instanceof ServerLevel world3 && world3.getGameTime() < 3600L ? signature(world3.getSeed(), which) : "";
    }

    public static String signature(long GRAIN, int which) {
        return REQUEST_WORD_EARLY[Math.floorMod(Long.hashCode(GRAIN) + which, REQUEST_WORD_EARLY.length)];
    }

    private static boolean firewoodBegan(ServerPlayer player, BoryaEntity borya, int choice) {
        if (borya.walled() != null) {
            return true;
        }

        Request r2 = borya.firewood();
        if (r2 != null && r2.go2() && !r2.oneself) {
            r2.alreadySay = true;
            borya.answer2(r2.help ? Lines.FIREWOOD_ALREADY_HELP : Lines.FIREWOOD_ALREADY, player);
            return true;
        }

        if (Foe.nearbyDangerous(borya)) {
            borya.answer2(Lines.FIGHT_DANGEROUS, player, Foe.toneRefusal(borya));
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а рядом злой: сейчас опасно");
            return true;
        }

        if (borya.angry()) {
            borya.angryRefusal(borya.hurtTo());
            borya.grumbling2(
                borya.angryBehindWall()
                    ? Lines.WALLED_FIREWOOD_ANGRY
                    : (
                        borya.angryBehindMines()
                            ? Lines.MINES_FIREWOOD_ANGRY
                            : (borya.angryBehindFurnace() ? Lines.FURNACE_FIREWOOD_ANGRY : (borya.angryBehindWater() ? Lines.WATER_FIREWOOD_ANGRY : Lines.FIREWOOD_ANGRY))
                    ),
                Set.of(),
                player
            );
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а он злится: не пойду");
            return true;
        }

        if (Tiredness.tired(borya)) {
            borya.answer2(Lines.FIREWOOD_WITHOUT_STRENGTH, player);
            borya.firewoodRefusal("устал");
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а сил нет: пока не отдохнёт, кнопка серая");
            return true;
        }

        ServerLevel world3 = player.serverLevel();
        if (Wood.rain(world3, borya)) {
            borya.answer2(Lines.FIREWOOD_RAIN, player);
            borya.firewoodRefusal("дождь");
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а на улице дождь: до конца дождя кнопка серая");
            return true;
        }

        boolean oldInChest = r2 != null && r2.step2 == Request.Step.REPORT && r2.inChest > 0;
        Request newName;
        if (r2 != null && r2.oneself) {
            newName = r2;
            Wood.oneselfIntoYours(borya, r2, player, choice);
        } else {
            newName = new Request(player.getUUID(), player.blockPosition());
            newName.choice = choice;
        }

        newName.behindMe = borya.switched("ходить за мной");
        if (newName.behindMe) {
            borya.flip("ходить за мной", false);
        }

        borya.firewood(newName);
        if (oldInChest) {
            borya.answer2(Lines.FIREWOOD_STILL_A_IN_CHEST, player);
        } else if (!Wood.willAskedAxe(borya) && (world3.isDay() || !borya.answer2(Lines.FIREWOOD_NIGHTS, player))) {
            borya.answer2(Lines.FIREWOOD_GO, player);
        }

        McFriend.LOGGER.info("Боря: колесо — «Добудь дерева»{}", choice > 0 ? " (" + choice + ")" : "");
        return true;
    }

    private static boolean foodBegan(ServerPlayer player, BoryaEntity borya) {
        if (borya.walled() != null) {
            return true;
        }

        if (borya.angry()) {
            borya.angryRefusal(borya.hurtTo());
            borya.grumbling2(
                borya.angryBehindWall()
                    ? Lines.FOUND_ANGRY_WALL
                    : (
                        borya.angryBehindMines()
                            ? Lines.FOUND_ANGRY_MINES
                            : (borya.angryBehindFurnace() ? Lines.FOUND_ANGRY_FURNACE : (borya.angryBehindWater() ? Lines.FOUND_ANGRY_WATER : Lines.FOUND_ANGRY_HIT))
                    ),
                Set.of(),
                player
            );
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а он злится: не пойду");
            return true;
        }

        ServerLevel world3 = player.serverLevel();
        if (Wood.rain(world3, borya)) {
            borya.answer2(Lines.FOUND_RAIN, player, Set.of("охота"));
            borya.foodRefusal("дождь");
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а на улице дождь: не пойду, до конца дождя кнопка серая");
            return true;
        }

        if (Tiredness.tired(borya)) {
            borya.answer2(Lines.FOUND_TIRED, player, Set.of("охота"));
            borya.foodRefusal("устал");
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а сил нет: пока не отдохнёт, кнопка серая");
            return true;
        }

        boolean behindMe = borya.switched("ходить за мной");
        if (behindMe) {
            borya.flip("ходить за мной", false);
        }

        borya.foundFood(player.getUUID(), world3.getGameTime(), behindMe);
        borya.answer2(Lines.FOUND_GO, player, Set.of("охота"));
        McFriend.LOGGER.info("Боря: колесо — «Найди еды»");
        return true;
    }

    /** Подпись пункта «Навыки» на языке игрока; если есть непотраченные очки, дописываются в скобках. */
    private static String skillText(ServerPlayer player, int points) {
        return points > 0 ? String.format(Locale.ROOT, PlayerLanguage.tr(player, "Навыки (+%d)"), points) : PlayerLanguage.tr(player, "Навыки");
    }

    public static void opens2(ServerPlayer player, WheelAsk requestWord) {
        BoryaEntity borya = nearest2(player);
        if (borya == null) {
            BoryaEntity far = BoryaWindowServer.whose(player);
            if (far == null) {
                player.displayClientMessage(Component.literal(PlayerLanguage.tr(player, "Бори в этом мире нет")), true);
            } else {
                List<WheelShow.Answer> answer = new ArrayList<>();
                int skillPoints = (BoryaProgress.existsOnPrepWhatSpend() ? BoryaProgress.points() : 0)
                    + (FightProgress.existsOnPrepWhatSpend() ? FightProgress.points() : 0)
                    + (MineProgress.existsOnPrepWhatSpend() ? MineProgress.points() : 0)
                    + (BranchPoints.existsOnPrepWhatSpend(OpenSkills.GARDEN) ? BranchPoints.points(OpenSkills.GARDEN) : 0)
                    + (BranchPoints.existsOnPrepWhatSpend(OpenSkills.HERD) ? BranchPoints.points(OpenSkills.HERD) : 0);
                answer.add(new WheelShow.Answer("навыки", skillText(player, skillPoints), true, ""));
                Platform.get().sendToPlayer(player, new WheelShow(far.getName().getString(), answer, Long.MIN_VALUE));
            }
        } else {
            BlockPos bed = bed(player, requestWord.look());
            Platform.get().sendToPlayer(
                player, new WheelShow(borya.getName().getString(), answer(player, borya, bed), bed == null ? Long.MIN_VALUE : bed.asLong())
            );
        }
    }

    public static boolean choice(ServerPlayer player, WheelPick choice) {
        String id = choice.id();
        if ("пассив".equals(id)) {
            ActiveSearch.togglePassive(player);
            return true;
        }
        if ("актив".equals(id)) {
            ActiveSearch.toggle(player);
            return true;
        }

        BoryaEntity borya = nearest2(player);
        if (borya == null) {
            return false;
        }

        BlockPos bed = choice.bed() == Long.MIN_VALUE ? null : bed(player, choice.bed());
        WheelShow.Answer answer = answer(player, borya, bed).stream().filter(o -> o.id().equals(choice.id())).findFirst().orElse(null);
        if (answer != null && answer.may()) {
            if (RecoveryModule.isChoice(answer.id())) return RecoveryModule.choice(player, borya, answer.id());
            switch (answer.id()) {
                case "иди":
                    if (borya.mine().cannotBehindByYou() && !OpenSkills.mine()) {
                        borya.said().forgets(Lines.MINE_NOT_USEFUL);
                        borya.grumbling2(Lines.MINE_NOT_USEFUL, Set.of(), player);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а ты в шахте и навыка шахты нет: не полезу");
                        return true;
                    }

                    if (borya.angry()) {
                        borya.angryRefusal(borya.hurtTo());
                        ResourceLocation ANGRY = borya.angryBehindWall()
                            ? Lines.WALLED_ANGRY
                            : (
                                borya.angryBehindMines()
                                    ? Lines.MINES_ANGRY
                                    : (borya.angryBehindFurnace() ? Lines.FURNACE_ANGRY : (borya.angryBehindWater() ? Lines.WATER_ANGRY : Lines.ANGRY))
                            );
                        borya.said().forgets(ANGRY);
                        borya.grumbling2(ANGRY, Set.of(), player);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а он злится: не пойду");
                        return true;
                    }

                    if (Tiredness.rested(borya) && Sleep.existsWhereLieDown(borya)) {
                        borya.tired().refusalBehindMe(true);
                        borya.said().forgets(Lines.NOT_I_WILL_GO);
                        Remark.say2(borya, Lines.NOT_I_WILL_GO, null);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а сил нет: не пойду, пока не отдохну");
                        return true;
                    }

                    if (borya.ownMine().inTrip()) {
                        OwnMine.Expedition trip = borya.ownMine().trip();
                        trip.behindMe = true;
                        if (trip.throwName.isEmpty()) {
                            trip.throwName = "за мной";
                        }

                        borya.answer2(Lines.GO_BEHIND_BY_YOU, player);
                        McFriend.LOGGER
                            .info(
                                "Боря: колесо — «Иди за мной» посреди похода в шахту: поднимусь, отдам, что накопал, и пойду ({} из {})",
                                trip.all2(),
                                trip.norm
                            );
                        return true;
                    }

                    Request r2 = borya.firewood();
                    if (r2 != null && r2.oneself) {
                        Wood.oneselfThrow(borya);
                    } else if (r2 != null && (r2.go2() || r2.step2 == Request.Step.AT_MET)) {
                        r2.behindMe = true;
                        r2.notEarly = -1L;
                        if (r2.step2 == Request.Step.AT_MET) {
                            r2.step2 = Request.Step.FROM_GIVE;
                        }

                        if (r2.throwName.isEmpty() || "топор".equals(r2.throwName)) {
                            r2.throwName = "за мной";
                        }

                        borya.mine().calledOver(borya);
                        borya.answer2(Lines.GO_BEHIND_BY_YOU, player);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной» посреди дров: отдам, что успел, и пойду ({}/{})", r2.chopped, r2.howMany);
                        return true;
                    }

                    if (borya.foundFood() != null) {
                        borya.foundFoodCalledOver2();
                        borya.mine().calledOver(borya);
                        borya.answer2(Lines.GO_BEHIND_BY_YOU, player);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной» посреди «Найди еды»: отдам, что добыл, и пойду");
                        return true;
                    }

                    borya.cancelGuideHome();
                    borya.flip("ходить за мной", true);
                    borya.mine().calledOver(borya);
                    Remark.say2(borya, borya.bed().carry2() ? Lines.CARRY_A_YOU_CALLED : Lines.GO_BEHIND_BY_YOU, null);
                    break;
                case "домой":
                    borya.cancelGuideHome();
                    borya.flip("ходить за мной", false);
                    borya.stockBlock().release();
                    borya.home2();
                    if (borya.angry()) {
                        borya.said().forgets(Lines.HOME_ANGRY);
                        borya.grumbling2(Lines.HOME_ANGRY, Set.of(), player);
                    } else if (Tiredness.rested(borya)) {
                        borya.answer2(Lines.HOME_WITHOUT_STRENGTH, player);
                    } else {
                        borya.answer2(Lines.HOME_GO, player);
                    }

                    McFriend.LOGGER.info("Боря: колесо — «Иди домой»");
                    break;
                case "не_ходи":
                    borya.cancelGuideHome();
                    borya.flip("ходить за мной", false);
                    borya.stockBlock().release();
                    break;
                case "вести_домой":
                    borya.flip("ходить за мной", false);
                    borya.leadHome(player);
                    McFriend.LOGGER.info("Боря: колесо — «Выведи нас домой»");
                    break;
                case "хватит_вести":
                    borya.cancelGuideHome();
                    borya.bubble().say2("Ладно, дальше сам!");
                    McFriend.LOGGER.info("Боря: колесо — «Хватит вести»");
                    break;
                case "кровать":
                    borya.home().enablePoint(bed);
                    boolean newName = !bed.equals(borya.bed().where());
                    borya.bed().assigned2(borya, bed);
                    if (newName) {
                        Remark.say2(borya, Lines.NEW_BED, null, Set.of("колесом"));
                    }
                    break;
                case "наш_дом":
                    if (!assignHome(player, borya)) {
                        return false;
                    }
                    break;
                case "дом_да":
                    borya.home().answerQuestion(borya, true, player.serverLevel().getGameTime());
                    break;
                case "дом_времянка":
                    borya.home().answerQuestion(borya, false, player.serverLevel().getGameTime());
                    break;
                case "разбудить":
                    Sleep.wokeHim(borya, player);
                    break;
                case "оживить":
                    borya.startRevival(player);
                    break;
                case "провожу":
                case "не_провожу":
                    borya.answerConduct(answer.id());
                    break;
                case "pingwheel_ore_yes":
                case "pingwheel_ore_no":
                    net.donila.friend.module.pingwheel.PingWheelModule.answerOre(borya, player, "pingwheel_ore_yes".equals(answer.id()));
                    break;
                case "шахта_пошли":
                    borya.mine().answer(borya, true);
                    break;
                case "шахта_нет":
                    borya.mine().answer(borya, false);
                    break;
                case "отдай_руду":
                    OreForYou.pressed(borya, player);
                    break;
                case HELP_BED:
                    borya.askedBed(1200);
                    McFriend.LOGGER.info("Боря: колесо — «Поработай на грядках»");
                    return true;
                case HELP_BEAST:
                    borya.askedBeast(1200);
                    McFriend.LOGGER.info("Боря: колесо — «Покорми зверей»");
                    return true;
                case "в_шахту":
                case "в_шахту:все":
                    return inMineBegan(player, borya, OwnMine.Goal.ALL);
                case "в_шахту:верх":
                    return inMineBegan(player, borya, OwnMine.Goal.TOP);
                case "в_шахту:алмазы":
                    return inMineBegan(player, borya, OwnMine.Goal.DIAMOND);
                case "шахта_хватит": {
                    OwnMine sh = borya.ownMine();
                    OwnMine.Expedition trip = sh.trip();
                    if (trip != null) {
                        trip.throwName = "хватит";
                        if (trip.step2 == OwnMine.Step.PLACE || !sh.exists()) {
                            trip.step2 = OwnMine.Step.FROM_GIVE;
                        } else if (trip.step2 == OwnMine.Step.DOWN) {
                            trip.step2 = OwnMine.Step.UP;
                        }
                        borya.bubble().say2("Ладно, сворачиваюсь! Поднимаюсь наверх.");
                        McFriend.LOGGER.info("Боря: колесо — «Хватит копать»: возвращаюсь наверх ({} из {})", trip.all2(), trip.norm);
                    }
                    return true;
                }
                case "шахта_отмена_кирки":
                    borya.ownMine().cancelPickaxeWait();
                    borya.bubble().say2("Хорошо, тогда за алмазами не пойду.");
                    McFriend.LOGGER.info("Боря: колесо — отмена ожидания железной кирки для похода за алмазами");
                    return true;
                case "шахта_отмена_дождя":
                    borya.ownMine().cancelAfterRain();
                    borya.bubble().say2("Хорошо, тогда в шахту не пойду.");
                    McFriend.LOGGER.info("Боря: колесо — отмена ожидания дождя для похода в шахту");
                    return true;
                case "шахта_факелы_дам":
                    borya.ownMine().answerTorchRequest(borya, player, true);
                    return true;
                case "шахта_факелы_нет":
                    borya.ownMine().answerTorchRequest(borya, player, false);
                    return true;
                case "дерево":
                    return firewoodBegan(player, borya, 0);
                case "еды":
                    return foodBegan(player, borya);
                case "дрова_хватит":
                    borya.firewood().throwName = "хватит";
                    break;
                case "дрова_не_надо":
                    borya.firewood().throwName = "не надо";
                    borya.helpNotMust(Chops.series2(player.getUUID()));
                    break;
                case "снаряжение_пока":
                    borya.gear().forNowSo(borya, player);
                    break;
                case "еда_нет":
                    borya.hunger().answerNo(player);
                    break;
                case "верстак_покажу":
                    borya.stockTree().answer2("покажу");
                    break;
                case "верстак_где_хочешь":
                    borya.stockTree().answer2("где хочешь");
                    break;
                case "это_тебе":
                    borya.throwName2().thisYouDat(player, borya);
                    break;
                case "дрова_руками":
                    borya.firewood().answer = "руками";
                    break;
                case "дрова_можно":
                    borya.firewood().answer = "можно";
                    break;
                case "дрова_нельзя":
                    borya.firewood().answer = "нельзя";
                    break;
                case "дрова_отдай":
                    borya.firewood().answer = "отдай";
                    break;
                case "дрова_пусть":
                    borya.firewood().answer = "пусть";
                    break;
                case "поехали":
                    if (!net.donila.friend.module.AeronauticsModule.board(borya, player)) {
                        return false;
                    }
                    McFriend.LOGGER.info("Боря: колесо — «Поехали со мной»");
                    return true;
                case "слезь":
                    if (!net.donila.friend.module.AeronauticsModule.leave(borya, player)) {
                        return false;
                    }
                    McFriend.LOGGER.info("Боря: колесо — «Встань»");
                    return true;
                default:
                    if (answer.id().startsWith("дерево:")) {
                        return firewoodBegan(player, borya, Integer.parseInt(answer.id().substring("дерево".length() + 1)));
                    }

                    return false;
            }

            McFriend.LOGGER.info("Боря: колесо — «{}»", answer.text());
            return true;
        } else {
            McFriend.LOGGER.info("Боря: колесо — «{}» уже нельзя", choice.id());
            return false;
        }
    }

    private static BlockPos craftingTableNearby(ServerPlayer player) {
        ServerLevel world3 = player.serverLevel();
        BlockPos center = player.blockPosition();
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos p : BlockPos.betweenClosed(
            center.getX() - CRAFTING_TABLE_RADIUS,
            center.getY() - 4,
            center.getZ() - CRAFTING_TABLE_RADIUS,
            center.getX() + CRAFTING_TABLE_RADIUS,
            center.getY() + 6,
            center.getZ() + CRAFTING_TABLE_RADIUS
        )) {
            if (world3.isLoaded(p) && world3.getBlockState(p).is(Blocks.CRAFTING_TABLE)) {
                double d = p.distSqr(center);
                if (d < nearest) {
                    nearest = d;
                    best2 = p.immutable();
                }
            }
        }

        return best2;
    }

    private static boolean assignHome(ServerPlayer player, BoryaEntity borya) {
        BlockPos craftingTable = craftingTableNearby(player);
        if (craftingTable == null) {
            return false;
        }

        ServerLevel world3 = player.serverLevel();
        long now2 = world3.getGameTime();
        double cx = craftingTable.getX() + 0.5;
        double cz = craftingTable.getZ() + 0.5;
        List<HomeGuess.Score> nearby = HomeGuess.rate(world3, craftingTable, 16, player);
        HomeGuess.Score withWalls = null;

        for (HomeGuess.Score o : nearby) {
            if (o.exists(HomeGuess.Clue.BOX)
                && o.tier().ordinal() >= HomeGuess.Tier.ALMOST_HOME.ordinal()
                && (HomeGuess.inside(o.zones(), cx, cz) || HomeGuess.inside(o.zones(), player.getX(), player.getZ()))) {
                withWalls = o;
                break;
            }
        }

        HomeMemory.Home newHome;
        if (withWalls != null) {
            newHome = new HomeMemory.Home(
                cx,
                cz,
                withWalls.zones().lower(),
                withWalls.zones().top(),
                HomeMemory.toFloats(withWalls.zones().x()),
                HomeMemory.toFloats(withWalls.zones().z()),
                HomeGuess.Tier.HOME,
                1.0,
                withWalls.exists(HomeGuess.Clue.SPENDS_NIGHT),
                now2,
                player.getUUID()
            );
        } else {
            newHome = HomeMemory.clusterArea(world3, craftingTable, player.getUUID(), now2, HomeGuess.Tier.HOME, 1.0);
        }

        borya.home().assignManually(borya, newHome, now2);
        String[] remarks = withWalls != null ? HOME_RECOGNIZED : WALLLESS_HOME;
        borya.bubble().say2(remarks[borya.getRandom().nextInt(remarks.length)]);
        return true;
    }
}

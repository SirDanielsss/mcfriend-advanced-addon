package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.nodes.built.Built;

/**
 * Единственное место, где собирается список задач Бори.
 * Планировщик {@link Tasks} больше не знает о конкретных задачах.
 */
public final class TaskRegistry {
    private static final Set<String> OFF = Set.of("Поесть");

    private TaskRegistry() {
    }

    public static List<Task> all() {
        ArrayList<Task> tasks = new ArrayList<Task>(List.of(
                new Fallen(), new Faint(), new GoesOut(), new Fight(), new Foe(), new WalledIn(),
                new Unload(), new WalkHome(), new LearnsToDig(), new PickaxeGrief(),
                new NewPickaxe(), new OreForYou(), new AfterSleep(), new GivesWay(), new Flower(),
                new ShowsOre(), new PicksUpOre(), new Mines(), new Listens(),
                new GivesOre(), new LooksOver(), new PlaysWithCrystals(), new Berries(),
                new HoldsFish(), new ForGift(), new Received(), new BringBack(), new Tool(),
                new HoldsValuable(), new Eat(), new Farming(), new Husbandry(),
                new AsksForPiece(), new AsksIntoMine(), new AsksByDay(), new AsksByNight(),
                new Follow(), new Boom(), new Ashore(), new Fear(), new Sleep(), new Pickup(),
                new BedCarry(), new Grumble(), new Tell(), new Hide(), new Wood(), new HimselfIntoMine(),
                new Afar(), new Dismantle(), new Unloading(), new OreIntoChest(), new ForSaplings(),
                new PlantsGrove(), new SaplingsIntoChest(), new DigsStone(), new Blocks(),
                new MakesThings(), new HomeIdle(), new AtEntrance(), new NothingToDo()));
        for (Task drawn : Built.all()) {
            if (OFF.contains(drawn.name())) {
                continue;
            }
            tasks.add(drawn);
        }
        return tasks;
    }
}

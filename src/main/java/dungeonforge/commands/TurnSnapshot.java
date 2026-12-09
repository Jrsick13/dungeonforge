package dungeonforge.commands;

import dungeonforge.behavior.CombatStrategy;
import dungeonforge.core.Monster;
import dungeonforge.core.Player;
import dungeonforge.core.Room;
import dungeonforge.items.Item;

import java.util.ArrayList;
import java.util.List;

public final class TurnSnapshot {

    private final Player player;
    private final Room room;

    private final int playerHp;
    private final int playerXp;
    private final int playerGold;
    private final List<Item> playerInventory;

    private final List<MonsterState> roomMonsters;
    private final List<Item> roomFloorItems;
    private final List<Item> chestContents;

    private record MonsterState(Monster monster, int hp, CombatStrategy strategy) { }

    private TurnSnapshot(
            Player player,
            Room room,
            int playerHp,
            int playerXp,
            int playerGold,
            List<Item> playerInventory,
            List<MonsterState> roomMonsters,
            List<Item> roomFloorItems,
            List<Item> chestContents
    ) {
        this.player = player;
        this.room = room;
        this.playerHp = playerHp;
        this.playerXp = playerXp;
        this.playerGold = playerGold;
        this.playerInventory = playerInventory;
        this.roomMonsters = roomMonsters;
        this.roomFloorItems = roomFloorItems;
        this.chestContents = chestContents;
    }

    public static TurnSnapshot capture(Player player, Room room) {
        List<Item> invCopy = new ArrayList<>(player.getInventory());

        List<MonsterState> monsterStates = new ArrayList<>();
        List<Item> floorCopy = new ArrayList<>();
        List<Item> chestCopy = null;

        if (room != null) {
            for (Monster m : room.getMonsters()) {
                monsterStates.add(new MonsterState(m, m.getHp(), m.getStrategy()));
            }
            floorCopy.addAll(room.getFloorItems());
            if (room.getChest() != null) {
                chestCopy = new ArrayList<>(room.getChest().getContents());
            }
        }

        return new TurnSnapshot(
                player,
                room,
                player.getHp(),
                player.getXp(),
                player.getGold(),
                invCopy,
                monsterStates,
                floorCopy,
                chestCopy
        );
    }

    public Room getRoom() {
        return room;
    }

    public void restore() {
        player.setHp(playerHp);
        player.setXp(playerXp);
        player.setGold(playerGold);

        player.getInventory().clear();
        player.getInventory().addAll(playerInventory);

        if (room != null) {
            room.getMonsters().clear();
            for (MonsterState ms : roomMonsters) {
                ms.monster().setHp(ms.hp());
                ms.monster().setStrategy(ms.strategy());
                room.getMonsters().add(ms.monster());
            }

            room.getFloorItems().clear();
            room.getFloorItems().addAll(roomFloorItems);

            if (room.getChest() != null && chestContents != null) {
                room.getChest().getContents().clear();
                room.getChest().getContents().addAll(chestContents);
            }
        }
    }
}
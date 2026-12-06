import java.util.Scanner;

public class GameManager
{
    private static Scanner input =
            new Scanner(System.in);

    public static void main(String[] args)
    {
        try
        {
            Loader loader =
                    new Loader();

            loader.loadCastle("Castle.txt");

            Castle castle =
                    buildCastle(loader);

            MissionManager missions =
                    buildMissionManager(loader);

            System.out.print("Enter player name: ");

            String playerName =
                    input.nextLine();

            Player player =
                    new Player(
                            playerName,
                            castle.getEntrance()
                    );

            player.increase_sanity(
                    loader.getInitialSanity()
            );

            System.out.println(
                    "Castle loaded successfully."
            );

            runGame(
                    player,
                    castle,
                    missions
            );
        }
        catch (InvalidFileException e)
        {
            System.out.println(
                    "Loading failed: "
                            + e.getMessage()
            );
        }
    }

    private static Castle buildCastle(
            Loader loader
    )
            throws InvalidFileException
    {
        Room[] rooms =
                new Room[loader.getRoomCount()];

        /*
         * Create all rooms first.
         */
        for (int i = 0; i < rooms.length; i++)
        {
            RoomRecord record =
                    loader.getRoomRecords()
                            .pop()
                            .getValue();

            rooms[i] =
                    new Room(record.getName());
        }

        /*
         * Create connections.
         */
        while (!loader.getConnectionRecords()
                .is_empty())
        {
            ConnectionRecord record =
                    loader.getConnectionRecords()
                            .pop()
                            .getValue();

            Room roomA =
                    findRoom(
                            rooms,
                            record.getRoomA()
                    );

            Room roomB =
                    findRoom(
                            rooms,
                            record.getRoomB()
                    );

            if (roomA == null || roomB == null)
            {
                throw new InvalidFileException(
                        "Connection refers to "
                                + "an unknown room."
                );
            }

            Connection connection =
                    new Connection(
                            roomA,
                            roomB,
                            record.isLocked(),
                            record.getRequiredItemId()
                    );

            roomA.addConnection(connection);
            roomB.addConnection(connection);
        }

        /*
         * Create and place items.
         */
        while (!loader.getItemRecords()
                .is_empty())
        {
            ItemRecord record =
                    loader.getItemRecords()
                            .pop()
                            .getValue();

            Room room =
                    findRoom(
                            rooms,
                            record.getRoomName()
                    );

            if (room == null)
            {
                throw new InvalidFileException(
                        "Item refers to an "
                                + "unknown room."
                );
            }

            Item item =
                    new Item(
                            record.getId(),
                            record.getName(),
                            room
                    );

            boolean placed = false;

            for (int i = 0; i < 10; i++)
            {
                SearchArea area =
                        room.getSearchArea(i);

                if (!area.containsItem())
                {
                    area.placeItem(item);
                    placed = true;
                    break;
                }
            }

            if (!placed)
            {
                throw new InvalidFileException(
                        "Room has no empty search area: "
                                + room.getName()
                );
            }
        }

        Room entrance =
                findRoom(
                        rooms,
                        loader.getEntranceName()
                );

        Room exit =
                findRoom(
                        rooms,
                        loader.getExitName()
                );

        if (entrance == null || exit == null)
        {
            throw new InvalidFileException(
                    "START or EXIT refers to "
                            + "an unknown room."
            );
        }

        return new Castle(
                entrance,
                exit,
                rooms.length
        );
    }

    private static MissionManager
    buildMissionManager(Loader loader)
    {
        LinkedList<Mission> missions =
                new LinkedList<Mission>();

        while (!loader.getMissionRecords()
                .is_empty())
        {
            MissionRecord record =
                    loader.getMissionRecords()
                            .pop()
                            .getValue();

            /*
             * This requires addLast() so that
             * mission order is preserved.
             */
            missions.addLast(new Mission(record.getType(), record.getTarget()));
        }

        return new MissionManager(
                missions.getHead(),
                missions
        );
    }

    private static Player createPlayer(
            Loader loader,
            Castle castle
    )
    {
        System.out.print("Enter player name: ");

        String name =
                input.nextLine();

        Player player =
                new Player(
                        name,
                        castle.getEntrance()
                );

        player.increase_sanity(
                loader.getInitialSanity()
        );

        return player;
    }

    private static Room findRoom(
            Room[] rooms,
            String roomName
    )
    {
        for (int i = 0; i < rooms.length; i++)
        {
            if (rooms[i].getName()
                    .equals(roomName))
            {
                return rooms[i];
            }
        }

        return null;
    }

    private static void runGame(
            Player player,
            Castle castle,
            MissionManager missions
    )
    {
        System.out.println(
                "Starting game for "
                        + player.getName()
        );

        System.out.println(
                "Current location: "
                        + player.getCurrentRoom()
                        .getName()
        );
    }
}
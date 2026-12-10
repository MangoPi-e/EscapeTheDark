import java.util.Scanner;

public class GameManager
{
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args)
    {
        try
        {
            Loader loader = new Loader();

            loader.loadCastle("src/Castle.txt");
            loader.loadLeaderboard("src/Leaderboard.txt");

            Castle castle = buildCastle(loader);

            MissionManager missions = buildMissionManager(loader);

            Player player = createPlayer(loader, castle);

            System.out.println("Castle loaded successfully.");

            runGame(
                    player,
                    castle,
                    missions,
                    loader.getLeaderboard()
            );

            int sanityLost =
                    loader.getInitialSanity()
                            - player.getSanity();

            PlayerRecord result = new PlayerRecord(
                    player.getName(),
                    sanityLost,
                    player.getSanity()
            );

            loader.getLeaderboard().insert(result);//insert new result
            loader.saveLeaderboard("src/Leaderboard.txt");//save
            System.out.println("Updated leaderboard:");
            loader.getLeaderboard().display();

        }
        catch (InvalidFileException e)
        {
            System.out.println("Loading failed: " + e.getMessage());
        }
    }


    private static Castle buildCastle(Loader loader)
            throws InvalidFileException
    {
        Room[] rooms = new Room[loader.getRoomCount()];

        /*
         * Create all rooms first.
         */
        for (int i = 0; i < rooms.length; i++)
        {
            RoomRecord record = loader.getRoomRecords().pop().getValue();

            rooms[i] = new Room(record.getName());
        }

        /*
         * Create connections.
         */
        while (!loader.getConnectionRecords().is_empty())
        {
            ConnectionRecord record = loader.getConnectionRecords().pop().getValue();

            Room roomA = findRoom(rooms, record.getRoomA());

            Room roomB = findRoom(rooms, record.getRoomB());

            if (roomA == null || roomB == null)
            {
                throw new InvalidFileException("Connection refers to " + "an unknown room.");
            }

            Connection connection = new Connection(roomA, roomB, record.isLocked(), record.getRequiredItemId());

            roomA.addConnection(connection);
            roomB.addConnection(connection);
        }

        /*
         * Create and place items.
         */
        while (!loader.getItemRecords().is_empty())
        {
            ItemRecord record = loader.getItemRecords().pop().getValue();

            Room room = findRoom(rooms, record.getRoomName());

            if (room == null)
            {
                throw new InvalidFileException("Item refers to an " + "unknown room.");
            }

            Item item = new Item(record.getId(), record.getName(), room);

            boolean placed = false;

            for (int i = 0; i < 10; i++)
            {
                SearchArea area = room.getSearchArea(i);

                if (!area.containsItem())
                {
                    area.placeItem(item);
                    placed = true;
                    break;
                }
            }

            if (!placed)
            {
                throw new InvalidFileException("Room has no empty search area: " + room.getName());
            }
        }

        Room entrance = findRoom(rooms, loader.getEntranceName());

        Room exit = findRoom(rooms, loader.getExitName());

        if (entrance == null || exit == null)
        {
            throw new InvalidFileException("START or EXIT refers to " + "an unknown room.");
        }

        return new Castle(entrance, exit, rooms.length);
    }

    private static MissionManager
    buildMissionManager(Loader loader)
    {
        LinkedList<Mission> missions = new LinkedList<Mission>();

        while (!loader.getMissionRecords().is_empty())
        {
            MissionRecord record = loader.getMissionRecords().pop().getValue();

            /*
             * This requires addLast() so that
             * mission order is preserved.
             */
            missions.addLast(new Mission(record.getType(), record.getTarget()));
        }

        return new MissionManager(missions.getHead(), missions);
    }

    private static Player createPlayer(Loader loader, Castle castle)
    {
        String name;
        while(true)
        {
            System.out.print("Enter player name: ");
            name = input.nextLine();
            String reason = validateName(name);
            if(reason.equals("")){break;}
            System.out.println("Invalid Name : " + reason);
        }

        Player player = new Player(name, castle.getEntrance(), loader.getNumberCount());

        player.increase_sanity(loader.getInitialSanity());

        return player;
    }

    private static Room findRoom(Room[] rooms, String roomName)
    {
        for (int i = 0; i < rooms.length; i++)
        {
            if (rooms[i].getName().equals(roomName))
            {
                return rooms[i];
            }
        }

        return null;
    }

    private static void runGame(
            Player player,
            Castle castle,
            MissionManager missions, Leaderboard leaderboard)
    {
        boolean running = true;

        System.out.println("Starting game for " + player.getName());
        System.out.println(
                "Current location: "
                        + player.getCurrentRoom().getName()
        );

        printCommands();

        while (running)
        {
            System.out.print("> ");
            String command = input.nextLine().trim();

            if (command.equalsIgnoreCase("help"))
            {
                printCommands();
            }
            else if (command.equalsIgnoreCase("inventory"))
            {
                player.getInventory().display();
            }
            else if (command.equalsIgnoreCase("look"))
            {
                displayRoom(player.getCurrentRoom());
            }
            else if (command.equalsIgnoreCase("leaderboard"))
            {
                leaderboard.display();
            }
            else if (command.equalsIgnoreCase("quit"))
            {
                running = false;
            }
            else if (command.equalsIgnoreCase("mission"))
            {
                System.out.println(
                        "Current mission: "
                                + missions.getActiveMissionDescription()
                );
            }
            else if (command.startsWith("move "))
            {
                String destination =
                        command.substring(5).trim();

                movePlayer(
                        player,
                        destination,
                        missions
                );
            }
            else if (command.startsWith("search "))
            {
                String indexText =
                        command.substring(7).trim();

                try
                {
                    int index = Integer.parseInt(indexText);

                    Item item = player.getCurrentRoom()
                            .checkSearchArea(index, player);

                    if (item == null)
                    {
                        System.out.println(
                                "This search area is empty."
                        );
                    }
                    else
                    {
                        System.out.println(
                                "You found "
                                        + item.getName()
                        );

                        missions.check_mission_progress(player);
                    }
                }
                catch (NumberFormatException e)
                {
                    System.out.println(
                            "Search area must be a number."
                    );
                }
                catch (IllegalArgumentException e)
                {
                    System.out.println(e.getMessage());
                }
                if (!player.isSane())
                {
                    System.out.println("Your sanity reached zero. " + "You lost the game.");
                    running = false;
                }
            }
            else
            {
                System.out.println(
                        "Unknown command. Type help."
                );
            }

            if (player.getCurrentRoom() == castle.getExit())
            {
                if (missions.isComplete())
                {
                    System.out.println(
                            "You reached the exit and escaped the castle!"
                    );

                    running = false;
                }
                else
                {
                    System.out.println(
                            "The exit is here, but your missions " + "are not complete, YOU CAN'T ESCAPE, NOT YET.");
                }
            }
        }

        System.out.println("Game ended.");
    }

    private static void displayRoom(Room room)
    {
        System.out.println(
                "Current room: " + room.getName()
        );

        System.out.println("Connections:");

        Node<Connection> connectionNode =
                room.getConnections().getHead();

        while (connectionNode != null)
        {
            Connection connection = connectionNode.value;
            Room otherRoom = connection.getOtherRoom(room);

            if (connection.isLocked())
            {
                System.out.println(
                        "- " + otherRoom.getName()
                                + " [Locked: "
                                + connection.getRequiredItemId()
                                + "]"
                );
            }
            else
            {
                System.out.println(
                        "- " + otherRoom.getName()
                                + " [Unlocked]"
                );
            }

            connectionNode = connectionNode.next;
        }

        System.out.println("Search areas:");

        for (int i = 0; i < 10; i++)
        {
            SearchArea area = room.getSearchArea(i);

            String status = area.containsItem()
                    ? "Contains something"
                    : "Empty";

            System.out.println(
                    "- Area " + i
                            + ": " + area.getName()
                            + " [" + status + "]"
            );
        }
    }

    private static void movePlayer(Player player,String destinationName,MissionManager missions)
    {
        Room currentRoom = player.getCurrentRoom();

        Connection connection =currentRoom.findConnection(destinationName);

        if (connection == null)
        {
            System.out.println("There is no connection to " + destinationName);
            return;
        }

        if (connection.isLocked())
        {
            String requiredItem =
                    connection.getRequiredItemId();

            if (!player.getInventory().contains(requiredItem))
            {
                System.out.println(  "This connection is locked. "   + "Required item: " + requiredItem);
                return;
            }

            connection.unlock();

            System.out.println("You used "+ player.getInventory().getName(requiredItem)+ " to unlock the connection." );
        }

        Room nextRoom =
                connection.getOtherRoom(currentRoom);

        player.setCurrentRoom(nextRoom);

        System.out.println( "You moved to "+ nextRoom.getName() );

        missions.check_mission_progress(player);
    }

    private static String validateName(String name)
    {
        if (name == null || name.trim().isEmpty())
        {
            return "name cannot be empty";
        }

        if (name.length() > 10)
        {
            return "name cannot be longer than 10 characters";
        }

        if (name.contains("|"))
        {
            return "name cannot contain |";
        }

        return "";
    }
    private static void printCommands()
    {
        System.out.println("Commands:");
        System.out.println("  move <room name>");
        System.out.println("  search <area number>");
        System.out.println("  inventory");
        System.out.println("  look");
        System.out.println("  mission");
        System.out.println("  leaderboard");
        System.out.println("  help");
        System.out.println("  quit");
    }

    public static void EndSession()
    {

    }
}
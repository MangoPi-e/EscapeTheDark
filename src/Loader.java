import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class Loader
{
    private Queue<RoomRecord> roomRecords;
    private Queue<ConnectionRecord> connectionRecords;
    private Queue<ItemRecord> itemRecords;
    private Queue<MissionRecord> missionRecords;

    private String entranceName;
    private String exitName;
    private int initialSanity;
    private int numberCount;

    private Leaderboard leaderboard;

    private static final int MAX_LEADERBOARD_CELL_SIZE = 50;

    public Loader()
    {
        roomRecords = new Queue<RoomRecord>();
        connectionRecords = new Queue<ConnectionRecord>();
        itemRecords = new Queue<ItemRecord>();
        missionRecords = new Queue<MissionRecord>();

        entranceName = null;
        exitName = null;
        initialSanity = -1;
        numberCount = 0;

        leaderboard = new Leaderboard();
    }
    /*
     * ==================Saving==========================
     */
    public void saveLeaderboard(String filePath)
            throws InvalidFileException
    {
        try
        {
            BufferedWriter writer =
                    new BufferedWriter(
                            new FileWriter(filePath)
                    );

            writer.write(
                    "| Rank | PlayerName | Sanity lost | Sanity left |"
            );
            writer.newLine();

            LeaderboardNode current =
                    leaderboard.getHead();

            int rank = 1;

            while (current != null)
            {
                PlayerRecord record =
                        current.getRecord();

                writer.write(
                        "| "
                                + rank
                                + " | "
                                + record.getPlayerName()
                                + " | "
                                + record.getSanityLost()
                                + " | "
                                + record.getSanityLeft()
                                + " |"
                );

                writer.newLine();

                current = current.getNext();
                rank++;
            }

            writer.close();
        }
        catch (IOException e)
        {
            throw new InvalidFileException(
                    "Could not save leaderboard file: "
                            + filePath
            );
        }
    }

    /*
     * ================= Castle loading =================
     */

    public void loadCastle(String filePath)
            throws InvalidFileException
    {
        try
        {
            BufferedReader reader =
                    new BufferedReader(
                            new FileReader(filePath)
                    );

            String line;

            while ((line = reader.readLine()) != null)
            {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#"))
                {
                    continue;
                }

                readCastleLine(line);
            }

            reader.close();
        }
        catch (IOException e)
        {
            throw new InvalidFileException(
                    "Could not read castle file: "
                            + filePath
            );
        }

        validateCastleData();
    }

    private void readCastleLine(String line)
            throws InvalidFileException
    {
        String[] data = line.split(",");

        for (int i = 0; i < data.length; i++)
        {
            data[i] = data[i].trim();
        }

        switch (data[0])
        {
            case "ROOM":
                requireFields(data, 2, line);

                roomRecords.add(
                        new QNode<RoomRecord>(
                                new RoomRecord(data[1])
                        )
                );
                break;

            case "CONNECT":
                requireFields(data, 3, line);

                String requiredItemId = null;

                if (data.length == 4)
                {
                    requiredItemId = data[3];
                }
                else if (data.length > 4)
                {
                    throw new InvalidFileException(
                            "Too many fields in line: " + line
                    );
                }

                connectionRecords.add(
                        new QNode<ConnectionRecord>(
                                new ConnectionRecord(
                                        data[1],
                                        data[2],
                                        requiredItemId
                                )
                        )
                );
                break;

            case "ITEM":
                requireFields(data, 4, line);

                itemRecords.add(
                        new QNode<ItemRecord>(
                                new ItemRecord(data[1],data[2],data[3])));
                updateInventorySize(data[1]);
                break;

            case "MISSION":
                requireFields(data, 3, line);

                missionRecords.add(
                        new QNode<MissionRecord>(
                                new MissionRecord(
                                        data[1],
                                        data[2]
                                )
                        )
                );
                break;

            case "START":
                requireFields(data, 2, line);
                entranceName = data[1];
                break;

            case "EXIT":
                requireFields(data, 2, line);
                exitName = data[1];
                break;

            case "SANITY":
                requireFields(data, 2, line);

                try
                {
                    initialSanity = Integer.parseInt(data[1]);
                }
                catch (NumberFormatException e)
                {
                    throw new InvalidFileException("Invalid sanity value: " + line);
                }

                if (initialSanity < 0)
                {
                    throw new InvalidFileException("Sanity cannot be negative.");
                }

                break;

            default:
                throw new InvalidFileException(
                        "Unknown castle command: " + data[0]
                );
        }
    }

    private void updateInventorySize(String itemId)
            throws InvalidFileException
    {
        if (itemId == null || itemId.length() < 2)
        {
            throw new InvalidFileException(
                    "Invalid item ID: " + itemId
            );
        }

        char letter = Character.toUpperCase(itemId.charAt(0));

        if (letter < 'A' || letter > 'Z')
        {
            throw new InvalidFileException(
                    "Item ID must start with a letter: " + itemId
            );
        }

        int number;

        try
        {
            number = Integer.parseInt(itemId.substring(1));
        }
        catch (NumberFormatException e)
        {
            throw new InvalidFileException(
                    "Invalid item number: " + itemId
            );
        }

        if (number < 0)
        {
            throw new InvalidFileException(
                    "Item number cannot be negative: " + itemId
            );
        }

        if (number + 1 > numberCount)
        {
            numberCount = number + 1;
        }
    }

    public int getNumberCount()
    {
        return numberCount;
    }

    private void validateCastleData()
            throws InvalidFileException
    {
        if (roomRecords.is_empty())
        {
            throw new InvalidFileException(
                    "The castle contains no rooms."
            );
        }

        if (connectionRecords.is_empty())
        {
            throw new InvalidFileException(
                    "The castle contains no connections."
            );
        }

        if (missionRecords.is_empty())
        {
            throw new InvalidFileException(
                    "The castle contains no missions."
            );
        }

        if (entranceName == null)
        {
            throw new InvalidFileException(
                    "START is missing."
            );
        }

        if (exitName == null)
        {
            throw new InvalidFileException(
                    "EXIT is missing."
            );
        }

        if (initialSanity < 0)
        {
            throw new InvalidFileException(
                    "SANITY is missing."
            );
        }
    }

    /*
     * ================= Leaderboard loading =================
     *
     * Format:
     *
     * Rank | PlayerName | Sanity lost | Sanity left
     *
     * Spaces and tabs inside the cells are preserved.
     */

    public void loadLeaderboard(String filePath)
            throws InvalidFileException
    {
        try
        {
            BufferedReader reader =
                    new BufferedReader(
                            new FileReader(filePath)
                    );

            String line;

            while ((line = reader.readLine()) != null)
            {
                if (line.isEmpty())
                {
                    continue;
                }

                readLeaderboardLine(line);
            }

            reader.close();
        }
        catch (IOException e)
        {
            throw new InvalidFileException(
                    "Could not read leaderboard file: "
                            + filePath
            );
        }
    }

    private void readLeaderboardLine(String line) throws InvalidFileException
    {
        if (line.startsWith("|"))
        {
            line = line.substring(1);
        }

        if (line.endsWith("|"))
        {
            line = line.substring(0, line.length() - 1);
        }

        String[] cells = line.split("\\|", -1);

        if (cells[0].trim().equalsIgnoreCase("Rank"))
        {
            return;
        }

        if (cells.length != 4)
        {
            throw new InvalidFileException(
                    "Leaderboard line must contain four cells: "
                            + line
            );
        }

        if (cells.length != 4)
        {
            throw new InvalidFileException(
                    "Leaderboard line must contain "
                            + "four cells: " + line
            );
        }

        for (int i = 0; i < cells.length; i++)
        {
            if (cells[i].length()
                    > MAX_LEADERBOARD_CELL_SIZE)
            {
                throw new InvalidFileException(
                        "Leaderboard cell is too large: "
                                + line
                );
            }
        }

        int rank =
                parseNumber(cells[0], "rank", line);

        int sanityLost =
                parseNumber(
                        cells[2],
                        "sanity lost",
                        line
                );

        int sanityLeft =
                parseNumber(
                        cells[3],
                        "sanity left",
                        line
                );

        if (rank < 1)
        {
            throw new InvalidFileException(
                    "Rank must be positive: " + line
            );
        }

        if (sanityLost < 0 || sanityLeft < 0)
        {
            throw new InvalidFileException(
                    "Sanity values cannot be negative: "
                            + line
            );
        }

        /*
         * The name is stored exactly as read.
         */
        PlayerRecord record =
                new PlayerRecord(
                        cells[1],
                        sanityLost,
                        sanityLeft
                );

        leaderboard.insert(record);
    }

    private int parseNumber(
            String cell,
            String fieldName,
            String line
    )
            throws InvalidFileException
    {
        try
        {
            /*
             * Numeric values may have spaces or tabs around them.
             * Only parsing ignores that surrounding whitespace.
             */
            return Integer.parseInt(cell.trim());
        }
        catch (NumberFormatException e)
        {
            throw new InvalidFileException(
                    "Invalid " + fieldName
                            + " in line: " + line
            );
        }
    }

    /*
     * ================= Getters =================
     */

    public Queue<RoomRecord> getRoomRecords()
    {
        return roomRecords;
    }

    public Queue<ConnectionRecord> getConnectionRecords()
    {
        return connectionRecords;
    }

    public Queue<ItemRecord> getItemRecords()
    {
        return itemRecords;
    }

    public Queue<MissionRecord> getMissionRecords()
    {
        return missionRecords;
    }

    public String getEntranceName()
    {
        return entranceName;
    }

    public String getExitName()
    {
        return exitName;
    }

    public int getInitialSanity()
    {
        return initialSanity;
    }

    public Leaderboard getLeaderboard()
    {
        return leaderboard;
    }

    public int getRoomCount()
    {
        return roomRecords.getSize();
    }

    public int getConnectionCount()
    {
        return connectionRecords.getSize();
    }

    public int getItemCount()
    {
        return itemRecords.getSize();
    }

    public int getMissionCount()
    {
        return missionRecords.getSize();
    }

    private void requireFields(
            String[] data,
            int requiredFields,
            String line
    )
            throws InvalidFileException
    {
        if (data.length < requiredFields)
        {
            throw new InvalidFileException(
                    "Malformed line: " + line
            );
        }
    }
}


/*
 * ================= Castle records =================
 */

class RoomRecord
{
    private String name;

    public RoomRecord(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return name;
    }
}

class ConnectionRecord
{
    private String roomA;
    private String roomB;
    private String requiredItemId;

    public ConnectionRecord(
            String roomA,
            String roomB,
            String requiredItemId
    )
    {
        this.roomA = roomA;
        this.roomB = roomB;
        this.requiredItemId = requiredItemId;
    }

    public String getRoomA()
    {
        return roomA;
    }

    public String getRoomB()
    {
        return roomB;
    }

    public String getRequiredItemId()
    {
        return requiredItemId;
    }

    public boolean isLocked()
    {
        return requiredItemId != null;
    }
}

class ItemRecord
{
    private String id;
    private String name;
    private String roomName;

    public ItemRecord(
            String id,
            String name,
            String roomName
    )
    {
        this.id = id;
        this.name = name;
        this.roomName = roomName;
    }

    public String getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public String getRoomName()
    {
        return roomName;
    }
}

class MissionRecord
{
    private String type;
    private String target;

    public MissionRecord(
            String type,
            String target
    )
    {
        this.type = type;
        this.target = target;
    }

    public String getType()
    {
        return type;
    }

    public String getTarget()
    {
        return target;
    }
}


/*
 * ================= Leaderboard =================
 */

class PlayerRecord
{
    private String playerName;
    private int sanityLost;
    private int sanityLeft;

    public PlayerRecord(
            String playerName,
            int sanityLost,
            int sanityLeft
    )
    {
        this.playerName = playerName;
        this.sanityLost = sanityLost;
        this.sanityLeft = sanityLeft;
    }

    public String getPlayerName()
    {
        return playerName;
    }

    public int getSanityLost()
    {
        return sanityLost;
    }

    public int getSanityLeft()
    {
        return sanityLeft;
    }
}

class Leaderboard
{
    private LeaderboardNode head;
    private int size;

    public Leaderboard()
    {
        head = null;
        size = 0;
    }

    public void insert(PlayerRecord record)
    {
        LeaderboardNode newNode =
                new LeaderboardNode(record);

        if (head == null ||
                record.getSanityLeft()
                        > head.getRecord().getSanityLeft())
        {
            newNode.setNext(head);
            head = newNode;
            size++;
            return;
        }

        LeaderboardNode current = head;

        while (current.getNext() != null &&
                current.getNext().getRecord()
                        .getSanityLeft()
                        >= record.getSanityLeft())
        {
            current = current.getNext();
        }

        newNode.setNext(current.getNext());
        current.setNext(newNode);
        size++;
    }

    public void display()
    {
        LeaderboardNode current = head;
        int rank = 1;

        while (current != null)
        {
            PlayerRecord record = current.getRecord();

            System.out.println(
                    rank + " : " + record.getPlayerName() + " : " + record.getSanityLost() + " : " + record.getSanityLeft()
            );

            current = current.getNext();
            rank++;
        }
    }

    public LeaderboardNode getHead()
    {
        return head;
    }

    public int getSize()
    {
        return size;
    }
}

class LeaderboardNode
{
    private PlayerRecord record;
    private LeaderboardNode next;

    public LeaderboardNode(PlayerRecord record)
    {
        this.record = record;
        this.next = null;
    }

    public PlayerRecord getRecord()
    {
        return record;
    }

    public LeaderboardNode getNext()
    {
        return next;
    }

    public void setNext(LeaderboardNode next)
    {
        this.next = next;
    }
}


/*
 * ================= Exception =================
 */

class InvalidFileException extends Exception
{
    public InvalidFileException(String message)
    {
        super(message);
    }
}
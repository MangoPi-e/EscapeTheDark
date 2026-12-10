public class Castle
{
    private Room entrance;
    private Room exit;
    private int roomCount;

    public Castle(Room entrance, Room exit, int roomCount)
    {
        this.entrance = entrance;
        this.exit = exit;
        this.roomCount = roomCount;
    }

    public Room getEntrance()
    {
        return entrance;
    }

    public Room getExit()
    {
        return exit;
    }

    public int getRoomCount()
    {
        return roomCount;
    }


}

class Room
{
    private String name;
    private SearchArea[] searchAreas;
    private LinkedList<Connection> connections;

    public Room(String name)
    {
        this.name = name;

        // Every room contains exactly 10 search areas.
        searchAreas = new SearchArea[10];
        for(int i=0; i<10;i++)
        {
            setSearchArea(i, new SearchArea("Container", 1, null));
        }

        // The number of connections depends on the room.
        connections = new LinkedList<Connection>();
    }

    public String getName()
    {
        return name;
    }

    public void addConnection(Connection connection)
    {
        connections.add(connection);
    }

    public Connection findConnection(String roomName)
    {
        Node<Connection> current = connections.getHead();

        while (current != null)
        {
            Connection connection = current.value;
            Room otherRoom = connection.getOtherRoom(this);

            if (otherRoom != null && otherRoom.getName().equals(roomName))
            {
                return connection;
            }

            current = current.next;
        }

        return null;
    }
    public Connection getConnection(int index)
    {
        if (index < 0)
        {
            return null;
        }

        Node<Connection> current =
                connections.getHead();

        int currentIndex = 0;

        while (current != null)
        {
            if (currentIndex == index)
            {
                return current.value;
            }

            current = current.next;
            currentIndex++;
        }

        return null;
    }

    public LinkedList<Connection> getConnections()
    {
        return connections;
    }

    public SearchArea getSearchArea(int index)
    {
        if (index < 0 || index > 9)
        {
            throw new IllegalArgumentException("Search area index must be from 0 to 9.");
        }
        return searchAreas[index];
    }

    public void setSearchArea(int index, SearchArea searchArea)
    {
        if (index < 0 || index > 9)
        {
            throw new IllegalArgumentException("Search area index must be from 0 to 9.");
        }

        searchAreas[index] = searchArea;
    }
    public Item checkSearchArea(int index, Player player)
    {
        if (index < 0 || index > 9)
        {
            throw new IllegalArgumentException("Search area index must be from 0 to 9.");
        }

        if (player == null)
        {
            throw new IllegalArgumentException("Player cannot be null.");
        }
        player.decrease_sanity(searchAreas[index].getCost());

        Item item = searchAreas[index].takeItem();

        if (item == null)
        {
            return null;
        }

        player.getInventory().add(
                item.getId(),
                item.getName()
        );

        item.setCurrentRoom(null);
        item.setInInventory(true);

        return item;
    }
}


class SearchArea
{
    private String name;

    // The number of moves required to search this area.
    // The exact rules for this cost will be decided later.
    private int cost;

    // null means this search area currently contains no item.
    private Item item;

    public SearchArea(String name, int cost, Item item)
    {
        this.name = name;
        this.cost = cost;
        this.item = item;
    }

    public String getName()
    {
        return name;
    }

    public int getCost()
    {
        return cost;
    }

    public Item getItem()
    {
        return item;
    }

    public boolean containsItem()
    {
        return item != null;
    }

    public Item takeItem()
    {
        Item takenItem = item;
        item = null;
        return takenItem;
    }

    public void placeItem(Item item)
    {
        this.item = item;
    }
}

class Connection
{
    private Room roomA;
    private Room roomB;
    private boolean locked;
    private String requiredItemId;

    public Connection(Room roomA, Room roomB, boolean locked, String requiredItemId)
    {
        this.roomA = roomA;
        this.roomB = roomB;
        this.locked = locked;
        this.requiredItemId = requiredItemId;
    }

    public Room getOtherRoom(Room currentRoom)
    {
        if (currentRoom == roomA)
        {
            return roomB;
        }

        if (currentRoom == roomB)
        {
            return roomA;
        }

        return null;
    }

    public boolean connectsTo(Room room)
    {
        return room == roomA || room == roomB;
    }

    public boolean isLocked()
    {
        return locked;
    }

    public String getRequiredItemId()
    {
        return requiredItemId;
    }

    public void unlock()
    {
        locked = false;
    }

    public void lock()
    {
        locked = true;
    }

    public Room getRoomA()
    {
        return roomA;
    }

    public Room getRoomB()
    {
        return roomB;
    }
}
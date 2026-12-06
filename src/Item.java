public class Item
{
    private String id;
    private String name;
    private Room currentRoom;
    private boolean inInventory;

    public Item(String id, String name, Room currentRoom)
    {
        this.id = id;
        this.name = name;
        this.currentRoom = currentRoom;
        this.inInventory = false;
    }

    public String getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    public void setCurrentRoom(Room room)
    {
        currentRoom = room;
    }

    public boolean isInInventory()
    {
        return inInventory;
    }

    public void setInInventory(boolean value)
    {
        inInventory = value;
    }
}
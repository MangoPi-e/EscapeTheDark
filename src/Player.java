 public class Player
{
    private String name;
    private Room currentRoom;
    private Inventory inventory;
    private int Sanity;

    public Player(String name,
                  Room startingRoom,
                  int letterCount,
                  int numberCount)
    {
        this.name = name;
        this.currentRoom = startingRoom;
        this.inventory = new Inventory(letterCount, numberCount);
    }

    public int getSanity() {
        return Sanity;
    }

    public void increase_sanity(int amount)
    {
        Sanity+= amount;
    }
    public void decrease_sanity(int amount)
    {
        Sanity-=amount;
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

    public Inventory getInventory()
    {
        return inventory;
    }
}

class InventoryEntry
{
    private String ItemName;
    private boolean availability;

    InventoryEntry(String name)
    {
        this.availability = false;
        this.ItemName = name;
    }

    void remove(){availability=false;}
    void add(){availability=true;}
    public String getItemName(){return ItemName;}
    public boolean isAvailable(){return availability;}
}

class Inventory
{
    private InventoryEntry[][] items;

    public Inventory(int letterCount, int numberCount)
    {
        items = new InventoryEntry[letterCount][numberCount];

        for (int i = 0; i < letterCount; i++)
        {
            for (int j = 0; j < numberCount; j++)
            {
                items[i][j] = new InventoryEntry("-");
            }
        }
    }

    private int getLetterIndex(String itemId)
    {
        return itemId.charAt(0) - 'A';
    }

    private int getNumberIndex(String itemId)
    {
        return Integer.parseInt(itemId.substring(1));
    }

    public void add(String itemId, String itemName)
    {
        int letter = getLetterIndex(itemId);
        int number = getNumberIndex(itemId);

        items[letter][number] = new InventoryEntry(itemName);
        items[letter][number].add();
    }

    public void remove(String itemId)
    {
        int letter = getLetterIndex(itemId);
        int number = getNumberIndex(itemId);

        items[letter][number].remove();
    }

    public boolean contains(String itemId)
    {
        int letter = getLetterIndex(itemId);
        int number = getNumberIndex(itemId);

        return items[letter][number].isAvailable();
    }

    public String getName(String itemId)
    {
        int letter = getLetterIndex(itemId);
        int number = getNumberIndex(itemId);

        return items[letter][number].getItemName();
    }

    public void display()
    {
        boolean empty = true;

        for (int i = 0; i < items.length; i++)
        {
            for (int j = 0; j < items[i].length; j++)
            {
                if (items[i][j].isAvailable())
                {
                    char letter = (char) ('A' + i);

                    System.out.println(
                            letter + "" + j + ": " + items[i][j].getItemName()
                    );

                    empty = false;
                }
            }
        }

        if (empty)
        {
            System.out.println("Inventory: empty");
        }
    }
}
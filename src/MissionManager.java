public class MissionManager
{
    Node<Mission> ActiveMission;
    LinkedList<Mission> missions;

    MissionManager(Node<Mission> activeMission, LinkedList<Mission> missions)
    {
        this.ActiveMission = activeMission;
        this.missions = missions;
    }

    void check_mission_progress(Player player)
    {
        Inventory inv = player.getInventory();
        if(ActiveMission.value.getType().equals("REACH"))
        {
            if(player.getCurrentRoom().getName() == ActiveMission.value.getTarget())
            {
                next_mission();
            }
        }
        else
        {
            if(inv.contains(ActiveMission.value.getTarget()))
            {
                inv.remove(ActiveMission.value.getTarget());
                next_mission();
            }
        }
    }

    public void next_mission()
    {
        if (ActiveMission == null)
        {
            return;
        }

        System.out.println(
                "Mission completed: "
                        + ActiveMission.value.getType()
                        + " "
                        + ActiveMission.value.getTarget()
        );

        if (ActiveMission.is_tail())
        {
            System.out.println("Congrats, you've finished the game!");

            ActiveMission = null;
            GameManager.EndSession();
        }
        else
        {
            ActiveMission = ActiveMission.next;

            System.out.println("New mission: " + ActiveMission.value.getType() + " " + ActiveMission.value.getTarget());
        }
    }
}

class Mission
{
    public static final String COLLECT = "COLLECT";
    public static final String REACH = "REACH";

    private String type;
    private String target;
    private boolean completed;

    public Mission(String type, String target)
    {
        if (!type.equals(COLLECT) &&
                !type.equals(REACH))
        {
            throw new IllegalArgumentException(
                    "Invalid mission type."
            );
        }

        this.type = type;
        this.target = target;
        this.completed = false;
    }

    public String getType()
    {
        return type;
    }

    public String getTarget()
    {
        return target;
    }

    public boolean isCompleted()
    {
        return completed;
    }

    public void complete()
    {
        completed = true;
    }

    public void reset()
    {
        completed = false;
    }

    public boolean targetsItem(String itemId)
    {
        return type.equals(COLLECT) && target.equals(itemId);
    }

    public boolean targetsRoom(String roomName)
    {
        return type.equals(REACH) &&  target.equals(roomName);
    }
}
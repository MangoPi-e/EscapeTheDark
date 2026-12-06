import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Loader
{
    private void readCastleFile(String filePath)
            throws InvalidCastleFileException
    {
        try
        {
            BufferedReader reader =new BufferedReader(new FileReader(filePath));

            String line;

            while ((line = reader.readLine()) != null)
            {
                line = line.trim();

                if (line.isEmpty() ||
                        line.startsWith("#"))
                {
                    continue;
                }

                readCastleLine(line);
            }

            reader.close();
        }
        catch (IOException e)
        {
            throw new InvalidCastleFileException("Could not read castle file: " + filePath);
        }

        //validateLoadedData();
    }

    private void readCastleLine(String line)
            throws InvalidCastleFileException
    {
        String[] data = line.split(",");

        for (int i = 0; i < data.length; i++)
        {
            data[i] = data[i].trim();
        }

        switch (data[0])
        {
            case "ROOM":
                //readRoom(data, line);
                break;

            case "CONNECT":
                //readConnection(data, line);
                break;

            case "ITEM":
                //readItem(data, line);
                break;

            case "MISSION":
                //readMission(data, line);
                break;

            case "START":
                //readStart(data, line);
                break;

            case "EXIT":
                //readExit(data, line);
                break;

            case "SANITY":
                //readSanity(data, line);
                break;

            default:
                throw new InvalidCastleFileException(
                        "Unknown command: " + data[0]
                );
        }
    }

    private void validateLoadedData()
            throws InvalidCastleFileException
    {
        if (roomRecords.isEmpty())
        {
            throw new InvalidCastleFileException(
                    "The castle must contain at least one room."
            );
        }

        if (connectionRecords.isEmpty())
        {
            throw new InvalidCastleFileException(
                    "The castle must contain at least one connection."
            );
        }

        if (missionRecords.isEmpty())
        {
            throw new InvalidCastleFileException(
                    "The castle must contain at least one mission."
            );
        }

        if (entranceName == null ||
                entranceName.isEmpty())
        {
            throw new InvalidCastleFileException(
                    "The START line is missing."
            );
        }

        if (exitName == null ||
                exitName.isEmpty())
        {
            throw new InvalidCastleFileException(
                    "The EXIT line is missing."
            );
        }

        if (initialSanity < 0)
        {
            throw new InvalidCastleFileException(
                    "The SANITY line is missing or invalid."
            );
        }
    }
}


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

class InvalidCastleFileException extends Exception
{
    public InvalidCastleFileException(String message)
    {
        super(message);
    }
}
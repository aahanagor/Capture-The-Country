import java.util.ArrayList;
import java.util.List;


public class Player
{
    private final String name;
    private String color;
    @SuppressWarnings("FieldMayBeFinal")
    private List<String> conqueredCountries;
    private final String startCountry;
    private int maxDistance;
    private int numFarPowerUps = 2;
    private String recentCountry;       //last clicked country
    private boolean hasReceivedDistanceHint;

    public Player(String name, String color, String country)
    {
        this.name = name;
        this.color = color;
        this.conqueredCountries = new ArrayList<>();
        startCountry  = country;
        maxDistance = 2;
        hasReceivedDistanceHint = false;
    }

    public void useDistanceHint()
    {
        hasReceivedDistanceHint = true;
    }

    public boolean hasDistanceHintAvailable()
    {
        return hasReceivedDistanceHint;
    }

    public void setRecentCountry(String country)
    {
        recentCountry = country;
    }

    public String getRecentCountry()
    {
        return recentCountry;
    }

    public boolean checkCountry(String country)
    {
        for(String conqueredCountry : conqueredCountries)
        {
            if(CountriesGraph.bfs(conqueredCountry, country).size() <= maxDistance)
            {
                return true;
            }
        }

        return false;
    }

    public void useFarPowerUp()
    {
        numFarPowerUps--;
    }

    public int getNumFarPowerUps()
    {
        return numFarPowerUps;
    }

    public void incrementMaxDistance()
    {
        maxDistance++;
    }

    public int getMaxDistance()
    {
        return maxDistance;
    }

    public String getStart()
    {
        return startCountry;
    }

    public String getName()
    {
        return name;
    }

    public String getColor()
    {
        return color;
    }

    public void setColor(String color)
    {
        this.color = color;
    }

    public List<String> getPath()
    {
        return CountriesGraph.bfs(conqueredCountries);
    }

    public List<String> getConqueredCountries()
    {
        return conqueredCountries;
    }

    @Override
    public String toString()
    {
        return name;
    }
}
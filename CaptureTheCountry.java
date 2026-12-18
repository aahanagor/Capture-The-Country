import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class CaptureTheCountry extends Server 
{
    public String startingCountry1;
    public String startingCountry2;
    private final String goldenCountry;
    private final ArrayList<String> usedCountries = new ArrayList<>();

    public CountriesGraph graph;

    private final Player player1;
    private final Player player2;
    private Player currentPlayer, opponentPlayer;

    private boolean isPlayer1Turn = true;
    private boolean gameOver = false;

    private final Map<String, String> powerupMap = new HashMap<>();        //holds country name and corresponding powerup
    private final Set<String> neighbors;
    private int hintCount;
    @SuppressWarnings("unused")
    private boolean oneColorPath = false;
    private String playerToSkip = "";

    public CaptureTheCountry() 
    {
        graph = new CountriesGraph();
        graph.loadData("CountryBorders.CSV");

        goldenCountry = graph.getRandomCountry();        //choose golden country randomly
        usedCountries.add(goldenCountry);
        System.out.println("Golden Country: " + goldenCountry);

        List<String> path;

        //set up for player 1
        do 
        {
            startingCountry1 = graph.getRandomCountry();
            path = graph.bfsExclude(startingCountry1, goldenCountry, null);
        } 
        while (startingCountry1.equals(goldenCountry) || path.size() < 2);
        
        usedCountries.add(startingCountry1);
        player1 = new Player("player1", "yellow", startingCountry1);
        player1.getConqueredCountries().add(startingCountry1);
        System.out.println("Path for Player 1: " + path);
        path.clear();
        
        //setup for player2
        do 
        {
            startingCountry2 = graph.getRandomCountry();
            path = graph.bfsExclude(startingCountry2, goldenCountry, startingCountry1);
        } 
        while (startingCountry2.equals(goldenCountry) || startingCountry2.equals(startingCountry1) || path.size() < 2);
        
        usedCountries.add(startingCountry2);
        player2 = new Player("player2", "red", startingCountry2);
        player2.getConqueredCountries().add(startingCountry2);
        System.out.println("Player2 starts at: " + player2.getStart() + " (" + player2.getColor() + ")");
        System.out.println("Path for Player 2: " + path);
        path.clear();

        addCountryColor(player1.getStart(), player1.getColor());
        addCountryColor(player2.getStart(), player2.getColor());

        String[] powerups = {"skipturn", "onecolorpath", "neighborhint", "removecountry", "countryhint"};

        for (int i = 0; i < 15; i++) 
        {
            String country = graph.getRandomCountry();

            while (usedCountries.contains(country))
            {
                country = graph.getRandomCountry();
            }

            usedCountries.add(country);
            String powerup = powerups[i % 5];
            powerupMap.put(country, powerup);

            /*if ("skipturn".equals(powerup))
                addCountryColor(country, "#FFA500"); // Orange

            else if ("onecolorpath".equals(powerup))
                addCountryColor(country, "#008000"); // Green

            else if ("neighborhint".equals(powerup))
                addCountryColor(country, "#00FFFF"); // Cyan

            else if ("removecountry".equals(powerup))
                addCountryColor(country, "#800080"); // Purple

            else if ("countryhint".equals(powerup))
                addCountryColor(country, "#FF00FF"); // Magenta*/
        }                  //set the random countries

        neighbors = new HashSet<>(CountriesGraph.getNeighbors(goldenCountry));            //get the neighbhors of golden country
        updateTurnDisplay();
    }

    @Override
    public void getColorPath() 
    {
        for (String s : player1.getPath()) 
        {
            addCountryColor(s, player1.getColor());
        }
        for (String s : player2.getPath()) 
        {
            addCountryColor(s, player2.getColor());
        }
    }

    @Override
    public void getInputCountries(String c1, String c2) 
    {
        this.startingCountry1 = c1;
        this.startingCountry2 = c2;
        updateTurnDisplay();
        getColorPath();
    }

    private void updateTurnDisplay() 
    {
        addCountryColor("distance", (isPlayer1Turn ? player1.getName() : player2.getName()) + "'s turn");
    }

    @Override
    public void handleClick(String country) 
    {
        if (gameOver) 
        {
            addCountryColor("distance", "Game Over! Rerun program to play again.");
            return;
        }
        if (country.equals(player1.getStart()) || country.equals(player2.getStart())) 
        {
            addCountryColor("distance", "You cannot conquer a starting country!");
            return;
        }

        if(isPlayer1Turn)
        {
            currentPlayer = player1;
            opponentPlayer = player2;
        }
        else
        {
            currentPlayer = player2;
            opponentPlayer = player1;
        }

        if (playerToSkip.equals(currentPlayer.getName())) 
        {
            addCountryColor("distance", "Your turn is skipped!");
            playerToSkip = "";
            isPlayer1Turn = !isPlayer1Turn;
            return;
        }

        if(powerupMap.containsKey(country)) //country is clicked country.
        {
            List<String> bestPath = null;
            int minDistance = Integer.MAX_VALUE;
            for (String s : currentPlayer.getConqueredCountries()) 
            {
                List<String> path = graph.bfsExclude(s, country, opponentPlayer.getStart());
                if (!path.isEmpty() && path.size() < minDistance) 
                {
                    minDistance = path.size();
                    bestPath = path;
                }
            }


            if (bestPath == null || bestPath.size() < 2)
            {
                addCountryColor("distance", "No path to selected country! Try again " + currentPlayer.getName());
                return;
            }

            for (String s : bestPath) 
            {
                opponentPlayer.getConqueredCountries().remove(s);
                currentPlayer.getConqueredCountries().add(s);
                if (currentPlayer == player1)
                {
                    player1.setRecentCountry(s);
                }
                else
                {
                    player2.setRecentCountry(s);
                }
                addCountryColor(s, currentPlayer.getColor());
            }

            String powerup = powerupMap.remove(country);
            powerUpEnabled(powerup, currentPlayer, opponentPlayer);

            if (currentPlayer.getConqueredCountries().contains(goldenCountry)) 
            {
                gameOver = true;
                addCountryColor("distance", "🏆 " + currentPlayer.getName() + " has won by conquering the Golden Country! It was " + goldenCountry);
                return;
            }

            updateConqueredCountryColors(currentPlayer);
            isPlayer1Turn = !isPlayer1Turn;
            updateTurnDisplay();
            return;
        }

        boolean conquerable = currentPlayer.getConqueredCountries().stream()
                .anyMatch(s -> graph.getDistance(s, country) <= currentPlayer.getMaxDistance());

        if (!conquerable && currentPlayer.getNumFarPowerUps() > 0) 
        {
            currentPlayer.useFarPowerUp();
            addCountryColor("distance", "You used a far power up! You can now conquer this country.");
        } 
        else if (!conquerable) 
        {
            addCountryColor("distance", "You cannot conquer this country! Pick a country within your distance.");
            return;
        }

        List<String> bestPath = null;
        int minDistance = Integer.MAX_VALUE;
        for (String s : currentPlayer.getConqueredCountries()) 
        {
            List<String> path = graph.bfsExclude(s, country, opponentPlayer.getStart());
            if (!path.isEmpty() && path.size() < minDistance) 
            {
                minDistance = path.size();
                bestPath = path;
            }
        }

        System.out.println("bestPath: " + bestPath);

        if (bestPath == null || bestPath.isEmpty() || bestPath.size() < 2) 
        {
            addCountryColor("distance", "No path to selected country! Try again " + currentPlayer.getName());
            return;
        }

        for (String s : bestPath) 
        {
            opponentPlayer.getConqueredCountries().remove(s);
            currentPlayer.getConqueredCountries().add(s);

            if (currentPlayer == player1) 
            {
                player1.setRecentCountry(s);
            }
            else
            {
                player2.setRecentCountry(s);
            }

            addCountryColor(s, currentPlayer.getColor());
        }

        if (currentPlayer.getConqueredCountries().contains(goldenCountry)) 
        {
            gameOver = true;
            addCountryColor("distance", "🏆 " + currentPlayer.getName() + " has won by conquering the Golden Country! It was " + goldenCountry);
            return;
        }

        updateConqueredCountryColors(currentPlayer);

        if (currentPlayer.hasDistanceHintAvailable() && currentPlayer.getConqueredCountries().size() >= 15) 
        {
            currentPlayer.useDistanceHint();
            generateDistanceHint();
        } 

        isPlayer1Turn = !isPlayer1Turn;
        updateTurnDisplay();
    }

    private void updateConqueredCountryColors(Player currentPlayer) 
    {
        List<String> conquered = new ArrayList<>(currentPlayer.getConqueredCountries());
        int minDistance = Integer.MAX_VALUE;
        int maxDistance = Integer.MIN_VALUE;
        Map<String, Integer> distances = new HashMap<>();

        for (String c : conquered)
        {
            int distance = graph.getDistance(goldenCountry, c);
            distances.put(c, distance);
            minDistance = Math.min(minDistance, distance);
            maxDistance = Math.max(maxDistance, distance);
        }

        for (String c : conquered) 
        {
            int distance = distances.get(c);
            float normalized = (maxDistance == minDistance) ? 0f : (float) (distance - minDistance) / (maxDistance - minDistance);
            float saturation = 1.0f - normalized;
            Color color = currentPlayer == player1 ? Color.getHSBColor(0.15f, saturation, 1.0f) : Color.getHSBColor(0.0f, saturation, 1.0f);
            String hexColor = String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
            addCountryColor(c, hexColor);
        }
    }

    public void powerUpEnabled(String powerup, Player currentPlayer, Player opponentPlayer) 
    {
        switch (powerup) 
        {
            case "skipturn" -> {
                showHintDialog("Power Up: You skipped your opponent's turn!");
                playerToSkip = opponentPlayer.getName();
            }

            case "onecolorpath" -> {
                addCountryColor("distance", "Penalty: Both player's path will now be a single color!");
                oneColorPath = true;
            }
            case "neighborhint" -> {
                if (!neighbors.isEmpty()) 
                {
                    Iterator<String> it = neighbors.iterator();
                    String c = it.next();
                    it.remove();
                    showHintDialog("Hint: Neighboring country of golden is: " + c);
                } 
                else
                {
                    showHintDialog("No more neighboring hints available.");
                }
            }
            case "countryhint" -> {
                hintCount++;
                if (hintCount % 2 == 1)
                {
                    showHintDialog("Hint: Golden country starts with: " + goldenCountry.charAt(0));
                }
                else
                {
                    showHintDialog( "Hint: Golden country ends with: " + goldenCountry.charAt(goldenCountry.length() - 1));
                }
                getColorPath();
            }
            case "removecountry" -> {
                if (!opponentPlayer.getConqueredCountries().isEmpty()) 
                {
                    String removed = opponentPlayer.getConqueredCountries().remove(opponentPlayer.getConqueredCountries().size() - 1);
                    showHintDialog( "Powerup: Removed " + removed + " from opponent's path!");
                    addCountryColor(removed, "#808080");
                    getColorPath();
                }
            }
        }
    }

    public void generateDistanceHint() 
    {
        showHintDialog("Hint for "+currentPlayer+" The golden country is " + graph.getDistance(goldenCountry, currentPlayer.getRecentCountry()) + " countries away from " + currentPlayer.getRecentCountry());
    }

    private void showHintDialog(String message) 
    {
        JFrame frame = new JFrame();
        frame.setAlwaysOnTop(true);
        JOptionPane.showMessageDialog(frame, message, "POWER UP", JOptionPane.INFORMATION_MESSAGE);
        frame.dispose();
    }

    public static void main(String[] args) 
    {
        Server server = new CaptureTheCountry();
        server.run();
        server.openURL();
    }
}

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a .pingu level file and turns it into real game objects.
 * This is the only class that knows the file is JSON, and the only
 * one that imports Gson.
 */
public class LevelInterpreter
{
    // Newest .pingu format version this game understands
    private static final int SUPPORTED_VERSION = 1;


    // =========================================================
    // WHAT THE GAME GETS BACK
    // =========================================================

    public static class Level
    {
        public final String name;
        public final Player player;
        public final Goal goal;
        public final Platform[] platforms;
        public final Enemy[] enemies;

        public Level(String name, Player player, Goal goal,
                     Platform[] platforms, Enemy[] enemies)
        {
            this.name = name;
            this.player = player;
            this.goal = goal;
            this.platforms = platforms;
            this.enemies = enemies;
        }
    }


    // =========================================================
    // DATA CLASSES
    // Plain containers whose field names match the JSON keys.
    // Gson fills them in automatically.
    // =========================================================

    private static class LevelData
    {
        String format;
        int version;
        String name;
        PointData player;
        PointData goal;
        List<PlatformData> platforms;
        List<EnemyData> enemies;
    }

    private static class PointData
    {
        double x, y;
    }

    private static class PlatformData
    {
        double x, y, width, height;
    }

    private static class EnemyData
    {
        String type;
        double x, y;
    }


    // =========================================================
    // LOADING
    // =========================================================

    /**
     * Loads a level from a .pingu file.
     *
     * @throws IOException with a readable message if the file is
     *         missing, isn't valid JSON, or doesn't describe a
     *         valid level
     */
    public static Level load(String path) throws IOException
    {
        // 1. Read the file's text
        String json;

        try
        {
            json = Files.readString(Path.of(path), StandardCharsets.UTF_8);
        }
        catch (NoSuchFileException e)
        {
            throw new IOException("Level file not found: " + path);
        }


        // 2. Let Gson fill in the data classes
        LevelData data;

        try
        {
            data = new Gson().fromJson(json, LevelData.class);
        }
        catch (JsonSyntaxException e)
        {
            throw new IOException("Not valid JSON: " + e.getMessage());
        }


        // 3. Check it really is a usable .pingu level
        if (data == null)
            throw new IOException("Level file is empty.");

        if (!"pingu".equals(data.format))
            throw new IOException("Not a PInGU level file (missing \"format\": \"pingu\").");

        if (data.version > SUPPORTED_VERSION)
            throw new IOException(
                "This level uses format version " + data.version
                + ", but this game only understands up to version "
                + SUPPORTED_VERSION + ". Update JPEnGUIn.");

        if (data.player == null)
            throw new IOException("Level is missing a \"player\" spawn.");

        if (data.goal == null)
            throw new IOException("Level is missing a \"goal\".");


        // 4. Build the real game objects
        Player player = new Player(data.player.x, data.player.y);

        Goal goal = new Goal(data.goal.x, data.goal.y);

        List<Platform> platformList = new ArrayList<>();

        if (data.platforms != null)
        {
            for (PlatformData p : data.platforms)
                platformList.add(new Platform(p.x, p.y, p.width, p.height));
        }

        List<Enemy> enemyList = new ArrayList<>();

        if (data.enemies != null)
        {
            for (EnemyData e : data.enemies)
                enemyList.add(createEnemy(e));
        }

        String name = (data.name != null) ? data.name : path;

        return new Level(
            name,
            player,
            goal,
            platformList.toArray(new Platform[0]),
            enemyList.toArray(new Enemy[0])
        );
    }


    // =========================================================
    // PEEKING AT A LEVEL'S NAME (used by the level menu)
    // =========================================================

    /**
     * Returns the "name" stored in a .pingu file, or null if the file
     * can't be read or has no name. Never throws -- a broken file just
     * gets listed under its filename instead.
     */
    public static String readName(String path)
    {
        try
        {
            String json = Files.readString(Path.of(path), StandardCharsets.UTF_8);

            LevelData data = new Gson().fromJson(json, LevelData.class);

            if (data != null && data.name != null && !data.name.isBlank())
                return data.name;
        }
        catch (IOException | JsonSyntaxException e)
        {
            // Fall through: caller will use the filename
        }

        return null;
    }


    // =========================================================
    // ENEMY FACTORY
    // Add one case here for each new enemy class you create.
    // =========================================================

    private static Enemy createEnemy(EnemyData e) throws IOException
    {
        if (e.type == null)
            throw new IOException("An enemy is missing its \"type\".");

        switch (e.type.toLowerCase())
        {
            case "goomba":
                return new Enemy.Goomba(e.x, e.y);

            case "swooper":
                return new Enemy.Swooper(e.x, e.y);

            case "crusher":
                return new Enemy.Crusher(e.x, e.y);

            default:
                throw new IOException("Unknown enemy type: \"" + e.type + "\"");
        }
    }
}
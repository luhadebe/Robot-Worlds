package za.co.wethinkcode.robots.DataBaseLayer;

import net.lemnik.eodsql.BaseQuery;
import net.lemnik.eodsql.Select;
import net.lemnik.eodsql.Update;

import java.util.List;

public interface WorldDAI extends BaseQuery {
    //SELECT
    @Select("SELECT w.world_id, w.name, w.size FROM world_names w WHERE w.name=?{1}")
    WorldDO getWorldByName(String name);

    @Select("SELECT o.id, o.type, o.x ,o.y FROM obstacles o WHERE id IN " +
            "(SELECT obstacle_id FROM world_obstacles " +
            "WHERE world_id = (SELECT world_id FROM world_names " +
            "WHERE name=?{1}))")
    List<ObstacleDO> getObstaclesByWorldName(String name);

    @Select("SELECT o.id, o.type, o.x ,o.y FROM obstacles o WHERE o.id=?{1}")
    ObstacleDO getObstacleById(int id);

    @Select("SELECT MAX(ID) FROM obstacles")
    int recentlyAddedObstacleId();

    @Select("SELECT MAX(world_id) FROM world_names")
    int recentlyAddedWorldId();

    @Select("SELECT * FROM world_names")
    List<WorldDO> getWorlds();

    //INSERT
    @Update("INSERT INTO obstacles (type,x,y) VALUES (?{1},?{2},?{3})")
    void addObstacle(String type, int x, int y);

    @Update("INSERT INTO world_names (name,size) VALUES (?{1},?{2})")
    void addWorld(String name, int size);

    @Update("INSERT INTO world_obstacles (world_id,obstacle_id) VALUES (?{1},?{2})")
    void addWorldToObstacleLink(int world_id, int obstacle_id);

    //DELETE
    @Update("DELETE FROM world_obstacles WHERE world_id=?{1}")
    void removeWorldToObstacleLink(int world_id);

    @Update("DELETE FROM world_names WHERE world_id=?{1}")
    void removeWorld(int world_id);

    @Update("DELETE FROM obstacles WHERE id=?{1}")
    void removeObstacle(int obstacle_id);

}


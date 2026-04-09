package elte.games.model.core.Transport;

import com.badlogic.gdx.math.Vector2;
import elte.games.model.core.map.Map;
import elte.games.model.core.map.RoadTile;

import java.util.*;

public class RoadPathfinder {

    private static class Node implements Comparable<Node> {
        int x, y;
        float gCost, hCost;
        Node parent;

        Node(int x, int y, float gCost, float hCost, Node parent) {
            this.x = x; this.y = y;
            this.gCost = gCost; this.hCost = hCost;
            this.parent = parent;
        }

        float fCost() { return gCost + hCost; }

        @Override
        public int compareTo(Node other) {
            return Float.compare(this.fCost(), other.fCost());
        }
    }

    public static List<Vector2> findPath(Map map, int startX, int startY, int targetX, int targetY) {
        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Set<String> closedSet = new HashSet<>();

        openSet.add(new Node(startX, startY, 0, heuristic(startX, startY, targetX, targetY), null));

        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}}; // N, S, E, W

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.x == targetX && current.y == targetY) {
                return retracePath(current);
            }

            closedSet.add(current.x + "," + current.y);

            for (int[] dir : directions) {
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];

                if (!map.isInBounds(nx, ny) || closedSet.contains(nx + "," + ny)) continue;

                // CRITICAL: Vehicles can only drive on roads!
                if (!(map.getTile(nx, ny) instanceof RoadTile)) continue;

                float newGCost = current.gCost + 1; // 1 tile movement cost
                openSet.add(new Node(nx, ny, newGCost, heuristic(nx, ny, targetX, targetY), current));
            }
        }
        return new ArrayList<>(); // No path found!
    }

    private static float heuristic(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2); // Manhattan distance
    }

    private static List<Vector2> retracePath(Node endNode) {
        List<Vector2> path = new ArrayList<>();
        Node current = endNode;
        while (current.parent != null) { // Stop before adding the start tile
            path.add(0, new Vector2(current.x, current.y));
            current = current.parent;
        }
        return path;
    }
}

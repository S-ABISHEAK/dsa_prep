
import java.util.*;

class LockingTree {

    static List<String> nodes = new ArrayList<>();     // [World, Asia, Africa, China, India, ...]
    static Map<String, Integer> indexMap = new HashMap<>();     // {World=0, Asia=1, China=3}
    static Map<String, Integer> lockedBy = new HashMap<>();     // {China=9, India=9}

    static int m;

    // Check whether any ancestor is locked
    static boolean hasLockedAncestor(int index) {

        while (index > 0) {
            index = (index - 1) / m;

            String parent = nodes.get(index);

            if (lockedBy.containsKey(parent))
                return true;
        }

        return false;
    }

    // Find all locked descendants using BFS
    static List<String> getLockedDescendants(int index) {

        List<String> result = new ArrayList<>();
        Queue<Integer> queue = new ArrayDeque<>();

        queue.add(index);

        while (!queue.isEmpty()) {

            int current = queue.poll();

            int firstChild = current * m + 1;

            for (int j = 0; j < m; j++) {

                int child = firstChild + j;

                if (child >= nodes.size()) // m = 3 and some parent can have only 2 or 1 children...
                    break;

                String childName = nodes.get(child);

                if (lockedBy.containsKey(childName))
                    result.add(childName);

                queue.add(child);
            }
        }

        return result;
    }

    // Operation 1: Lock
    static boolean lock(String name, int uid) {

        Integer index = indexMap.get(name);

        if (index == null)
            return false;

        // Node already locked
        if (lockedBy.containsKey(name))
            return false;

        // Ancestor is locked
        if (hasLockedAncestor(index))
            return false;

        // Descendant is locked
        if (!getLockedDescendants(index).isEmpty())
            return false;

        lockedBy.put(name, uid);

        return true;
    }

    // Operation 2: Unlock
    static boolean unlock(String name, int uid) {

        if (!Objects.equals(lockedBy.get(name), uid))
            return false;

        lockedBy.remove(name);

        return true;
    }

    // Operation 3: Upgrade
    static boolean upgrade(String name, int uid) {

        Integer index = indexMap.get(name);

        if (index == null)
            return false;

        // Current node must be unlocked
        if (lockedBy.containsKey(name))
            return false;

        // No locked ancestor allowed
        if (hasLockedAncestor(index))
            return false;

        List<String> descendants =
                getLockedDescendants(index);

        // At least one locked descendant required
        if (descendants.isEmpty())
            return false;

        // Every locked descendant must belong to uid
        for (String child : descendants) {

            if (!Objects.equals(lockedBy.get(child), uid))
                return false;
        }

        // Unlock all locked descendants
        for (String child : descendants) {
            lockedBy.remove(child);
        }

        // Lock current node
        lockedBy.put(name, uid);

        return true;
    }

    public static void main(String[] args) {

        int n = 7;
        m = 2;

        nodes = Arrays.asList(
                "World",
                "Asia",
                "Africa",
                "China",
                "India",
                "SouthAfrica",
                "Egypt"
        );

        // Precompute node indices
        for (int i = 0; i < n; i++) {
            indexMap.put(nodes.get(i), i);
        }

        String[] queries = {
                "1 China 9",
                "1 India 9",
                "3 Asia 9",
                "2 India 9",
                "2 Asia 9"
        };

        for (String query : queries) {

            String[] parts = query.split(" ");

            int operation = Integer.parseInt(parts[0]);
            String name = parts[1];
            int uid = Integer.parseInt(parts[2]);

            boolean result = false;

            switch (operation) {

                case 1:
                    result = lock(name, uid);
                    break;

                case 2:
                    result = unlock(name, uid);
                    break;

                case 3:
                    result = upgrade(name, uid);
                    break;
            }

            System.out.println(result);
        }
    }
}

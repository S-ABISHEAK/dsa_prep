import java.util.*;
class TreeofLockingSpace {
    static class Node {
        String name;
        Node parent;
        List<Node> children = new ArrayList<>();

        // -1 means unlocked
        int lockedBy = -1;

        Node(String name) {
            this.name = name;
        }
    }

    static class LockingTree {

        private final Map<String, Node> nodeMap = new HashMap<>();
        private final Node root;
        private final int m;

        // Build a tree from node names and parent-child edges
        LockingTree(String rootName, int m,
                    List<String> names,
                    String[][] edges) {

            if (m < 1)
                throw new IllegalArgumentException("Invalid m");

            if (rootName == null || names == null || edges == null)
                throw new IllegalArgumentException("Null input");

            this.m = m;

            // Create nodes
            for (String name : names) {
                if (name == null || nodeMap.containsKey(name))
                    throw new IllegalArgumentException("Invalid or duplicate name");

                nodeMap.put(name, new Node(name));
            }

            root = nodeMap.get(rootName);

            if (root == null)
                throw new IllegalArgumentException("Root not found");

            // Connect parent and child nodes
            for (String[] edge : edges) {

                if (edge == null || edge.length != 2)
                    throw new IllegalArgumentException("Invalid edge");

                Node parent = nodeMap.get(edge[0]);
                Node child = nodeMap.get(edge[1]);

                if (parent == null || child == null)
                    throw new IllegalArgumentException("Unknown node");

                if (child == root || child.parent != null)
                    throw new IllegalArgumentException("Invalid parent");

                if (parent.children.size() >= m)
                    throw new IllegalArgumentException("Too many children");

                parent.children.add(child);
                child.parent = parent;
            }

            // Verify that all nodes are reachable from root
            Set<Node> visited = new HashSet<>();
            Queue<Node> queue = new ArrayDeque<>();
            queue.add(root);

            while (!queue.isEmpty()) {

                Node current = queue.poll();

                if (!visited.add(current))
                    throw new IllegalArgumentException("Cycle detected");

                queue.addAll(current.children);
            }

            if (visited.size() != nodeMap.size())
                throw new IllegalArgumentException("Disconnected or cyclic tree");
        }

        // Check whether any ancestor is locked
        private boolean hasLockedAncestor(Node node) {

            Node parent = node.parent;

            while (parent != null) {

                if (parent.lockedBy != -1)
                    return true;

                parent = parent.parent;
            }

            return false;
        }

        // Find all locked descendants using BFS
        private List<Node> getLockedDescendants(Node node) {

            List<Node> result = new ArrayList<>();
            Queue<Node> queue = new ArrayDeque<>();

            queue.add(node);

            while (!queue.isEmpty()) {

                Node current = queue.poll();

                for (Node child : current.children) {

                    if (child.lockedBy != -1)
                        result.add(child);

                    queue.add(child);
                }
            }

            return result;
        }

        // Operation 1: Lock
        public boolean lock(String name, int uid) {

            Node node = nodeMap.get(name);

            if (node == null || uid == -1)
                return false;

            if (node.lockedBy != -1)
                return false;

            if (hasLockedAncestor(node))
                return false;

            if (!getLockedDescendants(node).isEmpty())
                return false;

            node.lockedBy = uid;

            return true;
        }

        // Operation 2: Unlock
        public boolean unlock(String name, int uid) {

            Node node = nodeMap.get(name);

            if (node == null || uid == -1)
                return false;

            if (node.lockedBy != uid)
                return false;

            node.lockedBy = -1;

            return true;
        }

        // Operation 3: Upgrade
        public boolean upgrade(String name, int uid) {

            Node node = nodeMap.get(name);

            if (node == null || uid == -1)
                return false;

            // Current node must be unlocked
            if (node.lockedBy != -1)
                return false;

            // No ancestor can be locked
            if (hasLockedAncestor(node))
                return false;

            List<Node> descendants =
                    getLockedDescendants(node);

            // At least one locked descendant required
            if (descendants.isEmpty())
                return false;

            // Validate ALL owners before changing anything
            for (Node child : descendants) {

                if (child.lockedBy != uid)
                    return false;
            }

            // Unlock all locked descendants
            for (Node child : descendants) {
                child.lockedBy = -1;
            }

            // Lock the requested node
            node.lockedBy = uid;

            return true;
        }

        // Safe inspection method for testing
        public Map<String, Integer> getLocks() {

            Map<String, Integer> result = new LinkedHashMap<>();

            for (Map.Entry<String, Node> entry : nodeMap.entrySet()) {

                if (entry.getValue().lockedBy != -1)
                    result.put(entry.getKey(), entry.getValue().lockedBy);
            }

            return result;
        }
    }

    public static void main(String[] args) {

        List<String> names = Arrays.asList(
                "World", "Asia", "Africa",
                "China", "India", "SouthAfrica", "Egypt"
        );

        // Explicit edges: supports unbalanced trees too
        String[][] edges = {
                {"World", "Asia"},
                {"World", "Africa"},
                {"Asia", "China"},
                {"Asia", "India"},
                {"Africa", "SouthAfrica"},
                {"Africa", "Egypt"}
        };

        LockingTree tree = new LockingTree(
                "World", 2, names, edges
        );

        String[] queries = {
                "1 China 9",
                "1 India 9",
                "3 Asia 9",
                "2 India 9",
                "2 Asia 9"
        };

        for (String query : queries) {

            String[] parts = query.trim().split("\\s+");

            int operation = Integer.parseInt(parts[0]);
            String name = parts[1];
            int uid = Integer.parseInt(parts[2]);

            boolean result;

            switch (operation) {
                case 1:
                    result = tree.lock(name, uid);
                    break;

                case 2:
                    result = tree.unlock(name, uid);
                    break;

                case 3:
                    result = tree.upgrade(name, uid);
                    break;

                default:
                    result = false;
            }

            System.out.println(result);
        }

        System.out.println("Final locks: " + tree.getLocks());
    }
}

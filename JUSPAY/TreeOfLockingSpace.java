
import java.util.*;

public class Main {

    static class Node {
        String name;
        Node parent;
        List<Node> children = new ArrayList<>();

        int lockedDescendantCount = 0;
        int lockedBy = -1; // -1 means unlocked

        Node(String name, Node parent) {
            this.name = name;
            this.parent = parent;
        }
    }

    static class LockingTree {

        Map<String, Node> nodeMap = new HashMap<>();

        // Build tree from level-order input
        LockingTree(List<String> names, int m) {

            Node root = new Node(names.get(0), null);
            nodeMap.put(root.name, root);

            Queue<Node> queue = new ArrayDeque<>();
            queue.add(root);

            int next = 1;

            while (next < names.size()) {

                Node parent = queue.poll();

                for (int i = 0;
                     i < m && next < names.size();
                     i++) {

                    Node child =
                        new Node(names.get(next++), parent);

                    parent.children.add(child);
                    nodeMap.put(child.name, child);

                    queue.add(child);
                }
            }
        }

        // Check whether any ancestor is locked
        boolean hasLockedAncestor(Node node) {

            Node parent = node.parent;

            while (parent != null) {

                if (parent.lockedBy != -1)
                    return true;

                parent = parent.parent;
            }

            return false;
        }

        // Update locked descendant count of ancestors
        void updateAncestorCounts(Node node, int change) {

            Node parent = node.parent;

            while (parent != null) {

                parent.lockedDescendantCount += change;
                parent = parent.parent;
            }
        }

        // Operation 1: Lock
        boolean lock(String name, int userId) {

            Node node = nodeMap.get(name);

            if (node == null)
                return false;

            // Node already locked
            if (node.lockedBy != -1)
                return false;

            // Descendant already locked
            if (node.lockedDescendantCount > 0)
                return false;

            // Ancestor already locked
            if (hasLockedAncestor(node))
                return false;

            node.lockedBy = userId;

            updateAncestorCounts(node, 1);

            return true;
        }

        // Operation 2: Unlock
        boolean unlock(String name, int userId) {

            Node node = nodeMap.get(name);

            if (node == null)
                return false;

            // Only the locking user can unlock
            if (node.lockedBy != userId)
                return false;

            node.lockedBy = -1;

            updateAncestorCounts(node, -1);

            return true;
        }

        // Operation 3: Upgrade
        boolean upgrade(String name, int userId) {

            Node node = nodeMap.get(name);

            if (node == null)
                return false;

            // Current node must be unlocked
            if (node.lockedBy != -1)
                return false;

            // At least one locked descendant required
            if (node.lockedDescendantCount == 0)
                return false;

            // No locked ancestor allowed
            if (hasLockedAncestor(node))
                return false;

            List<Node> lockedNodes = new ArrayList<>();
            Queue<Node> queue = new ArrayDeque<>();

            queue.add(node);

            // Step 1: Find and validate locked descendants
            while (!queue.isEmpty()) {

                Node current = queue.poll();

                for (Node child : current.children) {

                    if (child.lockedBy != -1) {

                        // Different user -> upgrade fails
                        if (child.lockedBy != userId)
                            return false;

                        lockedNodes.add(child);

                    } else if (child.lockedDescendantCount > 0) {

                        // Explore only branches containing locks
                        queue.add(child);
                    }
                }
            }

            // Step 2: Unlock all verified descendants
            for (Node lockedNode : lockedNodes) {
                unlock(lockedNode.name, userId);
            }

            // Step 3: Lock current node
            return lock(name, userId);
        }
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        int n = scanner.nextInt();
        int m = scanner.nextInt();
        int q = scanner.nextInt();

        List<String> names = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            names.add(scanner.next());
        }

        LockingTree tree = new LockingTree(names, m);

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < q; i++) {

            int operation = scanner.nextInt();
            String name = scanner.next();
            int userId = scanner.nextInt();

            boolean success = false;

            switch (operation) {

                case 1:
                    success = tree.lock(name, userId);
                    break;

                case 2:
                    success = tree.unlock(name, userId);
                    break;

                case 3:
                    success = tree.upgrade(name, userId);
                    break;
            }

            output.append(success).append('\n');
        }

        System.out.print(output);
        scanner.close();
    }
}


import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ToLC_Synchronised {

    static class PetersonLock {

        AtomicBoolean[] flag = {new AtomicBoolean(false), new AtomicBoolean(false)};
        AtomicInteger turn = new AtomicInteger(0);

        void enter(int threadID) {

            int other = 1 - threadID;
            flag[threadID].set(true);
            turn.set(other);

            while (flag[other].get() && turn.get() == other) {
                Thread.onSpinWait();
            }
        }

        void exit(int threadID) {
            flag[threadID].set(false);
        }
    }

    static class Node {

        String name;
        Node parent;
        List<Node> children = new ArrayList<>();
        int lockedDescendents = 0;
        int lockedBy = -1;

        Node(String name, Node parent) {
            this.name = name;
            this.parent = parent;
        }
    }

    static class LockingTree {

        final PetersonLock mutex = new PetersonLock();

        Map<String, Node> NodeMap = new HashMap<>();

        LockingTree(List<String> names, int m) {
            // first create the tree's root node
            Node root = new Node(names.get(0), null);
            NodeMap.put(root.name, root);

            Queue<Node> queue = new ArrayDeque<>();
            queue.add(root);

            int next = 1;

            while (next < names.size()) {
                Node parent = queue.poll();

                for (int i = 0; i < m && next < names.size(); i++) {
                    Node child = new Node(names.get(next++), parent);
                    NodeMap.put(child.name, child);
                    parent.children.add(child);
                    queue.add(child);
                }
            }
        }

        boolean hasLockedAncestors(Node node) {

            Node parent = node.parent;

            while (parent != null) {
                if (parent.lockedBy != -1) {
                    return true;
                }
                parent = parent.parent; // check if higher lvl parents are locked or not
            }
            return false;
        }

        void updateLockedDescendents(Node node, int count) {

            Node parent = node.parent;
            while (parent != null) {
                parent.lockedDescendents += count;
                parent = parent.parent;
            }
        }

        boolean lock(String name, int uid, int threadID) {

            mutex.enter(threadID);
            try {

                // get the node forst
                Node node = NodeMap.get(name);

                if (node == null) {
                    return false;
                }

                if (node.lockedBy != -1) {
                    return false;
                }

                if (hasLockedAncestors(node)) {
                    return false;
                }

                if (node.lockedDescendents > 0) {
                    return false;
                }

                node.lockedBy = uid;
                updateLockedDescendents(node, 1);
                return true;
            } finally {
                mutex.exit(threadID);
            }
        }

        boolean unlock(String name, int uid, int threadID) {

            mutex.enter(threadID);
            try {
                Node node = NodeMap.get(name);

                if (node == null) {
                    return false;
                }

                if (node.lockedBy != uid) {
                    return false;
                }

                node.lockedBy = -1;
                updateLockedDescendents(node, -1);
                return true;
            } finally {
                mutex.exit(threadID);
            }
        }

        boolean upgrade(String name, int uid, int threadID) {

            mutex.enter(threadID);

            try {
                Node node = NodeMap.get(name);

                if (node == null) {
                    return false;
                }

                if (node.lockedBy != -1) {
                    return false;
                }

                if (hasLockedAncestors(node)) {
                    return false;
                }

                if (node.lockedDescendents == 0) {
                    return false;
                }

                List<Node> childrens = new ArrayList<>();
                Queue<Node> queue = new ArrayDeque<>();

                // IMPORTENT.... if we create a queue then at that time itself we will need to puch in a node ,,,
                queue.add(node);

                while (!queue.isEmpty()) {
                    Node current = queue.poll();
                    for (Node child : current.children) {
                        if (child.lockedBy != -1) {
                            if (child.lockedBy != uid) {  // problem ??
                                return false;
                            } 
                            childrens.add(child);
                        }
                        else if (child.lockedDescendents > 0) {
                                queue.add(child);
                        }
                    }
                }
                for (Node child : childrens) {
                    // unlock(child.name, uid);
                    child.lockedBy = -1;
                    updateLockedDescendents(child, -1);
                }
                node.lockedBy = uid;
                updateLockedDescendents(node, 1);

                return true;
            } finally {
                mutex.exit(threadID);
            }

        }
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        int nodes = scanner.nextInt();
        int m_ary = scanner.nextInt();
        int queries = scanner.nextInt();

        List<String> names = new ArrayList<>();

        for (int i = 0; i < nodes; i++) {
            names.add(scanner.next());
        }

        LockingTree tree = new LockingTree(names, m_ary);

        StringBuilder output = new StringBuilder();

        int threadID = 0;

        for (int i = 0; i < queries; i++) {

            int operation = scanner.nextInt();
            String name = scanner.next();
            int uid = scanner.nextInt();

            boolean success = false;

            switch (operation) {

                case 1:
                    success = tree.lock(name, uid, threadID);
                    break;

                case 2:
                    success = tree.unlock(name, uid, threadID);
                    break;

                case 3:
                    success = tree.upgrade(name, uid, threadID);
                    break;
            }
            output.append(success).append("\n");
        }

        System.out.println(output);
        System.gc();
        scanner.close();
    }
}

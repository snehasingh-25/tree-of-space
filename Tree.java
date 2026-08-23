import java.util.*;

public class Tree {
    Node root;
    Map<String, Node> nodes = new HashMap<>();

    Tree(String[] names, int m) {
        for (String name : names) {
            Node node = new Node(name);
            nodes.put(name, node);
        }
        root = nodes.get(names[0]);
        for (int i = 1; i < names.length; i++) {
            int parentId = (i - 1) / m;
            Node current = nodes.get(names[i]);
            Node parent = nodes.get(names[parentId]);
            current.parent = parent;
            parent.children.add(current);
        }
    }

    void printTree(Node node, String space) {

        System.out.println(space + node.name); // Print current node with indentation

        for (Node child : node.children) {
            printTree(child, space + "  "); // Recursively print each child deeper
        }
    }

    boolean lock(String name, int userId) {
        Node node = nodes.get(name);
        if (node.locked) {
            return false;
        }
        if (!checkDescendants(node)) {
            return false;
        }
        Node current = node.parent;
        while (current != null) {
            if (current.locked) {
                return false;
            }
            current = current.parent;
        }
        node.locked = true;
        node.lockedBy = userId;
        return true;
    }

    boolean unlock(String name, int userId) {
        Node node = nodes.get(name);
        if (node.locked && node.lockedBy == userId) {
            node.locked = false;
            node.lockedBy = -1;
            return true;
        }
        return false;
    }

    boolean upgrade(String name, int userId) {
        Node node = nodes.get(name);

        if (node.locked) {
            return false;
        }

        Node parent = node.parent;
        while (parent != null) {
            if (parent.locked) {
                return false;
            }
            parent = parent.parent;
        }
        List<Node> lockedDescendants = new ArrayList<>();
        if (!checkLockedDescendantsByUser(node, userId, lockedDescendants)) {
            return false;
        }
        if (lockedDescendants.isEmpty()) {
            return false; // Upgrade requires at least one locked descendant
        }
        for (Node descendant : lockedDescendants) {
            descendant.locked = false; // Remove the lock
            descendant.lockedBy = -1; // Clear ownership
        }
        node.locked = true;
        node.lockedBy = userId;
        return true;
    }

    boolean checkLockedDescendantsByUser(Node node, int userId, List<Node> lockedDescendants) {
        for (Node child : node.children) {
            if (child.locked) {
                if (child.lockedBy != userId) {
                    return false;
                } else {
                    lockedDescendants.add(child);
                }
            }
            if (!checkLockedDescendantsByUser(child, userId, lockedDescendants)) {
                return false;
            }
        }
        return true;
    }

    void unlockDescendats(Node node, int userId) {
        for (Node child : node.children) {
            if (child.locked) {
                unlock(child.name, userId);
            }
            unlockDescendats(child, userId);
        }
    }

    boolean checkDescendants(Node node) {
        for (Node child : node.children) {
            if (child.locked) {
                return false;
            }
            if (!checkDescendants(child)) {
                return false;
            }
        }
        return true;
    }
}

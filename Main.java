public class Main {
    public static void main(String[] args) {
        String names[]={"A","B","C","D","E","F","G","H","I","J","K","L","M"};
        int m=3;
        Tree tree= new Tree(names, m);
        // System.out.println(tree.nodes.get("B").parent.name); // Should print A

        // for (Node child : tree.nodes.get("A").children) {
        //     System.out.println(child.name); // Should print B, C, D
        // }

        tree.printTree(tree.root, "");
        System.out.println(tree.lock("D",1));
        System.out.println(tree.lock("B",2));
        System.out.println(tree.lock("E",3));
        System.out.println(tree.unlock("E",3));
        System.out.println(tree.unlock("B",3));
        System.out.println(tree.unlock("B",2));
        System.out.println(tree.lock("E",1));
        System.out.println(tree.lock("F",2));
        System.out.println(tree.lock("E",1));
        System.out.println(tree.upgrade("B",1));
    }
}

import java.util.*;
class Node{
    String name;
    Node parent;
    List<Node> children;
    boolean locked;
    int lockedBy=-1;

    Node(String name){
        this.name=name;
        children=new ArrayList<>();
    }
}
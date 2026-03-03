package model.entity;

import java.util.LinkedList;

public class Queue {
    private LinkedList<String> queue = new LinkedList<>();
    // get the next part in line and remove it from the queue
    public String nextInLine() {
        if (queue.isEmpty()) {
            return null; // or throw an exception
        }
        else {
            return queue.removeFirst();
        }
    }
    // take the new part in line
    public void newInLine(String item) {
        queue.addLast(item);
    }

}

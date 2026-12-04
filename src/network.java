//
//
// This is Sylvie's awesome road navigation system.
//
//


import java.util.Queue;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Comparator;
import java.lang.IllegalArgumentException;

public class network {


    // Node class, these objects will represent the intersections:
    private static class node {
        int nid = -1;
        List<road> adjList;

        // Constructor, accepts a node ID for initialization:
        public node(int nid) { 
            this.nid = nid;
            adjList = new ArrayList<>();
        }

        // Method for adding an edge to the node's adjacency list:
        public boolean addRoad(int metric, node destination){
            try { adjList.add(new road(metric, destination)); }
            catch (IllegalArgumentException expt) { 
                System.out.println("Exception caught: " + expt.getMessage());
                return false;
            }
            return true;
        }

        // Method for removing an edge from the node's adjacency list:
        public boolean rmvRoad(int destinationNid){
            for ( road current : adjList ){
                if ( current.getDst().getNid() == destinationNid ){
                    adjList.remove(current);
                    return true;
                }
            } 
            return false;
        }

        // Getter methods:
        public int getNid(){ return this.nid; }
        public ArrayList<road> getAdj(){ return new ArrayList<>(adjList); }

        @Override
        public String toString() {
            return Integer.toString(nid);
            
        }
    }


    // Road Class, these objects will represent the edges/roads/links between intersections:
    private static class road {
        int metric = -1;
        node dst;
        
        // Constructor, accepts and sets metric and destination node:
        public road(int metric, node dst){ 
            if ( metric > 0 ){
                this.metric = metric;
            }
            else { 
                throw new IllegalArgumentException(
                "0-valued or negative metric provided to road constructor");
            }
            if ( dst != null ){
                this.dst = dst;
            }
            else { 
                throw new IllegalArgumentException(
                "null destination provided to road constructor"); 
            }
        }

        // Getter methods:
        public int getMetric(){ return metric; }
        public node getDst(){ return dst; }
        
        @Override
        public String toString() {
            // I'll use this later cuz i think it's stylish but it should be the main toString()
            // return "-" + this.metric + "-> [" + this.dst + "]";
            return this.dst + ":(" + this.metric + ")";
        }
    }
    

    // The HashMap that contains all of the nodes:
    private Map<Integer, node> netmap;

    // Generic constructor, for initializing an empty graph:
    public network() {
        netmap = new HashMap<>();
    }

    // Method to add a node to the map:
    public boolean addNode(int nid){
        if ( netmap.containsKey(nid) ){
            System.out.println("ADDNODE: Node ID provided to addNode() is already in use.");
            return false;
        }
        else {
            netmap.put(nid, new node(nid));
            return true;
        }
    }

    // Method to remove a node from the map:
    public boolean rmvNode(int nid){
        if ( netmap.containsKey(nid) ){
            netmap.remove(nid);
            System.out.println("RMVNODE: Node " + nid + " removed from netmap.");
            int rmvCount = 0;
            for ( node current : netmap.values() ){
                if (current.rmvRoad(nid)){ rmvCount++; }
            }
            System.out.println("RMVNODE: " + rmvCount + " connections to node " + nid 
                                        + " have been removed from other nodes.\n");
            return true;
        }
        else { 
            System.out.println("RMVNODE: Node ID provided to rmvNode() not found " 
                             + "in network, not removed.\n");
            return false; 
        }
    }

    // Method to connect two nodes:
    public boolean connect(int srcID, int dstID, int metric, boolean bidirectional){
        if (netmap.containsKey(srcID) && netmap.containsKey(dstID)){
            if ( metric > 0 ){
                netmap.get(srcID).addRoad(metric, netmap.get(dstID));
                if (bidirectional){
                    netmap.get(dstID).addRoad(metric, netmap.get(srcID));
                }
                return true;
            }
            else {
                System.out.println("CONNECT: Metric provided to connect() is 0-valued or negative.\n");
                return false;
            }
        }
        else { 
            System.out.println("CONNECT: One or more nodes provided to connect()" 
                             + "are not in the network. Please add them before connecting.\n");
            return false;
        }
    }

    // Method to disconnect two nodes:
    public boolean disconnect(int srcID, int dstID, boolean bidirectional){
        if (netmap.containsKey(srcID) && netmap.containsKey(dstID)){
            if ( bidirectional ) {
                int removed = 0;
                if (netmap.get(srcID).rmvRoad(dstID)){
                    System.out.println("DISCONNECT: Road [)" + srcID + "]-->[" 
                                        + dstID + "] successfully removed.");
                    removed++;
                }
                else {
                    System.out.println("DISCONNECT: Road [)" + srcID + "]-->[" 
                                        + dstID + "] not found, not removed.");
                }
                if (netmap.get(dstID).rmvRoad(srcID)){
                    System.out.println("DISCONNECT: Road [)" + dstID + "]-->[" 
                                        + srcID + "] successfully removed.");
                    removed++;
                }
                else {
                    System.out.println("DISCONNECT: Road [)" + dstID + "]-->[" 
                                        + srcID + "] not found, not removed.");
                }
                if ( removed == 1 ){
                    System.out.println("DISCONNECT: Bidirectional flag set, but only " 
                            + "unidirectional road exists. Existing road removed.\n");
                }
                return true;
            }
            else {
                if (netmap.get(srcID).rmvRoad(dstID)){
                    System.out.println("DISCONNECT: Road [)" + srcID + "]-->[" 
                                        + dstID + "] successfully removed.\n");
                    return true;
                }
                else {
                    System.out.println("DISCONNECT: Road [)" + srcID + "]-->[" 
                                        + dstID + "] not found, not removed.\n");
                    return false;
                }
            }
        }
        else { 
            System.out.println("DISCONNECT: One or more nodes provided to disconnect() " 
                             + "were not found in the network." + "\n"
                             + "If they were previously removed, they do not need to be disconnected.");
            return false;
        }
    }

    // BFS, used to find all nodes that are reachable from a given starting node:
    public List<Integer> bfsReachable(int startNode){
        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        List<Integer> reachableNodes = new ArrayList<>();

        queue.add(startNode);

        while (!queue.isEmpty()){
            int current = queue.poll();
            visited.add(current);
            reachableNodes.add(current);
            for ( road idx : netmap.get(current).getAdj() ){
                    int currentDstID = idx.getDst().getNid();
                if ( !visited.contains(currentDstID)){
                    visited.add(currentDstID);
                    queue.add(currentDstID);
                }
            }
        }
        return reachableNodes;
    }

    // DFS, used to find all nodes that are reachable from a given starting node:
    public Set<Integer> dfsReachable(int startNode){
        Set<Integer> visited = new HashSet<>();
        Set<Integer> reachableNodes = new HashSet<>();

        dfsVisit(startNode, visited, reachableNodes);

        return reachableNodes;
    }

    private void dfsVisit(int nid, Set<Integer> visited, Set<Integer> reachableNodes){
        visited.add(nid);
        reachableNodes.add(nid);
        for ( road toNeighbour : netmap.get(nid).getAdj() ){
            if ( !visited.contains(toNeighbour.getDst().getNid()) ){
                dfsVisit(toNeighbour.getDst().getNid(), visited, reachableNodes);
            }
        }
    }

    // Method to display all disjointed segments of the network, using BFS:
    public List<Set<Integer>> detectDisconnected(){
        List<Set<Integer>> segments = new ArrayList<>();
        for ( node current : netmap.values() ){
            segments.add(dfsReachable(current.getNid()));
        }
        
        Set<Integer> hashes = new HashSet<>();
        List<Set<Integer>> uniqueSegments = new ArrayList<>();

        for ( Set<Integer> segment : segments ){
            if ( !hashes.contains(segment.hashCode()) ){
                hashes.add(segment.hashCode());
                uniqueSegments.add(segment);
            }
        }
        return uniqueSegments;
    }

    // Dijkstra's algorithm, for finding the shortest path between two nodes:
    public List<Integer> route(int srcID, int dstID){
        Map<Integer, Integer> distance = new HashMap<>();
        Map<Integer, Integer> previous = new HashMap<>();
        for ( node current : netmap.values() ){
            distance.put(current.getNid(), 999999);
            previous.put(current.getNid(), null);
        }

        distance.remove(srcID);
        distance.put(srcID, 0);
        
        PriorityQueue<Integer> pQueue = new PriorityQueue<>(new Comparator<Integer>(){
            public int compare( Integer a, Integer b ){ return distance.get(a) - distance.get(b); }
        });
        
        for ( int nid : distance.keySet() ){
            pQueue.add(nid);
        }

        while ( !pQueue.isEmpty() ){
            Set<Integer> visited = new HashSet<>();

            int currentNid = pQueue.poll();
            node currentNode = netmap.get(currentNid);
            List<road> currentNeighbours = currentNode.getAdj();
            
            for ( road current : currentNeighbours ){
                int neighbourNid = current.getDst().getNid();
                if ( !visited.contains(neighbourNid) ){
                    visited.add(neighbourNid);
                    if ( distance.get(neighbourNid) > distance.get(currentNid) + current.getMetric() ){
                        distance.remove(neighbourNid);
                        distance.put(neighbourNid, distance.get(currentNid) + current.getMetric());
                        previous.remove(neighbourNid);
                        previous.put(neighbourNid, currentNid);
                    } 
                }
            }
        }

        List<Integer> finalRoute = new LinkedList<>();

        int current = dstID;
        while ( current != srcID ){
            finalRoute.addFirst( current );
            current = previous.get(current);
        }

        return finalRoute;
    }

    // Method to print a node and its adjacencies:
    public void printMap(){

        // Source - https://stackoverflow.com/a/1358519␍
        // Posted by erickson, modified by community. See post 'Timeline' for change history␍
        // Retrieved 2026-12-03, License - CC BY-SA 2.5␍

        System.out.printf("%n+---------+----------------+");
        System.out.printf("%n| %-7s | %-14s |", "Node ID", "Outgoing Roads");
        System.out.printf("%n+---------+----------------+-----------------------+");
        for ( node current : netmap.values() ){
            System.out.printf("%n| %5s   | %-3s %s", current, 
                                                     Integer.toString(current.getAdj().size()) + ":",
                                                     current.getAdj());
        }
        System.out.printf("%n+---------+----------------+-----------------------+");
        System.out.printf("%n%-10s| total: [destination:(metric), ...]%n%n", "");
    }

    public static void main(String[] args){
        //network net = new network(); Removed for testing
        network net = testData.build();

        // Built this section to read from test files

        java.io.InputStream in = System.in;
        if ( args.length > 0 ){
            try { in = new java.io.SequenceInputStream(new java.io.FileInputStream(args[0]), System.in); }
            catch (java.io.FileNotFoundException expt) { System.out.println("Could not open " + args[0]); }
        }
        java.util.Scanner input = new java.util.Scanner(in);
        int choice = -1;

        System.out.println("Road Navigation System");

        while ( choice != 0 ) {
            System.out.println("\n1. Add intersection");
            System.out.println("2. Remove intersection");
            System.out.println("3. Connect intersections");
            System.out.println("4. Disconnect intersections");
            System.out.println("5. Show map");
            System.out.println("6. Reachable intersections (BFS)");
            System.out.println("7. Reachable intersections (DFS)");
            System.out.println("8. Find disconnected segments");
            System.out.println("9. Shortest route");
            System.out.println("0. Quit");
            System.out.print("Choice: ");

            try {
                choice = input.nextInt();

                if ( choice == 1 ){
                    System.out.print("Node ID: ");
                    net.addNode(input.nextInt());
                }
                else if ( choice == 2 ){
                    System.out.print("Node ID: ");
                    net.rmvNode(input.nextInt());
                }
                else if ( choice == 3 ){
                    System.out.print("Source ID: ");
                    int src = input.nextInt();
                    System.out.print("Destination ID: ");
                    int dst = input.nextInt();
                    System.out.print("Metric: ");
                    int metric = input.nextInt();
                    System.out.print("Two-way road? (y/n): ");
                    boolean bidirectional = input.next().equalsIgnoreCase("y");
                    net.connect(src, dst, metric, bidirectional);
                }
                else if ( choice == 4 ){
                    System.out.print("Source ID: ");
                    int src = input.nextInt();
                    System.out.print("Destination ID: ");
                    int dst = input.nextInt();
                    System.out.print("Both directions? (y/n): ");
                    boolean bidirectional = input.next().equalsIgnoreCase("y");
                    net.disconnect(src, dst, bidirectional);
                }
                else if ( choice == 5 ){
                    net.printMap();
                }
                else if ( choice == 6 || choice == 7 ){
                    System.out.print("Start ID: ");
                    int start = input.nextInt();
                    if ( !net.netmap.containsKey(start) ){
                        System.out.println("Node " + start + " is not in the network.");
                    }
                    else if ( choice == 6 ){
                        System.out.println("BFS reachable: " + net.bfsReachable(start));
                    }
                    else {
                        System.out.println("DFS reachable: " + net.dfsReachable(start));
                    }
                }
                else if ( choice == 8 ){
                    System.out.println("Segments: " + net.detectDisconnected());
                }
                else if ( choice == 9 ){
                    System.out.print("Source ID: ");
                    int src = input.nextInt();
                    System.out.print("Destination ID: ");
                    int dst = input.nextInt();
                    if ( !net.netmap.containsKey(src) || !net.netmap.containsKey(dst) ){
                        System.out.println("One or both nodes are not in the network.");
                    }
                    else if ( !net.dfsReachable(src).contains(dst) ){
                        System.out.println("No route from " + src + " to " + dst + ".");
                    }
                    else {
                        System.out.println("Route: " + src + " " + net.route(src, dst));
                    }
                }
                else if ( choice != 0 ){
                    System.out.println("Invalid choice.");
                }
            }
            catch (java.util.InputMismatchException expt) {
                System.out.println("Please enter a number.");
                input.nextLine();
            }
        }
        input.close();
    }
}

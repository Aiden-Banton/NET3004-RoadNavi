//
// Test data for the road navigation system.
// Builds an 8-intersection network in two disconnected groups,
// with one one-way road (3 --> 4).
// Test Data built with Claude Code
//

public class testData {

    public static network build(){
        network net = new network();

        // Intersections:
        net.addNode(1);
        net.addNode(2);
        net.addNode(3);
        net.addNode(4);
        net.addNode(5);
        net.addNode(6);
        net.addNode(7);
        net.addNode(8);

        // Roads: connect(source, destination, metric, twoWay)
        net.connect(1, 2, 3, true);
        net.connect(1, 5, 6, true);
        net.connect(2, 5, 4, true);
        net.connect(2, 3, 4, true);
        net.connect(3, 4, 5, false);
        net.connect(5, 6, 2, true);
        net.connect(4, 6, 3, true);
        net.connect(7, 8, 2, true);

        return net;
    }
}

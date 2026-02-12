
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class ConsensusDemo {

    enum State {
        FOLLOWER,
        CANDIDATE,
        LEADER
    }

    static class Node {
        String id;
        State state = State.FOLLOWER;
        boolean alive = true;

        public Node(String id) {
            this.id = id;
        }

        public void crash() {
            this.alive = false;
            System.out.println("💥 Node " + id + " has crashed.");
        }

        public void revive() {
            this.alive = true;
            this.state = State.FOLLOWER;
            System.out.println("🔄 Node " + id + " is back online.");
        }
    }

    static class Cluster {
        List<Node> nodes;

        public Cluster(int size) {
            nodes = new ArrayList<>();
            for (int i = 1; i <= size; i++) {
                nodes.add(new Node("N" + i));
            }
        }

        public Optional<Node> electLeader() {
            List<Node> aliveNodes = getAliveNodes();

            if (!hasQuorum(aliveNodes)) {
                System.out.println("❌ No quorum available. Cannot elect leader.");
                return Optional.empty();
            }

            Node candidate = aliveNodes.get(ThreadLocalRandom.current()
                    .nextInt(aliveNodes.size()));

            candidate.state = State.CANDIDATE;
            System.out.println("\n🗳 Election started by " + candidate.id);

            int votes = 0;

            for (Node node : aliveNodes) {
                if (ThreadLocalRandom.current().nextBoolean()) {
                    votes++;
                    System.out.println("   ✔ " + node.id + " voted for " + candidate.id);
                }
            }

            int quorum = quorumSize(aliveNodes.size());

            if (votes >= quorum) {
                candidate.state = State.LEADER;
                System.out.println("🎉 Leader elected: " + candidate.id +
                        " with " + votes + "/" + aliveNodes.size() + " votes");
                return Optional.of(candidate);
            } else {
                System.out.println("❌ Election failed. Only " + votes + " votes.");
                candidate.state = State.FOLLOWER;
                return Optional.empty();
            }
        }

        private List<Node> getAliveNodes() {
            List<Node> alive = new ArrayList<>();
            for (Node node : nodes) {
                if (node.alive) alive.add(node);
            }
            return alive;
        }

        private boolean hasQuorum(List<Node> aliveNodes) {
            return aliveNodes.size() >= quorumSize(nodes.size());
        }

        private int quorumSize(int total) {
            return (total / 2) + 1;
        }

        public void printClusterState() {
            System.out.println("\n📊 Cluster State:");
            for (Node node : nodes) {
                System.out.println("   " + node.id +
                        " | State: " + node.state +
                        " | Alive: " + node.alive);
            }
        }
    }

    public static void main(String[] args) {

        Cluster cluster = new Cluster(5);

        System.out.println("Starting cluster with 5 nodes...");
        cluster.printClusterState();

        Optional<Node> leader = cluster.electLeader();

        cluster.printClusterState();

        if (leader.isPresent()) {
            System.out.println("\nSimulating leader crash...");
            leader.get().crash();
        }

        cluster.printClusterState();

        System.out.println("\nTriggering new election...");
        cluster.electLeader();

        cluster.printClusterState();
    }
}

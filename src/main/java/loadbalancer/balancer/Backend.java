package loadbalancer.balancer;

public record Backend(String id, String host, int port) {

    @Override
    public String toString() {
        return "Backend " + id + " (" + host + ":" + port + ")";
    }
}
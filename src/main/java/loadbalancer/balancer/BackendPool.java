package loadbalancer.balancer;

import java.util.List;

public class BackendPool {
    private final List<Backend> backends;

    public BackendPool(List<Backend> backends) {
        if (backends.isEmpty()) {
            throw new IllegalArgumentException("Pool needs at least one backend");
        }
        this.backends = List.copyOf(backends);
    }

    public List<Backend> all() {
        return backends;
    }

    public int size() {
        return backends.size();
    }
}
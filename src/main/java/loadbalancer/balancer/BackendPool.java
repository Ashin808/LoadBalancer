package loadbalancer.balancer;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class BackendPool {
    private final List<Backend> backends;
    private final AtomicInteger counter = new AtomicInteger(0);

    public BackendPool(List<Backend> backends) {
        if (backends.isEmpty()) {
            throw new IllegalArgumentException("Pool needs at least one backend");
        }
        this.backends = List.copyOf(backends);
    }

    public Backend next() {
        int index = Math.floorMod(counter.getAndIncrement(), backends.size());
        return backends.get(index);
    }

    public List<Backend> all() {
        return backends;
    }

    public int size() {
        return backends.size();
    }
}
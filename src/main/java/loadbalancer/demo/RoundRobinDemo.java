package loadbalancer.demo;

import loadbalancer.balancer.Backend;
import loadbalancer.balancer.BackendPool;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinDemo {
    public static void main(String[] args) throws InterruptedException {
        BackendPool pool = new BackendPool(List.of(
                new Backend("1", "localhost", 9001),
                new Backend("2", "localhost", 9002),
                new Backend("3", "localhost", 9003)));

        System.out.println("Nine picks in a row:");
        for (int i = 0; i < 9; i++) {
            System.out.println("pick " + (i + 1) + " -> " + pool.next());
        }

        // Now 8 threads pick 3000 times each, all at the same moment
        BackendPool shared = new BackendPool(pool.all());
        AtomicInteger[] counts = {
                new AtomicInteger(), new AtomicInteger(), new AtomicInteger()};

        Thread[] threads = new Thread[8];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 3000; i++) {
                    Backend b = shared.next();
                    counts[Integer.parseInt(b.id()) - 1].incrementAndGet();
                }
            });
            threads[t].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("24000 picks from 8 threads:");
        for (int i = 0; i < counts.length; i++) {
            System.out.println("Backend " + (i + 1) + " picked " + counts[i].get() + " times");
        }
    }
}
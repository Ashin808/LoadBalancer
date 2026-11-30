package loadbalancer.demo;

import loadbalancer.balancer.Backend;
import loadbalancer.balancer.BackendPool;

import java.util.List;

public class PoolDemo {
    public static void main(String[] args) {
        BackendPool pool = new BackendPool(List.of(
                new Backend("1", "localhost", 9001),
                new Backend("2", "localhost", 9002),
                new Backend("3", "localhost", 9003)));

        System.out.println("Pool has " + pool.size() + " backends:");
        for (Backend b : pool.all()) {
            System.out.println(b);
        }

        try {
            new BackendPool(List.of());
        } catch (IllegalArgumentException e) {
            System.out.println("Empty pool rejected: " + e.getMessage());
        }
    }
}
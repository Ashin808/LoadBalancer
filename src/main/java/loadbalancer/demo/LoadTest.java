package loadbalancer.demo;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class LoadTest {

    record Result(String body, long finishedMs, boolean ok) {}

    public static void main(String[] args) throws Exception {
        int total = args.length >= 1 ? Integer.parseInt(args[0]) : 12;
        String url = args.length >= 2 ? args[1] : "http://localhost:8080/";

        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .GET()
                .build();

        System.out.println("Sending " + total + " requests at once to " + url);
        long start = System.nanoTime();

        List<Future<Result>> futures = new ArrayList<>();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < total; i++) {
                futures.add(pool.submit(() -> send(client, request, start)));
            }
        }

        Map<String, Integer> perServer = new TreeMap<>();
        List<Long> finishTimes = new ArrayList<>();
        int failures = 0;
        for (Future<Result> future : futures) {
            Result r = future.get();
            perServer.merge(r.body(), 1, Integer::sum);
            finishTimes.add(r.finishedMs());
            if (!r.ok()) {
                failures++;
            }
        }
        Collections.sort(finishTimes);
        long totalMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println();
        System.out.println("Total time: " + totalMs + " ms");
        System.out.println("Failures: " + failures);
        System.out.println("Finish times (ms): " + finishTimes);
        System.out.println("Answers:");
        perServer.forEach((body, count) -> System.out.println("  " + body + " x " + count));
    }

    private static Result send(HttpClient client, HttpRequest request, long start) {
        try {
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            long ms = (System.nanoTime() - start) / 1_000_000;
            return new Result(response.body(), ms, response.statusCode() == 200);
        } catch (Exception e) {
            long ms = (System.nanoTime() - start) / 1_000_000;
            return new Result("error: " + e.getClass().getSimpleName(), ms, false);
        }
    }
}
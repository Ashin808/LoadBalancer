package loadbalancer.balancer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.io.InputStreamReader;
import java.io.BufferedReader;

public class LoadBalancer {
    private static final int PORT = 8080;
    private static final String BACKEND_HOST = "localhost";
    private static final int BACKEND_PORT = 9001;

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Load balancer listening on port " + PORT);

            while (true) {
                Socket client = server.accept();
                handle(client);
            }
        }
    }


    private static void peekBackend(String request) {
        try (Socket backend = new Socket(BACKEND_HOST, BACKEND_PORT)) {
            OutputStream toBackend = backend.getOutputStream();
            toBackend.write(request.getBytes(StandardCharsets.UTF_8));
            toBackend.flush();

            BufferedReader fromBackend = new BufferedReader(
                    new InputStreamReader(backend.getInputStream()));
            String statusLine = fromBackend.readLine();
            System.out.println("Backend answered: " + statusLine);
        } catch (IOException e) {
            System.out.println("Backend unreachable: " + e.getMessage());
        }
    }


    private static void handle(Socket client) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(client.getInputStream()));

        String requestLine = in.readLine();
        if (requestLine == null) {
            client.close();
            return;
        }

        StringBuilder request = new StringBuilder();
        request.append(requestLine).append("\r\n");

        String header;
        while ((header = in.readLine()) != null && !header.isEmpty()) {
            request.append(header).append("\r\n");
        }
        request.append("\r\n");

        System.out.println("---- request received ----");
        System.out.print(request);
        System.out.println("--------------------------");
        peekBackend(request.toString());

        String body = "Balancer got your request: " + requestLine;
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        String head = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: text/plain; charset=utf-8\r\n"
                + "Content-Length: " + bodyBytes.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";

        OutputStream out = client.getOutputStream();
        out.write(head.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
        client.close();
    }
}
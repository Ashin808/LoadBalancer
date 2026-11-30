package loadbalancer.balancer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class LoadBalancer {
    private static final int PORT = 8080;

    private static final BackendPool POOL = new BackendPool(List.of(
            new Backend("1", "localhost", 9001),
            new Backend("2", "localhost", 9002),
            new Backend("3", "localhost", 9003)));

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Load balancer listening on port " + PORT
                    + " with " + POOL.size() + " backends");

            while (true) {
                Socket client = server.accept();
                handle(client);
            }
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

        forward(requestLine, request.toString(), client);
        client.close();
    }

    private static void forward(String requestLine, String request, Socket client)
            throws IOException {
        OutputStream toClient = client.getOutputStream();

        Backend backend = POOL.next();
        System.out.println("Forwarding: " + requestLine + " -> " + backend);

        Socket socket;
        try {
            socket = new Socket(backend.host(), backend.port());
        } catch (IOException e) {
            System.out.println(backend + " unreachable: " + e.getMessage());
            sendError(toClient, 502, "Bad Gateway", "Backend unavailable");
            return;
        }

        try (socket) {
            OutputStream toBackend = socket.getOutputStream();
            toBackend.write(request.getBytes(StandardCharsets.UTF_8));
            toBackend.flush();

            socket.getInputStream().transferTo(toClient);
            toClient.flush();
        }
    }

    private static void sendError(OutputStream out, int code, String reason, String body)
            throws IOException {
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        String head = "HTTP/1.1 " + code + " " + reason + "\r\n"
                + "Content-Type: text/plain; charset=utf-8\r\n"
                + "Content-Length: " + bodyBytes.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(head.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
    }
}

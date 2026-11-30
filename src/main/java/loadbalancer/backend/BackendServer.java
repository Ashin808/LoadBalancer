package loadbalancer.backend;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class BackendServer {
    public static void main(String[] args) throws IOException {
        int port = args.length >= 1 ? Integer.parseInt(args[0]) : 9001;
        String id = args.length >= 2 ? args[1] : "1";

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Backend " + id + " listening on port " + port);

            while (true) {
                Socket client = server.accept();
                handle(client, id);
            }
        }
    }

    private static void handle(Socket client, String id) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(client.getInputStream()));

        String requestLine = in.readLine();
        if (requestLine == null) {
            client.close();
            return;
        }
        System.out.println("[Backend " + id + "] Request: " + requestLine);

        // skip the headers until the blank line
        String header;
        while ((header = in.readLine()) != null && !header.isEmpty()) {
            // ignore for now
        }

        String[] parts = requestLine.split(" ");
        String path = parts.length >= 2 ? parts[1] : "/";

        if (path.equals("/")) {
            sendResponse(client, 200, "OK", "Hello from server " + id);
        } else if (path.equals("/health")) {
            sendResponse(client, 200, "OK", "OK");
        } else {
            sendResponse(client, 404, "Not Found", "Not found");
        }
    }

    private static void sendResponse(Socket client, int code, String reason, String body)
            throws IOException {
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);

        String head = "HTTP/1.1 " + code + " " + reason + "\r\n"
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
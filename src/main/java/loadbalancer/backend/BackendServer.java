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
        int port = 9001;

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Backend listening on port " + port);

            while (true) {
                Socket client = server.accept();

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(client.getInputStream()));

                String requestLine = in.readLine();
                System.out.println("Request: " + requestLine);

                // skip the headers until the blank line
                String header;
                while ((header = in.readLine()) != null && !header.isEmpty()) {
                    // ignore for now
                }

                String body = "Hello from server 1";
                byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);

                String response = "HTTP/1.1 200 OK\r\n"
                        + "Content-Type: text/plain; charset=utf-8\r\n"
                        + "Content-Length: " + bodyBytes.length + "\r\n"
                        + "Connection: close\r\n"
                        + "\r\n"
                        + body;

                OutputStream out = client.getOutputStream();
                out.write(response.getBytes(StandardCharsets.UTF_8));
                out.flush();
                client.close();
            }
        }
    }
}
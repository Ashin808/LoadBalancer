package loadbalancer.demo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class HelloServer {
    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("Server waiting on port 5000...");

            Socket client = server.accept();
            System.out.println("Client connected: " + client.getRemoteSocketAddress());

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));
            String line = in.readLine();
            System.out.println("Client said: " + line);

            client.close();
        }
    }
}
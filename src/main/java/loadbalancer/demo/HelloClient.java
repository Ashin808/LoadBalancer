package loadbalancer.demo;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class HelloClient {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("localhost", 5000)) {
            System.out.println("Connected to server");

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            out.println("Hello from my own client!");

            System.out.println("Message sent");
        }
    }
}
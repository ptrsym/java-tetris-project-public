package org.pg33.external;

import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.net.Socket;

public class ServerConnectionControllor {
    private static final Logger logger = LoggerFactory.getLogger(ServerConnectionControllor.class);
    private static final String HOST = "localhost";
    private static final int PORT = 3000;
    private final Gson gson = new Gson();

    public OpMove requestMove(PureGame game) {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Serialize PureGame to JSON
            String jsonGame = gson.toJson(game);
            out.println(jsonGame);
            logger.info("Sent game state: {}", jsonGame);

            // Read and deserialize OpMove from JSON
            String response = in.readLine();
            logger.info("Received response: {}", response);

            return gson.fromJson(response, OpMove.class);

        } catch (IOException e) {
            logger.warn("Failed to connect or parse response: {}", e.getMessage());

            return null;
        }
    }
}

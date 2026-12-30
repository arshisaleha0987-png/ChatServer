package com.arshi.privatechat;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ScrollView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatActivity extends AppCompatActivity {

    TextView tvMessages;
    EditText etMessage;
    Button btnSend;
    ScrollView scrollView;
    String username;

    Socket socket;
    PrintWriter out;

    // Yahan apna server IP daalo
    String SERVER_IP;
    int SERVER_PORT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        username = getIntent().getStringExtra("username");
        SERVER_IP = getIntent().getStringExtra("socket_ip");
        SERVER_PORT = getIntent().getIntExtra("socket_port", 5000);

        tvMessages = findViewById(R.id.tvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        scrollView = findViewById(R.id.scrollView);

        // Server se connect karo
        connectToServer();

        btnSend.setOnClickListener(v -> {
            String msg = etMessage.getText().toString().trim();
            if (!msg.isEmpty()) {
                sendMessage(msg);
                etMessage.setText("");
            }
        });
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                socket = new Socket(SERVER_IP, SERVER_PORT);
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("LOGIN");
                out.println(username);
                out.println(getIntent().getStringExtra("password"));

                Scanner in = new Scanner(socket.getInputStream());
                String response = in.nextLine();
                String[] parts = response.split(":");

                if (parts[0].equals("SUCCESS")) {
                    runOnUiThread(() ->
                            tvMessages.append("Connected! \n")
                    );
                    while (in.hasNextLine()) {
                        String msg = in.nextLine();
                        runOnUiThread(() -> {
                            tvMessages.append(msg + "\n");
                            scrollView.fullScroll(ScrollView.FOCUS_DOWN);
                        });
                    }
                } else {
                    runOnUiThread(() ->
                            tvMessages.append("Login failed!\n")
                    );
                }
            } catch (Exception e) {
                runOnUiThread(() ->
                        tvMessages.append("Error: " + e.getMessage() + "\n")
                );
            }
        }).start();
    }

    private void sendMessage(String msg) {
        new Thread(() -> {
            if (out != null) {
                out.println(msg);
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (socket != null) socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

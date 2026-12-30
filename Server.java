import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {

    static List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    static Map<String, String> users = new ConcurrentHashMap<>();
    static final String USERS_FILE = "users.txt";

    public static void main(String[] args) throws Exception {
        loadUsers();
        System.out.println("Server start ho gaya - Port 5000");
        ServerSocket serverSocket = new ServerSocket(5000);
        while (true) {
            Socket socket = serverSocket.accept();
            System.out.println("Naya client connected!");
            new Thread(new ClientHandler(socket)).start();
        }
    }

    static void loadUsers() {
        try {
            File f = new File(USERS_FILE);
            if (!f.exists()) return;
            Scanner sc = new Scanner(f);
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(":");
                if (parts.length == 2) users.put(parts[0], parts[1]);
            }
            System.out.println("Users load ho gaye: " + users.size());
        } catch (Exception e) {
            System.out.println("Users file nahi mili!");
        }
    }

    static void saveUser(String username, String password) {
        try {
            FileWriter fw = new FileWriter(USERS_FILE, true);
            fw.write(username + ":" + password + "\n");
            fw.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    static class ClientHandler implements Runnable {
        Socket socket;
        PrintWriter out;
        String username;

        ClientHandler(Socket socket) { this.socket = socket; }

        public void run() {
            try {
                Scanner in = new Scanner(socket.getInputStream());
                out = new PrintWriter(socket.getOutputStream(), true);

                String action = in.nextLine();
                String uname = in.nextLine();
                String password = in.nextLine();

                if (!action.equals("REGISTER") && !action.equals("LOGIN")) {
                    out.println("ERROR:Galat action!");
                    socket.close(); return;
                }

                if (action.equals("REGISTER")) {
                    if (uname.isEmpty() || password.isEmpty() || uname.contains(":") || password.contains(":")) {
                        out.println("ERROR:Username ya password khali nahi ho sakta, aur ':' allowed nahi hai!");
                        socket.close(); return;
                    }
                    if (users.putIfAbsent(uname, password) != null) {
                        out.println("ERROR:Username pehle se exist karta hai!");
                        socket.close(); return;
                    }
                    saveUser(uname, password);
                    out.println("SUCCESS:Register ho gaya!");
                    username = uname;

                } else if (action.equals("LOGIN")) {
                    if (!users.containsKey(uname)) {
                        out.println("ERROR:User nahi mila!");
                        socket.close(); return;
                    }
                    if (!users.get(uname).equals(password)) {
                        out.println("ERROR:Password galat hai!");
                        socket.close(); return;
                    }
                    out.println("SUCCESS:Login ho gaya!");
                    username = uname;
                }

                clients.add(this);
                broadcast(username + " chat mein aa gaya! 👋");

                while (in.hasNextLine()) {
                    String msg = in.nextLine();
                    broadcast(username + ": " + msg);
                }

            } catch (Exception e) {
                System.out.println(username + " disconnect ho gaya");
            } finally {
                clients.remove(this);
                if (username != null) broadcast(username + " chat se chala gaya!");
                try { socket.close(); } catch (Exception e) {}
            }
        }

        void broadcast(String msg) {
            System.out.println(msg);
            for (ClientHandler c : clients) c.out.println(msg);
        }
    }
}
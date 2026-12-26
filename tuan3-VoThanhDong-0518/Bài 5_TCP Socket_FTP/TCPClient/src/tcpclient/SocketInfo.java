package tcpclient;

import java.net.Socket;

public class SocketInfo {
    public static void main(String[] args) {
        String host = "google.com";
        int port = 80;
        try {
            Socket socket = new Socket(host, port);
            System.out.println("=== THONG TIN SOCKET ===");
            System.out.println("Dia chi may dich (Remote IP): " + socket.getInetAddress());
            System.out.println("Cong may dich (Remote Port): " + socket.getPort());
            System.out.println("Dia chi may cuc bo (Local IP): " + socket.getLocalAddress());
            System.out.println("Cong may cuc bo (Local Port): " + socket.getLocalPort());
            socket.close();
        } catch (Exception e) {
            System.out.println("Loi ket noi: " + e.getMessage());
        }
    }
}
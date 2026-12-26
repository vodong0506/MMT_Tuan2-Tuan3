package tcpclient;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class ThreadChat implements Runnable {
    private Scanner in = null;
    private Socket socket = null;
    public frmChat chat = null;
    ServerSocket server = null;

    // Nhận cổng lắng nghe truyền từ Form vào
    public ThreadChat(int port) {
        try {
            server = new ServerSocket(port);
            System.out.println("Dang lang nghe tin nhan tai cong: " + port);
        } catch (Exception e) {
            e.printStackTrace();
        }
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            while (true) {
                while ((socket = server.accept()) != null) {
                    this.in = new Scanner(this.socket.getInputStream());
                    String chuoi = in.nextLine().trim();
                    chat.Hienthi(chuoi + "\n");
                    socket.close();
                }
            }
        } catch (Exception e) {
        }
    }
}
package ftpserver; // Giữ nguyên tên package của project FTPServer

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class FTPServer {
    public static final int DANGNHAP = 1;
    public static final int KHONGLALENH = 0;
    public static final int DANGNHAPKHONGTHANHCONG = 0;
    public static final int DANGNHAPTHANHCONG = 1;
    public static final int THOAT = 2;
    public static final int UPLOAD = 3;
    public static final int DOWNLOAD = 4;

    public static final int PORT = 10000;

    public static int laLenh(String cmd) {
        if (cmd.equals("DANGNHAP")) return DANGNHAP;
        if (cmd.equals("UPLOAD")) return UPLOAD;
        if (cmd.equals("DOWNLOAD")) return DOWNLOAD;
        if (cmd.equals("THOAT")) return THOAT;
        return KHONGLALENH;
    }

    static void traThuMucClient(String path, PrintWriter out) {
        try {
            File dir = new File(path);
            File dsFile[] = dir.listFiles();
            if (dsFile != null) {
                out.println(dsFile.length);
                for (int i = 0; i < dsFile.length; i++) {
                    out.println(dsFile[i].getName());
                }
                out.flush();
            }
        } catch (Exception e) {
            System.out.println(e.toString());
        }
    }

    public static void main(String[] args) {
        String userA = "tu";
        String passA = "tu";
        // Sửa lại đường dẫn này nếu bạn tạo thư mục ở ổ C (ví dụ "C:/ftp_server")
        String path = "D:/ftp_server";

        try {
            ServerSocket s = new ServerSocket(PORT);
            System.out.println("FTP Server dang lang nghe tai cong " + PORT + "...");
            while (true) {
                Socket new_s = s.accept();
                System.out.println("Co Client ket noi!");
                Scanner sc = new Scanner(new_s.getInputStream());
                PrintWriter pw = new PrintWriter(new_s.getOutputStream(), true);
                boolean lap = true;

                while (lap && sc.hasNextLine()) {
                    String cmd = sc.nextLine().trim();
                    switch (laLenh(cmd)) {
                        case DANGNHAP:
                            String user = sc.nextLine().trim();
                            String pass = sc.nextLine().trim();
                            if (user.equals(userA) && pass.equals(passA)) {
                                pw.println(DANGNHAPTHANHCONG);
                                File dir = new File(path);
                                File dsFile[] = dir.listFiles();
                                if (dsFile == null) {
                                    JOptionPane.showMessageDialog(null, "Duong dan khong dung hay khong phai thu muc!");
                                    pw.println(0);
                                } else {
                                    pw.println(dsFile.length);
                                    for (int i = 0; i < dsFile.length; i++) {
                                        pw.println(dsFile[i].getName());
                                    }
                                }
                            } else {
                                pw.println(DANGNHAPKHONGTHANHCONG);
                                pw.println("Dang nhap ko thanh cong");
                            }
                            pw.flush();
                            break;

                        case UPLOAD:
                            System.out.println("Da vao lenh upload");
                            String fileName = sc.nextLine().trim();
                            try {
                                String path2 = path.endsWith("/") ? (path + fileName) : (path + "/" + fileName);
                                FileOutputStream fos = new FileOutputStream(new File(path2));
                                BufferedOutputStream bos = new BufferedOutputStream(fos);
                                BufferedInputStream bis = new BufferedInputStream(new_s.getInputStream());

                                Thread.sleep(200);
                                byte buf[] = new byte[bis.available()];
                                int len = bis.read(buf);
                                if (len > 0) {
                                    bos.write(buf, 0, len);
                                }
                                bos.flush();
                                bos.close();

                                pw.println("DANHAN");
                                pw.flush();
                                traThuMucClient(path, pw);
                            } catch (Exception e) {
                                System.out.println(e);
                            }
                            break;

                        case DOWNLOAD:
                            System.out.println("Da vao lenh download");
                            String fileNameD = sc.nextLine().trim();
                            try {
                                String cpath = path.endsWith("/") ? (path + fileNameD) : (path + "/" + fileNameD);
                                File fileDown = new File(cpath);
                                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(fileDown));
                                byte buf[] = new byte[(int) fileDown.length()];
                                int len = bis.read(buf);
                                bis.close();

                                // Gửi kích thước file trước để Client đọc chính xác không bị thiếu/thừa
                                pw.println(len);
                                pw.flush();

                                BufferedOutputStream bos = new BufferedOutputStream(new_s.getOutputStream());
                                if (len > 0) {
                                    bos.write(buf, 0, len);
                                }
                                bos.flush();

                                String cmdRequest = sc.nextLine().trim();
                                if (cmdRequest.equals("DANHAN")) {
                                    System.out.println("Da gui tap tin thanh cong");
                                } else {
                                    System.out.println("Gui tap tin that bai");
                                }
                            } catch (Exception e) {
                                System.out.println(e);
                            }
                            break;

                        case THOAT:
                            lap = false;
                            break;
                    }
                }
                new_s.close();
            }
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }
}
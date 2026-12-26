package com.mycompany.bai4_xulytientrinh;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

// Lớp quản lý tài nguyên dùng chung có đồng bộ hóa
class SharedFile {
    private String fileName;
    private boolean isWriteCompleted = false; // Cờ đánh dấu đã ghi xong chưa

    public SharedFile(String fileName) {
        this.fileName = fileName;
    }

    // Phương thức ghi đồng bộ
    public synchronized void writeFile() {
        Random rand = new Random();
        try (FileWriter writer = new FileWriter(fileName)) {
            System.out.println("[Luong Ghi] Bat dau ghi du lieu vao " + fileName + "...");
            for (int i = 1; i <= 10; i++) {
                int num = rand.nextInt(100);
                writer.write(num + " ");
                System.out.println("[Luong Ghi] Da ghi so thu " + i + ": " + num);
                Thread.sleep(100);
            }
            System.out.println("[Luong Ghi] >>> GHI HOAN TAT! Thong bao cho luong doc.");
            
            isWriteCompleted = true; // Cập nhật trạng thái
            notify(); // Đánh thức luồng đọc đang đợi (wait)
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Phương thức đọc đồng bộ
    public synchronized void readFile() {
        // Nếu chưa ghi xong thì phải chờ
        while (!isWriteCompleted) {
            try {
                System.out.println("[Luong Doc] Chua co du lieu, dang tam dung cho luong ghi...");
                wait(); // Giải phóng khóa và chờ đến khi nhận được notify()
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Sau khi được đánh thức, tiến hành đọc file
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            System.out.println("[Luong Doc] Bat dau doc du lieu tu " + fileName + ":");
            String content = reader.readLine();
            System.out.println("[Luong Doc] >>> KET QUA DOC DUOC: " + content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

// Luồng chuyên ghi
class WriterThread extends Thread {
    private SharedFile sharedFile;

    public WriterThread(SharedFile sharedFile) {
        this.sharedFile = sharedFile;
    }

    @Override
    public void run() {
        sharedFile.writeFile();
    }
}

// Luồng chuyên đọc
class ReaderThread extends Thread {
    private SharedFile sharedFile;

    public ReaderThread(SharedFile sharedFile) {
        this.sharedFile = sharedFile;
    }

    @Override
    public void run() {
        sharedFile.readFile();
    }
}

// Lớp chính chạy kiểm thử
public class SyncReadWrite {
    public static void main(String[] args) {
        SharedFile shared = new SharedFile("sync_data.txt");

        WriterThread writer = new WriterThread(shared);
        ReaderThread reader = new ReaderThread(shared);

        // Cố tình cho luồng ĐỌC chạy trước luồng GHI để kiểm chứng tính đồng bộ
        reader.start();
        writer.start();
    }
}
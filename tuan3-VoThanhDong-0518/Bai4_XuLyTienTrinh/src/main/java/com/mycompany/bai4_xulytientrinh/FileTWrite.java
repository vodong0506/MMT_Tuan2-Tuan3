package com.mycompany.bai4_xulytientrinh;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class FileTWrite extends Thread {
    private String fileName;

    public FileTWrite(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public void run() {
        Random rand = new Random();
        // Dùng try-with-resources để tự động đóng FileWriter sau khi ghi xong
        try (FileWriter writer = new FileWriter(fileName)) {
            for (int i = 0; i < 15; i++) {
                int soNgauNhien = rand.nextInt(100); // Tạo số ngẫu nhiên từ 0 - 99
                writer.write(soNgauNhien + " ");
                System.out.println("Dang ghi [" + soNgauNhien + "] vao " + fileName);
                Thread.sleep(50); // Nghỉ 50ms để dễ quan sát 3 luồng chạy xen kẽ
            }
            System.out.println(">>> HOAN TAT ghi file: " + fileName);
        } catch (IOException | InterruptedException e) {
            System.out.println("Loi khi ghi " + fileName + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        FileTWrite t1 = new FileTWrite("data1.txt");
        FileTWrite t2 = new FileTWrite("data2.txt");
        FileTWrite t3 = new FileTWrite("data3.txt");

        // Kích hoạt 3 tiến trình chạy song song
        t1.start();
        t2.start();
        t3.start();
    }
}
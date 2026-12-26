package com.mycompany.bai4_xulytientrinh;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class FileTReader extends Thread {
    private String fileName;

    public FileTReader(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("Noi dung [" + fileName + "]: " + line);
            }
        } catch (IOException e) {
            System.out.println("Khong the doc file " + fileName + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Đọc lại 3 file đã tạo ở Bài 4.3.1
        FileTReader r1 = new FileTReader("data1.txt");
        FileTReader r2 = new FileTReader("data2.txt");
        FileTReader r3 = new FileTReader("data3.txt");

        r1.start();
        r2.start();
        r3.start();
    }
}
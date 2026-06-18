package com.coverseed.resources;

import java.io.FileWriter;
import java.io.IOException;

public class FileWriterExample {

    private final FileWriter writer;

    public FileWriterExample(final String fileName) throws IOException {
        writer = new FileWriter(fileName);
    }

    public void writeStuff(final String message) throws IOException {
        writer.write(message);
    }

    public void finalize() throws IOException { // Java 9 中已弃用
        writer.close();
    }

    public void close() throws IOException { // 不是一个好方案
        writer.close();
    }

    public static void callClose(final String[] args) throws IOException {
        final FileWriterExample writerExample =
                new FileWriterExample("peekaboo.txt");

        writerExample.writeStuff("peek-a-boo");
        writerExample.close();
    }

    public static void main(String[] args) throws IOException {
        // 确保清理发生
        final FileWriterExample writerExample =
                new FileWriterExample("peekaboo.txt");

        try { // 相当啰嗦
            writerExample.writeStuff("peek-a-boo");
        } finally {
            writerExample.close();
        }
    }

}

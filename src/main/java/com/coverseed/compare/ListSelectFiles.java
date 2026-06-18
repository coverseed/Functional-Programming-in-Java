package com.coverseed.compare;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 列出目录中选定的文件
 */
public class ListSelectFiles {
    public static void main(String[] args) throws IOException {
        final String[] files = new File(".").list(new FilenameFilter() {
            public boolean accept(final File dir, final String name) {
                return name.endsWith(".xml");
            }
        });
        if (files != null) {
            for (String file : files) {
                System.out.println(file);
            }
        }

        Files.newDirectoryStream(
                        Paths.get("."), path -> path.toString().endsWith(".xml"))
                .forEach(System.out::println);
    }
}

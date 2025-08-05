package org.pg33.util;

import java.io.File;

public class CheckFile {
    public static boolean exists(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }
}

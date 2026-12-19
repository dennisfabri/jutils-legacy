package de.df.jutils.io;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.LinkedList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FileUtils {
    private static final Logger log = LoggerFactory.getLogger(FileUtils.class);

    private FileUtils() {
        // Hide constructor
    }

    public static final String[] EMPTY = new String[0];

    public static String[] readTextFile(String name) {
        return readTextFile(new File(name));
    }

    private static String[] readTextFile(File name) {
        FileInputStream is = null;
        BufferedReader br = null;
        try {
            is = new FileInputStream(name);
            br = new BufferedReader(new InputStreamReader(is, "Cp1252"));
            LinkedList<String> result = new LinkedList<>();
            String data = br.readLine();
            while (data != null) {
                if (data.length() > 0) {
                    result.addLast(data);
                }
                data = br.readLine();
            }
            return result.toArray(new String[result.size()]);
        } catch (IOException e) {
            log.error("Could not read text file", e);
            return null;
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    // Nothing to do
                }
            }
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    // Nothing to do
                }
            }
        }
    }

    public static String[] readTextFile(String name, String encoding) {
        return readTextFile(new File(name), encoding);
    }

    public static String[] readTextFile(File name, String encoding) {
        FileInputStream is = null;
        BufferedReader br = null;
        try {
            is = new FileInputStream(name);
            br = new BufferedReader(new InputStreamReader(is, encoding));
            LinkedList<String> result = new LinkedList<>();
            String data = br.readLine();
            while (data != null) {
                if (data.length() > 0) {
                    result.addLast(data);
                }
                data = br.readLine();
            }
            return result.toArray(new String[result.size()]);
        } catch (IOException e) {
            log.error("Could not read text file", e);
            return null;
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    // Nothing to do
                }
            }
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    // Nothing to do
                }
            }
        }
    }

    public static String[] readTextFile(InputStream is) {
        return readTextFile(is, "Cp1252");
    }

    public static String[] readTextFile(InputStream is, String encoding) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(is, encoding));
            LinkedList<String> result = new LinkedList<>();
            String data = br.readLine();
            while (data != null) {
                if (data.length() > 0) {
                    result.addLast(data);
                }
                data = br.readLine();
            }
            return result.toArray(new String[result.size()]);
        } catch (IOException e) {
            log.error("Could not read text file", e);
            return null;
        }
    }

    public static byte[] readFile(InputStream is) throws IOException {

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] temp = new byte[1024];
            int size = is.read(temp);
            while (size >= 0) {
                bos.write(temp, 0, size);
                size = is.read(temp);
            }
            return bos.toByteArray();
        }
    }
}

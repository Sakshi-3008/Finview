package org.apache.maven.wrapper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.Properties;

public class MavenWrapperDownloader {

    private static final String DEFAULT_FAVORITE_REPO = "https://repo.maven.apache.org/maven2";
    private static final String MAVEN_WRAPPER_PROPERTIES_PATH = ".mvn/wrapper/maven-wrapper.properties";
    private static final String PROPERTY_WRAPPER_URL = "wrapperUrl";

    public static void main(String[] args) {
        System.out.println("- Downloader started");
        File baseDir = new File(args[0]);
        System.out.println("- Using base directory: " + baseDir.getAbsolutePath());

        File mavenWrapperPropertyFile = new File(baseDir, MAVEN_WRAPPER_PROPERTIES_PATH);
        String url = DEFAULT_FAVORITE_REPO + "/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar";
        if (mavenWrapperPropertyFile.exists()) {
            FileInputStream mavenWrapperPropertyFileInputStream = null;
            try {
                mavenWrapperPropertyFileInputStream = new FileInputStream(mavenWrapperPropertyFile);
                Properties mavenWrapperProperties = new Properties();
                mavenWrapperProperties.load(mavenWrapperPropertyFileInputStream);
                url = mavenWrapperProperties.getProperty(PROPERTY_WRAPPER_URL, url);
            } catch (IOException e) {
                System.out.println("- ERROR loading '" + MAVEN_WRAPPER_PROPERTIES_PATH + "'");
            } finally {
                try {
                    if (mavenWrapperPropertyFileInputStream != null) {
                        mavenWrapperPropertyFileInputStream.close();
                    }
                } catch (IOException e) {
                    // Ignore
                }
            }
        }
        System.out.println("- Downloading from: " + url);

        File outputFile = new File(baseDir.getAbsolutePath(), ".mvn/wrapper/maven-wrapper.jar");
        if (!outputFile.getParentFile().exists()) {
            outputFile.getParentFile().mkdirs();
        }

        System.out.println("- Downloading to: " + outputFile.getAbsolutePath());
        try {
            download(url, outputFile);
            System.out.println("Done");
            System.exit(0);
        } catch (Throwable e) {
            System.out.println("- Error downloading");
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void download(String urlString, File destination) throws Exception {
        URL website = new URL(urlString);
        ReadableByteChannel rbc = Channels.newChannel(website.openStream());
        FileOutputStream fos = new FileOutputStream(destination);
        fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
        fos.close();
        rbc.close();
    }
}

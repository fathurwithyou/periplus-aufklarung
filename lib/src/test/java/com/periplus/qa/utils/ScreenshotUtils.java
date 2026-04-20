package com.periplus.qa.utils;

import com.periplus.qa.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtils {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static final Path OUTPUT_DIR = Paths.get("build", "screenshots");

    private ScreenshotUtils() {}

    public static Path captureOnFailure(String testName) {
        try {
            WebDriver driver = DriverManager.get();
            if (!(driver instanceof TakesScreenshot shooter)) {
                return null;
            }
            byte[] bytes = shooter.getScreenshotAs(OutputType.BYTES);
            Files.createDirectories(OUTPUT_DIR);
            Path target = OUTPUT_DIR.resolve(
                    testName + "-" + LocalDateTime.now().format(STAMP) + ".png");
            Files.write(target, bytes);
            log.info("Saved failure screenshot: {}", target.toAbsolutePath());
            return target;
        } catch (Exception ex) {
            log.warn("Could not capture screenshot for {}: {}", testName, ex.getMessage());
            return null;
        }
    }
}

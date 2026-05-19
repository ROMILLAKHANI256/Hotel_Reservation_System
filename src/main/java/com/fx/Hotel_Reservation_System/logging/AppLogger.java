
package com.fx.Hotel_Reservation_System.logging;

import java.io.IOException;
import java.util.logging.*;

public class AppLogger {

    private static final Logger logger = Logger.getLogger("com.fx.Hotel_Reservation_System");
    private static boolean isInitialized = false;

    public static Logger getLogger() {
        if (!isInitialized) {
            try {
                // 1MB per file, max 10 rotated files
                FileHandler fileHandler = new FileHandler("system_logs.%g.log", 1024 * 1024, 10, true);

                // Simple text format for logs
                fileHandler.setFormatter(new SimpleFormatter());

                logger.addHandler(fileHandler);
                logger.setLevel(Level.ALL);

                // Optional: prevent console logging duplicate
                Logger rootLogger = Logger.getLogger("");
                Handler[] handlers = rootLogger.getHandlers();
                for (Handler h : handlers) {
                    if (h instanceof ConsoleHandler) {
                        rootLogger.removeHandler(h);
                    }
                }

                isInitialized = true;
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Failed to initialize logger", e);
            }
        }
        return logger;
    }
}
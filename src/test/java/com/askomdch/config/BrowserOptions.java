package com.askomdch.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;

public final class BrowserOptions {

    private BrowserOptions() {
        // Utility class: no instances
    }

    // Set with: mvn test -Dheadless=true
    public static boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", "false"));
    }

    // Set with: mvn test -DslowMo=300 (milliseconds between actions)
    public static BrowserType.LaunchOptions launchOptions() {
        int slowMo = Integer.parseInt(System.getProperty("slowMo", "0"));
        return new BrowserType.LaunchOptions()
                .setHeadless(isHeadless())
                .setSlowMo(slowMo);
    }

    // Applied to every context: a fixed window size and a base URL
    public static Browser.NewContextOptions contextOptions() {
        return new Browser.NewContextOptions()
                .setViewportSize(1280, 720)
                .setBaseURL("https://askomdch.com");
    }
}
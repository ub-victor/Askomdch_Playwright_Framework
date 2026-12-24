package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.askomdch.config.BrowserOptions;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

class BrowserConfigTest {

    @Test
    void contextOptionsSetViewportAndBaseUrl() {
        try (Playwright playwright = Playwright.create();
             Browser browser = playwright.chromium().launch(BrowserOptions.launchOptions())) {

            BrowserContext context = browser.newContext(BrowserOptions.contextOptions());
            Page page = context.newPage();

            // "/" is resolved against the base URL in the context options
            page.navigate("/");

            int width = ((Number) page.evaluate("window.innerWidth")).intValue();
            assertEquals(1280, width, "Viewport width should come from the context options");
            assertTrue(page.url().startsWith("https://askomdch.com"), "Unexpected URL: " + page.url());

            context.close();
        }
    }
}
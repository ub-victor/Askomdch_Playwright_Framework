package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.askomdch.config.BrowserOptions;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.Cookie;

public class ContextStateTest {
    private static final Path STATE_FILE = Paths.get("target", "askomdch-state.json");

@Test
void savedStateCanBeReusedInANewContext() {
    try (Playwright playwright = Playwright.create();
        Browser browser = playwright.chromium()
                .launch(BrowserOptions.launchOptions())) {

        // 1. Create the first context
        BrowserContext first = browser.newContext();

        // 2. Add a cookie
        first.addCookies(List.of(
                new Cookie("demo_cookie", "saved-value")
                        .setDomain("askomdch.com")
                        .setPath("/")
        ));

        // Check the cookie before saving
        System.out.println("FIRST CONTEXT COOKIES:");
        first.cookies().forEach(cookie ->
                System.out.println(cookie.name + " = " + cookie.value)
        );

        // 3. Save storage state
        first.storageState(
                new BrowserContext.StorageStateOptions()
                        .setPath(STATE_FILE)
        );

        first.close();

        // 4. Create a new context using saved state
        BrowserContext second = browser.newContext(
                new Browser.NewContextOptions()
                        .setStorageStatePath(STATE_FILE)
        );

        // 5. Inspect restored cookies
        System.out.println("SECOND CONTEXT COOKIES:");

        second.cookies().forEach(cookie ->
                System.out.println(cookie.name + " = " + cookie.value)
        );

        boolean restored = second.cookies().stream()
                .anyMatch(cookie ->
                        cookie.name.equals("demo_cookie")
                        && cookie.value.equals("saved-value")
                );

        second.close();

        assertTrue(restored,
                "The cookie should be restored from the saved state");
    }
}
}

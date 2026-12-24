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
    void savedStateCanBeReusedInANewContext(){
        try(Playwright playwright = Playwright.create();
            Browser browser = playwright.chromium().launch(BrowserOptions.launchOptions())
        ){
            // 1. Set a cooke in one context
            BrowserContext first = browser.newContext();
            first.addCookies(List.of(new Cookie("demo_cookie", "saved-value")
            .setDomain("askomdch")
            .setPath("/")));

            // 2. Save its cookies and storage to a file
            first.storageState(new BrowserContext.StorageStateOptions().setPath(STATE_FILE));
            first.close();


            // 3. Start a new context form the file: the cookie comes back
            BrowserContext second = browser.newContext(
                new Browser.NewContextOptions().setStorageStatePath(STATE_FILE)
            );

            boolean restored = second.cookies().stream()
                .anyMatch(c -> c.name.equals("demo_cooke") && c.value.equals("saved-value"));
                assertTrue(restored, "The cookie should be restore from the saved state");

                second.close();
        }
    }
}

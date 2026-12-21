
package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.Cookie;
import java.util.List;
import org.junit.jupiter.api.Test;



class BrowserArchitectureTest {

        @Test
        void cookieSetInOneContextIsNotVisibleInAnother() {

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch(
                        new BrowserType.LaunchOptions().setHeadless(false))) {

                // Create two isolated browser contexts
                BrowserContext contextA = browser.newContext();
                BrowserContext contextB = browser.newContext();

                // Add a cookie only to Context A
                contextA.addCookies(List.of(
                        new Cookie("demo_cookie", "from-context-a")
                                .setDomain("askomdch.com")
                                .setPath("/")));

                // Verify cookie isolation
                assertTrue(hasCookie(contextA, "demo_cookie"),
                        "Context A should have the cookie");

                assertFalse(hasCookie(contextB, "demo_cookie"),
                        "Context B should not see the cookie");

                contextA.close();
                contextB.close();
        }
        }

        @Test
        void pagesInSameContextShareCookies() {

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch(
                        new BrowserType.LaunchOptions().setHeadless(false))) {

                // Create one browser context
                BrowserContext context = browser.newContext();

                // Add a cookie to the context
                context.addCookies(List.of(
                        new Cookie("demo_cookie", "from-same-context")
                                .setDomain("askomdch.com")
                                .setPath("/")));

                // Create two pages in the same context
                Page pageOne = context.newPage();
                Page pageTwo = context.newPage();

                // Verify that Page Two sees the cookie
                assertTrue(
                        hasCookie(pageTwo.context(), "demo_cookie"),
                        "Page Two should see the cookie");

                context.close();
        }
        }

        // Helper method to check whether a context contains a cookie
        private boolean hasCookie(BrowserContext context, String name) {
        return context.cookies().stream()
                .anyMatch(cookie -> cookie.name.equals(name));
        }
}

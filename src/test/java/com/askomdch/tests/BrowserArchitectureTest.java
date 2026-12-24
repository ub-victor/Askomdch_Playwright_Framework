
package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.Cookie;

class BrowserArchitectureTest {
        // A helper method to search for cookie
        private boolean hasCookie(BrowserContext context, String name){
                return context.cookies().stream()
                        .anyMatch(cookie -> cookie.name.equals(name));
        }
        @Test
        void cookieSetInOneContextIsNotVisibleInAnother(){
                //Step 1: Start Playwright and launch Chromium
                try(Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch(
                        new BrowserType.LaunchOptions().
                        setHeadless(false)
                )
                ){
                        // Step 2: Create two separate browser profiles
                        BrowserContext contextA = browser.newContext();
                        BrowserContext contextB = browser.newContext();

                        // Step 3. Add a cookie to Context A only
                        contextA.addCookies(List.of(
                                new Cookie("demo_cookie", "from_context_a")
                                .setDomain("askomdch.com")
                                .setPath("/")
                        ));

                        // Step 4: Check that context A has the cookie
                        assertTrue(
                                hasCookie(contextA, "demo_cookie"),
                                "Context A should have the cookie"
                        );

                        // Step 5: Check that context B does Not have the cookie
                        assertFalse(
                                hasCookie(contextB, "demo_cookie"), "Context  B shout not see the cookie"
                        );

                        // Step 6. close both contexts
                        contextA.close();
                        contextB.close();


                }
        }
        @Test
        void pagesInSameContextShareCookes(){
                try (Playwright playwright = Playwright.create();
                        Browser browser = playwright.chromium().launch(
                        new BrowserType.LaunchOptions().setHeadless(false)
                )
                ){
                        BrowserContext context = browser.newContext();

                        context.addCookies(List.of(
                                new Cookie("demo_cookie", "from-same-context")
                                .setDomain("askomdch.com")
                                .setPath("/")
                        ));

                        Page pageOne = context.newPage();
                        Page pageTwo = context.newPage();

                        assertTrue(hasCookie(pageTwo.context(), "demo_cookie"), "Page two should see the cookie");

                        context.close();
                }
        }
}

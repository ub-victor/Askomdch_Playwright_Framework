package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.askomdch.config.BrowserOptions;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

public class FirstPlaywrightTest {
    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private BrowserContext context;


    @BeforeAll
    static void launchBrowser(){
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
            BrowserOptions.launchOptions()
        );
    }

    @AfterAll
    static void closeBrowser(){
        browser.close();
        playwright.close();
    }

    @BeforeEach
    void openNewContextAndPage(){
        context = browser.newContext(BrowserOptions.contextOptions());
        page = context.newPage();
    }

    @AfterEach
    void closeContext(){
        context.close(); // close the page too
    }

    @Test
    void homePageTitleMentionsAskOmDch(){
        page.navigate("https://askomdch.com");
        String title = page.title();
        System.out.println("Page title: "+ title);
        assertTrue(title.contains("AskOmDch"), "Unexpected title "+ title);
    }

    @Test
    void contactPageUrlContainsContactUs(){
        page.navigate("https://askomdch.com/contact-us/");
        String currentUrl = page.url();
        System.out.println("Contact Page URL: "+ currentUrl);
        assertTrue(currentUrl.contains("contact-us"), "Unexpected URL: "+ currentUrl);
    }

    @Test
    void featuredProductsSectionIsVisible(){
        page.navigate("https://askomdch.com/");
        boolean isVisible = page.getByText("Featured Products").isVisible();
        assertTrue(isVisible, "Feature Products section is not visible");
    }

    @Test
    void searchBoxAcceptsTypedTextAndSubmits(){
        page.navigate("https://askomdch.com/store/");
        Locator searchBox = page.getByRole(AriaRole.SEARCHBOX);

        searchBox.fill("jeans");
        searchBox.press("Enter");
        page.waitForURL(url -> url.contains("s=jeans"));
        assertEquals("jeans", searchBox.inputValue());
        assertTrue(page.url().contains("s=jeans"), "Unexpected URL:" + page.url());
    }

    @Test
    void clickingFindMoreOpensContactPage(){
        page.navigate("https://askomdch.com/");
        page.getByText("Find More").click();
        page.waitForURL("**/contact-us/");
        assertTrue(page.url().contains("contact-us"), "Unexpected URL:" + page.url());
    }
}
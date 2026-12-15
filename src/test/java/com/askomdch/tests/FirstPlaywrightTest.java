package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

public class FirstPlaywrightTest {

    private static Playwright playwright;
    private static Browser browser;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false));
    }

    @AfterAll
    static void closeBrowser() {
        playwright.close();
    }

    @Test
    void homePageTitleMentionsAskOmDch() {
        Page page = browser.newPage();
        try {
            page.navigate("https://askomdch.com/");
            String title = page.title();
            System.out.println("Page title: " + title);
            assertTrue(title.contains("AskOmDch"), "Unexpected title: " + title);
        } finally {
            page.close();
        }
    }
    @Test
    void contactPageUrlContainsContactUs(){
        Page page = browser.newPage();

        try{
            page.navigate("https://askomdch.com/contact-us/");

            String currentUrl = page.url();
            System.out.println("Contact page URL: "+ currentUrl);
            assertTrue(currentUrl.contains("contact-us"), "Unexpected URL: "+ currentUrl);
        }finally{
            page.close();
        }
    }
    @Test
    void clickingFindMoreOpensContactPage() {
        Page page = browser.newPage();
        try {
            page.navigate("https://askomdch.com/");
            page.getByText("Find More").click();
            page.waitForURL("**/contact-us/");
            assertTrue(page.url().contains("contact-us"), "Unexpected URL: " + page.url());
        } finally {
            page.close();
        }
    }
    @Test
    void featuredProductsSectionIsVisible(){
        Page page = browser.newPage();

        try{
            page.navigate("https://askomdch.com/");
            boolean isVisible = page.getByText("Featured Products").isVisible();
            assertTrue(isVisible,"Featured Product section is not visible");
        }finally{
            page.close();
        }
    }
    @Test
    void searchBoxAcceptsTypedTextAndSubmits(){
        Page page = browser.newPage();

        try {
            page.navigate("https://askomdch.com/store/");

            Locator searchBox = page.getByRole(AriaRole.SEARCHBOX);

            searchBox.pressSequentially("shirt");
            searchBox.press("Enter");
            page.waitForURL(url -> url.contains("s=shirt"));

            assertEquals("shirt", searchBox.inputValue());
            assertTrue(page.url().contains("s=shirt"), "Unexpected URL: " + page.url());
        } finally{
            page.close();
        }
    }
}
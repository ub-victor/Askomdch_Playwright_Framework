package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.beans.ConstructorProperties;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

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

        // Open a new browser page
        Page page = browser.newPage();

        try {
            // Navigate to the AskOmDch website
            page.navigate("https://askomdch.com");

            // Get the website title
            String title = page.title();

            // Print the title in the console
            System.out.println("Page title: " + title);

            // Verify that the title contains Selenium
            assertTrue(title.contains("Selenium"),
                    "Unexpected title: " + title);

        } finally {

            // Always close the page, even if the test fails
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
    void clickingFindMoreOPensContactPage(){
        // Arrange: open the home page
        Page page = browser.newPage();
        try{
            page.navigate("https://askomdch.com/");

            // Act: click the "Find More" link and wait for the URL to change
            page.getByText("Find More").click();
            page.waitForURL("**/contact-us/");

            // Assert: check where we ended up
            assertTrue(page.url().contains("contact-us"), "Unexpected URL" + page.url());
        }finally{
            page.close();
        }
    }
}
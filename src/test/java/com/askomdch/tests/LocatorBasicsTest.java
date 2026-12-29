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

class LocatorBasicsTest {

    private static Playwright playwright;
    private static Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(BrowserOptions.launchOptions());
    }

    @AfterAll
    static void closeBrowser() {
        playwright.close();
    }

    @BeforeEach
    void openPage() {
        context = browser.newContext(BrowserOptions.contextOptions());
        page = context.newPage();
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    @Test
    void locatorCountsMatchesAndPicksOne() {
        page.navigate("https://askomdch.com/");

        // A locator is a description. Nothing is searched yet.
        Locator shopNowLinks = page.getByText("Shop Now");

        // count() searches now and returns how many elements match
        int matches = shopNowLinks.count();
        System.out.println("Shop Now matches: " + matches);
        assertTrue(matches > 1, "Expected several Shop Now links, found " + matches);

        // first() picks one match, so actions don't hit strict mode
        assertTrue(shopNowLinks.first().isVisible(), "First Shop Now link is not visible");

    }

    @Test
    void roleLocatorFindsTheSearchBox() {
        page.navigate("https://askomdch.com/store/");

        Locator searchBox = page.getByRole(AriaRole.SEARCHBOX);
        assertEquals(1, searchBox.count(), "Expected exactly one search box");
    }

    /*
    
    @Test
    void discoverFormFieldsContactPage(){
        //Discover test: it prints what the page exposes so we can choose locators

        //It has no assertions yet , because we don't know the fields.
        page.navigate("https://askomdch.com/account/");

        Locator textBoxes = page.getByRole(AriaRole.TEXTBOX);
        int count = textBoxes.count();
        System.out.println("Text boxes on contact page: " + count);
        System.out.println("Textareas on contact page: " + page.locator("textarea").count());

        for (int i = 0; i < count; i ++){
            Locator box = textBoxes.nth(i);
            System.out.println(" #" + i
                    + " name="+ box.getAttribute("name")
                    + " placeholder=" + box.getAttribute("placeholder")
                    + " aria-label=" + box.getAttribute("aria-label")
            );
        }
    }
     */
    @Test
    void uniqueLabelsMatchOneFieldAndDuplicateLabelsMatchTwo(){
        page.navigate("https://askomdch.com/account/");

        System.out.println("Username or email matches: " + page.getByLabel("Username or email address").count());
        System.out.println("Email address matches: " + page.getByLabel("Email address").count());
        System.out.println("Username matches: "+ page.getByLabel("Username").count());
        System.out.println("Password matches: " + page.getByLabel("Password").count());

        // Unique labels: exactly one match each
        assertEquals(1, page.getByLabel("Username or email address").count());
        assertEquals(2, page.getByLabel("Email address").count());

        // Duplicate label: the login and register forms both have "Password"
        assertEquals(2, page.getByLabel("Password").count());
    }

    @Test
    void scopePasswordLocationFindsTheLoginField(){
        page.navigate("https://askomdch.com/account/");

        //Scope to the login form first, then find the field inside it
        Locator loginPassword = page.locator("form.woocommerce-form-login")
            .getByLabel("Password");
        assertEquals(1, loginPassword.count());
    }

    @Test
    void loginUsernameCanBeFilledAndReadBack(){
        page.navigate("https://askomdch.com/account/");

        //Find the login username field
        Locator username = page.getByLabel("Username or email address");

        // Enter a username
        username.fill("test_user");

        //Veify the entered value
        assertEquals("test_user", username.inputValue());
    }
}
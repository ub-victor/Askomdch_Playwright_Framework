package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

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
import com.microsoft.playwright.Locator.GetByRoleOptions;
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

    
    @Test
    void uniqueLabelsMatchOneField() {
        page.navigate("https://askomdch.com/account/");

        // "Username or email address" appears only once
        assertEquals(1, page.getByLabel("Username or email address").count());

        // "Email address" also matches the login label, so scope to the register form
        Locator registerEmail = page.locator("form.woocommerce-form-register")
                .getByLabel("Email address");
        assertEquals(1, registerEmail.count());
    }

    @Test
    void duplicateLabelsMatchTwoFields() {
        page.navigate("https://askomdch.com/account/");

        // "Password" appears in both forms
        assertEquals(2, page.getByLabel("Password").count());

        // "Username" matches both the login and register labels
        assertEquals(2, page.getByLabel("Username").count());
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

        //Verify the entered value
        assertEquals("test_user", username.inputValue());
    }

    @Test
    void testIdLocatorFieldsButtonByDataTestID(){
        page.setContent("""
            <form>
                <label for="name">Name</label>
                <input id="name" data-testid="customer-name">
                <button data-testid="save-customer">Save</button>
            </form>
        """);

        Locator save = page.getByTestId("save-customer");
        assertEquals(1, save.count());
        assertEquals("Save", save.textContent());


        page.getByTestId("customer-name").fill("Jane Doe");
        assertEquals("Jane Doe", page.getByTestId("customer-name").inputValue());
    }

    @Test
    void collectionLocatorsCountPickAndReadItems() {
        page.setContent("""
            <ul>
                <li>Blue Shoes</li>
                <li>Denim Blue Jeans</li>
                <li>Anchor Bracelet</li>
            </ul>
        """);

        Locator products = page.getByRole(AriaRole.LISTITEM);

        assertEquals(3, products.count());
        assertEquals("Denim Blue Jeans", products.nth(1).textContent());
        assertEquals("Anchor Bracelet", products.last().textContent());
        assertEquals(
            List.of("Blue Shoes", "Denim Blue Jeans", "Anchor Bracelet"), products.allTextContents());
        assertEquals(0, products.nth(5).count());
    }

    @Test
    void printAllShopNowLinks(){
        page.navigate("https://askomdch.com/");

        Locator shopNowLinks = page.getByText("Shop Now");
        assertTrue(shopNowLinks.count()>0, "No Shop Now links found");
        System.out.println("Number of shop Now elements: "+ shopNowLinks.count());
        System.out.println("Shop Now texts: " + shopNowLinks.allTextContents());
    }

    @Test
    void cssLocatorsFindElementsByIdClassAndAttribute(){
        page.setContent("""
            <div class="card">
                <h2 id="title">Order summary</h2>
                <button class="btn primary" data-action="pay">Pay now</button>
                <button class="btn">Cancel</button>
            </div>
        """);

        //By id: unique on the page
        assertEquals("Order summary", page.locator("#title").textContent());

        //By class: can match several elements
        assertEquals(2, page.locator(".btn").count());

        //By attribute value
        assertEquals("Pay now", page.locator(".card > button[data-action='pay']").textContent());

        // Direct child of .card that has the primary class
        assertEquals("Pay now", page.locator(".card > button.primary").textContent());
    }


    @Test
    void cssIdLocationFindsLoginUsernameButNameIsAmbiguous(){
        page.navigate("https://askomdch.com/account/");

        //The id is unique on the page
        assertEquals(1, page.locator("#username").count());

        // The name attribute repeats across the login and register forms
        assertEquals(2, page.locator("input[name='password']").count());
    }

    @Test
    void cssNotSelectorFindsCancelButton() {
        page.setContent("""
            <div class="card">
                <h2 id="title">Order summary</h2>
                <button class="btn primary" data-action="pay">Pay now</button>
                <button class="btn">Cancel</button>
            </div>
        """);

        assertEquals("Cancel", page.locator(".btn:not(.primary)").textContent());
    }

    @Test
    void nestedLocatorScopeSearchToOneSection(){
        page.setContent("""
            <section id="shipping">
                <h2>Shipping</h2>
                <button>Edit</button>
            </section>
            <section id="billing">
                <h2>Billing</h2>
                <button>Edit</button>
            </section>
        """);

        //Two Edit button on the page
        assertEquals(2, page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Edit")).count());

        // Scope to the billing section, then find the button inside it
        Locator billingEdit = page.locator("#billing")
            .getByRole(AriaRole.BUTTON, new GetByRoleOptions().setName("Edit"));
        assertEquals(1, billingEdit.count());

        //filter keeps only the section  that contains the text "Shipping"

        Locator shippingSection = page.locator("section")
            .filter(new Locator.FilterOptions().setHasText("Shipping"));
        assertEquals(1, shippingSection.count());
    }

@Test
    void filterFindsEditButtonInsideBillingSection() {
        page.setContent("""
            <section id="shipping">
                <h2>Shipping</h2>
                <button>Edit</button>
            </section>
            <section id="billing">
                <h2>Billing</h2>
                <button>Edit</button>
            </section>
        """);

        // Find the section containing the text "Billing"
        Locator billingSection = page.locator("section")
            .filter(new Locator.FilterOptions().setHasText("Billing"));

        // Find the Edit button inside the Billing section
        Locator billingEdit = billingSection
            .getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Edit"));

        // Assert that exactly one Edit button exists
        assertEquals(1, billingEdit.count());
    }

    @Test
    void liveDemoLoginFormUsesStableLocators(){
        page.navigate("https://askomdch.com/account/");

        // Scope to the login form so every search stays inside it
        Locator loginForm = page.locator("form.woocommerce-form-login");

        Locator username = loginForm.getByLabel("Username or email address");
        Locator password = loginForm.getByLabel("Password");
        Locator rememberMe = loginForm.getByLabel("Remember me");
        Locator loginButton = loginForm.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Log in"));
        Locator lostPassword = loginForm.getByRole(AriaRole.LINK,
            new Locator.GetByRoleOptions().setName("Lost your password?"));


        username.fill("test_user");
        password.fill("not-real");
        rememberMe.check();

        // Fake data only. The login button is never clicked
        assertEquals("test_user", username.inputValue());
        assertEquals("not-real", password.inputValue());
        assertTrue(rememberMe.isChecked(), "Remember me should be checked");
        assertEquals(1, loginButton.count());
        assertEquals(1, lostPassword.count());
    }

    @Test
    void liveDemoRegisterFormUsesStableLocators() {
        page.navigate("https://askomdch.com/account/");

        // Scope to the register form
        Locator registerForm = page.locator("form.woocommerce-form-register");

        // Locate fields using their labels
        Locator username = registerForm.getByLabel("Username");
        Locator email = registerForm.getByLabel("Email address");

        // Fill with fake data
        username.fill("test_register_user");
        email.fill("test_register@example.com");

        // Verify entered values
        assertEquals("test_register_user", username.inputValue());
        assertEquals("test_register@example.com", email.inputValue());

        // Confirm both fields exist exactly once
        assertEquals(1, username.count());
        assertEquals(1, email.count());

        // Register button is intentionally never clicked
    }

}
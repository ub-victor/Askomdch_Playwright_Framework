package com.askomdch.tests;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.Assertions.assertThat;

import java.util.List;
import java.util.regex.Pattern;

public class AssertionsTest extends BaseTest {
    
    private static final String FIELDS_HTML = """
        <label for= "name">Name</label>
        <input id="name" required>
        <label for="code">Customer code</label>
        <input id="code" value="ABC-42" disabled>
        <label for="terms">I accept the terms</label>
        <input id="terms" type="checkbox">
    """;

    @Test
    void playwrightAsssertionWaitsForTextToChange(){
        page.setContent("""
            <div id="status">Loading</div>
            <script>
            setTimeout(()=> document.getElementById('status').textContent= 'Ready', 1500);
            </script>
        """);

        //Retrieves until the text is "Ready"
        assertThat(page.locator("#status")).hasText("Ready");
    }

    @Test
    void pageTitleAndUrlAssertions(){
        page.navigate("https://askomdch.com/contact-us/");
        asserThat(page).hasTitle(Pattern.compile(".*Contact Us"));
        assertThat(page).hasURL(Pattern.compile(".*contact-us"))
    }

    @Test
    void fieldAssertionsCheckStateAndValue(){
        page.setContent(FIELDS_HTML);

        assertThat(page.getByLabel("Name")).isEmpty();
        assertThat(page.getByLabel("Name")).isEditable();
        assertThat(page.getByLabel("Name")).hasAttribute("required", "");
        assertThat(page.getByLabel("Customer code")).isDisabled();
        assertThat(page.getByLabel("Customer code")).hasValue("ABC-42");
        assertThat(page.getByLabel("I accept the terms")).not().isChecked();
    
        page.getByLabel("I accept the terms").check();
        assertThat(page.getByLabel("I accept the terms")).isChecked();
    }

    @Test
    void loginUsernameIsEditableOnAccountPage() {
        page.navigate("https://askomdch.com/account/");
        assertThat(page.getByLabel("Username or email address")).isEditable
    }

    @Test
    void assertJChecksPlainJavaValue(){
        page.setContent("""
            <ul>
                <li>Blue Shoes</li>
                <li>Denim Blue Jeans</li>
                <li>Anchor Bracelet</li>
            </ul>
        """);

        List<String> products = page.getByRole(AriaRole.LISTITEM).allTextContents();

        Assertions.assertThat(products)
            .hasSize(3)
            .containsExactly("Blue Shoes", "Denim Blue Jean", "Anchor Bracelet");
        Assertions.assertThat(products.get(0).startsWith("Blue").endsWith("Shoes"));
    }

    @Test
    void assertJChecksPageTitleText(){
        page.navigate("https://askomdch.com/");
        Assertions.assertThat(page.title()).contains("AskOmDch");
    }
}

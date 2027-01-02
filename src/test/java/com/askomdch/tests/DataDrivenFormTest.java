package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;

@UsePlaywright
class DataDrivenFormTest {

    private static final String EMAIL_FORM = """
            <form>
              <label for="email">Email *</label>
                <input id="email" type="email" required>
            </form>
            """;

    @ParameterizedTest(name = "email \"{0}\" is valid: {1}")
    @CsvSource({
            "jane@example.com, true",
            "not-an-email, false",
            "'', false"
    })
    void emailFieldValidatesEachSample(String email, boolean expectedValid, Page page) {
        page.setContent(EMAIL_FORM);
        Locator field = page.getByLabel("Email");

        if (!email.isEmpty()) {
            field.fill(email);
        }

        boolean valid = (Boolean) field.evaluate("el => el.checkValidity()");
        assertEquals(expectedValid, valid, "Unexpected validity for: " + email);
    }
}

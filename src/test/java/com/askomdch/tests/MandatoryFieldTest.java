package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Locator;

class MandatoryFieldTest extends BaseTest {

    private static final String SIGNUP_HTML = """
        <form id="signup">
            <label for="name">Name *</label>
                <input id="name" type="text" required>
            <label for="email">Email *</label>
                <input id="email" type="email" required>
            <label for="phone"> Phone *</label>
                <input id="phone" type="tel"required>
            <label for="note">Note (optional)</label>
                <input id="note" type="text">
        </form>
        """;

    @Test
    void emptyMandatoryFieldFailsValidation() {
        page.setContent(SIGNUP_HTML);
        Locator name = page.getByLabel("Name");

        assertFalse((Boolean) name.evaluate("el => el.checkValidity()"));
        String message = (String) name.evaluate("el => el.validationMessage");
        assertFalse(message.isEmpty(), "The browser should give a validation message");
    }

    @Test
    void filledMandatoryFieldsPassValidationAndOptionalCanBeEmpty() {
        page.setContent(SIGNUP_HTML);

        page.getByLabel("Name").fill("Jane Doe");
        page.getByLabel("Email").fill("jane@example.com");
        page.getByLabel("Phone").fill("0788123456");

        assertTrue((Boolean) page.locator("#signup")
                .evaluate("f => f.checkValidity()"));
    }

    @Test
    void registerFormMarksThreeFieldsAsMandatory() {
        page.navigate("https://askomdch.com/account/");

        // Username, Email address and Password carry the required marker
        assertEquals(3, page.locator("form.woocommerce-form-register span.required").count());
    }

    @Test
void phoneIsRequiredForSuccessfulValidation() {
    page.setContent(SIGNUP_HTML);

    page.getByLabel("Name").fill("Jane Doe");
    page.getByLabel("Email").fill("jane@example.com");

    // Phone is empty, so the form should be invalid
    assertFalse((Boolean) page.locator("#signup")
            .evaluate("f => f.checkValidity()"));

    // Fill the missing Phone field
    page.getByLabel("Phone").fill("0788123456");

    // All mandatory fields are now filled
    assertTrue((Boolean) page.locator("#signup")
            .evaluate("f => f.checkValidity()"));
}
}

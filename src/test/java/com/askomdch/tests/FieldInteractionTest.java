package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Locator;

public class FieldInteractionTest extends BaseTest {
    private static final String FORM_HTML = """
        <form>
            <label for="first">First name</label>
                <input id="first" type="text">
            <label for="email">Email</label>
                <input id="email" type="email">
            <label for="customer">Customer ID</label>
                <input id="customer" type="text" value="C-1001" readonly>
        </form>
        """;

    private static final String CONTROLS_HTML = """
        <label for="country">Country</label>
        <select id="country">
            <option value="">Choose...</option>
            <option value="fr">France</option>
            <option value="de">Germany</option>
        </select>
        <label for="photo">Profile photo</label>
            <input id="photo" type="file">
        """;

    @Test
    void fillReplacesTheWholeValue(){
        page.setContent(FORM_HTML);

        Locator firstName = page.getByLabel("First name");

        firstName.fill("Jane");
        firstName.fill("Janet"); // replaces "Jane", does not append

        assertEquals("Janet", firstName.inputValue());
    }

    @Test
    void pressSequentiallyAddsToTheExistingText(){
        page.setContent(FORM_HTML);
        Locator firstName = page.getByLabel("First name");
        firstName.fill("Jane");
        firstName.pressSequentially(" Doe"); // types one key a time, appends

        assertEquals("Janet  Doe", firstName.inputValue());
    }

    @Test
    void clearEmptiesAField(){
        page.setContent(FORM_HTML);
        Locator email = page.getByLabel("Email");

        email.fill("jane@example.com");
        email.clear();

        assertEquals("", email.inputValue());
    }

    @Test
    void readOnlyFieldCanBeReadNotEdited(){
        page.setContent(FORM_HTML);
        Locator customerId = page.getByLabel("Customer ID");

        assertEquals("C-1001", customerId.inputValue());
        assertFalse(customerId.isEditable());
    }

    @Test
    void selectOptionChoosesFromDropdown(){
        page.setContent(CONTROLS_HTML);
        Locator country = page.getByLabel("Country");

    }
}

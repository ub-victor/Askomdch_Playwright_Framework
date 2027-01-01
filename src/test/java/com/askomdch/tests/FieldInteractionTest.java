package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.SelectOption;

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

        assertEquals("Jane Doe", firstName.inputValue());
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

        country.selectOption("de"); // by value
        assertEquals("de", country.inputValue());

        country.selectOption(new SelectOption().setLabel("France")); // by  visible text
        assertEquals("fr", country.inputValue());
    }

    @Test
    void setInputFilesUploadsAFile() throws Exception {
        page.setContent(CONTROLS_HTML);
        Path photo = Files.createTempFile("fake-photo", ".txt");
        Files.writeString(photo, "fake image bytes");

        Locator photoInput = page.getByLabel("Profile photo");
        photoInput.setInputFiles(photo);

        String uploadedName = (String) photoInput.evaluate("el => el.files[0].name");
        assertEquals(photo.getFileName().toString(), uploadedName);
    }

    @Test
    void setInputFilesClearsTheFileSelection() throws Exception {
        page.setContent(CONTROLS_HTML);

        Path photo = Files.createTempFile("fake-photo", ".txt");
        Files.writeString(photo, "fake image bytes");

        Locator photoInput = page.getByLabel("Profile photo");

        // Upload a file
        photoInput.setInputFiles(photo);

        // Verify that a file is selected
        int uploadedFiles = ((Number) photoInput.evaluate(
            "el => el.files.length"
        )).intValue();

        assertEquals(1, uploadedFiles);

        // Clear the file selection
        photoInput.setInputFiles(new Path[0]);

        // Verify that no file is selected
        int remainingFiles = ((Number) photoInput.evaluate(
            "el => el.files.length"
        )).intValue();

        assertEquals(0, remainingFiles);
    }
}

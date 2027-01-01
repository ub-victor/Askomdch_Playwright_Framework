package com.askomdch.tests;

import org.junit.jupiter.api.Test;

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
        
    }
}

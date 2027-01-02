package com.askomdch.tests;

import org.junit.jupiter.api.Test;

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
    }
}

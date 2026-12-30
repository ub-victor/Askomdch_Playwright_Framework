package com.askomdch.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;

@UsePlaywright
public class UsePlaywrightDemoTest {
    @Test    void pageIsInjectedIntoTheTest(Page page){
        page.navigate("https://askomdch.com/");
        String title = page.title();
        System.out.println("Page title: "+ title);
        assertTrue(title.contains("AskOmDch"), "Unexpected title" + title);
    }

    @Test
    void storePageHasOneSearchBox(Page page){
        page.navigate("https://askomdch.com/store/");

        assertEquals(1, page.getByRole(AriaRole.SEARCHBOX).count());
    }
}

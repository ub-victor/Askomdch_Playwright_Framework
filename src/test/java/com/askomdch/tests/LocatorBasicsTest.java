package com.askomdch.tests;

import org.junit.jupiter.api.BeforeAll;

import com.askomdch.config.BrowserOptions;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class LocatorBasicsTest {
    private static Playwright playwright;
    private static Browser browser;
    private BrowserContext context;
    private Page page;


    @BeforeAll
    static void launchBrowser(){
        playwright = Playwright.create();
        browser = playwright.chromium().launch(BrowserOptions.launchOptions());
    }
}

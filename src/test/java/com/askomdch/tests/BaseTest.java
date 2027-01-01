package com.askomdch.tests;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

// Abstract: Junit does not run tests in this class directly
public abstract class BaseTest {

    protected static Playwright playwright;
    protected static Browser browser;
    protected Page page;
}

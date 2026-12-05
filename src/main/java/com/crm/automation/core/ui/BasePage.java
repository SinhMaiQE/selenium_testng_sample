package com.crm.automation.core.ui;

import com.crm.automation.core.config.Config;
import com.crm.automation.core.driver.DriverManager;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Base for all page objects. Locators are {@link By} (no PageFactory), every interaction waits explicitly.
 * Page objects expose business actions; tests never touch {@link WebDriver} directly.
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait = new WebDriverWait(driver, Config.explicitWait());
    }

    // ------------------------------------------------------------------ navigation

    /** Opens a path relative to {@code base.url}, or an absolute URL. */
    protected void navigate(String pathOrUrl) {
        String url = pathOrUrl.startsWith("http") ? pathOrUrl : Config.baseUrl() + stripLeadingSlash(pathOrUrl);
        log.info("Navigate to {}", url);
        driver.get(url);
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String title() {
        return driver.getTitle();
    }

    protected void refresh() {
        driver.navigate().refresh();
    }

    protected void back() {
        driver.navigate().back();
    }

    public void waitForPageLoad() {
        wait.until(d -> Objects.equals(js().executeScript("return document.readyState"), "complete"));
    }

    protected void waitForUrlContains(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    // ------------------------------------------------------------------ waits

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitVisible(By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement waitPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected boolean waitInvisible(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    // ------------------------------------------------------------------ state checks (never throw)

    /** Immediate check, no waiting. */
    protected boolean isVisible(By locator) {
        try {
            List<WebElement> elements = driver.findElements(locator);
            return !elements.isEmpty() && elements.get(0).isDisplayed();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    /** Waits up to {@code timeout} for the element to become visible. */
    protected boolean isVisible(By locator, Duration timeout) {
        try {
            waitVisible(locator, timeout);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean isEnabled(By locator) {
        return isVisible(locator) && driver.findElement(locator).isEnabled();
    }

    protected boolean isSelected(By locator) {
        return waitPresent(locator).isSelected();
    }

    protected int count(By locator) {
        return driver.findElements(locator).size();
    }

    // ------------------------------------------------------------------ actions

    protected void click(By locator) {
        log.debug("Click {}", locator);
        waitClickable(locator).click();
    }

    protected void type(By locator, String text) {
        log.debug("Type into {}", locator);
        WebElement el = waitVisible(locator);
        el.clear();
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    protected void clear(By locator) {
        waitVisible(locator).clear();
    }

    protected void pressKey(By locator, Keys key) {
        waitVisible(locator).sendKeys(key);
    }

    protected void check(By checkbox, boolean checked) {
        WebElement el = waitClickable(checkbox);
        if (el.isSelected() != checked) {
            el.click();
        }
    }

    protected void selectByText(By dropdown, String text) {
        new Select(waitVisible(dropdown)).selectByVisibleText(text);
    }

    protected void selectByValue(By dropdown, String value) {
        new Select(waitVisible(dropdown)).selectByValue(value);
    }

    protected String selectedText(By dropdown) {
        return new Select(waitVisible(dropdown)).getFirstSelectedOption().getText();
    }

    protected String text(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected String attribute(By locator, String name) {
        return waitPresent(locator).getDomAttribute(name);
    }

    protected String cssValue(By locator, String property) {
        return waitVisible(locator).getCssValue(property);
    }

    protected void hover(By locator) {
        new Actions(driver).moveToElement(waitVisible(locator)).perform();
    }

    protected void doubleClick(By locator) {
        new Actions(driver).doubleClick(waitClickable(locator)).perform();
    }

    protected void rightClick(By locator) {
        new Actions(driver).contextClick(waitClickable(locator)).perform();
    }

    protected void dragAndDrop(By source, By target) {
        new Actions(driver).dragAndDrop(waitVisible(source), waitVisible(target)).perform();
    }

    protected void scrollTo(By locator) {
        js().executeScript("arguments[0].scrollIntoView({block:'center'});", waitPresent(locator));
    }

    protected void jsClick(By locator) {
        js().executeScript("arguments[0].click();", waitPresent(locator));
    }

    protected Object executeJs(String script, Object... args) {
        return js().executeScript(script, args);
    }

    // ------------------------------------------------------------------ alerts, frames, windows

    protected Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    protected void acceptAlert() {
        waitForAlert().accept();
    }

    protected void dismissAlert() {
        waitForAlert().dismiss();
    }

    protected void switchToFrame(By frame) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frame));
    }

    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    protected void switchToNewWindow() {
        String current = driver.getWindowHandle();
        wait.until(d -> d.getWindowHandles().size() > 1);
        driver.getWindowHandles().stream()
                .filter(h -> !h.equals(current))
                .findFirst()
                .ifPresent(h -> driver.switchTo().window(h));
    }

    // ------------------------------------------------------------------ helpers

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private static String stripLeadingSlash(String path) {
        return path.startsWith("/") ? path.substring(1) : path;
    }
}

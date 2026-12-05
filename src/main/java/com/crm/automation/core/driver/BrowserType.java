package com.crm.automation.core.driver;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Arrays;
import java.util.Locale;

/**
 * Each browser knows how to build its own options and local driver.
 * Adding a browser = adding one constant here; nothing else changes.
 */
public enum BrowserType {

    CHROME {
        @Override
        public Capabilities options(DriverSettings s) {
            ChromeOptions o = new ChromeOptions();
            if (s.headless()) o.addArguments("--headless=new");
            o.addArguments("--window-size=" + s.windowWidth() + "," + s.windowHeight(),
                    "--disable-notifications", "--disable-search-engine-choice-screen");
            return o;
        }

        @Override
        WebDriver createLocal(Capabilities options) {
            return new ChromeDriver((ChromeOptions) options);
        }
    },

    EDGE {
        @Override
        public Capabilities options(DriverSettings s) {
            EdgeOptions o = new EdgeOptions();
            if (s.headless()) o.addArguments("--headless=new");
            o.addArguments("--window-size=" + s.windowWidth() + "," + s.windowHeight(),
                    "--disable-notifications");
            return o;
        }

        @Override
        WebDriver createLocal(Capabilities options) {
            return new EdgeDriver((EdgeOptions) options);
        }
    },

    FIREFOX {
        @Override
        public Capabilities options(DriverSettings s) {
            FirefoxOptions o = new FirefoxOptions();
            if (s.headless()) o.addArguments("-headless");
            o.addArguments("--width=" + s.windowWidth(), "--height=" + s.windowHeight());
            return o;
        }

        @Override
        WebDriver createLocal(Capabilities options) {
            return new FirefoxDriver((FirefoxOptions) options);
        }
    };

    public abstract Capabilities options(DriverSettings settings);

    abstract WebDriver createLocal(Capabilities options);

    public static BrowserType from(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported browser '" + name + "'. Supported: "
                    + Arrays.toString(values()), e);
        }
    }
}

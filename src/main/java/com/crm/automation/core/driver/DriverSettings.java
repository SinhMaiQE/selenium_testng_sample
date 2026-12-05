package com.crm.automation.core.driver;

import com.crm.automation.core.config.Config;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Optional;

/** Immutable snapshot of everything needed to start a browser. */
public record DriverSettings(
        BrowserType browser,
        boolean headless,
        int windowWidth,
        int windowHeight,
        Optional<URL> gridUrl,
        Duration pageLoadTimeout) {

    public static DriverSettings fromConfig() {
        String[] size = Config.windowSize().toLowerCase().split("x");
        if (size.length != 2) {
            throw new IllegalArgumentException("window.size must look like 1920x1080, got: " + Config.windowSize());
        }
        return new DriverSettings(
                BrowserType.from(Config.browser()),
                Config.headless(),
                Integer.parseInt(size[0].trim()),
                Integer.parseInt(size[1].trim()),
                Config.gridUrl().map(DriverSettings::toUrl),
                Config.pageLoadTimeout());
    }

    private static URL toUrl(String url) {
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid grid.url: " + url, e);
        }
    }
}

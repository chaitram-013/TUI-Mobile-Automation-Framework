package com.tui.qa.pages;

import com.tui.qa.driver.Drivers;
import java.util.Locale;
import java.util.Map;
import org.openqa.selenium.By;

public final class ResultsPage extends MobilePage {
    public void awaitOpen() {
        visible(resource("search_result_screen_root"));
    }

    public void select(String category) {
        click(resource("top_app_bar_" + category.toLowerCase(Locale.ROOT) + "_tab"));
    }

    public String offerName(int position, String expected) {
        var locator = resource("content_card_hotel_name_" + position);
        awaitText(locator, expected);
        return text(locator);
    }

    public String firstPrice(String expected) {
        var locator = By.xpath("//*[@resource-id='content_card_price_button_0']//android.widget.TextView");
        awaitText(locator, expected);
        return text(locator);
    }

    public void scrollDown() {
        var listBounds = visible(resource("search_result_content_screen_root")).getRect();
        int sideInset = listBounds.getWidth() / 20;
        int topInset = listBounds.getHeight() / 40;
        int bottomInset = listBounds.getHeight() / 16;
        Drivers.current().executeScript("mobile: scrollGesture", Map.of(
                "left", listBounds.getX() + sideInset, "top", listBounds.getY() + topInset,
                "width", listBounds.getWidth() - 2 * sideInset,
                "height", listBounds.getHeight() - topInset - bottomInset,
                "direction", "down", "percent", 0.85));
    }

    public void goBack() {
        Drivers.current().navigate().back();
    }
}

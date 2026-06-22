package steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.List;

import static java.lang.Thread.sleep;
import static org.testng.Assert.*;

public class SearchStep {

    WebDriver driver;
    private WebElement foundHotelTitle;

    @Before
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--incognito",
                "--disable-notifications",
                "--disable-popup-blocking",
                "--disable-infobars");
    }

    @Given("booking search page is opened")
    public void bookingSearchPageIsOpened() {
        driver.get("https://www.booking.com/searchresults.en-gb.html");
    }

    @When("user searches for {string}")
    public void userSearchesFor(String hotel) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement searchInput = driver.findElement(By.xpath("//input[@name='ss']"));
        searchInput.clear();
        searchInput.click();
        searchInput.sendKeys(hotel);

        WebElement suggestion = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//li[contains(., '" + hotel + "')]")
        ));
        suggestion.click();

        driver.findElement(By.xpath("//button[@type='submit']")).click();
    }

    @Then("{string} hotel is shown")
    public void hotelIsShown(String expectedResult) throws InterruptedException {
        sleep(5000);
        List<WebElement> titles = driver.findElements(By.cssSelector("[data-testid=title]"));
        boolean isHotelFound = false;
        foundHotelTitle = null;
        SoftAssert softAssert = new SoftAssert();
        for (WebElement title : titles) {
            if (title.getText().equals(expectedResult)) {
                isHotelFound = true;
                foundHotelTitle = title;
                break;
            }
        }
        assertTrue(isHotelFound, "Hotel wasn't found");
        assertNotNull(foundHotelTitle, "Hotel title element wasn't saved");
        softAssert.assertAll();
    }

    @And("{string} hotel raiting is {string}")
    public void akraKemerHotelRaitingIs(String hotelName, String expectedRating) {
        String actualRating = foundHotelTitle.findElement(By.xpath(
                "./ancestor::div[@data-testid='property-card'][1]" +
                        "//div[@data-testid='review-score']//div[@aria-hidden='true']"
        )).getText();

        assertEquals(actualRating, expectedRating,
                "Rating mismatch for hotel: " + hotelName);
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

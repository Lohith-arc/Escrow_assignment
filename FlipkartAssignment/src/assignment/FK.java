package assignment;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

public class FK {
	@Test
	public void demoAddToCart() throws IOException, InterruptedException {
		FileInputStream fis = new FileInputStream("./data/fk_commondata.properties");
		Properties p = new Properties();
		p.load(fis);
		String url = p.getProperty("url");
		FileInputStream fiss = new FileInputStream("./data/flipkart.xlsx");
		Workbook wb = WorkbookFactory.create(fiss);
		String search = wb.getSheet("search").getRow(1).getCell(0).getStringCellValue();
		WebDriver driver = new ChromeDriver();
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
		driver.get(url);
		driver.findElement(By.xpath("//input[contains(@title,'Search for Products')]")).sendKeys(search + Keys.ENTER);
		driver.findElement(By.xpath("//div[text()='Brand']")).click();
		driver.findElement(By.xpath("//div[text()='boAt']")).click();
		Thread.sleep(2000);
		driver.findElement(By.xpath("//div[text()='4★ & above']")).click();
		WebElement price = driver.findElement(By.xpath("//div[contains(text(),'Low to High')]"));
		wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("div[contains(text(),'Low to High')]")));
		price.click();
		for (int i = 0; i < 1000; i++) {
			try {
				driver.findElement(By.xpath("//a[contains(text(),'boAt')]")).click();
				break;
			} catch (Exception e) {
				System.out.println();
			}

		}
		String parent = driver.getWindowHandle();
		Set<String> allWin = driver.getWindowHandles();
		Iterator<String> i = allWin.iterator();
		while (i.hasNext()) {
			String win = i.next();
			driver.switchTo().window(win);
			if (!win.equals(parent)) {

				break;
			}
		}
		wait.until(ExpectedConditions.urlContains("boat"));
		driver.findElement(By.xpath("//span[contains(text(),'more offers')]")).click();
		List<WebElement> offers = driver.findElements(By.xpath("//span[text()='T&C']"));
		System.out.println("Number of offers to the boAt speaker are: " + offers.size());
		WebElement addToCart = driver.findElement(By.xpath("//button[text()='Add to cart']"));
		boolean cart = addToCart.isEnabled();
		if (cart) {
			addToCart.click();
			TakesScreenshot ts = (TakesScreenshot) driver;
			wait.until(ExpectedConditions.titleContains("Shopping Cart"));
			File scr = ts.getScreenshotAs(OutputType.FILE);
			File dest = new File("./scr/cart_result.png");
			FileHandler.copy(scr, dest);

		}

		else {
			System.out.println("Product unavailable-could not be add to cart");
			TakesScreenshot ts = (TakesScreenshot) driver;
			File scr = ts.getScreenshotAs(OutputType.FILE);
			File dest = new File("./scr/result.png");
			FileHandler.copy(scr, dest);
		}
		driver.quit();
	}

}

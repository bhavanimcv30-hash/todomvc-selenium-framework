package com.todomvc.test;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class TodoMVCTest {

    WebDriver driver;
    WebDriverWait wait;
    String url = "https://todomvc.com/examples/angular/dist/browser/#/all";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(url);
    }

    // Helper: add a todo item
    private void addTodo(String text) {
        WebElement input = driver.findElement(By.cssSelector("input.new-todo"));
        input.sendKeys(text);
        input.sendKeys(Keys.ENTER);
    }

    @Test(priority = 1)
    public void testAddTodo() {
        addTodo("Buy groceries");

        List<WebElement> items = driver.findElements(By.cssSelector(".todo-list li"));
        Assert.assertEquals(items.size(), 1, "Todo item was not added");
        Assert.assertEquals(items.get(0).findElement(By.tagName("label")).getText(), "Buy groceries");
    }

    @Test(priority = 2)
    public void testMarkComplete() {
        addTodo("Read a book");

        WebElement item = driver.findElement(By.cssSelector(".todo-list li"));
        WebElement checkbox = item.findElement(By.cssSelector(".toggle"));
        checkbox.click();

        // Verify item is marked completed (class 'completed' added to <li>)
        wait.until(ExpectedConditions.attributeContains(item, "class", "completed"));
        Assert.assertTrue(item.getAttribute("class").contains("completed"));

        // Verify counter at bottom-left
        String countText = driver.findElement(By.cssSelector(".todo-count")).getText();
        Assert.assertTrue(countText.contains("0"), "Remaining count should be 0 after completing the only item");
    }

    @Test(priority = 3)
    public void testDeleteTodo() {
        addTodo("Temporary task");

        WebElement item = driver.findElement(By.cssSelector(".todo-list li"));

        // Destroy (x) button appears on hover
        Actions actions = new Actions(driver);
        actions.moveToElement(item).perform();

        WebElement deleteBtn = item.findElement(By.cssSelector(".destroy"));
        deleteBtn.click();

        List<WebElement> items = driver.findElements(By.cssSelector(".todo-list li"));
        Assert.assertEquals(items.size(), 0, "Todo item was not deleted");
    }

    @Test(priority = 4)
    public void testFilterTodos() {
        addTodo("Active task");
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".todo-list li"), 1));

        addTodo("Completed task");
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".todo-list li"), 2));

        List<WebElement> items = driver.findElements(By.cssSelector(".todo-list li"));
        Assert.assertEquals(items.size(), 2, "Expected 2 todo items before marking complete");

        // Mark second item as completed
        items.get(1).findElement(By.cssSelector(".toggle")).click();

        // Click "Active" filter
        driver.findElement(By.linkText("Active")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".todo-list li"), 1));
        List<WebElement> activeItems = driver.findElements(By.cssSelector(".todo-list li"));
        Assert.assertEquals(activeItems.size(), 1);
        Assert.assertEquals(activeItems.get(0).findElement(By.tagName("label")).getText(), "Active task");

        // Click "Completed" filter
        driver.findElement(By.linkText("Completed")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".todo-list li"), 1));
        List<WebElement> completedItems = driver.findElements(By.cssSelector(".todo-list li"));
        Assert.assertEquals(completedItems.size(), 1);
        Assert.assertEquals(completedItems.get(0).findElement(By.tagName("label")).getText(), "Completed task");

        // Click "All" filter
        driver.findElement(By.linkText("All")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".todo-list li"), 2));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
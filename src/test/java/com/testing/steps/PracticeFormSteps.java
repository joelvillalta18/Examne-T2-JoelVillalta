package com.testing.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.Map;
import java.util.HashMap;

public class PracticeFormSteps {

    private WebDriver driver;
    private WebDriverWait wait;

    @Before
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Given("que el usuario abre el formulario de registro")
    public void abrirFormulario() {
        driver.get("https://demoqa.com/automation-practice-form");
        cerrarAnuncios();
    }

    @When("completa los campos obligatorios:")
    public void completarCamposObligatorios(Map<String, String> data) {
        if (data.containsKey("firstName"))
            driver.findElement(By.id("firstName")).sendKeys(data.get("firstName"));
        if (data.containsKey("lastName"))
            driver.findElement(By.id("lastName")).sendKeys(data.get("lastName"));
        if (data.containsKey("gender"))
            seleccionarGenero(data.get("gender"));
        if (data.containsKey("mobile"))
            driver.findElement(By.id("userNumber")).sendKeys(data.get("mobile"));
    }

    @When("completa parcialmente los campos:")
    public void completarParcialmenteCampos(Map<String, String> data) {
        completarCamposObligatorios(data);
    }

    @And("completa los campos adicionales:")
    public void completarCamposAdicionales(Map<String, String> data) {
        if (data.containsKey("email"))
            driver.findElement(By.id("userEmail")).sendKeys(data.get("email"));
        if (data.containsKey("hobbies"))
            seleccionarHobbies(data.get("hobbies"));
        if (data.containsKey("currentAddress"))
            driver.findElement(By.id("currentAddress")).sendKeys(data.get("currentAddress"));
    }

    private void seleccionarGenero(String gender) {
        Map<String, String> genderMap = new HashMap<>();
        genderMap.put("male", "gender-radio-1");
        genderMap.put("female", "gender-radio-2");
        genderMap.put("other", "gender-radio-3");

        String genderId = genderMap.getOrDefault(gender.toLowerCase(), "gender-radio-1");
        WebElement label = driver.findElement(By.cssSelector("label[for='" + genderId + "']"));
        label.click();
    }

    private void seleccionarHobbies(String hobbies) {
        cerrarAnuncios();
        String[] listaHobbies = hobbies.split(",\\s*");
        Map<String, String> hobbyMap = new HashMap<>();
        hobbyMap.put("sports", "hobbies-checkbox-1");
        hobbyMap.put("reading", "hobbies-checkbox-2");
        hobbyMap.put("music", "hobbies-checkbox-3");

        for (String h : listaHobbies) {
            String id = hobbyMap.get(h.toLowerCase());
            if (id != null) {
                WebElement label = driver.findElement(By.cssSelector("label[for='" + id + "']"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", label);
            }
        }
    }

    @And("envía el formulario")
    public void enviarFormulario() {
        cerrarAnuncios();
        WebElement submit = driver.findElement(By.id("submit"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", submit);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submit);
    }

    @Then("debería visualizar un mensaje o modal de registro exitoso")
    public void validarModalVisible() {
        WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("example-modal-sizes-title-lg")
        ));
        Assertions.assertTrue(modal.isDisplayed(), "El modal no se mostró correctamente");
    }

    @Then("el título del modal debería ser {string}")
    public void validarTituloModal(String tituloEsperado) {
        WebElement modalTitle = driver.findElement(By.id("example-modal-sizes-title-lg"));
        Assertions.assertEquals(tituloEsperado, modalTitle.getText(), "El título del modal no coincide");
    }

    @When("intenta enviar el formulario sin llenar los campos obligatorios")
    public void intentaEnviarSinCamposObligatorios() {
        cerrarAnuncios();
        WebElement submit = driver.findElement(By.id("submit"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submit);
    }

    @Then("el formulario no debe enviarse correctamente")
    public void formularioNoDebeEnviarse() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));
            Assertions.fail("El formulario se envió aunque faltaban campos obligatorios.");
        } catch (TimeoutException e) {
            Assertions.assertTrue(true); // correcto: NO se abrió el modal
        }
    }

    private void cerrarAnuncios() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                    "document.querySelectorAll('#adplus-anchor,#fixedban,.advert,iframe').forEach(e => e.remove());"
            );
        } catch (Exception ignored) {}
    }

    @After
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}

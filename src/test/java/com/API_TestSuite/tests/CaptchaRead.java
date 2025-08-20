package com.API_TestSuite.tests;

import org.testng.annotations.Test;
import org.testng.annotations.BeforeClass;
import java.io.File;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;


public class CaptchaRead {
	WebDriver driver;
	CaptchaRead ob ;
	WebElement captchaImage ;
	File captchaFile;
	String captcha;
	public String captcha(File captchaimgfile)
	{
		RestAssured.baseURI = "http://192.168.7.38:5010/predict";
		RequestSpecification request = RestAssured.given()
				.contentType("multipart/form-data")
				.multiPart("image", captchaimgfile)
				.formParam("description", "This is an image file");
		Response response= request.post();
		Map<String, String> responseMap = response.as(Map.class);
		String captcha=responseMap.get("text");
		return captcha;			
	}
	@BeforeClass
	public void setup()
	{
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		ob =new CaptchaRead();
	}

	@Test(enabled = false)
	public void bluedart()
	{
		driver.get("https://www.bluedart.com/");
		captchaImage = driver.findElement(By.xpath("//img[@alt='captcha']"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for Bluedart is : "+captcha);

	}
	@Test(enabled = false)
	public void sbi()
	{
		driver.get("https://retail.onlinesbi.sbi/retail/userdrivenregdetails.htm");
		driver.navigate().refresh();
		captchaImage = driver.findElement(By.xpath("//img[@alt='Captcha']"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for sbi is : "+captcha);
	}
	@Test(enabled = false)
	public void epfo()
	{
		driver.get("https://passbook.epfindia.gov.in/MemberPassBook/login");
		captchaImage = driver.findElement(By.id("captcha_id"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for epfo is : "+captcha);
	}
	@Test(enabled=false)
	public void goamiles()
	{
		driver.get("https://www.goamiles.com/Home/LogIn");
		captchaImage = driver.findElement(By.id("idCaptcha"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for goamiles is : "+captcha);
	}
	@Test(enabled=false)
	public void indianarmy()
	{
		driver.get("https://www.joinindianarmy.nic.in/Authentication.aspx");
		captchaImage = driver.findElement(By.xpath("//img[@alt='Captcha']"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for indian army is : "+captcha);
	}
	@Test(enabled = false)
	public void indianNavy()
	{
		driver.get("https://www.joinindiannavy.gov.in/en/account/account/state");
		captchaImage = driver.findElement(By.xpath("//img[@class='captchaImage']"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for indian navy is : "+captcha);
	}
	@Test(enabled = false)
	public void upsrtc()
	{
		driver.get("https://www.onlineupsrtc.co.in/#/login/2");
		captchaImage = driver.findElement(By.xpath("//img[@alt='captcha image']"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for upsrtc is : "+captcha);
	}
	@Test(enabled = false)
	public void irctc() throws Throwable
	{
		driver.get("https://www.irctc.co.in/nget/train-search");
		driver.findElement(By.xpath("(//a[@tabindex='0'])[1]")).click();
		Thread.sleep(3000);
		driver.findElement(By.xpath("//button[@class='search_btn']")).click();
		Thread.sleep(2000);
		captchaImage = driver.findElement(By.xpath("//img[@class='captcha-img']"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for irctc is : "+captcha);
	}
	@Test(enabled = false)
	public void esaf()throws Throwable
	{
		driver.get("https://netbanking.esafbank.com/ESAFRIB/");
		captchaImage = driver.findElement(By.xpath("//canvas[@id='canv']"));
		captchaFile = captchaImage.getScreenshotAs(org.openqa.selenium.OutputType.FILE);
		captcha = ob.captcha(captchaFile);
		System.out.println("The retrieved captcha for irctc is : "+captcha);
	}


}
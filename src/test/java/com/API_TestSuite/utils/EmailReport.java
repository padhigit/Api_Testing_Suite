package com.API_TestSuite.utils;

import java.io.File;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.BodyPart;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMessage.RecipientType;
import javax.mail.internet.MimeMultipart;

import com.codoid.products.fillo.Connection;
import com.codoid.products.fillo.Fillo;
import com.codoid.products.fillo.Recordset;

public class EmailReport {
//   String h1;
//   String finalPassData = "";
//   String finalFailData = "";
//   String h2;
//   int passCount = 0;
//   int failCount = 0;
   String excelresultsFilePath = null;
   String ResultSheet=null;
   String extentResultsFilePath = null;
   private final String fromemail="pratyush.padhi@apmosys.com";
   private final String toemail = "pratyush.padhi@apmosys.com";
   private final String ccemail = "pratyush.padhi@apmosys.com";
   private final String password = "Pratyush_2024";
   
   public EmailReport(String ResultSheet) throws Exception {
	   
	   this.ResultSheet=ResultSheet;
	   
	   String month = LocalDate.now().getMonth().toString();
       String dayOfMonth = String.valueOf(LocalDate.now().getDayOfMonth());
       excelresultsFilePath = System.getProperty("user.dir") + File.separator +
               "Test results" + File.separator +
               month + File.separator +
               dayOfMonth + File.separator +
               "API Test Results.xlsx";
       if(ResultSheet != null && !ResultSheet.isEmpty() && ResultSheet.contains("Positive")) {
    	   extentResultsFilePath="positiveTest ExtentResult/TestReports.html";
       }else if(ResultSheet != null && !ResultSheet.isEmpty() && ResultSheet.contains("Negative")){
    	   extentResultsFilePath="negativeTest ExtentResult/TestReports.html";
       }else if(ResultSheet != null && !ResultSheet.isEmpty() && ResultSheet.contains("Load")) {
    	   extentResultsFilePath="loadTest Extentresult/TestReports.html";
       }
       else {
    	   System.out.println("No Extent file generated for the test class");
       }
//      ReadData();
      mailsend();
   }

//   public void ReadData() throws Exception {       
//      ArrayList<String> passList = new ArrayList();
//      ArrayList<String> failList = new ArrayList();
//      Fillo fillo = new Fillo();
//      Connection connection = fillo.getConnection(excelresultsFilePath);
//      String configstr = "Select * from "+ ResultSheet;
//      Recordset recordSet = connection.executeQuery(configstr);
//
//      for(int srNo = 1; recordSet.next(); ++srNo) {
//         String Method = recordSet.getField("Method");
//         String Endpoint = recordSet.getField("Endpoint");
//         String PathParam = recordSet.getField("PathParam");
//         String QueryParams = recordSet.getField("QueryParams");
//         String Payload = recordSet.getField("Payload");
//         String ExpectedStatus = recordSet.getField("ExpectedStatus");
//         String ActualStatus = recordSet.getField("ActualStatus");
//         String Result = recordSet.getField("Result");
//         String ResponseBody = recordSet.getField("ResponseBody");
//         String ResponseHeaders = recordSet.getField("ResponseHeaders");
//         String StatusLine = recordSet.getField("StatusLine");
//         if (Result.equalsIgnoreCase("passed")) {
//            passList.add(String.valueOf(srNo));
//            passList.add(Method);
//            passList.add(Endpoint);
//            passList.add(PathParam);
//            passList.add(QueryParams);
//            passList.add(Payload);
//            passList.add(ExpectedStatus);
//            passList.add(ActualStatus);
//            passList.add(Result);
//            passList.add(ResponseBody);
//            passList.add(ResponseHeaders);
//            passList.add(StatusLine);
//            passdata(passList);
//            passList.clear();
//            ++passCount;
//         } else {
//            failList.add(String.valueOf(srNo));
//            failList.add(Method);
//            failList.add(Endpoint);
//            failList.add(PathParam);
//            failList.add(QueryParams);
//            failList.add(Payload);
//            failList.add(ExpectedStatus);
//            failList.add(ActualStatus);
//            failList.add(Result);
//            failList.add(ResponseBody);
//            failList.add(ResponseHeaders);
//            failList.add(StatusLine);
//            faildata(failList);
//            failList.clear();
//            ++failCount;
//         }
//      }
//
////      System.out.println(passList);
////      System.out.println(failList);
//   }

//   public void passdata(List<String> list) {
//      String var10000 = (String)list.get(0);
//      String h2 = "<tr><th  style=\"text-align:center; border: 1px solid black;\">" + var10000 + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(1) + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(2) + "</th><th style=\"text-align:center; border: 1px solid black; \">" + (String)list.get(3) + "</th><th style=\"text-align:center; border: 1px solid black; \">" + (String)list.get(4) + "</th><th style=\"text-align:center; border: 1px solid black; \">" + (String)list.get(5) + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(6) + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(7) + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(8) + "</th><th  style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(9) + "</th><th  style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(10) + "</th><th  style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(11) + "</th></th> </tr>";
//      finalPassData = finalPassData.concat(h2);
//   }
//
//   public void faildata(List<String> list) {
//      String var10000 = (String)list.get(0);
//      String h2 = "<tr><th  style=\"text-align:center; border: 1px solid black;\">" + var10000 + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(1) + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(2) + "</th><th style=\"text-align:center; border: 1px solid black; \">" + (String)list.get(3) + "</th><th style=\"text-align:center; border: 1px solid black; \">" + (String)list.get(4) + "</th><th style=\"text-align:center; border: 1px solid black; \">" + (String)list.get(5) + "</th><th style=\"text-align:center; border: 1px solid black; \">" + (String)list.get(6) + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(7) + "</th><th style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(8) + "</th><th  style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(9) + "</th><th  style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(10) + "</th><th  style=\"text-align:center; border: 1px solid black;\">" + (String)list.get(11) + "</th></th> </tr>";
//      finalFailData = finalFailData.concat(h2);
//   }

   public void mailsend() {
	    Properties pro = new Properties();
	    pro.put("mail.smtp.host", "apmosys.icewarpcloud.in");
	    pro.put("mail.smtp.port", "587");
	    pro.put("mail.smtp.auth", "true"); // Enable authentication
	    pro.put("mail.smtp.starttls.enable", "true"); // Enable TLS

	    // Set up the Authenticator
	    Authenticator auth = new Authenticator() {
	        @Override
	        protected PasswordAuthentication getPasswordAuthentication() {
	            return new PasswordAuthentication(fromemail, password); // replace with your actual email and password
	        }
	    };

	    Session se = Session.getInstance(pro, auth);

	    String string = "Hi Team,<br/><br/>Please find attached the execution Report of the APIs. <br/><br/>Thanks & Regards <br/>Automation Team";
//	    int var10000 = passCount + failCount;
//	    String summary = "<table style=\"border: 1px solid black; border-collapse: collapse; width: 50%;\"><tr><th style=\"text-align:center; border: 1px solid black;\">Total Count</th><th style=\"text-align:center; border: 1px solid black;\">Pass Count</th><th style=\"text-align:center; border: 1px solid black;\">Fail Count</th></tr><tr><td style=\"text-align:center; border: 1px solid black;\">" + var10000 + "</td><td style=\"text-align:center; border: 1px solid black;\">" + passCount + "</td><td style=\"text-align:center; border: 1px solid black;\">" + failCount + "</td></tr></table><br/><br/>";

	    try {
//	        h1 = string + summary + "<b><u>Pass Result</u></b> <br/><br/><TABLE style=\"border: 1px solid black; border-collapse: collapse; background-color:#FFFFFF\"  width=\"100%\"><tr><th  style=\"text-align:center; border: 1px solid black;\">Sr.</th><th style=\"text-align:center; border: 1px solid black;\">Method</th><th style=\"text-align:center; border: 1px solid black;\">Endpoints</th><th style=\"text-align:center; border: 1px solid black;\">Path Parameter</th><th style=\"text-align:center; border: 1px solid black;\">Query Parameter</th><th style=\"text-align:center; border: 1px solid black;\">Payload</th><th style=\"text-align:center; border: 1px solid black;\">Expected Status code</th><th style=\"text-align:center; border: 1px solid black;\">Actual Status code</th><th style=\"text-align:center; border: 1px solid black;\">Result</th><th style=\"text-align:center; border: 1px solid black;\">Response Body</th><th style=\"text-align:center; border: 1px solid black;\">Response Headers</th><th style=\"text-align:center; border: 1px solid black;\">Status line</th>" + finalPassData + "</tr></TABLE> <br> <br>";
//	        h2 = "<b><u>Error Result</u></b> <br/><br/><TABLE style=\"border: 1px solid black; border-collapse: collapse; background-color:#FFFFFF\"  width=\"100%\"><tr><th  style=\"text-align:center; border: 1px solid black;\">Sr.</th><th style=\"text-align:center; border: 1px solid black;\">Method</th><th style=\"text-align:center; border: 1px solid black;\">Endpoints</th><th style=\"text-align:center; border: 1px solid black;\">Path Parameter</th><th style=\"text-align:center; border: 1px solid black;\">Query Parameter</th><th style=\"text-align:center; border: 1px solid black;\">Payload</th><th style=\"text-align:center; border: 1px solid black;\">Expected Status code</th><th style=\"text-align:center; border: 1px solid black;\">Actual Status code</th><th style=\"text-align:center; border: 1px solid black;\">Result</th><th style=\"text-align:center; border: 1px solid black;\">Response Body</th><th style=\"text-align:center; border: 1px solid black;\">Response Headers</th><th style=\"text-align:center; border: 1px solid black;\">Status line</th>" + finalFailData + "</tr></TABLE> <br> <br>";
//	        System.out.println("=========================================");
	        
	        MimeMessage msg = new MimeMessage(se);
	        msg.setFrom(new InternetAddress(fromemail)); // replace with actual email
	        msg.setRecipients(RecipientType.TO, InternetAddress.parse(toemail)); // to email address
	        msg.setRecipients(RecipientType.CC, InternetAddress.parse(""));
	        
	        Calendar calendar = Calendar.getInstance();
	        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
	        String formattedDate = dateFormat.format(calendar.getTime());
//	        String body = h1.concat(h2);
	        String body=string;
	        msg.setSubject("Automated API Test Execution Report-" + formattedDate);
	        
	        BodyPart bodypart = new MimeBodyPart();
	        bodypart.setContent(body,"text/html");
	        
	        MimeBodyPart attachmentPart1 = new MimeBodyPart();
//	        String filePath = "TestReports.html"; // Path to Extent report
//	        attachmentPart.attachFile(new File(filePath));
	        attachmentPart1.attachFile(new File(excelresultsFilePath));
	        
	        MimeBodyPart attachmentPart2 = new MimeBodyPart();
	        attachmentPart2.attachFile(new File(extentResultsFilePath));
	        
	        Multipart multi = new MimeMultipart();
	        multi.addBodyPart(bodypart);
	        multi.addBodyPart(attachmentPart1);
	        multi.addBodyPart(attachmentPart2);
	        msg.setContent(multi);
	        System.out.println("=========================================");
	        Transport.send(msg);
	        System.out.println("=========================================");
	        System.out.println("Message sent successfully");
	    } catch (Exception var11) {
	        var11.printStackTrace();
	    }
   }
   }

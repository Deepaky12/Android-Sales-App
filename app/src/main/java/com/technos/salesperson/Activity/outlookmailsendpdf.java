package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.R;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Paragraph;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;

public class outlookmailsendpdf extends AppCompatActivity {

    private Button btn;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outlookmailsendpdf);
        btn = findViewById(R.id.btn);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call AsyncTask to handle email sending in the background
                new SendEmailTask().execute();
            }
        });
    }

    // AsyncTask to send email in background
    private class SendEmailTask extends AsyncTask<Void, Void, Void> {

        File pdfFile = createPdfFile();  // Create the PDF file to attach

        String sendermail = "andriod@apltechno.com";
        String passwordsendermail = "Cat92882";
        String receivermail = "andriod@apltechno.com";

        String host = "smtp-mail.outlook.com";
        Properties properties = new Properties();

        {
            properties.put("mail.smtp.host", host);
            properties.put("mail.smtp.port", "587");  // Use port 587 for STARTTLS
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");  // Enable STARTTLS
        }

        // Set up email session with authentication
        javax.mail.Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sendermail, passwordsendermail);
            }
        });

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                // Create email content
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(sendermail));  // Explicitly set the sender's address
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(receivermail));
                message.setSubject("Subject: Android App - PDF Data");

                // Create email body
                MimeBodyPart textPart = new MimeBodyPart();
                textPart.setText("Please find the attached PDF file with company details.");

                // Attach PDF File
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(pdfFile);

                // Create multipart message
                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(textPart);
                multipart.addBodyPart(attachmentPart);

                // Set the content of the message
                message.setContent(multipart);

                // Send the email
                Transport.send(message);
                Log.d("SendEmail", "Email sent successfully with the PDF attachment.");

            } catch (Exception e) {
                Log.e("SendEmailError", "Error sending email: ", e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);
            Log.d("SendEmail", "Email task completed.");
        }
    }

    private File createPdfFile() {
        try {
            // Create a new PDF document using iText
            File pdfFile = new File(getExternalFilesDir(null), "payment_details.pdf");
            PdfWriter writer = new PdfWriter(pdfFile);
            com.itextpdf.kernel.pdf.PdfDocument pdfDoc = new com.itextpdf.kernel.pdf.PdfDocument(writer);
            com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdfDoc);

            // Add a title to the PDF document
            document.add(new Paragraph("Payment Details").setBold().setFontSize(18));

            // Add a table for the main payment data
            Table table = new Table(UnitValue.createPercentArray(new float[]{1, 3})).useAllAvailableWidth();

            // Adding column headers
            table.addHeaderCell("Field");
            table.addHeaderCell("Value");

            // Hardcoded values
            BigDecimal totalAmount = new BigDecimal("1000.00").setScale(2, BigDecimal.ROUND_HALF_UP);
            BigDecimal paidAmount = new BigDecimal("600.00").setScale(2, BigDecimal.ROUND_HALF_UP);
            BigDecimal pendingAmount = new BigDecimal("400.00").setScale(2, BigDecimal.ROUND_HALF_UP);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            String currentDate = dateFormat.format(new Date());

            String selectedPayMode = "Cash";  // Hardcoded payment mode

            // Add main data to table
            table.addCell("Payment Entry");
            table.addCell("PaymentEntry001");
            table.addCell("Batch List ID");
            table.addCell("Batch001");
            table.addCell("Outstanding Amount");
            table.addCell(totalAmount.toString());
            table.addCell("Paid Amount");
            table.addCell(paidAmount.toString());
            table.addCell("Pending Amount");
            table.addCell(pendingAmount.toString());
            table.addCell("Payment Mode");
            table.addCell(selectedPayMode);
            table.addCell("Created By");
            table.addCell("SP001");
            table.addCell("Created Date");
            table.addCell(currentDate);

            // Add invoice data (hardcoded)
            document.add(new Paragraph("\nInvoice Details:").setBold());
            Table invoiceTable = new Table(UnitValue.createPercentArray(new float[]{1, 2, 3, 2, 2, 2})).useAllAvailableWidth();
            invoiceTable.addHeaderCell("SRNO");
            invoiceTable.addHeaderCell("Invoice No");
            invoiceTable.addHeaderCell("Invoice Date");
            invoiceTable.addHeaderCell("Bill Amt");
            invoiceTable.addHeaderCell("Pend Amt");
            invoiceTable.addHeaderCell("Amt Pay");

            // Hardcoded invoice data
            DecimalFormat decimalFormat = new DecimalFormat("#0.00");
            invoiceTable.addCell("1");  // SRNO
            invoiceTable.addCell("INV001");  // Invoice Number
            invoiceTable.addCell("2024-12-17");  // Invoice Date
            invoiceTable.addCell(decimalFormat.format(new BigDecimal("500.00")));  // Bill Amount
            invoiceTable.addCell(decimalFormat.format(new BigDecimal("200.00")));  // Pending Amount
            invoiceTable.addCell(decimalFormat.format(new BigDecimal("300.00")));  // Amount Paid

            // Add the invoice table to the document
            document.add(invoiceTable);

            // Close the document to save the PDF file
            document.close();

            // Return the generated PDF file
            return pdfFile;

        } catch (IOException e) {
            Log.e("PDFCreationError", "Error creating PDF: ", e);
        }
        return null;
    }
}

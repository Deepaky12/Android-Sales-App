package com.technos.salesperson.Activity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.technos.salesperson.R;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class Admin_Activity extends AppCompatActivity {
    private Button btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        btn = findViewById(R.id.btn);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call AsyncTask to handle email sending in background
                new SendEmailTask().execute();
            }
        });
    }

    // AsyncTask to send email in background
    private class SendEmailTask extends AsyncTask<Void, Void, Void> {

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                // Prepare Excel File
                File excelFile = createExcelFile();

                String sendermail = "deepaky7112000@gmail.com";
                String passwordsendermail = "quyqsomjybjkaiys";
                String receivermail = "deepaky7112000@gmail.com";

                String host = "smtp.gmail.com";
                Properties properties = System.getProperties();

                properties.put("mail.smtp.host", host);
                properties.put("mail.smtp.port", "465");
                properties.put("mail.smtp.ssl.enable", "true");
                properties.put("mail.smtp.auth", "true");

                // Create session with authentication
                Session session = Session.getInstance(properties, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(sendermail, passwordsendermail);
                    }
                });

                MimeMessage message = new MimeMessage(session);
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(receivermail));
                message.setSubject("Subject: Android App - Excel Data");

                // Create email body
                MimeBodyPart textPart = new MimeBodyPart();
                textPart.setText("Please find the attached Excel file with company details.");

                // Attach Excel File
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(excelFile);

                // Create multipart message
                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(textPart);
                multipart.addBodyPart(attachmentPart);

                // Set the message content
                message.setContent(multipart);

                // Send email
                Transport.send(message);
                Log.d("Email", "Email sent successfully with Excel attachment.");

            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            // This method will be called when the background task is finished
            super.onPostExecute(result);
            Log.d("Email", "Email task completed.");
        }
    }

    private File createExcelFile() throws IOException {
        // Creating a Workbook
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Company Data");

        // Column Headers
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Company Name");
        headerRow.createCell(1).setCellValue("ID Cust");

        // Adding Data
        Row row = sheet.createRow(1);
        row.createCell(0).setCellValue("apl");
        row.createCell(1).setCellValue("sp001");

        // Save Excel File to Internal Storage
        File file = new File(getExternalFilesDir(null), "company_data.xlsx");
        FileOutputStream fileOut = new FileOutputStream(file);
        workbook.write(fileOut);
        fileOut.close();
        workbook.close();

        return file;
    }
}

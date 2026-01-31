package com.technos.salesperson.Adapter;

public class EmailSender{

//    private static final String username = "abc@gmail.com"; // Your email
//    private static final String password = "yourpassword"; // Your email password
//    private static final String subject = "Sales Return Successful"; // Email subject
//
//    // Send email using SMTP
//    public void sendEmailWithSMTP(String recipientEmail, String messageBody) {
//        Session session = createSessionObject();
//
//        try {
//            Message message = createMessage(recipientEmail, subject, messageBody, session);
//            new SendMailTask().execute(message); // Async task to send the email
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    // Create Session object for SMTP
//    private Session createSessionObject() {
//        Properties properties = new Properties();
//        properties.put("mail.smtp.auth", "true");
//        properties.put("mail.smtp.starttls.enable", "true");
//        properties.put("mail.smtp.host", "smtp.gmail.com");
//        properties.put("mail.smtp.port", "587");
//
//        return Session.getInstance(properties, new javax.mail.Authenticator() {
//            protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(username, password);
//            }
//        });
//    }
//
//    // Create the actual email message
//    private Message createMessage(String email, String subject, String messageBody, Session session) throws MessagingException, UnsupportedEncodingException {
//        Message message = new MimeMessage(session);
//        message.setFrom(new InternetAddress("xyz@outlook.com", "Your Name"));  // "From" email
//        message.addRecipient(Message.RecipientType.TO, new InternetAddress(email, email));  // "To" email
//        message.setSubject(subject);  // Subject of the email
//        message.setText(messageBody);  // Body of the email
//        return message;
//    }
//
//    // AsyncTask to send email
//    private class SendMailTask extends AsyncTask<Message, Void, Void> {
//        @Override
//        protected Void doInBackground(Message... messages) {
//            try {
//                Transport.send(messages[0]);
//            } catch (MessagingException e) {
//                e.printStackTrace();
//            }
//            return null;
//        }
//
//        @Override
//        protected void onPreExecute() {
//            super.onPreExecute();
//            // You can show a ProgressDialog here if you want to show a loading indicator while sending email
//        }
//
//        @Override
//        protected void onPostExecute(Void result) {
//            super.onPostExecute(result);
//            // Handle any actions after the email is sent (e.g., dismiss progress dialog)
//        }
//    }
}

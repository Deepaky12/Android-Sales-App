package com.technos.salesperson.Activity;

import static com.airbnb.lottie.L.TAG;

import android.Manifest;

import com.itextpdf.layout.Style;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;

import android.annotation.SuppressLint;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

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

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.itextpdf.layout.properties.TextAlignment;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.Serializable;

import com.technos.salesperson.Adapter.GlobalData;

import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.CashEntry_GET;
import com.technos.salesperson.Adapter.DbBitmapUtility;
import com.technos.salesperson.Adapter.INVfetch;
import com.technos.salesperson.Adapter.InvoiceAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Cash_Entry_Activity extends BaseActivity {
    private AutoCompleteTextView customerBox;
    private Spinner invoiceBox;
    private Context context;
    private static final int REQUEST_CODE_SHOW_INVOICES = 100;  // Define a unique request code
    private double totalAmount = 0.0;
    private CardView new_card;
    private Uri photoURI;
    private ArrayList<Uri> imageList = new ArrayList<>();
    private RequestQueue requestQueue;
    private RecyclerView inv_rv;
    private TextView texts, total;
    boolean usePngCompression = true;
    private ImageView add_image, add_cust_image, imageView, preview_photo, arrow;
    private boolean isChequeSelected = false;// Existing request code
    private ArrayAdapter<String> nameAdapter;
    private List<String> names = new ArrayList<>();
    private List<CashEntry_GET> customerList;
    private ArrayAdapter<String> adapters;
    private List<String> customerName = new ArrayList<>();
    private String[] mainItems = {"--Select Mode of Payment--", "CREDIT CARD", "CHEQUE", "DEBIT CARD", "RTGS", "CASH", "GPay/UPI"};
    private String selectedIdCust;
    private String email1; // Variable to store EMAIL1
    private String email2; // Variable to store EMAIL2
    String selectedStreet;
    String selectedName;
    private List<INVfetch> invoiceList;
    private static final int CAMERA_REQUEST = 1;
    private static final int GALLERY_REQUEST = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private EditText date_box, blac_box, total_amount_box, paid_amount_box, pend_amount_box, amount_pay_box, pend_amnt_box, total_pend_amount_box, desc_box; // Renamed blac_box to due_box for clarity
    private List<INVfetch> invoiceDataList = new ArrayList<>();
    private Spinner mainSpinner;
    private Button btn,btns;
    private ImageView invoice_btn;
    private ProgressBar progressBar, progressBars;
    private boolean isSuccessful = true; // Flag to track overall success
    BigDecimal totalPaidAmount = BigDecimal.ZERO;
    private InvoiceAdapter invoiceAdapter;  // Correct variable name
    private boolean isCustomerSelected = false;
    private View overlayView;
    private BigDecimal initialTotalAmount = BigDecimal.ZERO;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private BigDecimal totalPendingAmount = BigDecimal.ZERO;
    private Handler handler;
    private Runnable checkPaidAmountRunnable;
    ArrayList<String> base64ImageList = new ArrayList<>();
    private boolean isPaymentModeSelected = false;
  //  private String token;  // Variable to hold the token
    private ArrayList<Map<String, String>> imageListWithDesc = new ArrayList<>();
    private String currentDesc = "";  // To hold the current description input
    private ArrayList<MenuItem> menuItems;

    @Override
    @SuppressLint({"RestrictedApi", "MissingInflatedId"})
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cash_entry);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        invoiceBox = findViewById(R.id.invoice_box);
        customerBox = findViewById(R.id.customer_box);
        blac_box = findViewById(R.id.blac_box); // Use a clear name for due amount
        date_box = findViewById(R.id.date_box);
        add_image = findViewById(R.id.add_image);
        mainSpinner = findViewById(R.id.mainSpinner);
        add_cust_image = findViewById(R.id.add_cust_image);
        texts = findViewById(R.id.texts);
        imageView = findViewById(R.id.imageView);
        preview_photo = findViewById(R.id.preview_photo);
        total_amount_box = findViewById(R.id.total_amount_box);
        paid_amount_box = findViewById(R.id.paid_amount_box);
        arrow = findViewById(R.id.arrow);
        //pend_amount_box = findViewById(R.id.pend_amount_box);
        btn = findViewById(R.id.btn);
        progressBar = findViewById(R.id.progressBar);
        amount_pay_box = findViewById(R.id.amount_pay_box);
        progressBars = findViewById(R.id.progressBars);
        pend_amnt_box = findViewById(R.id.pend_amnt_box);
        total_pend_amount_box = findViewById(R.id.total_pend_amount_box);
        inv_rv = findViewById(R.id.inv_rv);
        invoice_btn = findViewById(R.id.invoice_btn);
        new_card = findViewById(R.id.new_card);
        desc_box = findViewById(R.id.desc_box);
//        btns = findViewById(R.id.btns);
//
//               btns.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Force a NullPointerException
//                String crash = null;
//                crash.length();  // 💥 This will crash the app
//
//                // OR you can also do this:
//                // throw new RuntimeException("Manual Crash Test");
//
//                // If you're using Firebase Crashlytics:
//                // FirebaseCrashlytics.getInstance().recordException(new RuntimeException("Test Crash"));
//            }
//        });

        handler = new Handler();

        // Define the task to check and update the paid amount every 5 seconds
        checkPaidAmountRunnable = new Runnable() {
            @Override
            public void run() {
                checkAndUpdateAmount();
                handler.postDelayed(this, 1000); // Re-run the task every 1 seconds
            }
        };

        // Start the periodic checking when the activity is created
        handler.post(checkPaidAmountRunnable);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

//        String invoiceCount = getIntent().getStringExtra("invoiceCount");
//
//// Find the TextView where the count is displayed
//        TextView invoiceCountTextView = findViewById(R.id.total); // Use your actual TextView ID
//
//// Set the updated invoice count
//        if (invoiceCount != null) {
//            invoiceCountTextView.setText(invoiceCount);
//        }
//
//// Optionally, you can also get the position and total invoices if needed
//        int currentInvoicePosition = getIntent().getIntExtra("currentInvoicePosition", -1);
//        int totalInvoices = getIntent().getIntExtra("totalInvoices", -1);
//        updateInvoiceCountInCashEntryActivity(currentInvoicePosition, totalInvoices);

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPermissionsAndShowOptions();
            }
        });

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        total_amount_box.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // Optional: You can use this to track changes before they happen
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                // Call the method to update the remaining amount when the total amount changes
                updateRemainingAmount();
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Optional: You can use this to track changes after they happen
            }
        });

        //token = getIntent().getStringExtra("TOKEN");

        if (token != null && !token.isEmpty()) {
            // Token is valid, proceed with your logic
            Log.d("SecondActivity", "Received Token: " + token);
        } else {
            // Handle the case where token is missing
            Toast.makeText(this, "No token received", Toast.LENGTH_LONG).show();
        }
//
//       paid_amount_box.addTextChangedListener(new TextWatcher() {
//    @Override
//    public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//        // Not needed for this case
//    }
//
//    @Override
//    public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
//        // Only update if the text has changed
//        String currentPaidAmount = paid_amount_box.getText().toString().trim();
//
//        // Check if the value has changed from the last value
//        if (!currentPaidAmount.equals(lastPaidAmount)) {
//            // Update the pending amount when the value changes
//            updateTotalPendAmountBox(currentPaidAmount);
//
//            // Update the lastPaidAmount to the current value
//            lastPaidAmount = currentPaidAmount;
//        }
//    }
//
//    @Override
//    public void afterTextChanged(Editable editable) {
//        // Not needed for this case
//    }
//});

        View.OnClickListener clickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Check if the EditText has a value
                if (v instanceof EditText) {
                    EditText editText = (EditText) v;
                    if (!editText.getText().toString().isEmpty()) {
                        // If it has a value, show a toast indicating it's non-selectable
                        Toast.makeText(Cash_Entry_Activity.this, "This field is non-selectable", Toast.LENGTH_LONG).show();
                    } else {
                        // If it's empty, show the initial prompt to select an invoice
                        Toast.makeText(Cash_Entry_Activity.this, "First select Invoice No", Toast.LENGTH_LONG).show();
                    }
                }
            }
        };

// Set the click listener on the EditTexts
        date_box.setOnClickListener(clickListener);
        blac_box.setOnClickListener(clickListener);
        total_amount_box.setOnClickListener(clickListener);
        paid_amount_box.setOnClickListener(clickListener);
        total_pend_amount_box.setOnClickListener(clickListener);

        // ADD IMAGE INTO LIST
        add_cust_image.setOnClickListener(v -> {
            // Ensure desc_box is not null
            if (desc_box != null) {
                // Get the description from the EditText
                currentDesc = desc_box.getText().toString().trim();

                if (!imageList.isEmpty() && !currentDesc.isEmpty()) {
                    Uri imageUri = imageList.get(imageList.size() - 1);  // Get the last image from the list

                    // Create a map to store both image URI and description
                    Map<String, String> imageWithDesc = new HashMap<>();
                    imageWithDesc.put("imageUri", imageUri.toString());  // Store the image URI as a string
                    imageWithDesc.put("desc", currentDesc);  // Store the description

                    // Add the image and description map to the list
                    imageListWithDesc.add(imageWithDesc);

                    // Clear the description input for next use
                    desc_box.setText("");
                    texts.setText("");

                    Toast.makeText(this, "Image added with description", Toast.LENGTH_LONG).show();
                } else {
                    if (imageList.isEmpty()) {
                        Toast.makeText(this, "No images added to the list yet", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Please provide a description for the image", Toast.LENGTH_LONG).show();
                    }
                }
            } else {
                // If desc_box is null, show a Toast with error message
                Toast.makeText(this, "Description box not initialized", Toast.LENGTH_LONG).show();
            }
        });

        preview_photo.setOnClickListener(v -> {
            if (!imageList.isEmpty()) {
                Intent intents = new Intent(this, ImagePreviewActivity.class);
                intents.putParcelableArrayListExtra("imageList", imageList);
                startActivity(intents);
            } else {
                Toast.makeText(this, "No images added yet", Toast.LENGTH_LONG).show();
            }
        });

        invoiceList = new ArrayList<>();
        customerList = new ArrayList<>();

        // Assuming 'invoiceBox' is the spinner where the user selects the invoice
        invoiceBox.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Only check if a customer is selected when the invoiceBox is interacted with
                if (selectedIdCust == null) {
                    // Show the toast if no customer is selected yet
                    //Toast.makeText(Cash_Entry_Activity.this, "Please select a customer name first!", Toast.LENGTH_LONG).show();
                    return; // Exit the method and prevent any further actions
                }

                // If a valid invoice is selected (position > 0)
                if (position > 0) {
                    String selectedId = ((String) parent.getItemAtPosition(position)).trim();

                    // Loop through the invoiceList to find the selected invoice
                    for (INVfetch invoice : invoiceList) {
                        if (invoice.getIdInvC().trim().equals(selectedId)) {
                            // Set the date box directly
                            // Assuming invoice.getInvDate() returns BigDecimal
                            date_box.setText(invoice.getInvDate().toString());
                            // Assuming invDate is correctly populated

                            // Convert BigDecimal to String and set the text for invNetWtx (Invoice Net Weight)
                            blac_box.setText(invoice.getInvNetWtx().toString());

                            // Set the outstanding amount (outSamt)
                            pend_amnt_box.setText(invoice.getOutSamt().toString());

                            break; // Exit loop once the correct invoice is found
                        }
                    }
                } else {
                    // Clear the fields if no valid selection (position == 0)
                    date_box.setText("");
                    blac_box.setText("");
                    pend_amnt_box.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });


//        new_card.setOnClickListener(view -> {
//            Toast.makeText(Cash_Entry_Activity.this, "button cliked", Toast.LENGTH_LONG).show();
//
//            // Log the current selected position of the spinner for debugging
//            Log.d("SpinnerSelection", "Selected position on button click: " + mainSpinner.getSelectedItemPosition());
//
//            // Check if the selected item is "Select Mode of Payment" (Position 0)
//            if (mainSpinner.getSelectedItemPosition() == 0) {  // Position 0 is "Select Mode of Payment"
//                // Show a Toast if no valid payment mode is selected
//                Toast.makeText(Cash_Entry_Activity.this, "Please select a mode of payment first!", Toast.LENGTH_LONG).show();
//                return;  // Prevent further action if no valid payment mode is selected
//            }
//
//            // If a valid mode of payment is selected, show a toast for card payment
//            Toast.makeText(Cash_Entry_Activity.this, "Card payment selected. Proceeding with payment...", Toast.LENGTH_LONG).show();
//        });

        adapters = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, customerName);
        customerBox.setAdapter(adapters);
        customerBox.setThreshold(1);

        // Show a toast indicating that data is being fetched
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Fetching customer data, please wait...")
                .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // This will close the dialog when the user clicks OK
                        dialog.dismiss();
                    }
                });

        // Show the AlertDialog
        AlertDialog alert = builder.create();
        alert.show();

        // Disable UI interactions (for example, using a transparent overlay)
        disableUserInteractions();

        //String spid = getIntent().getStringExtra("SPID");
        fetchCustomerSuggestions(spid);

        // Add blank entry to invoice spinner
        List<String> initialInvoiceIds = new ArrayList<>();
        initialInvoiceIds.add("Select INV");
        ArrayAdapter<String> invoiceAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, initialInvoiceIds);
        invoiceBox.setAdapter(invoiceAdapter);
        invoiceBox.setVisibility(View.VISIBLE);

        // Customer selection logic
        customerBox.setOnItemClickListener((parent, view, position, id) -> {
            // Get the selected customer info
            String selectedInfo = (String) parent.getItemAtPosition(position);
            Log.d(TAG, "Selected customer: " + selectedInfo);

            boolean customerFound = false;

            // Disable user interactions while fetching invoices
            disableUserInteractions();

            // Show a Toast to inform the user that invoices are being fetched
            AlertDialog.Builder builders = new AlertDialog.Builder(this);
            builders.setMessage("Fetching invoices for selected customer, please wait...")
                    .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // This will close the dialog when the user clicks OK
                            dialog.dismiss();
                        }
                    });

            // Show the AlertDialog
            AlertDialog alerts = builders.create();
            alerts.show();

            // Toast.makeText(Cash_Entry_Activity.this, "Fetching invoices for selected customer, please wait...", Toast.LENGTH_LONG).show();

            // Loop through the customer list to find the selected customer
            for (CashEntry_GET customer : customerList) {
                String displayText = String.format("ID: %s, Name: %s", customer.getIdCust(), customer.getNameCust());
                Log.d(TAG, "Checking customer: " + displayText);

                // If a match is found, set the selected customer data
                if (displayText.trim().equals(selectedInfo.trim())) {
                    selectedIdCust = customer.getIdCust().trim();
                    selectedName = customer.getNameCust().trim();
                    //    selectedStreet = customer.getLocation().trim();
                    Log.d(TAG, "Customer found: ID=" + selectedIdCust + ", Name=" + selectedName);

                    fetchEmailsForSelectedCustomer(selectedName);

                    // Fetch invoices for the selected customer
                    fetchInvoices(selectedIdCust);  // This call will handle the blocking of UI while fetching invoices
                    customerFound = true;
                    break;
                }
            }

            // If no customer was found, log an error and clear the selected customer data
            if (!customerFound) {
                Log.e(TAG, "No matching customer found for selection: " + selectedInfo);
                selectedIdCust = null;  // Clear selectedIdCust if no matching customer found
            }

            // Log the customer ID after selection
            Log.d(TAG, "CUSTID after customer selection: " + selectedIdCust);
        });

//        btn.setOnClickListener(v -> {
//            makeApiRequest(invoiceList);
////            isSuccessful = true; // Reset the flag for each button click
////            if (invoiceDataList.isEmpty()) {
////                Toast.makeText(this, "No invoices to upload.", Toast.LENGTH_LONG).show();
////                return;
////            }
////
////            // Disable the button and show the progress bar
////            btn.setEnabled(false);
////            btn.setVisibility(View.GONE); // Hide the button
////            progressBar.setVisibility(View.VISIBLE); // Show the progress bar
////
////            // Start the process of uploading payment details
////            uploadPaymentDetails(invoiceDataList);
//        });

        // Get the token and availableModules from the Intent
        //String token = getIntent().getStringExtra("TOKEN");  // Get the token

        // String spid = getIntent().getStringExtra("SPID");
//        ArrayList<String> availableModulesList = getIntent().getStringArrayListExtra("AVAILABLE_MODULES");
//
//// Convert ArrayList to Set if needed
//        Set<String> availableModules = availableModulesList != null ? new HashSet<>(availableModulesList) : new HashSet<>();
//
//// Check if availableModules was received correctly
//        if (availableModules != null && !availableModules.isEmpty()) {
//            //Toast.makeText(this, "Received available modules: " + availableModules, Toast.LENGTH_LONG).show();
//        } else {
//            //Toast.makeText(this, "No available modules received!", Toast.LENGTH_LONG).show();
//        }


        btn.setOnClickListener(v -> {

            btn.setVisibility(View.GONE);  // Hide the button
            progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

            // Calculate the total number of invoices
            int totalInvoices = invoiceList.size();

            // Now call the method with both the invoiceList and totalInvoices
            makeApiRequest(token, invoiceList, totalInvoices, imageList);
        });

//        if (inv_rv != null) {
//            inv_rv.setLayoutManager(new LinearLayoutManager(this));  // Set LayoutManager
//        } else {
//            // Log or throw an error if the RecyclerView is not found
//            Log.e("Cash_Entry_Activity", "RecyclerView (inv_rv) not found in the layout.");
//        }

//        // Initialize the adapter
//        InvoiceAdapter invoiceAdapters = new InvoiceAdapter(invoiceDataList); // Initialize the adapter
//        inv_rv.setAdapter(invoiceAdapters); // Set adapter to RecyclerView

        // Rest of your code for button actions
        invoice_btn.setOnClickListener(v -> {
            // Check if the invoiceDataList is empty
            if (invoiceDataList.isEmpty()) {
                // You said you don't want a Toast on this button, so we simply skip showing a Toast here.
                // If you want to perform some other action when no invoices are added, you can add that here.
            } else {
                // If there are invoices, pass the data to ShowInvoicesActivity
                Intent intent = new Intent(Cash_Entry_Activity.this, ShowInvoicesActivity.class);
                intent.putExtra("invoiceDataList", (Serializable) invoiceDataList);

                // Start ShowInvoicesActivity for result
                startActivityForResult(intent, REQUEST_CODE_SHOW_INVOICES);
            }
        });

        amount_pay_box.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // You can handle logic before the text is changed
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                // Validate decimal input
                String input = charSequence.toString();
                if (input.contains(".")) {
                    // Ensure only one decimal point
                    int decimalIndex = input.indexOf(".");
                    if (input.substring(decimalIndex).length() > 3) {
                        // Limit to two decimal places (or any other logic you need)
                        amount_pay_box.setText(input.substring(0, decimalIndex + 3));
                        amount_pay_box.setSelection(amount_pay_box.getText().length());
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // You can handle logic after the text has been changed
            }
        });
        add_image.setOnClickListener(v -> {
            // Check if an invoice is selected
            if (invoiceBox.getSelectedItemPosition() > 0) {
                // Get the selected invoice from the invoice list
                INVfetch selectedInvoice = invoiceList.get(invoiceBox.getSelectedItemPosition() - 1);

                // Get the value from amount_pay_box (manual input from the user)
                String amountPayStr = amount_pay_box.getText().toString().trim();

                // Check if the user has entered an amount in the amount_pay_box
                if (amountPayStr.isEmpty()) {
                    Toast.makeText(this, "Please enter an amount.", Toast.LENGTH_LONG).show();
                    return;  // Exit if no amount is entered
                }

                // Validate that the entered amount is not 0
                if (amountPayStr.equals("0")) {
                    Toast.makeText(this, "You cannot enter 0 as the amount.", Toast.LENGTH_LONG).show();
                    return;  // Exit if the amount is 0
                }

                // Try to convert the entered amount to BigDecimal
                BigDecimal amountPay;
                try {
                    amountPay = new BigDecimal(amountPayStr);  // Convert to BigDecimal
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid amount entered. Please enter a valid number.", Toast.LENGTH_LONG).show();
                    return;  // Exit if parsing fails
                }

                // Retrieve the current value in paid_amount_box (if any)
                String currentPaidAmountStr = paid_amount_box.getText().toString().trim();
                BigDecimal currentPaidAmount = BigDecimal.ZERO;
                if (!currentPaidAmountStr.isEmpty()) {
                    try {
                        currentPaidAmount = new BigDecimal(currentPaidAmountStr);  // Existing paid amount
                    } catch (NumberFormatException e) {
                        currentPaidAmount = BigDecimal.ZERO;  // Default to zero if invalid input
                    }
                }

                // Retrieve the value in pend_amnt_box (outstanding amount) for validation
                String pendAmntStr = pend_amnt_box.getText().toString().trim();
                BigDecimal pendAmnt = BigDecimal.ZERO;
                if (!pendAmntStr.isEmpty()) {
                    try {
                        pendAmnt = new BigDecimal(pendAmntStr);  // Outstanding amount
                    } catch (NumberFormatException e) {
                        pendAmnt = BigDecimal.ZERO;  // Default to zero if invalid input
                    }
                }

                // Validate that the entered amount is not greater than the outstanding amount (pend_amnt)
                if (amountPay.compareTo(pendAmnt) > 0) {
                    Toast.makeText(this, "Amount cannot be greater than the Pending amount.", Toast.LENGTH_LONG).show();
                    return;  // Exit if amount exceeds outstanding balance
                }

                // Add the entered amount to the current paid amount
                BigDecimal totalPaidAmount = currentPaidAmount.add(amountPay);

                // Update the paid_amount_box with the new total amount
                paid_amount_box.setText(totalPaidAmount.toString());

                // Update pend_amnt_box with the outstanding amount (outSamt)
                pend_amnt_box.setText(selectedInvoice.getOutSamt().toString());

                // Create a new INVfetch object with the updated payment amount
                INVfetch newInvoice = new INVfetch(
                        selectedIdCust,
                        selectedInvoice.getIdInvC(),
                        selectedInvoice.getInvDecDt(),  // Assuming this is a Date field, format as needed
                        selectedInvoice.getDueDate(),   // Assuming this is a Date field, format as needed
                        selectedInvoice.getOutSamt(),
                        selectedInvoice.getInvDate(),  // Use the formatted date string here
                        selectedInvoice.getInvNetWtx(),
                        amountPay  // Add the manually entered payment amount
                );

                // -----------------------------
                // Log the details of the invoice being added to the list
                Log.d("AddInvoice", "Adding Invoice to List:");
                Log.d("AddInvoice", "Customer ID: " + selectedIdCust);
                Log.d("AddInvoice", "Invoice Number: " + selectedInvoice.getIdInvC());
                Log.d("AddInvoice", "Invoice Date: " + selectedInvoice.getInvDate());
                Log.d("AddInvoice", "Due Date: " + selectedInvoice.getDueDate());
                Log.d("AddInvoice", "Outstanding Amount (OutSamt): " + selectedInvoice.getOutSamt());
                Log.d("AddInvoice", "Invoice Net Weight (InvNetWtx): " + selectedInvoice.getInvNetWtx());
                Log.d("AddInvoice", "Amount Pay: " + amountPay.toString());

                // Add the newly created invoice to the invoiceDataList
                invoiceDataList.add(newInvoice);

                // -----------------------------
                // Update the total paid amount to include all previous payments
                BigDecimal totalSumPaidAmount = BigDecimal.ZERO;
                for (INVfetch invoice : invoiceDataList) {
                    if (invoice.getAmountPay() != null) {
                        totalSumPaidAmount = totalSumPaidAmount.add(invoice.getAmountPay());
                    }
                }

                // Update the paid_amount_box with the new total sum
                paid_amount_box.setText(totalSumPaidAmount.toString());

                // -----------------------------
                // Subtraction Logic: Calculate remaining amount by subtracting totalPaidAmount from totalAmount
                String totalAmountStr = total_amount_box.getText().toString().trim();
                BigDecimal totalAmount = BigDecimal.ZERO;
                if (!totalAmountStr.isEmpty()) {
                    try {
                        totalAmount = new BigDecimal(totalAmountStr); // Total outstanding amount
                    } catch (NumberFormatException e) {
                        totalAmount = BigDecimal.ZERO;  // Default to zero if invalid input
                    }
                }

                // Subtract the totalPaidAmount (the sum of all Net Weights added) from totalAmount (finalTotalOutSamt)
                BigDecimal remainingAmount = totalAmount.subtract(totalSumPaidAmount);
                if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
                    remainingAmount = BigDecimal.ZERO;
                }

                // Update the invoice count
                updateInvoiceCountInCashEntryActivity(invoiceDataList.size());

                // Clear the input fields
                invoiceBox.setSelection(0);
                date_box.setText("");
                amount_pay_box.setText("");  // Clear the manual payment amount input box
                blac_box.setText("");  // Clear the invoice net weight box
                pend_amnt_box.setText("");  // Clear the outstanding amount box

                // Optionally, you can add a success message
                Toast.makeText(this, "Invoice payment added successfully.", Toast.LENGTH_LONG).show();
            }
        });


        // Initialize spinner with mainItems array
        ArrayAdapter<String> mainAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, mainItems);
        mainAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mainSpinner.setAdapter(mainAdapter);

// Set the spinner to the first (default) selection: "Select Mode of Payment"
        mainSpinner.setSelection(0); // Default selection

// Log the initial selection for debugging
        Log.d("SpinnerSelection", "Initial selected position: " + mainSpinner.getSelectedItemPosition());

// Spinner item selection listener
        mainSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = mainItems[position];

                // Log the selected item for debugging
                Log.d("SpinnerSelection", "Item selected: " + selectedItem);

                // If "Select Mode of Payment" is selected, treat it as invalid, so we can leave the spinner enabled
                if ("--Select Mode of Payment--".equals(selectedItem)) {
                    invoiceBox.setEnabled(true);  // Enable invoiceBox for valid payment mode selection
                    mainSpinner.setEnabled(true); // Ensure the spinner remains enabled
                } else {
                    // Check if a valid payment mode is already selected
//                    if (isPaymentModeSelected) {
//                        // If the user tries to select again after already selecting a payment mode, show a Toast
//                        Toast.makeText(Cash_Entry_Activity.this, "You can select the payment mode only once.", Toast.LENGTH_LONG).show();
//
//                        // Revert the spinner selection to the default "Select Mode of Payment"
//                        mainSpinner.setSelection(0);  // This sets the spinner back to the default selection (position 0)
//                        return; // Exit to prevent further action
//                    }

                    // Enable the invoiceBox for valid payment methods
                    invoiceBox.setEnabled(true);

                    // Set the flag to indicate that a valid payment mode is selected
                    if ("CREDIT CARD".equals(selectedItem) || "CHEQUE".equals(selectedItem) ||
                            "DEBIT CARD".equals(selectedItem) || "RTGS".equals(selectedItem) ||
                            "CASH".equals(selectedItem) || "GPay/UPI".equals(selectedItem)) {

                        // Set the flag indicating a valid payment mode has been selected
                        isPaymentModeSelected = true;

                        // Optionally, show a dialog or additional options for "CHEQUE"
                        if ("CHEQUE".equals(selectedItem)) {
                            if (!isChequeSelected) {
                                isChequeSelected = true;
                                showSubSelectionDialog();  // Show a dialog for CHEQUE selection
                            }
                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing when no item is selected (this shouldn't happen in this case)
            }
        });

// Button click listener for new_card
    }

    private void fetchEmailsForSelectedCustomer(String nameCust) {
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        // Construct the full URL with the orgId as a query parameter

        String url = ApiConstants.BASE_URL_6 + ApiConstants.FOR_EMAIL1_EMAIL2 + "?strdbnm=" + selectedOrgId;
        // String url = "http://172.16.1.110/WebApltechnoApiWithAuth/api/ApltArRcptall/GETARCUS";

        @SuppressLint("RestrictedApi") JsonArrayRequest emailRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean emailFound = false;

                        // Iterate through the response to find matching NAMECUST
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject customerObject = response.getJSONObject(i);
                            String apiNameCust = customerObject.getString("NAMECUST").trim();

                            // Check if NAMECUST matches the selected customer name
                            if (apiNameCust.equals(nameCust)) {
                                email1 = customerObject.getString("EMAIL1").trim();
                                email2 = customerObject.getString("EMAIL2").trim();

                                // Log the fetched emails for debugging purposes
                                Log.d(TAG, "Email1: " + email1);
                                Log.d(TAG, "Email2: " + email2);
                                emailFound = true;
                                break;
                            }
                        }

                        if (!emailFound) {
                            runOnUiThread(() -> {
                               // Toast.makeText(Cash_Entry_Activity.this, "No emails found for the selected customer.", Toast.LENGTH_LONG).show();
                            });
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            Toast.makeText(Cash_Entry_Activity.this, "Error parsing email data.", Toast.LENGTH_LONG).show();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "Error fetching email data: ", error);
                    runOnUiThread(() -> {
                        // Toast.makeText(Cash_Entry_Activity.this, "Error fetching email data.", Toast.LENGTH_LONG).show();
                    });
                }
        );

        // Set a retry policy and add the request to the queue
        emailRequest.setRetryPolicy(new DefaultRetryPolicy(
                60000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        requestQueue.add(emailRequest);
    }


//    private void makeApiRequest(List<INVfetch> invoiceList, int totalInvoices) {
//        // Check if imageList is empty
//        if (imageList.isEmpty()) {
//            Toast.makeText(this, "Please select at least one image", Toast.LENGTH_LONG).show();
//            Log.e("makeApiRequest", "Image list is empty.");
//            return;
//        }
//
//        // Prepare the image files and parameters
//        List<DataPart> files = new ArrayList<>();
//        HashMap<String, String> params = new HashMap<>();
//
//        // Get selected payment mode
//        String selectedPayMode = mainSpinner.getSelectedItem().toString();
//        Log.d("makeApiRequest", "Selected payment mode: " + selectedPayMode);
//
//        // Add other common parameters
//        params.put("ENTRYNO", "-111");
//        params.put("PAYENTRYNO", "123");
//        params.put("CUSTID", selectedIdCust);
//        params.put("NAMECUST", selectedName);
//        params.put("LOCATION", selectedStreet);
//        params.put("PAYMODE", selectedPayMode);
//        params.put("CREATEDBY", "APL");
//
//        Log.d("makeApiRequest", "Common parameters added to request.");
//
//        // Clean the number strings before parsing (remove commas)
//        try {
//            String totalAmountText = total_amount_box.getText().toString().trim();
//            String paidAmountText = paid_amount_box.getText().toString().trim();
//            String pendAmountText = total_pend_amount_box.getText().toString().trim();
//
//            // Remove commas and check for valid number format
//            totalAmountText = totalAmountText.replace(",", "");
//            paidAmountText = paidAmountText.replace(",", "");
//            pendAmountText = pendAmountText.replace(",", "");
//
//            Log.d("makeApiRequest", "Total amount (cleaned): " + totalAmountText);
//            Log.d("makeApiRequest", "Paid amount (cleaned): " + paidAmountText);
//            Log.d("makeApiRequest", "Pending amount (cleaned): " + pendAmountText);
//
//            BigDecimal outAmount = new BigDecimal(totalAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);
//            BigDecimal paidAmount = new BigDecimal(paidAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);
//            BigDecimal pendAmount = new BigDecimal(pendAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);
//
//            params.put("OUTAMT", outAmount.toString());  // BigDecimal to String
//            params.put("PAIDAMNT", paidAmount.toString());  // BigDecimal to String
//            params.put("PENDAMT", pendAmount.toString());  // BigDecimal to String
//
//            Log.d("makeApiRequest", "Amount parameters added to request.");
//        } catch (NumberFormatException e) {
//            Log.e("makeApiRequest", "Invalid number format: " + e.getMessage());
//            Toast.makeText(this, "Invalid number format", Toast.LENGTH_LONG).show();
//            return;  // Exit the method if number format is invalid
//        }
//
//        // Static params for all invoices
//        params.put("ACCNTBTCH", "1336");
//        params.put("ACDOCNO", "SLSAPPSP01");
//        params.put("RepError", "1122");
//
//        Log.d("makeApiRequest", "Static parameters added to request.");
//
//        // Create a list of SRNO values based on totalInvoices
//        List<String> srnoList = new ArrayList<>();
//        for (int i = 1; i <= totalInvoices; i++) {
//            srnoList.add(String.valueOf(i));  // Add serial numbers 1, 2, 3... up to totalInvoices
//        }
//
//        Log.d("makeApiRequest", "SRNO list created for invoices.");
//
//        // Loop through the invoiceList to extract data for each invoice
//        for (int i = 0; i < invoiceList.size(); i++) {
//            INVfetch invoice = invoiceList.get(i);
//
//            // Assuming you have a selected invoice
//            String invNo = invoice.getIdInvC();
//            BigDecimal billAmt = invoice.getInvNetWtx();  // Bill Amount
//            BigDecimal pendAmt = invoice.getOutSamt();  // Pending Amount
//            BigDecimal amtPay = invoice.getAmountPay();  // Amount Paid
//
//            Log.d("makeApiRequest", "Processing invoice: " + invNo);
//            Log.d("makeApiRequest", "Bill amount: " + billAmt);
//            Log.d("makeApiRequest", "Pending amount: " + pendAmt);
//            Log.d("makeApiRequest", "Amount paid: " + amtPay);
//
//            // Format the invoice date for server (yyyyMMdd format)
//            String formattedDate = InvoiceAdapter.formatDateForServer(invoice.getInvDate()); // Call the method from Adapter
//
//            if (formattedDate.isEmpty()) {
//                Log.e("makeApiRequest", "Invoice date is null or invalid for invoice: " + invNo);
//                continue;  // Skip this invoice and move to the next one
//            }
//
//            Log.d("makeApiRequest", "Formatted date for invoice: " + formattedDate);
//
//            // Convert the formatted date to BigDecimal
//            BigDecimal invDateDecimal = new BigDecimal(formattedDate);
//            Log.d("makeApiRequest", "Converted invoice date to BigDecimal: " + invDateDecimal);
//
//
////            "ENTRYNO": 2,
////                    "SRNO": 1,
////                    "INVNO": "24/000815",
////                    "INVDATE": 20230703,
////                    "BILLAMT": 425450.000,
////                    "PENDAMT": 425430.000,
////                    "AMTPAY": 20.00
//
//            // Get SRNO from the list (1, 2, 3,...)
//            String srno = srnoList.get(i);
//            //params.put("SRNO", "10");  // Add SRNO to the request
//            Log.d("makeApiRequest", "SRNO for this invoice: " + srno);
//
//            // Add dynamic parameters to the params map
//            params.put("ENTRYNO", "11");
//            params.put("SRNO", "10");
//            params.put("INVNO", invNo);
//            params.put("INVDATE", invDateDecimal.toString());  // Pass the date as BigDecimal (e.g., 20000405)
//            params.put("BILLAMT", billAmt.toString());  // Convert BigDecimal to String
//            params.put("PENDAMT", pendAmt.toString());  // Convert BigDecimal to String
//            params.put("AMTPAY", amtPay.toString());  // Convert BigDecimal to String
//
//            Log.d("makeApiRequest", "Dynamic parameters added to request for invoice: " + invNo);
//
//            // For each image, generate unique ENTRYNO and DOCID
////            String entryNo = String.valueOf(i + 1);  // Unique ENTRYNO
////            String docId = String.valueOf(i + 100);  // Unique DOCID
//
//
////            "ENTRYNO": 2,
////                    "DOCID": 1,
////                    "IMAGE": "QmFzZTY0RW5jb2RlZElNQUdF",
////                    "DESC": "Document image for 24/000815"
//
//            // Add image-specific parameters
//            params.put("ENTRYNO", "11");  // Unique ENTRYNO
//            params.put("DOCID", "12");  // Unique DOCID
//            //params.put("DESC", "desc");  // Description for the image
//
//           // Log.d("makeApiRequest", "Image-specific parameters added: ENTRYNO=" + entryNo + ", DOCID=" + docId);
//
//            // Convert URI to File and add image to the request
//            // Inside your loop where you handle images:
//            // Iterate through the imageList to process images for upload
//            for (int f = 0; f < imageList.size(); f++) {
//                Uri imageUri = imageList.get(f);  // Get image URI from the list
//                String imagePath = getRealPathFromURI(imageUri);  // Convert URI to file path
//
//                if (imagePath != null) {
//                    // Check if the image file exists before proceeding
//                    File imageFile = new File(imagePath);
//                    if (!imageFile.exists()) {
//                        Log.e("makeApiRequest", "File does not exist for image: " + imagePath);
//                        continue;  // Skip this image if the file doesn't exist
//                    }
//
//                    // Convert the image to byte[] (VARBINARY format for database)
//                    byte[] imageBytes = getFileBytes(Uri.fromFile(imageFile));  // Convert file to byte array
//
//                    if (imageBytes != null) {
//                        String imageName = getImageName(imageUri);  // Get image name dynamically
//
//                        // Create a DataPart for the image
//                        DataPart dataPart = new DataPart("IMAGE", imageBytes, imageName);
//                        params.put("DESC", "desc");
//
//                        // Add the DataPart to the list of files
//                        files.add(dataPart);
//                        Log.d("makeApiRequest", "Image added to request: " + imageName);
//                    } else {
//                        Log.e("makeApiRequest", "Failed to convert image to byte array: " + imageUri);
//                    }
//                } else {
//                    Log.e("makeApiRequest", "Failed to get image path from URI: " + imageUri);
//                }
//            }
//
//            int timeoutMs = 50000;  // 50 seconds, adjust as needed
//            RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                    timeoutMs,  // Timeout (in milliseconds)
//                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Number of retries
//                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT  // Backoff multiplier
//            );
//
//// Proceed with uploading the images
//            MultipartRequest multipartRequest = new MultipartRequest(
//                    "http://172.16.1.110/WEBAPIALLSERVICE/api/apltarrcptall/",  // API URL
//                    new Response.Listener<String>() {
//                        @Override
//                        public void onResponse(String response) {
//                            // On success, handle the response
//                            btn.setVisibility(View.VISIBLE);  // Show the button again
//                            progressBar.setVisibility(View.GONE);  // Hide the progress bar
//                            Toast.makeText(getApplicationContext(), "Upload successful: " + response, Toast.LENGTH_LONG).show();
//                            Log.d("makeApiRequest", "Upload successful: " + response);
//                        }
//                    },
//                    new Response.ErrorListener() {
//                        @Override
//                        public void onErrorResponse(VolleyError error) {
//                            // Handle the error and log more details
//                            handleError(error);  // Pass the error to the handleError method
//                            btn.setVisibility(View.VISIBLE);  // Show the button again
//                            progressBar.setVisibility(View.GONE);  // Hide the progress bar
//                            Log.e("makeApiRequest", "Upload failed: " + error.getMessage());
//
//                            // Check if it's a network-related error
//                            if (error instanceof NetworkError) {
//                                Log.e("makeApiRequest", "Network error occurred: " + error.getMessage());
//                            } else {
//                                Log.e("makeApiRequest", "Unknown error occurred: " + error.toString());
//                            }
//                        }
//                    },
//                    params,  // Pass the other parameters
//                    files,   // Pass the list of image files with "IMAGE" as the key
//                    this     // Context
//            );
//
//            multipartRequest.setRetryPolicy(retryPolicy);
//
//// Add request to Volley queue
//            Volley.newRequestQueue(this).add(multipartRequest);
//            Log.d("makeApiRequest", "MultipartRequest added to the request queue.");
//
//// Optionally, disable the button and show a pcrogress bar while uploading
//            btn.setVisibility(View.GONE);  // Hide the button during the upload
//            progressBar.setVisibility(View.VISIBLE);  // Show a progress bar during upload
//        }
//        }


    ///////////////////data not reached//////////////////////////
//    private void makeApiRequest() {
//        // Show a progress bar or loading state (optional)
//        progressBar.setVisibility(View.VISIBLE);
//
//        // Create an empty params map for the request (since we are sending null)
//        HashMap<String, String> params = new HashMap<>();
//
//        // Optional: Log the action
//        Log.d("makeApiRequest", "Sending null data to API...");
//
//        int timeoutMs = 50000;  // 50 seconds, adjust as needed
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                timeoutMs,  // Timeout (in milliseconds)
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Number of retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT  // Backoff multiplier
//        );
//
//        // Make the API request using Volley
//        StringRequest stringRequest = new StringRequest(Request.Method.POST,
//                "http://172.16.1.110/WEBAPIALLSERVICE/api/apltarrcptall/",  // Your API URL
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        // Hide the progress bar
//                        progressBar.setVisibility(View.GONE);
//
//                        // Handle the response (show it in Toast)
//                        if (response != null && !response.trim().isEmpty()) {
//                            // Successful response
//                            Toast.makeText(getApplicationContext(), "Response from API: " + response, Toast.LENGTH_LONG).show();
//                            Log.d("makeApiRequest", "Response: " + response);
//                        } else {
//                            // If response is empty or null, handle accordingly
//                            Toast.makeText(getApplicationContext(), "No data received from API", Toast.LENGTH_LONG).show();
//                            Log.e("makeApiRequest", "API response is empty or null.");
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Hide the progress bar
//                        progressBar.setVisibility(View.GONE);
//
//                        // Handle the error
//                        Log.e("makeApiRequest", "Upload failed: " + error.getMessage());
//                        Toast.makeText(getApplicationContext(), "Upload failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
//
//                        // Handle different types of errors (optional)
//                        if (error instanceof NetworkError) {
//                            Log.e("makeApiRequest", "Network error occurred: " + error.getMessage());
//                        } else if (error instanceof ServerError) {
//                            Log.e("makeApiRequest", "Server error occurred: " + error.getMessage());
//                        } else if (error instanceof TimeoutError) {
//                            Log.e("makeApiRequest", "Timeout error occurred: " + error.getMessage());
//                        }
//                    }
//                }) {
//            @Override
//            protected Map<String, String> getParams() {
//                // Return null or empty map as params (simulating null request body)
//                return params;  // Passing empty map (or params can be null if necessary)
//            }
//
//            @Override
//            public byte[] getBody() throws AuthFailureError {
//                // If you want to send an actual "null" body, override getBody() and return null
//                return null;  // Sending null body to the API
//            }
//        };
//
//        // Set retry policy
//        stringRequest.setRetryPolicy(retryPolicy);
//
//        // Add request to Volley queue
//        Volley.newRequestQueue(this).add(stringRequest);
//        Log.d("makeApiRequest", "Request sent with null payload.");
//    }

//    private void makeApiRequest() {
//        // Show the progress bar or loading state (optional)
//        progressBar.setVisibility(View.VISIBLE);
//
//        // Create the parameters for the request as a JSON string
//        JSONObject jsonParams = new JSONObject();
//        try {
//            jsonParams.put("ENTRYNO", 2);
//            jsonParams.put("PAYENTRYNO", "1");
//            jsonParams.put("CUSTID", "HS01");
//            jsonParams.put("NAMECUST", "HR & Son's (KAMOTHE)");
//            jsonParams.put("LOCATION", "M");
//            jsonParams.put("OUTAMT", 425450.000);  // Use numeric format here
//            jsonParams.put("PAIDAMNT", 20.00);    // Ensure it's a number
//            jsonParams.put("PENDAMT", 425430.000);  // Use numeric format here
//            jsonParams.put("PAYMODE", "CASH");
//            jsonParams.put("CREATEDBY", "ADMIN");
//            jsonParams.put("CREATEDDATE", "2024-11-04T12:00:00Z");  // Ensure correct date format
//            jsonParams.put("ACCNTBTCH", "1336");
//            jsonParams.put("ACDOCNO", "SLSAPP~SP01");
//
//            // Send null or empty value for optional fields if necessary
//            jsonParams.put("RepError", null);  // If the field is optional, pass null
//
//            // Creating the 'rcpdtinv' array
//            JSONArray rcpdtinvArray = new JSONArray();
//            JSONObject rcpdtinv1 = new JSONObject();
//            rcpdtinv1.put("ENTRYNO", 2);
//            rcpdtinv1.put("SRNO", 1);
//            rcpdtinv1.put("INVNO", "24/000815");
//            rcpdtinv1.put("INVDATE", 20230703);  // Ensure this is the correct format for the server
//            rcpdtinv1.put("BILLAMT", 425450.000);  // Numeric format for amount
//            rcpdtinv1.put("PENDAMT", 425430.000);  // Numeric format for amount
//            rcpdtinv1.put("AMTPAY", 20.00);  // Numeric format for amount
//
//            JSONObject rcpdtinv2 = new JSONObject();
//            rcpdtinv2.put("ENTRYNO", 2);
//            rcpdtinv2.put("SRNO", 2);
//            rcpdtinv2.put("INVNO", "24/000815");
//            rcpdtinv2.put("INVDATE", 20230703);
//            rcpdtinv2.put("BILLAMT", 425450.000);
//            rcpdtinv2.put("PENDAMT", 425450.000);
//            rcpdtinv2.put("AMTPAY", 0.00);  // Numeric format for amount
//
//            // Add the invoices to the array
//            rcpdtinvArray.put(rcpdtinv1);
//            rcpdtinvArray.put(rcpdtinv2);
//            jsonParams.put("rcpdtinv", rcpdtinvArray);
//
//            // Creating the 'rcpdtdoc' array
//            JSONArray rcpdtdocArray = new JSONArray();
//            JSONObject rcpdtdoc = new JSONObject();
//            rcpdtdoc.put("ENTRYNO", 2);
//            rcpdtdoc.put("DOCID", 1);
//            rcpdtdoc.put("IMAGE", "QmFzZTY0RW5jb2RlZElNQUdF");  // Base64 encoded image
//            rcpdtdoc.put("DESC", "Document image for 24/000815");
//
//            // Add the document to the array
//            rcpdtdocArray.put(rcpdtdoc);
//            jsonParams.put("rcpdtdoc", rcpdtdocArray);
//
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//
//        // Log the payload
//        Log.d("makeApiRequest", "Sending JSON data to API: " + jsonParams.toString());
//
//        // Set timeout and retry policy
//        int timeoutMs = 50000;  // 50 seconds
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                timeoutMs,  // Timeout (in milliseconds)
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Number of retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT  // Backoff multiplier
//        );
//
//        // Make the API request using Volley
//        StringRequest stringRequest = new StringRequest(Request.Method.POST,
//                "http://172.16.1.110/WEBAPIALLSERVICE/api/apltarrcptall/",  // Your API URL
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        // Hide the progress bar
//                        progressBar.setVisibility(View.GONE);
//
//                        // Handle the response (show it in Toast)
//                        if (response != null && !response.trim().isEmpty()) {
//                            // Check the actual response from the server
//                            Toast.makeText(getApplicationContext(), "Response from API: " + response, Toast.LENGTH_LONG).show();
//                            Log.d("makeApiRequest", "Response from API: " + response);
//                        } else {
//                            // Handle empty or null response
//                            Toast.makeText(getApplicationContext(), "No data received from API", Toast.LENGTH_LONG).show();
//                            Log.e("makeApiRequest", "API response is empty or null.");
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Hide the progress bar
//                        progressBar.setVisibility(View.GONE);
//
//                        // Log and show error
//                        Log.e("makeApiRequest", "Upload failed: " + error.getMessage());
//                        Toast.makeText(getApplicationContext(), "Upload failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
//
//                        // Detailed error handling
//                        if (error instanceof NetworkError) {
//                            Log.e("makeApiRequest", "Network error occurred: " + error.getMessage());
//                        } else if (error instanceof ServerError) {
//                            Log.e("makeApiRequest", "Server error occurred: " + error.getMessage());
//                        } else if (error instanceof TimeoutError) {
//                            Log.e("makeApiRequest", "Timeout error occurred: " + error.getMessage());
//                        }
//                    }
//                }) {
//            @Override
//            public byte[] getBody() throws AuthFailureError {
//                return jsonParams.toString().getBytes();
//            }
//        };
//
//        // Set retry policy
//        stringRequest.setRetryPolicy(retryPolicy);
//
//        // Add request to Volley queue
//        Volley.newRequestQueue(this).add(stringRequest);
//        Log.d("makeApiRequest", "Request sent with full payload.");
//    }

    private void makeApiRequest(String token, List<INVfetch> invoiceList, int totalInvoices, ArrayList<Uri> imageList) {
        // Log the invoice list before proceeding with the request

        if (invoiceList.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select at least one invoice", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;  // Exit early if no invoices are selected
        }

////        // Validate if at least one image is selected
        if (imageList.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select at least one image", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;  // Exit early if no images are selected
        }

        String customerName = customerBox.getText().toString().trim();
        if (customerName.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a customer", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;  // Exit early if no customer is selected
        }

        String totalamount = total_amount_box.getText().toString().trim();
        if (totalamount.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a customer name to get a Outstanding Amount", Toast.LENGTH_LONG).show();
            return;  // Exit early if no customer is selected
        }

        String paidamount = paid_amount_box.getText().toString().trim();
        if (paidamount.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select atleast one invoice to get Total Paid Amount", Toast.LENGTH_LONG).show();
            return;  // Exit early if no customer is selected
        }

        String totalpendamount = total_pend_amount_box.getText().toString().trim();
        if (totalpendamount.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select atleast one invoice to get Total Pend Amount", Toast.LENGTH_LONG).show();
            return;  // Exit early if no customer is selected
        }

        Log.d("makeApiRequest", "Selected invoices to send: ");
        for (INVfetch invoice : invoiceList) {
            Log.d("makeApiRequest", "Invoice ID: " + invoice.getIdInvC() + ", Amount: " + invoice.getInvNetWtx());
        }
        //String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();

        // Show the progress bar or loading state (optional)
        progressBar.setVisibility(View.VISIBLE);

        // Create the parameters for the request as a JSON object
        JSONObject jsonParams = new JSONObject();

        try {
            // Parse amount fields
            String totalAmountText = total_amount_box.getText().toString().trim().replace(",", "");
            String paidAmountText = paid_amount_box.getText().toString().trim().replace(",", "");
            String pendAmountText = total_pend_amount_box.getText().toString().trim().replace(",", "");

            Log.d("makeApiRequest", "Total Amount: " + totalAmountText);
            Log.d("makeApiRequest", "Paid Amount: " + paidAmountText);
            Log.d("makeApiRequest", "Pending Amount: " + pendAmountText);

            BigDecimal outAmount = new BigDecimal(totalAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);
            BigDecimal paidAmount = new BigDecimal(paidAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);
            BigDecimal pendAmount = new BigDecimal(pendAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            // Get the current date and time
            String currentDate = dateFormat.format(new Date());

            // Add common parameters
            String selectedPayMode = mainSpinner.getSelectedItem().toString();
           // String spid = getIntent().getStringExtra("SPID");
            SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
            //String token = sharedPreferences.getString("TOKEN", null);
          //  String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
            // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();

            jsonParams.put("ENTRYNO", -111);
            jsonParams.put("PAYENTRYNO", "123");
            jsonParams.put("CUSTID", selectedIdCust.trim());
            jsonParams.put("NAMECUST", selectedName.trim());
            jsonParams.put("LOCATION", " ");
            jsonParams.put("OUTAMT", outAmount);
            jsonParams.put("PAIDAMNT", paidAmount);
            jsonParams.put("PENDAMT", pendAmount);
            jsonParams.put("PAYMODE", selectedPayMode);
            jsonParams.put("CREATEDBY", spid);
            jsonParams.put("CREATEDDATE", currentDate);
            //jsonParams.put("strdbnm", selectedOrgId);

            // Static params
            jsonParams.put("ACCNTBTCH", -111);
            jsonParams.put("ACDOCNO", "SLSAPP~SP01");
            jsonParams.put("RepError", "AL");

            // Create the 'rcpdtinv' array
            JSONArray rcpdtinvArray = new JSONArray();

            // Loop through the invoiceDataList
            for (int i = 0; i < invoiceDataList.size(); i++) {
                INVfetch invoice = invoiceDataList.get(i);

                // Get the invoice number and ensure it's in the correct format
                String invNo = invoice.getIdInvC();  // Invoice number
                Log.d("makeApiRequest", "Processing invoice ID: " + invNo);

                // Remove backslashes (escape character for backslash)
                invNo = invNo.replaceAll("\"", "");
                invNo = invNo.trim();  // Remove any leading or trailing spaces

                Log.d("makeApiRequest", "Processed INVNO: " + invNo);  // Log after cleaning

                // Get other invoice details
                BigDecimal billAmt = invoice.getInvNetWtx();
                BigDecimal pendAmt = invoice.getOutSamt();
                BigDecimal amtPay = invoice.getAmountPay();

                Log.d("makeApiRequest", "Invoice Amount: " + billAmt + ", Pending Amount: " + pendAmt + ", Amount Paid: " + amtPay);

                // Format the invoice date for the server (ensure the date is valid)
                String formattedDate = InvoiceAdapter.formatDateForServer(invoice.getInvDate());
                if (formattedDate.isEmpty()) {
                    Log.e("makeApiRequest", "Invalid date for invoice: " + invNo);
                    continue;  // Skip this invoice if the date is invalid
                }

                Log.d("makeApiRequest", "Formatted Invoice Date: " + formattedDate);

                // Convert the formatted date to a BigDecimal (ensure it's a valid number)
                BigDecimal invDateDecimal = new BigDecimal(formattedDate);

                // Create the JSON object for this invoice
                JSONObject rcpdtinv = new JSONObject();
                try {
                    rcpdtinv.put("ENTRYNO", -111);
                    rcpdtinv.put("SRNO", i + 1);
                    rcpdtinv.put("INVNO", invNo);  // Sending the correctly formatted invoice number
                    rcpdtinv.put("INVDATE", invDateDecimal);
                    rcpdtinv.put("BILLAMT", billAmt);
                    rcpdtinv.put("PENDAMT", pendAmt);
                    rcpdtinv.put("AMTPAY", amtPay);

                    // Add the invoice object to the array
                    rcpdtinvArray.put(rcpdtinv);

                } catch (JSONException e) {
                    Log.e("makeApiRequest", "Error creating JSON object for invoice: " + invNo, e);
                }
            }

            // Add the invoice array to the final parameters
            jsonParams.put("rcpdtinv", rcpdtinvArray);

            // Create the 'rcpdtdoc' array (for document images)
            JSONArray rcpdtdocArray = new JSONArray();

            // Method to process images and limit the byte array size before sending
            for (int i = 0; i < imageListWithDesc.size(); i++) {
                Map<String, String> imageData = imageListWithDesc.get(i);
                String imageUriString = imageData.get("imageUri");  // Get image URI as string
                String description = imageData.get("desc");

                JSONObject rcpdtdoc = new JSONObject();

                try {
                    rcpdtdoc.put("ENTRYNO", -111);
                    rcpdtdoc.put("DOCID", i + 1);  // You can customize the DOCID as needed

                    // Log the URI and description before processing
                    Log.d("ImageProcessing", "Processing image at index " + i + " with URI: " + imageUriString + " and Description: " + description);

                    // Check if the imageUri is not null or empty before proceeding
                    if (imageUriString != null && !imageUriString.isEmpty()) {
                        // Parse the URI from the string
                        Uri imageUri = Uri.parse(imageUriString);

                        // Convert image URI to Bitmap (assuming you already have this method)
                        Bitmap bitmap = getBitmapFromUri(imageUri);

                        if (bitmap != null) {
                            // Compress the image and get the compressed bitmap
                            bitmap = compressImage(imageUri);  // Compress the image

                            if (bitmap == null) {
                                Log.e("ImageProcessing", "Failed to compress image at index " + i);
                                continue;  // Skip this image if compression failed
                            }

                            // After compression, convert the bitmap to a byte array
                            byte[] imageByteArray = DbBitmapUtility.getBytes(bitmap);

                            // Create a JSON array to hold the image byte data
                            JSONArray imageByteArrayJson = new JSONArray();
                            for (byte b : imageByteArray) {
                                imageByteArrayJson.put(b & 0xFF);  // Mask the byte to get the unsigned value (0-255)
                            }

                            // Add the short image byte array to the document object
                            rcpdtdoc.put("IMAGE", imageByteArrayJson);  // Add the raw byte array in JSON array format

                            // Add the description to the document object
                            rcpdtdoc.put("DESC", description);  // Add the description

                        } else {
                            Log.e("ImageProcessing", "Failed to load bitmap from URI at index " + i);
                        }
                    } else {
                        // If the imageUri is not found or is empty, log a message and proceed without adding the image data
//                        Log.w("ImageProcessing", "No image URI found for image at index " + i);
//                        rcpdtdoc.put("IMAGE", null);  // Explicitly set the image field to null
//                        //rcpdtdoc.put("DESC", description);  // Still include the description
                    }

                    // Add the document object to the JSON array
                    rcpdtdocArray.put(rcpdtdoc);

                } catch (JSONException e) {
                    Log.e("ImageProcessing", "Error processing image at index " + i + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }

            // Add the rcpdtdoc array to the jsonParams
            jsonParams.put("rcpdtdoc", rcpdtdocArray);

            // Log the final JSON payload before sending
            Log.d("makeApiRequest", "Sending JSON data to API: " + jsonParams.toString());

        } catch (JSONException e) {
            Log.e("makeApiRequest", "Failed to construct JSON payload: " + e.getMessage(), e);
            //progressBar.setVisibility(View.GONE);
            resetUIToButton();
            return;  // Exit early if the JSON construction fails
        }

        // Configure timeout and retry policy
        int timeoutMs = 300000;
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                timeoutMs,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );
       // String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
       // String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
      //  String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        Context context = getApplicationContext();
        // Make the API request
        StringRequest stringRequest = new StringRequest(Request.Method.POST,
                ApiConstants.BASE_URL_6 + ApiConstants.APLTARRCPTALL_ENDPOINT + "?strdbnm=" + selectedOrgId, // Combine base URL and endpoint
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        progressBar.setVisibility(View.GONE);
                        if (response != null && !response.trim().isEmpty()) {
                            // Handle response
                            Log.d("makeApiRequest", "Response From API: " + response);

                            AlertDialog.Builder builder = new AlertDialog.Builder(Cash_Entry_Activity.this);
                            builder.setMessage("API Response: " + response) // Show the API response in the message
                                    .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            // Close the dialog when the user clicks OK
                                            dialog.dismiss();
                                        }
                                    });

                            // Create and show the alert dialog
                            AlertDialog alert = builder.create();
                            alert.show();

                            // Parse the response
                            String paymentEntry = "";
                            String batchListId = "";

                            // Extract the Payment Entry ID (e.g., PE/000007)
                            int paymentEntryStart = response.indexOf("PE/");  // Start of payment entry
                            int paymentEntryEnd = response.indexOf(")", paymentEntryStart); // End of payment entry

                            if (paymentEntryStart != -1 && paymentEntryEnd != -1) {
                                paymentEntry = response.substring(paymentEntryStart, paymentEntryEnd);  // Extract the Payment Entry ID
                            }

                            // Extract the Batchlist ID (e.g., 1076)
                            int batchListStart = response.indexOf(":") + 1;  // Start of batch list after ":"
                            if (batchListStart != -1) {
                                batchListId = response.substring(batchListStart).trim(); // Extract the Batchlist ID
                            }

                            // Log the extracted values
                            Log.d("makeApiRequest", "Payment Entry ID: " + paymentEntry);
                            Log.d("makeApiRequest", "Batchlist ID: " + batchListId);

                            // Check if both fields are non-empty before proceeding
                            if (!paymentEntry.isEmpty() && !batchListId.isEmpty()) {
                                // Both values are successfully extracted, navigate to the next activity

                                Intent intent = getIntent();
                                Set<String> availableModules = (Set<String>) intent.getSerializableExtra("AVAILABLE_MODULES");
                               // String spid = intent.getStringExtra("SPID");
                               // String token = intent.getStringExtra("TOKEN");
                                SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                                String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
                                String token = sharedPreferences.getString("TOKEN", null);
                                String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
                                String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

                                // Pass the data to CashEntrySubmittedActivity
                                Intent nextIntent = new Intent(Cash_Entry_Activity.this, Cash_Entry_Submitted_Activity.class);
                                nextIntent.putExtra("paymentEntry", paymentEntry);
                                nextIntent.putExtra("batchListId", batchListId);
                                nextIntent.putExtra("TOKEN", token);
                                nextIntent.putExtra("SPID", spid);
                                intent.putParcelableArrayListExtra("menuItems", menuItems);
                                intent.putExtra("selectedOrgId", selectedOrgId);
                                intent.putExtra("selectedCompanyName", selectedCompanyName);
                                nextIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));  // Pass modules
                                startActivity(nextIntent);

                                customerBox.setText("");
                                total_amount_box.setText("");
                                mainSpinner.setSelection(0);
                                paid_amount_box.setText("");
                                total_pend_amount_box.setText("");
                                invoiceList.clear(); // Clears the list
                                imageList.clear(); // Clears the list
                                imageListWithDesc.clear(); // Clears the list

                                new SendEmailTask(paymentEntry, batchListId).execute();

                            } else {
                                // Either the Payment Entry or Batchlist is missing, display a message or handle error
                                //Toast.makeText(getApplicationContext(), "Error: Missing Payment Entry or Batchlist ID", Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builders = new AlertDialog.Builder(Cash_Entry_Activity.this);
                                builders.setMessage("Error: Missing Payment Entry or Batchlist ID")
                                        .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int id) {
                                                // This will close the dialog when the user clicks OK
                                                dialog.dismiss();
                                            }
                                        });

                                // Show the AlertDialog
                                AlertDialog alerts = builders.create();
                                alerts.show();
                                resetUIToButton();
                            }
                        } else {
                            Log.e("makeApiRequest", "Received empty response.");
                            resetUIToButton();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        progressBar.setVisibility(View.GONE);
                        if (error.networkResponse != null) {
                            Log.e("makeApiRequest", "Status Code: " + error.networkResponse.statusCode);
                            Log.e("makeApiRequest", "Response Body: " + new String(error.networkResponse.data));
                            resetUIToButton();
                        } else {
                            Log.e("makeApiRequest", "No network response available.");
                            resetUIToButton();
                            //Toast.makeText(getApplicationContext(), "Upload failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builder = new AlertDialog.Builder(Cash_Entry_Activity.this);
                            builder.setMessage("Upload failed:  " + error.getMessage()) // Show the API response in the message
                                    .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            // Close the dialog when the user clicks OK
                                            dialog.dismiss();
                                        }
                                    });

                            // Create and show the alert dialog
                            AlertDialog alert = builder.create();
                            alert.show();
                        }
                    }
                }) {

            @Override
            public byte[] getBody() throws AuthFailureError {
                return jsonParams.toString().getBytes(StandardCharsets.UTF_8);  // Convert the JSON to bytes
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();

                // Check if token is not null and not empty
                if (token != null && !token.trim().isEmpty()) {
                    // Trim any extra spaces or quotes from the token (if applicable)
                    String trimmedToken = token.trim();  // Trim spaces

                    // Optional: If the token has extra quotes, remove them
                    if (trimmedToken.startsWith("\"") && trimmedToken.endsWith("\"")) {
                        trimmedToken = trimmedToken.substring(1, trimmedToken.length() - 1);  // Remove surrounding quotes
                    }

                    // Add the Authorization header with Bearer token
                    headers.put("Authorization", "Bearer " + trimmedToken);

                    // Log the token for debugging purposes (avoid logging sensitive information in production)
                    Log.d("makeApiRequest", "Using Token: " + trimmedToken);
                } else {
                    // Handle the case where the token is invalid (for example, token is null or empty)
                    Log.w("makeApiRequest", "Token is null or empty.");
                }

//                if (TOKEN != null && !TOKEN.trim().isEmpty()) {
//                    headers.put("Authorization", "Bearer " + TOKEN);  // No additional quotes here, just the token
//                    Log.d("makeApiRequest", "Using Token: " + TOKEN);
//                }

                // Add content type header for JSON request
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Set retry policy to the request
        stringRequest.setRetryPolicy(retryPolicy);

        // Use getApplicationContext() to ensure context is not null
        Volley.newRequestQueue(context).add(stringRequest);
    }

    private void resetUIToButton() {
        progressBar.setVisibility(View.GONE);  // Hide the progress bar
        btn.setVisibility(View.VISIBLE);  // Show the button again
    }

    // Function to limit the size of a byte array (e.g., to X bytes)
    private byte[] limitByteArraySize(byte[] byteArray, int maxSize) {
        if (byteArray == null) {
            return new byte[maxSize];  // If input is null, return an empty array of maxSize
        }

        if (byteArray.length < maxSize) {
            // If the byte array is smaller, create a new array of maxSize and copy the original bytes
            byte[] paddedArray = new byte[maxSize];
            System.arraycopy(byteArray, 0, paddedArray, 0, byteArray.length);

            // Optionally, the remaining bytes in paddedArray will be set to 0 (default behavior)
            // You can also fill with another byte value if required (e.g., 0xFF).
            return paddedArray;
        } else if (byteArray.length > maxSize) {
            // If the byte array is larger, truncate it to the maxSize
            byte[] shortenedArray = new byte[maxSize];
            System.arraycopy(byteArray, 0, shortenedArray, 0, maxSize);
            return shortenedArray;
        } else {
            // If the byte array is exactly the desired size, return it as is
            return byteArray;
        }
    }

    public Bitmap getBitmapFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            return BitmapFactory.decodeStream(inputStream);
        } catch (FileNotFoundException e) {
            Log.e("ImageProcessing", "Error loading bitmap from URI: " + e.getMessage());
            resetUIToButton();
            return null;
        }
    }

    private Bitmap compressImage(Uri imageUri) {
        try {
            // Decode the image URI into a Bitmap
            Bitmap originalBitmap = BitmapFactory.decodeStream(getContentResolver().openInputStream(imageUri));

            if (originalBitmap != null) {
                // Get the original image size in KB (no compression yet)
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                originalBitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);  // Compress with 100% quality to get the original size
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                int originalSizeKB = byteArray.length / 1024;  // Convert bytes to KB

                // Log the original image size
                Log.d("ImageProcessing", "Original Image Size: " + originalSizeKB + " KB");

                // If the original image is too large, resize it before compressing
                if (originalSizeKB > 2000) { // For example, if the image is over 2MB, resize it
                    originalBitmap = resizeImage(originalBitmap);  // Resize the image
                }

                // Compress the bitmap to 20KB or less
                int quality = 90;  // Start with 90% quality
                byteArrayOutputStream.reset();  // Reset the ByteArrayOutputStream

                // Compress the image until it is less than or equal to 20 KB
                do {
                    byteArrayOutputStream.reset();
                    originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream);
                    quality -= 5;  // Reduce quality by 5% after each iteration (more aggressive)

                    // If the size is now less than or equal to 20 KB, stop compressing
                    if (byteArrayOutputStream.size() <= 30 * 1024) {
                        break;  // Stop further compression
                    }

                } while (quality > 10);  // Stop if the quality reaches 10% (minimum)

                // If the compressed image is still too large, apply resizing
                if (byteArrayOutputStream.size() > 30 * 1024) {
                    Log.d("ImageProcessing", "Compressed image size is still too large, applying resizing.");

                    // Resize image to fit under the desired size (still within 20KB)
                    originalBitmap = resizeImage(originalBitmap);
                    byteArrayOutputStream.reset();
                    originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream);
                }

                // Convert the compressed image to a Bitmap and return
                byte[] compressedByteArray = byteArrayOutputStream.toByteArray();
                Bitmap compressedBitmap = BitmapFactory.decodeByteArray(compressedByteArray, 0, compressedByteArray.length);

                // Log the compressed image size
                int compressedSizeKB = compressedByteArray.length / 1024;  // Convert bytes to KB
                Log.d("ImageProcessing", "Compressed Image Size: " + compressedSizeKB + " KB");

                // If the size is under 20 KB, proceed
                if (compressedSizeKB <= 30) {
                    Log.d("ImageProcessing", "Final Compressed Image Size: " + compressedSizeKB + " KB (Sending directly)");
                    return compressedBitmap;  // This is the image you want to send
                } else {
                    Log.e("ImageProcessing", "Compressed image size is still too large: " + compressedSizeKB + " KB");
                }
            }
        } catch (IOException e) {
            Log.e("ImageProcessing", "Error compressing image", e);
            resetUIToButton();
        }

        return null;  // Return null if compression failed
    }

    // Helper method to resize the image to a manageable size
    private Bitmap resizeImage(Bitmap originalBitmap) {
        int maxWidth = 800;  // Maximum width in pixels
        int maxHeight = 800; // Maximum height in pixels
        int width = originalBitmap.getWidth();
        int height = originalBitmap.getHeight();

        // Calculate the new dimensions maintaining the aspect ratio
        float aspectRatio = (float) width / height;
        if (width > height) {
            width = maxWidth;
            height = Math.round(width / aspectRatio);
        } else {
            height = maxHeight;
            width = Math.round(height * aspectRatio);
        }

        // Resize the bitmap to the new dimensions
        return Bitmap.createScaledBitmap(originalBitmap, width, height, false);
    }

    private JSONArray getImageBytesAsJsonArray(Uri imageUri, boolean usePngCompression) {
        try {
            // Open input stream to read the image
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (originalBitmap == null) {
                Log.e("ImageEncoding", "Failed to decode the image.");
                return null;
            }

            // Log original dimensions and size

            int originalWidth = originalBitmap.getWidth();
            int originalHeight = originalBitmap.getHeight();
            Log.d("ImageSending", "Original dimensions: " + originalWidth + "x" + originalHeight);

            // Resize the image to a maximum width/height (400x400) if necessary
            int maxWidth = 400;
            int maxHeight = 400;
            if (originalWidth > maxWidth || originalHeight > maxHeight) {
                float scale = Math.min((float) maxWidth / originalWidth, (float) maxHeight / originalHeight);
                int newWidth = Math.round(scale * originalWidth);
                int newHeight = Math.round(scale * originalHeight);
                originalBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true);
                Log.d("ImageSending", "Resized dimensions: " + newWidth + "x" + newHeight);
            }

            // Initialize a ByteArrayOutputStream to hold the compressed image
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            int quality = 10;  // Start with a high quality for initial compression

            // Begin compression loop with a maximum file size target (e.g., 50 KB)
            do {
                byteArrayOutputStream.reset();  // Clear any previous data
                Bitmap.CompressFormat format = usePngCompression ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG;
                originalBitmap.compress(format, quality, byteArrayOutputStream);

                // Log compressed image size after each attempt
                long compressedSize = byteArrayOutputStream.size();
                Log.d("ImageSending", "Compressed image size at quality " + quality + ": " + compressedSize + " bytes");

                // Reduce quality for the next iteration if needed
                quality -= 10;
                if (quality < 10) {  // Stop if quality goes below 10 to avoid over-compression
                    break;
                }
            } while (byteArrayOutputStream.size() > 10000);  // 50 KB maximum size

            // Convert the final compressed byte array to a JSON array
            byte[] imageBytes = byteArrayOutputStream.toByteArray();
            JSONArray imageJsonArray = new JSONArray();
            for (byte b : imageBytes) {
                imageJsonArray.put(b & 0xFF);  // Convert each byte to an unsigned int and add to JSON array
            }

            // Log final compressed image size
            long finalSize = imageBytes.length;
            Log.d("ImageSending", "Final image size after compression loop: " + finalSize + " bytes");

            return imageJsonArray;
        } catch (IOException e) {
            Log.e("ImageEncoding", "Error processing image: " + e.getMessage());
            return null;
        }
    }

    private byte[] getFileBytes(Uri imageUri) {
        try (InputStream inputStream = getContentResolver().openInputStream(imageUri);
             ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            if (inputStream != null) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, length);
                }
            }
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            Log.e("getFileBytes", "Error reading file: " + e.getMessage());
            return null;
        }
    }

    public String getRealPathFromURI(Uri contentUri) {
        String result = null;
        String[] projection = {MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.RELATIVE_PATH};
        ContentResolver resolver = getContentResolver();

        // Check if the URI is a content URI (i.e., from MediaStore)
        if (contentUri.getScheme().equalsIgnoreCase("content")) {
            // For Android 10+ (API 29) and above, use the scoped storage approach
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Scoped Storage: For Android 10 or above
                Cursor cursor = resolver.query(contentUri, projection, null, null, null);
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        int displayNameIndex = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                        String displayName = cursor.getString(displayNameIndex);
                        result = displayName;  // Return just the display name (no path)
                        Log.d("getRealPathFromURI", "Display Name: " + displayName);
                    }
                    cursor.close();
                }
            } else {
                // For Android versions below 10, use the old approach with _data column
                Cursor cursor = resolver.query(contentUri, projection, null, null, null);
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                        result = cursor.getString(columnIndex);  // Get the file path
                        Log.d("getRealPathFromURI", "File Path: " + result);
                    }
                    cursor.close();
                }
            }
        } else if (contentUri.getScheme().equalsIgnoreCase("file")) {
            // Handle file URIs for non-scoped storage (pre-Android 10)
            result = contentUri.getPath();
            Log.d("getRealPathFromURI", "File URI Path: " + result);
        }

        if (result == null) {
            Log.e("getRealPathFromURI", "Failed to get real path from URI: " + contentUri);
        }

        return result;
    }

    public void updateInvoiceCountInCashEntryActivity(int totalInvoices) {
        // Update the invoice count in CashEntryActivity
        TextView invoiceCountTextView = findViewById(R.id.total); // Ensure this is your actual TextView ID
        if (invoiceCountTextView != null) {
            // Set the invoice count to display as "No. of invoices: X"
            invoiceCountTextView.setText("No. of invoices: " + totalInvoices);
        }
    }

    @SuppressLint("RestrictedApi")
    private void updateRemainingAmount() {
        // Get the value from total_amount_box (Total Outstanding Amount)
//        String totalAmountStr = total_amount_box.getText().toString().trim();
//        BigDecimal totalAmount = BigDecimal.ZERO;
//        if (!totalAmountStr.isEmpty()) {
//            try {
//                totalAmount = new BigDecimal(totalAmountStr); // Total outstanding amount
//            } catch (NumberFormatException e) {
//                totalAmount = BigDecimal.ZERO;  // Default to zero if invalid input
//            }
//        }
//
//        // Get the value from paid_amount_box (Total Paid Amount)
//        String paidAmountStr = paid_amount_box.getText().toString().trim();
//        BigDecimal paidAmount = BigDecimal.ZERO;
//        if (!paidAmountStr.isEmpty()) {
//            try {
//                paidAmount = new BigDecimal(paidAmountStr);  // Total paid amount
//            } catch (NumberFormatException e) {
//                paidAmount = BigDecimal.ZERO;  // Default to zero if invalid input
//            }
//        }
//
//        // Log the values being used in the subtraction
//        Log.d(TAG, "Total Amount (from total_amount_box): " + totalAmount);
//        Log.d(TAG, "Paid Amount (from paid_amount_box): " + paidAmount);
//
//        // Add the paid amount to the total amount and calculate the remaining balance
//        BigDecimal remainingAmount = totalAmount.subtract(paidAmount);
//
//        // Log the result of the subtraction
//        Log.d(TAG, "Remaining Amount (Total Amount - Paid Amount): " + remainingAmount);
//
//        // If remaining amount is negative (overpayment), set it to zero
//        if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
//            remainingAmount = BigDecimal.ZERO;
//            Log.d(TAG, "Overpayment detected, remaining amount set to zero.");
//        }
//

//
//        // Log the final value set in the total_pend_amount_box
//        Log.d(TAG, "Updated remaining amount in total_pend_amount_box: " + remainingAmount);
    }

    private void disableUserInteractions() {
        // If the overlay already exists, don't add another one
        if (overlayView == null) {
            // Create a new view that covers the entire screen to block user interaction
            overlayView = new View(this);
            overlayView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            overlayView.setBackgroundColor(Color.parseColor("#80000000")); // Semi-transparent black

            // This will block all touches
            overlayView.setOnTouchListener((v, event) -> true);  // Consume touch events to prevent any interaction

            // Add the overlay view to the root view (it covers the entire screen)
            ((ViewGroup) findViewById(android.R.id.content)).addView(overlayView);
        }
    }

    private void checkPermissionsAndShowOptions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        } else {
            showImageSourceOptions();
        }
    }

    private void showImageSourceOptions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image Source")
                .setItems(new CharSequence[]{"Camera", "Gallery"}, (dialog, which) -> {
                    if (which == 0) {
                        openCamera();
                    } else {
                        openGallery();
                    }
                })
                .show();
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        if (galleryIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(galleryIntent, GALLERY_REQUEST);
        } else {
            Toast.makeText(this, "No gallery app available", Toast.LENGTH_LONG).show();
        }
    }

    private void openCamera() {
        File photoFile = null;
        try {
            // Create a temporary file for the image to be saved
            photoFile = File.createTempFile("camera_image", ".jpg", getExternalFilesDir(null));
            photoURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (photoFile != null) {
            // Check if the camera intent is resolved
            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                // Provide the URI and grant permission to the camera app only
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                // Grant read permission only if necessary (this depends on whether you want to share the file with other apps)
                cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Optional, for future reads

                // Start the camera activity
                startActivityForResult(cameraIntent, CAMERA_REQUEST);
            } else {
                Toast.makeText(this, "No camera app found to handle this intent", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Failed to create file for camera image", Toast.LENGTH_LONG).show();
        }
    }


    private void showSubSelectionDialog() {
        String[] subItems = {"PDC", "CDC"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select a Format for CHEQUE")
                .setItems(subItems, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Handle the selection
                        String selectedSubItem = subItems[which];
                        Toast.makeText(Cash_Entry_Activity.this, "Selected: " + selectedSubItem, Toast.LENGTH_LONG).show();

                        // Update the spinner to show the selected subcategory
                        updateMainSpinnerWithSubcategory(selectedSubItem);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateMainSpinnerWithSubcategory(String selectedSubItem) {
        String updatedText = "CHEQUE: " + selectedSubItem;

        // Use a new array for the adapter
        String[] updatedMainItems = new String[mainItems.length];
        System.arraycopy(mainItems, 0, updatedMainItems, 0, mainItems.length);
        updatedMainItems[1] = updatedText; // Update the CHEQUE position

        // Create a new adapter with the updated items
        ArrayAdapter<String> updatedAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, updatedMainItems);
        updatedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mainSpinner.setAdapter(updatedAdapter);

        // Reset selection
        mainSpinner.setSelection(1);// Set it back to "Select Category"
    }

    @SuppressLint("RestrictedApi")
    private void fetchCustomerSuggestions(String spid) {
        // Retrieve selectedOrgId from GlobalData
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
       // String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.FOR_EMAIL1_EMAIL2 + "?strdbnm=" + selectedOrgId;

        // Log the selectedOrgId to verify its value
        Log.d(TAG, "Fetching customer data with selectedOrgId: " + selectedOrgId);

        @SuppressLint("RestrictedApi") JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    names.clear();
                    customerList.clear();
                    Log.d(TAG, "fetchCustomerData: API response received");

                    try {
                        // Parse the response asynchronously
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject customerObject = response.getJSONObject(i);

                            // Extract and trim the values for IDCUST and NAMECUST
                            String idCust = customerObject.getString("IDCUST").trim();  // Trim IDCUST
                            String nameCust = customerObject.getString("NAMECUST").trim();  // Trim NAMECUST

                            // Extract the five CODESLSP fields
//                            String codeSlsp1 = customerObject.getString("CODESLSP1").trim();
//                            String codeSlsp2 = customerObject.getString("CODESLSP2").trim();
//                            String codeSlsp3 = customerObject.getString("CODESLSP3").trim();
//                            String codeSlsp4 = customerObject.getString("CODESLSP4").trim();
//                            String codeSlsp5 = customerObject.getString("CODESLSP5").trim();
//
//                            // Check if the spid matches any of the CODESLSP fields
//                            if (spid.equals(codeSlsp1) || spid.equals(codeSlsp2) || spid.equals(codeSlsp3)
//                                    || spid.equals(codeSlsp4) || spid.equals(codeSlsp5)) {
//                                // If a match is found, create the display text for dropdown
                                String displayText = String.format("ID: %s, Name: %s", idCust, nameCust);
//
//                                // Store only the necessary data
                                CashEntry_GET customer = new CashEntry_GET(idCust, nameCust);
                                customerList.add(customer);
                                names.add(displayText);  // No need to trim displayText, as it is already clean
//                            }
                        }

                        // Update the UI once all data has been processed
                        runOnUiThread(() -> {
                            nameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
                            customerBox.setAdapter(nameAdapter);
                            Log.d(TAG, "fetchCustomerData: Data set successfully");

                            // Re-enable UI interactions after the API is done
                            enableUserInteractions();
                        });

                    } catch (JSONException e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            Toast.makeText(Cash_Entry_Activity.this, "Error parsing customer data", Toast.LENGTH_LONG).show();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "fetchCustomerData: Error fetching data", error);
                    runOnUiThread(() -> {
                        Toast.makeText(Cash_Entry_Activity.this, "Error fetching customer data", Toast.LENGTH_LONG).show();
                        enableUserInteractions();
                    });
                }
        ) {
            @Override
            public RetryPolicy getRetryPolicy() {
                return new DefaultRetryPolicy(
                        60000, // Timeout in milliseconds
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            }
        };

        // Execute the request in a background thread
        requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(jsonArrayRequest);
    }

    private void enableUserInteractions() {
        // Remove the overlay view from the layout to allow user interaction again
        if (overlayView != null) {
            ((ViewGroup) findViewById(android.R.id.content)).removeView(overlayView);
            overlayView = null;  // Reset the reference to null to indicate the overlay is removed
        }
    }

    @SuppressLint("RestrictedApi")
    private void fetchInvoices(String idCust) {
        // Construct the full URL using the base URL and endpoint from ApiConstants
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
       // String selectedId = getIntent().getStringExtra("selectedOrgId");
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_INVOICES_BY_CUST_ID_ENDPOINT
                + "?idCust=" + idCust.trim()
                + "&strdbnm=" + selectedOrgId;

        Log.d("TAG", "Fetching invoices for customer ID: " + idCust.trim());

        // Log the selectedOrgId to verify its value
        Log.d(TAG, "Fetching Pending Invoices with selectedOrgId: " + selectedOrgId);

        // Show the progress bar while fetching
        progressBars.setVisibility(View.VISIBLE);

        // Disable user interactions while fetching invoices
        disableUserInteractions();

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    Log.d("TAG", "API response: " + response.toString());

                    try {
                        invoiceList.clear(); // Clear the existing invoice list
                        List<String> invoiceIds = new ArrayList<>(); // To store unique invoice IDs
                        BigDecimal totalOutSamt = BigDecimal.ZERO; // Initialize total amount variable

                        // Add a blank value to the list to display as default in spinner
                        invoiceIds.add(""); // This will be the default empty entry for the spinner

                        // Parse the response and sum up the outSamt for all invoices
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject invoiceObject = response.getJSONObject(i);
                            Log.d("TAG", "Processing invoice: " + invoiceObject.toString());

                            try {
                                // Get values from the JSON response
                                String idCusts = invoiceObject.getString("IDCUST").trim();
                                String nameCust = invoiceObject.getString("NAMECUST").trim();
                                String idInvC = invoiceObject.getString("IDINVC").trim();
                                String invDate = invoiceObject.getString("INVDATE").trim();
                                String dueDate = invoiceObject.getString("DUEDATE").trim();
                                String location = invoiceObject.getString("LOCATION").trim();
                                BigDecimal outSamt = new BigDecimal(invoiceObject.getString("OUTSAMT"));
                                BigDecimal invDecDt = new BigDecimal(invoiceObject.getString("INVDECDT"));
                                BigDecimal invNetWtx = new BigDecimal(invoiceObject.getString("INVNETWTX"));

                                // Get the value for 'amountPay' (manually entered by the user)
                                String amountPayStr = amount_pay_box.getText().toString().trim();
                                BigDecimal amountPay = BigDecimal.ZERO;  // Default to BigDecimal.ZERO if no value is entered

                                // Ensure the value is a valid number
                                if (!amountPayStr.isEmpty()) {
                                    try {
                                        amountPay = new BigDecimal(amountPayStr);  // Convert to BigDecimal for consistency
                                    } catch (NumberFormatException e) {
                                        Log.e("TAG", "Invalid amountPay value: " + e.getMessage());
                                    }
                                }

                                // Create the INVfetch object with the additional amountPay field
                                INVfetch invoice = new INVfetch(
                                        idCusts,
                                        idInvC,
                                        invDecDt,
                                        dueDate,
                                        outSamt,
                                        invDate,  // Pass invDate as String
                                        invNetWtx,
                                        amountPay // Pass the manually entered amountPay to the constructor
                                );

                                invoiceList.add(invoice); // Add the invoice to the list
                                invoiceIds.add(idInvC); // Add invoice ID to the list

                                // Accumulate the outSamt to get the total amount for this customer
                                totalOutSamt = totalOutSamt.add(outSamt);

                            } catch (JSONException e) {
                                Log.e("TAG", "Error parsing invoice fields: " + e.getMessage());
                            }
                        }

                        // Store the fetched total amount (outstanding total)
                        initialTotalAmount = totalOutSamt;

                        // Check if there are no invoices in the list
                        if (invoiceList.isEmpty()) {
                            runOnUiThread(() -> {
                                // Show a Toast message indicating no pending invoices
                               // Toast.makeText(Cash_Entry_Activity.this, "No pending invoices for the selected customer.", Toast.LENGTH_LONG).show();

                                // Show a toast indicating that data is being fetched
                                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                                builder.setMessage("No pending invoices for the selected customer.")
                                        .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int id) {
                                                // This will close the dialog when the user clicks OK
                                                dialog.dismiss();
                                            }
                                        });

                                // Show the AlertDialog
                                AlertDialog alert = builder.create();
                                alert.show();
                            });
                        }

                        // Once the sum is calculated, pass it into the UI thread for updating
                        final BigDecimal finalTotalOutSamt = totalOutSamt;

                        // Update the UI with all fetched invoices and the total sum
                        runOnUiThread(() -> {
                            // Update the invoice box with the list of invoices
                            ArrayAdapter<String> invoiceAdapter = new ArrayAdapter<>(this,
                                    android.R.layout.simple_dropdown_item_1line, invoiceIds);
                            invoiceBox.setAdapter(invoiceAdapter);
                            invoiceBox.setVisibility(View.VISIBLE); // Show the invoiceBox

                            // Format the totalOutSamt (ensure it's numeric)
                            DecimalFormat df = new DecimalFormat("#,###.##");
                            total_amount_box.setText(df.format(finalTotalOutSamt)); // Show total sum in the total_amount_box
                        });

                    } catch (Exception e) {
                        Log.e("TAG", "Error processing API response: " + e.getMessage());
                    } finally {
                        // Hide the progress bar once done
                        runOnUiThread(() -> {
                            progressBars.setVisibility(View.GONE);
                            // Re-enable user interactions after fetching invoices
                            enableUserInteractions();
                        });
                    }
                },
                error -> {
                    Log.e("TAG", "fetchInvoices: Error fetching data", error);
                    Toast.makeText(this, "Error fetching invoice data", Toast.LENGTH_LONG).show();
                    // Hide the progress bar on error
                    runOnUiThread(() -> {
                        progressBars.setVisibility(View.GONE);
                        // Re-enable user interactions in case of error
                        enableUserInteractions();
                    });
                }
        );

// Add the request to the Volley request queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                60000, // Timeout in milliseconds (60 seconds)
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        requestQueue.add(jsonArrayRequest);
    }

    @SuppressLint("RestrictedApi")
    private void updateTotalPendAmountBox(String paidAmountStr) {
//        BigDecimal paidAmount = BigDecimal.ZERO;
//
//        // Ensure the paid amount is a valid number
//        if (!paidAmountStr.isEmpty()) {
//            try {
//                paidAmount = new BigDecimal(paidAmountStr.replace(",", "").trim()); // Convert to BigDecimal
//            } catch (NumberFormatException e) {
//                paidAmount = BigDecimal.ZERO; // Default to zero if invalid input
//                Log.e(TAG, "Invalid paid amount entered. Setting to zero.");
//            }
//        }
//
//        // Ensure the initial total amount is correctly initialized
//        if (initialTotalAmount == null) {
//            Log.e(TAG, "initialTotalAmount is not initialized");
//            initialTotalAmount = BigDecimal.ZERO; // Default to zero if not set
//        } else {
//            Log.d(TAG, "Initial total amount: " + initialTotalAmount);
//        }
//
//        // Subtract the paid amount from the initial total amount to get the remaining balance
//        BigDecimal remainingAmount = initialTotalAmount.subtract(paidAmount);
//
//        // Ensure the remaining amount is not negative
//        if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
//            remainingAmount = BigDecimal.ZERO;
//            Log.d(TAG, "Remaining amount is negative. Setting to zero.");
//        }
//
//        // Format and set the remaining amount in the total_pend_amount_box
//        String formattedRemainingAmount = formatCurrency(remainingAmount);
//        total_pend_amount_box.setText(formattedRemainingAmount);

        // Log for debugging
        // Log.d(TAG, "Remaining Amount updated in total_pend_amount_box: " + formattedRemainingAmount);
    }

    @SuppressLint("RestrictedApi")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Check if the result is successful
        if (resultCode == RESULT_OK) {

            // Handle image capture from the camera
            if (requestCode == CAMERA_REQUEST && photoURI != null) {
                texts.setText("Image Name: Camera Image");
                imageList.add(photoURI);  // Add the photo URI to the image list

                // Debug log to ensure the URI is being added correctly
                Log.d("CameraCapture", "Captured image URI: " + photoURI.toString());
            }

            // Handle image selection from the gallery
            else if (requestCode == GALLERY_REQUEST && data != null) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    String imageName = getImageName(selectedImage);
                    texts.setText("Image Name: " + imageName);
                    imageList.add(selectedImage);  // Add the gallery image URI to the list

                    // Debug log to ensure the URI is being added correctly
                    Log.d("GalleryImage", "Selected image URI: " + selectedImage.toString());
                }
            }
            // Handle invoice updates from ShowInvoicesActivity (deletion or update)
            else if (requestCode == REQUEST_CODE_SHOW_INVOICES) {
                // Check if the result contains updated invoice data
                if (data != null && data.hasExtra("updatedInvoiceDataList")) {
                    // Retrieve the updated invoice list from the intent
                    List<INVfetch> updatedInvoiceList = (List<INVfetch>) data.getSerializableExtra("updatedInvoiceDataList");

                    // Ensure updatedInvoiceList is valid
                    if (updatedInvoiceList != null && !updatedInvoiceList.isEmpty()) {
                        // Clear the existing list and add the updated invoices
                        invoiceDataList.clear();
                        invoiceDataList.addAll(updatedInvoiceList);

                        // Notify the adapter to refresh the RecyclerView
                        if (invoiceAdapter != null) {
                            invoiceAdapter.notifyDataSetChanged();
                        } else {
                            Log.e(TAG, "InvoiceAdapter is not initialized");
                        }

                        // Update the invoice count in the TextView
                        updateInvoiceCountTextView(invoiceDataList.size());

                        // Recalculate the total paid amount and update the paid_amount_box
                        updatePaidAmountBox();

                        // Recalculate the remaining amount (pending amount) after updating invoices
                        // updateTotalPendAmountBox();

                        // Optional: Show success message or perform additional actions
                        Toast.makeText(this, "Invoices updated successfully.", Toast.LENGTH_LONG).show();
                    } else {
                        // No valid updated invoices received
                        Toast.makeText(this, "No invoices to update.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    // No updated invoice data received in the Intent
                    Toast.makeText(this, "No updated invoice data received.", Toast.LENGTH_LONG).show();
                }
            }
        } else {
            // Handle failure or canceled result
            // Toast.makeText(this, "Operation canceled or failed.", Toast.LENGTH_LONG).show();
        }
    }


    // Method to update the invoice count in the UI (TextView)
    private void updateInvoiceCountTextView(int invoiceCount) {
        TextView invoiceCountTextView = findViewById(R.id.total); // Ensure this is your actual TextView ID
        if (invoiceCountTextView != null) {
            // Update the TextView with the count of invoices
            invoiceCountTextView.setText("No. of Invoices: " + invoiceCount); // Modify as per your desired format
        }
    }

    @SuppressLint("RestrictedApi")
    private void updatePaidAmountBox() {
        // Initialize the total paid amount to zero
        BigDecimal totalPaidAmount = BigDecimal.ZERO;

        // Add the AmountPay values from the updated invoices
        for (INVfetch invoice : invoiceDataList) {
            if (invoice.getAmountPay() != null) {
                totalPaidAmount = totalPaidAmount.add(invoice.getAmountPay());
            }
        }

        // Format and update the paid_amount_box with the recalculated total amount
        String newPaidAmountText = totalPaidAmount.compareTo(BigDecimal.ZERO) == 0 ? "No payments made" : formatCurrency(totalPaidAmount);

        // Check if the paid amount has changed before updating the UI
        if (!newPaidAmountText.equals(paid_amount_box.getText().toString())) {
            // Log the change (for debugging purposes)
            Log.d(TAG, "Paid Amount updated: " + newPaidAmountText);

            // Update the paid_amount_box with the new value
            paid_amount_box.setText(newPaidAmountText); // Update the paid_amount_box with the recalculated value

            // Update the lastPaidAmount to the current value
            // lastPaidAmount = newPaidAmountText;

            // Call the method to update the total pending amount
            updateTotalPendAmountBox(newPaidAmountText); // Pass the new paid amount to update the pending amount
        } else {
            Log.d(TAG, "No change in Paid Amount.");
        }

        // Log the updated total paid amount for debugging
        Log.d(TAG, "Total Paid Amount updated: " + totalPaidAmount);
    }

    private String formatCurrency(BigDecimal amount) {
        // Format the amount as currency (for example, "USD 1,234.56")
        // You can modify this method based on your locale or currency format needs
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.getDefault());
        return currencyFormat.format(amount);
    }

    private String getImageName(Uri uri) {
        String result = null;
        String[] projection = {MediaStore.Images.Media.DISPLAY_NAME};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
            cursor.moveToFirst();
            result = cursor.getString(nameIndex);
            cursor.close();
        }
        return result != null ? result : "Unknown Image";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showImageSourceOptions();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure the periodic check starts when the activity is resumed
        if (handler != null && checkPaidAmountRunnable != null) {
            handler.post(checkPaidAmountRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop the handler when the activity is paused to prevent unnecessary background tasks
        if (handler != null) {
            handler.removeCallbacks(checkPaidAmountRunnable);
        }
    }

    @SuppressLint("RestrictedApi")
    private void checkAndUpdateAmount() {
        // Get the value entered in the paid_amount_box (if any)
        String paidAmountString = paid_amount_box.getText().toString();

        // Remove any non-numeric characters like the currency symbol (₹)
        paidAmountString = paidAmountString.replaceAll("[^0-9.]", "");

        if (!paidAmountString.isEmpty()) {
            try {
                // Convert the cleaned string to BigDecimal
                paidAmount = new BigDecimal(paidAmountString);
            } catch (NumberFormatException e) {
                // Handle any possible formatting issues
                Log.e(TAG, "Invalid number format: " + paidAmountString, e);
                paidAmount = BigDecimal.ZERO;
            }
        } else {
            paidAmount = BigDecimal.ZERO;
        }

        // Subtract the paidAmount from the initialTotalAmount to get the total pending amount
        totalPendingAmount = initialTotalAmount.subtract(paidAmount);

        // Update the total_pend_amount_box with the new value
        total_pend_amount_box.setText(totalPendingAmount.toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up the handler and runnable when the activity is destroyed to avoid memory leaks
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }

    private class SendEmailTask extends AsyncTask<Void, Void, Void> {
        private String paymentEntry;
        private String batchListId;

        public SendEmailTask(String paymentEntry, String batchListId) {
            this.paymentEntry = paymentEntry;
            this.batchListId = batchListId;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                // Prepare the PDF file to attach
                File pdfFile = createPdfFile();  // Create the PDF file to attach

                String senderMail = GlobalData.getInstance().getEmailUser();
                String passwordSenderMail = GlobalData.getInstance().getEmailPswd();
                String receivermail = GlobalData.getInstance().getEmailAddr();
                String ccEmails = GlobalData.getInstance().getCcAddr();
                String bccEmails = GlobalData.getInstance().getBccAddr();

                String[] toEmails = receivermail.split(",");
                String[] ccEmailList = (ccEmails != null && !ccEmails.isEmpty()) ? ccEmails.split(",") : null;
                String[] bccEmailList = (bccEmails != null && !bccEmails.isEmpty()) ? bccEmails.split(",") : null;


                int port = GlobalData.getInstance().getEmailPort();
                String host = GlobalData.getInstance().getEmailHost();

                Properties properties = new Properties();
                properties.put("mail.smtp.host", host);
                properties.put("mail.smtp.port", port);  // Use port 587 for STARTTLS
                properties.put("mail.smtp.auth", "true");
                properties.put("mail.smtp.starttls.enable", "true");  // Enable STARTTLS

                // Set up email session with authentication
                javax.mail.Session session = Session.getInstance(properties, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(senderMail, passwordSenderMail);
                    }
                });

                // Create email content
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(senderMail));  // Explicitly set the sender's address
                // message.addRecipient(Message.RecipientType.TO, new InternetAddress(receivermail));

                // Check if CC and BCC are available and add them if present
//                if (GlobalData.getInstance().getCcAddr() != null && !GlobalData.getInstance().getCcAddr().isEmpty()) {
//                    message.addRecipient(Message.RecipientType.CC, new InternetAddress(GlobalData.getInstance().getCcAddr()));
//                }
//
//                if (GlobalData.getInstance().getBccAddr() != null && !GlobalData.getInstance().getBccAddr().isEmpty()) {
//                    message.addRecipient(Message.RecipientType.BCC, new InternetAddress(GlobalData.getInstance().getBccAddr()));
//                }

                // Add recipients (TO)
                for (String toEmail : toEmails) {
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(toEmail.trim()));  // Trim to remove any spaces
                }

                if (email1 != null && !email1.isEmpty()) {
                    for (String bccEmail : email1.split(",")) {
                        message.addRecipient(Message.RecipientType.TO, new InternetAddress(bccEmail.trim()));
                    }
                } else {
                    // Show toast if email1 is empty
                    runOnUiThread(() -> {
                        //Toast.makeText(Cash_Entry_Activity.this, "Email1 is empty or not found.", Toast.LENGTH_LONG).show();
                    });
                }

// Now check email2 and add it as a TO recipient
                if (email2 != null && !email2.isEmpty()) {
                    for (String bccEmail : email2.split(",")) {
                        message.addRecipient(Message.RecipientType.TO, new InternetAddress(bccEmail.trim()));
                    }
                } else {
                    // Show toast if email2 is empty
                    runOnUiThread(() -> {
                        //Toast.makeText(Cash_Entry_Activity.this, "Email2 is empty or not found.", Toast.LENGTH_LONG).show();
                    });
                }

// If both emails are empty, show a message saying no emails found.
                if ((email1 == null || email1.isEmpty()) && (email2 == null || email2.isEmpty())) {
                    runOnUiThread(() -> {
                        //Toast.makeText(Cash_Entry_Activity.this, "No valid email addresses found.", Toast.LENGTH_LONG).show();
                    });
                }

// Add CC recipients if available (only if ccEmailList is not empty)
                // Add CC recipients if available (only if ccEmailList is not null and not empty)
                if (ccEmailList != null && ccEmailList.length > 0) {
                    for (String ccEmail : ccEmailList) {
                        message.addRecipient(Message.RecipientType.CC, new InternetAddress(ccEmail.trim()));
                    }
                }

// Add BCC recipients if available (only if bccEmailList is not null and not empty)
                if (bccEmailList != null && bccEmailList.length > 0) {
                    for (String bccEmail : bccEmailList) {
                        message.addRecipient(Message.RecipientType.BCC, new InternetAddress(bccEmail.trim()));
                    }
                }

                message.setSubject("Android App - PDF Data");

                // Create email body
//                MimeBodyPart textPart = new MimeBodyPart();
//                textPart.setContent("Please find the attached PDF file with company details.", "text/plain; charset=UTF-8");

                String totalAmountText = total_amount_box.getText().toString().trim().replace(",", "");
                String paidAmountText = paid_amount_box.getText().toString().trim().replace(",", "");
                String pendAmountText = total_pend_amount_box.getText().toString().trim().replace(",", "");

                BigDecimal outAmount = new BigDecimal(totalAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);
                BigDecimal paidAmount = new BigDecimal(paidAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);
                BigDecimal pendAmount = new BigDecimal(pendAmountText).setScale(2, BigDecimal.ROUND_HALF_UP);

                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
                String currentDate = dateFormat.format(new Date());

                String selectedPayMode = mainSpinner.getSelectedItem().toString();

                // Add all the keys and values to the email content
                StringBuilder emailContent = new StringBuilder();

                emailContent.append("Please find the attached PDF file with cash entry details.\n\n");
                //emailContent.append("\n\n");
                emailContent.append("Payment Entry: ").append(paymentEntry).append("\n")
                        .append("Customer ID: ").append(selectedIdCust.trim()).append("\n")
                        .append("Customer Name: ").append(selectedName.trim()).append("\n")
                        .append("Payment Mode: ").append(selectedPayMode).append("\n")
                        .append("Outstanding Amount: ").append(outAmount).append("\n")
                        .append("Paid Amount: ").append(paidAmount).append("\n")
                        .append("Pending Amount: ").append(pendAmount).append("\n")
                        .append("\n\n")
                        .append("Invoice Details:\n");

                // Add invoice data (from invoiceDataList)
                DecimalFormat decimalFormat = new DecimalFormat("#0.00");
                for (int i = 0; i < invoiceDataList.size(); i++) {
                    INVfetch invoice = invoiceDataList.get(i);

                    String invNo = invoice.getIdInvC();
                    String invDate = invoice.getInvDate();  // Format or get the invoice date
                    BigDecimal billAmts = invoice.getInvNetWtx();
                    BigDecimal pendAmts = invoice.getOutSamt();
                    BigDecimal amtPays = invoice.getAmountPay();

                    // Add additional space for better readability
                    //emailContent.append("\n\n");  // Add 2 new lines for extra space
                    //  emailContent.append(String.format("Invoice %d: \n", i + 1))
                    emailContent.append("SRNO: ").append(i + 1).append("\n")
                            .append("INVNO: ").append(invNo).append("\n")
                            .append("INVDATE: ").append(invDate).append("\n")
                            .append("BILLAMT: ").append(decimalFormat.format(billAmts)).append("\n")
                            .append("PENDAMT: ").append(decimalFormat.format(pendAmts)).append("\n")
                            .append("AMTPAY: ").append(decimalFormat.format(amtPays)).append("\n\n");
                }
                // Append the invoice details to the email content
//                MimeBodyPart textPart = new MimeBodyPart();
//                StringBuilder emailContentBuilder = new StringBuilder();
//                emailContentBuilder.append("Please find the attached PDF file with cash entry details.");
//                emailContentBuilder.append("\n\n");
//                // emailContentBuilder.append(emailContent); // Additional content if needed
//                textPart.setContent(emailContentBuilder.toString(), "text/plain; charset=UTF-8");

                MimeBodyPart textPart = new MimeBodyPart();
                textPart.setContent(emailContent.toString(), "text/plain; charset=UTF-8");

                // Attach the PDF file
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
                Log.d("SendEmail", "Email sent successfully with the PDF attachment and invoice details.");

            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        private File createPdfFile() throws IOException {
            // Define the file where the PDF will be saved
            File file = new File(getExternalFilesDir(null), "Payment_Details.pdf");

            // Initialize PdfWriter (make sure to handle exceptions)
            PdfWriter writer = new PdfWriter(new FileOutputStream(file)); // Use FileOutputStream for the writer
            PdfDocument pdfDocument = new PdfDocument(writer); // Create a PdfDocument instance

            // Initialize the Document object (which is used to add content to the PDF)
            Document document = new Document(pdfDocument);  // Use the PdfDocument for the Document object
            Style titleStyle = new Style().setBold().setFontSize(16);

            // Add content to the document
            document.add(new Paragraph("Payment Entry Details").addStyle(titleStyle)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("Payment Entry: " + paymentEntry));
            document.add(new Paragraph("Customer ID: " + selectedIdCust.trim()));
            document.add(new Paragraph("Customer Name: " + selectedName.trim()));
            document.add(new Paragraph("Payment Mode: " + mainSpinner.getSelectedItem().toString()));
            document.add(new Paragraph("\n\n"));

            // Convert the values from EditText to BigDecimal
            BigDecimal outAmount = new BigDecimal(total_amount_box.getText().toString().trim().replace(",", ""));
            BigDecimal paidAmount = new BigDecimal(paid_amount_box.getText().toString().trim().replace(",", ""));
            BigDecimal pendAmount = new BigDecimal(total_pend_amount_box.getText().toString().trim().replace(",", ""));

            // Create DecimalFormat instance for formatting the amounts
            DecimalFormat decimalFormat = new DecimalFormat("#0.00");

            // Create a table with 2 columns for Amounts (Column 1: Label, Column 2: Value)
            Table amountTable = new Table(2); // Two columns: Label and Value

            // Add headers for the amount table
            amountTable.addCell(new Cell().add(new Paragraph("Outstanding Amount").setBold()));  // Bold header for amount
            amountTable.addCell(new Cell().add(new Paragraph(decimalFormat.format(outAmount))));

            amountTable.addCell(new Cell().add(new Paragraph("Paid Amount").setBold()));  // Bold header for paid amount
            amountTable.addCell(new Cell().add(new Paragraph(decimalFormat.format(paidAmount))));

            amountTable.addCell(new Cell().add(new Paragraph("Pending Amount").setBold()));  // Bold header for pending amount
            amountTable.addCell(new Cell().add(new Paragraph(decimalFormat.format(pendAmount))));

            // Add the table to the document
            document.add(amountTable);

            document.add(new Paragraph("\n\n"));

            document.add(new Paragraph("Invoice Details").addStyle(titleStyle)
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("\n\n"));
            // Add Invoice Details in a table format
            Table invoiceTable = new Table(6);  // 6 columns for Invoice details
            invoiceTable.addCell(new Cell().add(new Paragraph("Sr No").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("Invoice No").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("Invoice Date").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("Bill Amount").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("Pending Amount").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("Amount Paid").setBold()));

            // Add invoice data as rows under each header
            for (int i = 0; i < invoiceDataList.size(); i++) {
                INVfetch invoice = invoiceDataList.get(i);

                invoiceTable.addCell(new Cell().add(new Paragraph(String.valueOf(i + 1))));
                invoiceTable.addCell(new Cell().add(new Paragraph(invoice.getIdInvC())));
                invoiceTable.addCell(new Cell().add(new Paragraph(invoice.getInvDate())));
                invoiceTable.addCell(new Cell().add(new Paragraph(decimalFormat.format(invoice.getInvNetWtx()))));
                invoiceTable.addCell(new Cell().add(new Paragraph(decimalFormat.format(invoice.getOutSamt()))));
                invoiceTable.addCell(new Cell().add(new Paragraph(decimalFormat.format(invoice.getAmountPay()))));
            }

            // Add the invoice details table to the document
            document.add(invoiceTable);
//            document.add(new Paragraph("\n\n"));
//
//            document.add(new Paragraph("UPLOADED IMAGES").addStyle(titleStyle)
//                    .setTextAlignment(TextAlignment.CENTER));
//            document.add(new Paragraph("\n\n"));
//
//            // Add the images to the PDF
//            // Check if image list is not empty
//            for (int i = 0; i < imageListWithDesc.size(); i++) {
//                Map<String, String> imageData = imageListWithDesc.get(i);
//                String imageUriString = imageData.get("imageUri");  // Get image URI as string
//
//                // Log the image being processed
//                Log.d("ImageProcessing", "Processing image at index " + i + " with URI: " + imageUriString);
//
//                try {
//                    // Check if the imageUri is not null or empty before proceeding
//                    if (imageUriString != null && !imageUriString.isEmpty()) {
//                        // Parse the URI from the string
//                        Uri imageUri = Uri.parse(imageUriString);
//
//                        // Convert image URI to Bitmap
//                        Bitmap bitmap = getBitmapFromUri(imageUri);  // Ensure getBitmapFromUri() handles the Uri correctly
//
//                        if (bitmap != null) {
//                            // Optionally, compress the image
//                            bitmap = compressImage(imageUri);  // Compress the image (if needed)
//
//                            if (bitmap == null) {
//                                Log.e("ImageProcessing", "Failed to compress image at index " + i);
//                                continue;  // Skip this image if compression failed
//                            }
//
//                            // Convert the bitmap to a byte array
//                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
//                            byte[] byteArray = byteArrayOutputStream.toByteArray();
//
//                            // Create an iText Image from the byte array
//                            Image img = new Image(com.itextpdf.io.image.ImageDataFactory.create(byteArray));
//
//                            // Optionally, set the image to auto-scale to fit the page
//                            img.setAutoScale(true);  // This will scale the image to fit into the document
//
//                            // Add the image to the PDF document
//                            document.add(img);
//
//                            // Check if this is NOT the last image and add a page break only if necessary
//                            if (i < imageListWithDesc.size() - 1) {
//                                document.add(new AreaBreak());  // Force a page break after this image, but not after the last image
//                            }
//
//                            Log.d("ImageProcessing", "Added image at index " + i + " successfully.");
//                        } else {
//                            Log.e("ImageProcessing", "Failed to convert Uri to Bitmap for image: " + imageUriString);
//                        }
//                    } else {
//                        Log.e("ImageProcessing", "Invalid image URI for image: " + imageUriString);
//                    }
//                } catch (Exception e) {
//                    Log.e("ImageProcessing", "Error processing image at index " + i + ": " + e.getMessage());
//                }
//            }

// Close the document to finalize the PDF
            document.close();  // This automatically saves the PDF

            return file;  // Return the generated PDF file
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
      //  String token = getIntent().getStringExtra("TOKEN");
      //  String spid = getIntent().getStringExtra("SPID");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedOrgId);
        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }

    private Bitmap resizeImages(Bitmap bitmap, float targetWidth) {
        float ratio = targetWidth / bitmap.getWidth();  // Calculate scaling ratio
        int targetHeight = (int) (bitmap.getHeight() * ratio);  // Adjust height based on ratio

        // Resize the bitmap
        return Bitmap.createScaledBitmap(bitmap, (int) targetWidth, targetHeight, false);
    }
}

//<!--            <intent-filter>-->
//<!--                <action android:name="android.intent.action.MAIN" />-->
//
//<!--                <category android:name="android.intent.category.LAUNCHER" />-->
//<!--            </intent-filter>-->
//<!--        </activity>-->
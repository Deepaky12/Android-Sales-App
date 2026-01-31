package com.technos.salesperson.Activity;

import static com.airbnb.lottie.L.TAG;
import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.pending_order_report;
import static com.technos.salesperson.Adapter.ApiConstants.ppcloc;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.Agent;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.ByteRequest;
import com.technos.salesperson.Adapter.Customer;
import com.technos.salesperson.Adapter.CustomerGroup;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.OrderCustomer;
import com.technos.salesperson.Adapter.PendingOrder;
import com.technos.salesperson.Adapter.Pending_Item_No;
import com.technos.salesperson.Adapter.customer_loc;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Pending_order_activity extends BaseActivity {

    private static final String CHANNEL_ID = "Pending_Order_report_channel";
    private static final int PERMISSION_REQUEST_CODE = 123;  // Define the permission request code
    private ImageView arrow;
    private AutoCompleteTextView customer_grp,customer_loc_box;
    private List<CustomerGroup> customerGroupsList;
    private AutoCompleteTextView agentNameAutoComplete;
    private Spinner loc_spinner;
    private List<String> locationList = new ArrayList<>();

    // Declare list to hold only LOCATION values
    private List<String> locationDescList = new ArrayList<>();  //store the location

    // Declare list to hold LOCDESC values
    private List<String> locationFullDescList = new ArrayList<>(); // store the locdesc
    private String savedLocation = "";
    private String savedLocationDesc = "";
    private String location; // Variable to store the selected loc
    private List<customer_loc> customerLocList = new ArrayList<>();
    private ArrayAdapter<customer_loc> adapterss;
    private List<Agent> agentList;
    private List<PendingOrder> orders; // List to store Order objects
    private List<String> customerIds;
    private String selectedCustId;
    private String selectedAgentCode;
    private Button btn,btnViewPdf;
    private EditText due_days_box;
    private ProgressBar progressBar;

    // PENDING ITEM NO
    private AutoCompleteTextView form_item_no, to_item_no;
    private List<Pending_Item_No> itemList = new ArrayList<>();
    private ArrayAdapter<String> itemAdapter;

    // Variables to hold selected ITEMNOs for both fields
    private String selectedFormItemNo = ""; // Default value 00000
    private String selectedToItemNo = "";   // Default value ZZZZZ

    // order no

    private AutoCompleteTextView from_order_no, to_order_no;
    private List<OrderCustomer> orderCustomerList = new ArrayList<>();
    private String selectedFromOrderNo = "";  // Default value for from_order_no 0000000
    private String selectedToOrderNo = "";  // Default value for to_order_no 1111111

    // CUSTOMER ID
    private AutoCompleteTextView from_cust_id, to_cust_id;
    private String selectedFromCustId = "";    // Default value for "From" custid 0000000
    private String selectedToCustId = "";      // Default value for "To" custid ZZZZZZ
    private List<String> customerDisplay = new ArrayList<>(); // For showing both IDCUST and NAMECUST
    private List<String> customerd = new ArrayList<>();
    private ArrayAdapter<String> adapter;


    // customer name

    private AutoCompleteTextView from_cust_name, to_cust_name;
    private List<String> customerSuggestions = new ArrayList<>();
    private List<String> customerNames = new ArrayList<>();
    private List<String> customerCodes = new ArrayList<>();
    private String selectedFromCustomer = "";  // Default value for 'from' customer  0000000
    private String selectedToCustomer = "";    // Default value for 'to' customer  ZZZZZZ
    private List<String> customerds = new ArrayList<>();
    private List<Customer> customerList = new ArrayList<>();
    private List<String> customerDisplays = new ArrayList<>(); // For displaying IDCUST - NAMECUST in suggestions
    private FrameLayout overlayLayout;
    private LinearLayout full_layout;
    private View overlayView;
    private boolean isDataFetched = false;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_order);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        arrow = findViewById(R.id.arrow);
        btn = findViewById(R.id.btn);
        due_days_box = findViewById(R.id.due_days_box);
        progressBar = findViewById(R.id.progressBar);
        form_item_no = findViewById(R.id.form_item_no);
        to_item_no = findViewById(R.id.to_item_no);
        from_order_no = findViewById(R.id.from_order_no);
        to_order_no = findViewById(R.id.to_order_no);
        from_cust_name = findViewById(R.id.from_cust_name);
        to_cust_name = findViewById(R.id.to_cust_name);
       // customer_loc_box = findViewById(R.id.customer_loc_box);
        from_cust_id = findViewById(R.id.from_cust_id);
        to_cust_id = findViewById(R.id.to_cust_id);
        agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);
        btnViewPdf = findViewById(R.id.btnViewPdf);
        full_layout = findViewById(R.id.full_layout);
//        to_order_no = findViewById(R.id.to_order_no);
//        from_order_no = findViewById(R.id.from_order_no);
       loc_spinner = findViewById(R.id.loc_spinner);

        if (!isDataFetched) {
            fetchLocationData();
        }


        form_item_no.setThreshold(1);
        to_item_no.setThreshold(1);
        from_order_no.setThreshold(1);
        to_order_no.setThreshold(1);
        from_cust_id.setThreshold(1);
        to_cust_id.setThreshold(1);
        from_cust_name.setThreshold(1);
        to_cust_name.setThreshold(1);

        // Get the 'SPID' value from the Intent
       // String spid = getIntent().getStringExtra("SPID");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

// Log the value to verify it's being passed correctly
        Log.d("Fetching SPID", spid);

// Find the AutoCompleteTextView by its ID
        AutoCompleteTextView agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);

 //Set the SPID value in the AutoCompleteTextView
        if (spid != null) {
            agentNameAutoComplete.setText(spid);
        }

        // CUSTOMER ID

        // Set default values initially to show in AutoCompleteTextViews
        from_cust_id.setText(selectedFromCustId);
        to_cust_id.setText(selectedToCustId);

        // Fetch customer IDs via Volley
        fetchcustomerd(spid);

        from_cust_id.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            // Extract only the IDCUST (before the ' - ')
            String selectedCustId = selectedItem.split(" - ")[0];  // Extracts IDCUST only
            selectedFromCustId = selectedCustId;  // Update selectedFromCustId to IDCUST
            from_cust_id.setText(selectedFromCustId); // Update the displayed value in AutoCompleteTextView
            //showToast();
        });

        to_cust_id.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            // Extract only the IDCUST (before the ' - ')
            String selectedCustId = selectedItem.split(" - ")[0];  // Extracts IDCUST only
            selectedToCustId = selectedCustId;  // Update selectedToCustId to IDCUST
            to_cust_id.setText(selectedToCustId); // Update the displayed value in AutoCompleteTextView
            //showToast();
        });

        // Set threshold to start filtering when typing (1 character)
        from_cust_id.setThreshold(1);
        to_cust_id.setThreshold(1);

        // location

        // Set the threshold for AutoCompleteTextView to show suggestions after 1 character
//        customer_loc_box.setThreshold(1); // Trigger filtering after 1 character
//
//        // Set an item click listener for AutoCompleteTextView
//        customer_loc_box.setOnItemClickListener((parent, view, position, id) -> {
//            customer_loc selectedLoc = (customer_loc) parent.getItemAtPosition(position);
//            location = selectedLoc.getLocation();
//            // Optionally show a toast to confirm selection
//            //Toast.makeText(LOCACTIVITY.this, "Selected Location: " + location, Toast.LENGTH_LONG).show();
//        });

// Fetch all location data when the activity is created
        fetchLocationData();

        // Set initial default values
        from_cust_name.setText(selectedFromCustomer);
        to_cust_name.setText(selectedToCustomer);

        // Call the API to fetch the customer data
        fetchCustomerData(spid);

        // Fetch item data when the activity starts
        fetchItemData();

        // FOR PENDING ORDER
//        cust_id_box = findViewById(R.id.cust_id_box);
//        orders = new ArrayList<>();
//        customerIds = new ArrayList<>();
//        fetchCustomerData();

        // customer name

        // Set listener for the 'from' customer name AutoCompleteTextView
        from_cust_name.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            String[] parts = selectedItem.split(" - ");
            String selectedCustId = parts[0];  // IDCUST
            String selectedCustName = parts[1]; // NAMECUST

            selectedFromCustomer = selectedCustName; // Store IDCUST in selectedFromCustomer
            from_cust_name.setText(selectedCustName); // Display only NAMECUST

            //showToasts();
        });

        // Set listener for the 'to' customer name AutoCompleteTextView
        to_cust_name.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = (String) parent.getItemAtPosition(position);
            String[] parts = selectedItem.split(" - ");
            String selectedCustId = parts[0];  // IDCUST
            String selectedCustName = parts[1]; // NAMECUST

            selectedToCustomer = selectedCustName; // Store IDCUST in selectedToCustomer
            to_cust_name.setText(selectedCustName); // Display only NAMECUST

           // showToasts();
        });

        // order no

        from_order_no = findViewById(R.id.from_order_no);
        to_order_no = findViewById(R.id.to_order_no);

        // Set default values for both order numbers and customer IDs
        from_order_no.setText(selectedFromOrderNo);  // Set default value for From Order No and CustId
        to_order_no.setText(selectedToOrderNo);  // Set default value for To Order No and CustId

        // Setup AutoCompleteTextView for "From Order No"
        ArrayAdapter<OrderCustomer> fromAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, orderCustomerList);
        from_order_no.setAdapter(fromAdapter);
        from_order_no.setThreshold(1); // Show suggestions after 1 character typed

        // Setup AutoCompleteTextView for "To Order No"
        ArrayAdapter<OrderCustomer> toAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, orderCustomerList);
        to_order_no.setAdapter(toAdapter);
        to_order_no.setThreshold(1); // Show suggestions after 1 character typed

        // Set listeners for when the user selects an item
        from_order_no.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // When the user selects a suggestion, update the variables
                OrderCustomer selectedOrderCustomer = orderCustomerList.get(position);
                selectedFromOrderNo = selectedOrderCustomer.getOrdno().trim(); // Get the ordno
               // selectedFromCustId = selectedOrderCustomer.getCustid().trim(); // Get the custid

                // Update the AutoCompleteTextView with the selected order number and customer ID
                from_order_no.setText(selectedOrderCustomer.toString()); // Displays ordno - custid

                // Show a Toast with the selected order details
                Toast.makeText(Pending_order_activity.this, "Selected From Order No: " + selectedFromOrderNo , Toast.LENGTH_LONG).show();
            }
        });

        to_order_no.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // When the user selects a suggestion, update the variables
                OrderCustomer selectedOrderCustomer = orderCustomerList.get(position);
                selectedToOrderNo = selectedOrderCustomer.getOrdno().trim(); // Get the ordno
               // selectedToCustId = selectedOrderCustomer.getCustid().trim(); // Get the custid

                // Update the AutoCompleteTextView with the selected order number and customer ID
                to_order_no.setText(selectedOrderCustomer.toString()); // Displays ordno - custid

                // Show a Toast with the selected order details
                Toast.makeText(Pending_order_activity.this, "Selected To Order No: " + selectedToOrderNo , Toast.LENGTH_LONG).show();
            }
        });

        // Fetch pending orders from the API
        fetchPendingOrders();


        // FOR CUST GROUP
//        customer_grp = findViewById(R.id.customer_grp);  // Make sure this exists in your XML layout
//        customerGroupsList = new ArrayList<>();
//        ArrayAdapter<CustomerGroup> customerGroupAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, customerGroupsList);
//        customer_grp.setAdapter(customerGroupAdapter);
//        fetchCustomerGroups(customerGroupAdapter);

        // FOR AGENT CODE
//        agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete); // Assuming this is the AutoCompleteTextView
//        agentList = new ArrayList<>();
//        ArrayAdapter<Agent> agentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, agentList);
//        agentNameAutoComplete.setAdapter(agentAdapter);

        // Handle selection from agent AutoCompleteTextView
//        agentNameAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
//            // Check if the list is empty before proceeding
//            if (agentList.isEmpty()) {
//                Toast.makeText(Pending_order_activity.this, "No agents available", Toast.LENGTH_LONG).show();
//                return;
//            }
//
//            // Get the selected agent
//            Agent selectedAgent = (Agent) parent.getItemAtPosition(position);
//            // Store the CODESLSP in the selectedAgentCode variable
//            selectedAgentCode = selectedAgent.getCodeSlsp();
//            // Optionally, show a message or use the selected agent code
//            // Toast.makeText(Pending_order_activity.this, "Selected Agent Code: " + selectedAgentCode, Toast.LENGTH_LONG).show();
//        });

        // Add a TextWatcher to filter suggestions as the user types
//        agentNameAutoComplete.addTextChangedListener(new android.text.TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
//                // Filter agent list based on input
//                String query = charSequence.toString().trim().toLowerCase();
//                filterAgentSuggestions(query, agentAdapter);
//            }
//
//            @Override
//            public void afterTextChanged(android.text.Editable editable) {}
//        });
//
//        fetchAgentData(agentAdapter);

        // Handle arrow click to close the activity
        arrow.setOnClickListener(v -> finish());

        // Set OnClickListener for the button
        btnViewPdf.setOnClickListener(v -> {

//            if (location == null || location.isEmpty()) {
//                Toast.makeText(getApplicationContext(), "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
//                return;  // Exit early if no location is selected or if it's empty
//            }

            if (form_item_no == null || form_item_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select From Item No from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }


            if (to_item_no == null || to_item_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select To Item No from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }


            if (from_order_no == null || from_order_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select From Order No from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (to_order_no == null || to_order_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select To Order No from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (from_cust_name == null || from_cust_name.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select From Cust name from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (to_cust_name == null || to_cust_name.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select To cust name from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

//                if (customer_loc_box == null || customer_loc_box.getText().toString().trim().isEmpty()) {
//                    Toast.makeText(Pending_order_activity.this, "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
//                    return; // Prevent further action if From Date is not selected
//                }
            if (from_cust_id == null || from_cust_id.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select From Customer ID from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }
            if (to_cust_id == null || to_cust_id.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Please select To Customer ID from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }
            if (agentNameAutoComplete == null || agentNameAutoComplete.getText().toString().trim().isEmpty()) {
                Toast.makeText(Pending_order_activity.this, "Agent Code is mandatory", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }
            String selectedLocation = loc_spinner.getSelectedItem().toString().trim(); // get selected item from spinner


            String agntcode = agentNameAutoComplete.getText().toString().trim();
            String fitemno = form_item_no.getText().toString().trim();
            String titemno = to_item_no.getText().toString().trim();
            String forderno = from_order_no.getText().toString().trim();
            String torderno = to_order_no.getText().toString().trim();
            String fcustid = from_cust_id.getText().toString().trim();
            String tcustid = to_cust_id.getText().toString().trim();
            String fcustname = from_cust_name.getText().toString().trim();
            String tcustname = to_cust_name.getText().toString().trim();

            // Continue with the PDF fetching and saving if permissions are granted
            RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
            int selectedRadioId = radioGroup.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = findViewById(selectedRadioId);
            String strWithDetail = selectedRadioButton.getText().toString();
           // String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
           // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
           // String selectedId = getIntent().getStringExtra("selectedOrgId");

            String pdfUrl = BASE_URL_6 + pending_order_report + "?" +
                    "frmitemno=" + fitemno +
                    "&toitemno=" + titemno +
                    "&frmordno=" + forderno +
                    "&toordno=" + torderno +
                    "&frmcustnm=" + fcustname +
                    "&tocustnm=" + tcustname +
                    "&strloc=" + savedLocation +
                    "&blamtshow=" + strWithDetail +
                    "&frmcustid=" + fcustid +
                    "&tocustid=" + tcustid +
                    "&stragncd=" + agntcode +
                    "&strcompnm=" + selectedCompanyName +
                    "&strdbnm=" + selectedOrgId;

            Log.d("PDF_URL", "Generated PDF URL: " + pdfUrl);

            // PDF URL
          //  String pdfUrl = "http://172.16.1.110/WebSalesappApi/api/Reportapi/GetLedgerReportinpdf?strWITHDETAIL=N&strCUIR=AF02&strInvfrmdt=01/01/2024&strInvtodt=01/01/2025&strcompnm=APLTDT&strdbnm=BHI&stragncd=0000";

            try {
                // Create an Intent to open the PDF
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(pdfUrl), "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(Pending_order_activity.this, "Error opening PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("RestrictedApi")
            @Override
            public void onClick(View v) {

//                if (location == null || location.isEmpty()) {
//                    Toast.makeText(getApplicationContext(), "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
//                    return;  // Exit early if no location is selected or if it's empty
//                }

                if (form_item_no == null || form_item_no.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select From Item No from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }


                if (to_item_no == null || to_item_no.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select To Item No from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }


                if (from_order_no == null || from_order_no.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select From Order No from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

                if (to_order_no == null || to_order_no.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select To Order No from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

                if (from_cust_name == null || from_cust_name.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select From Cust name from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

                if (to_cust_name == null || to_cust_name.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select To cust name from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

//                if (customer_loc_box == null || customer_loc_box.getText().toString().trim().isEmpty()) {
//                    Toast.makeText(Pending_order_activity.this, "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
//                    return; // Prevent further action if From Date is not selected
//                }
                if (from_cust_id == null || from_cust_id.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select From Customer ID from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }
                if (to_cust_id == null || to_cust_id.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Please select To Customer ID from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }
                if (agentNameAutoComplete == null || agentNameAutoComplete.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Pending_order_activity.this, "Agent Code is mandatory", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }
                String selectedLocation = loc_spinner.getSelectedItem().toString().trim(); // get selected item from spinner


                // Hide the Button and Show ProgressBar
                Log.d(TAG, "Setting btnFetchPdf visibility to INVISIBLE and ProgressBar visibility to VISIBLE");
                btn.setVisibility(View.INVISIBLE);  // Make the button invisible
                progressBar.setVisibility(View.VISIBLE);   // Show ProgressBar
                fetchAndSavePdf();
            }
        });
    }

    private void showToasts() {
        String toastMessage = "";

        // Show message for selected 'From Customer'
        if (!selectedFromCustomer.equals("0000000")) {
            toastMessage = "From Customer name: " + selectedFromCustomer;
        }

        // Show message for selected 'To Customer'
        if (!selectedToCustomer.equals("ZZZZZZ")) {
            if (!toastMessage.isEmpty()) {
                toastMessage += ", ";  // Add a separator
            }
            toastMessage += "To Customer name: " + selectedToCustomer;
        }

        // Display the toast message if any customer is selected
        if (!toastMessage.isEmpty()) {
            Toast.makeText(Pending_order_activity.this, toastMessage, Toast.LENGTH_LONG).show();
        }

    }

    private void showToast() {
        String toastMessage = "";

        // Check if "From Customer ID" has been selected and append to toastMessage
        if (!selectedFromCustId.equals("000000")) {
            toastMessage = "From Customer ID: " + selectedFromCustId;
        }

        // Check if "To Customer ID" has been selected and append to toastMessage
        if (!selectedToCustId.equals("ZZZZZZ")) {
            if (!toastMessage.isEmpty()) {
                toastMessage += ", ";  // Add a separator if both values are selected
            }
            toastMessage += "To Customer ID: " + selectedToCustId;
        }

        // Show the selected message in the Toast if any value is selected
        if (!toastMessage.isEmpty()) {
            Toast.makeText(Pending_order_activity.this, toastMessage, Toast.LENGTH_LONG).show();
        }
    }

    private void fetchcustomerd(String spid) {
     //   String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
       // String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm=" + selectedOrgId;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                try {
                    // Parse the response and extract customer IDs and names
                    for (int i = 0; i < response.length(); i++) {
                        JSONObject customerObject = response.getJSONObject(i);
                        String custId = customerObject.getString("IDCUST").trim();
                        String namecust = customerObject.getString("NAMECUST").trim();

                        // Extract the five CODESLSP fields
//                        String codeSlsp1 = customerObject.getString("CODESLSP1").trim();
//                        String codeSlsp2 = customerObject.getString("CODESLSP2").trim();
//                        String codeSlsp3 = customerObject.getString("CODESLSP3").trim();
//                        String codeSlsp4 = customerObject.getString("CODESLSP4").trim();
//                        String codeSlsp5 = customerObject.getString("CODESLSP5").trim();
//
//                        // Check if the spid matches any of the CODESLSP fields
//                        if (spid.equals(codeSlsp1) || spid.equals(codeSlsp2) || spid.equals(codeSlsp3)
//                                || spid.equals(codeSlsp4) || spid.equals(codeSlsp5)) {
                          customerd.add(custId);  // Adding IDCUST to the list for selection purposes
                            customerDisplay.add(custId + " - " + namecust);  // Display both IDCUST and NAMECUST
//                        }
                    }

                    // Initialize the adapter with the customer display names (both IDCUST and NAMECUST)
                    adapter = new ArrayAdapter<>(Pending_order_activity.this, android.R.layout.simple_dropdown_item_1line, customerDisplay);
                    from_cust_id.setAdapter(adapter);
                    to_cust_id.setAdapter(adapter);

                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(Pending_order_activity.this, "Error parsing response", Toast.LENGTH_LONG).show();
                    Log.e("error","custid", e);
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("Volley Error", error.toString());
                Toast.makeText(Pending_order_activity.this, "Error fetching data", Toast.LENGTH_LONG).show();
            }
        });

        // Set retry policy to prevent network timeout
        request.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

    // Add the request to the Volley queue
        Volley.newRequestQueue(this).add(request);
    }

    private void fetchLocationData() {
        //String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/Getppcloc";
        //String url = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/Getppcloc";
        String url = BASE_URL_6 + ppcloc;
        Log.d("API Request", "Calling API with URL: " + url);

        // Mark that data is being fetched
        isDataFetched = true;

        // Set custom timeout for the request (in milliseconds)
        int timeoutMs = 500000; // seconds timeout for this request

        // Create a JsonArrayRequest with custom timeout
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("API Response", "Received data: " + response.toString()); // Log response
                        parseLocationData(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log the error details for debugging
                        Log.e("API Error", "Error: " + error.toString());
                        Toast.makeText(Pending_order_activity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        isDataFetched = false; // Reset flag if API call fails
                    }
                }) {
            @Override
            public com.android.volley.Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
                // Optionally, you can handle network responses manually if you need more control.
                return super.parseNetworkResponse(response);
            }
        };

        // Set timeouts for the request
        request.setRetryPolicy(new DefaultRetryPolicy(timeoutMs, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the queue
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void parseLocationData(JSONArray response) {
        try {
            locationList.clear();
            locationDescList.clear();
            locationFullDescList.clear();

            // Log the response data for debugging
            Log.d("Location Data", "Parsing response: " + response.toString());

            for (int i = 0; i < response.length(); i++) {
                JSONObject obj = response.getJSONObject(i);
                String location = obj.getString("LOCATION");
                String locDesc = obj.getString("LOCDESC");

                // Combine LOCATION and LOCDESC for display
                locationList.add(location + " - " + locDesc);

                // Store LOCATION and LOCDESC separately for later use
                locationDescList.add(location);  // Store LOCATION
                locationFullDescList.add(locDesc);  // Store LOCDESC
            }

            // Log the parsed data
            Log.d("Location Data", "Parsed data: " + locationList);

            // Setup the Spinner with the location data
            setupSpinner();

        } catch (JSONException e) {
            Log.e("JSON Parsing Error", "Error parsing JSON response: " + e.getMessage());
            e.printStackTrace();
            isDataFetched = false; // Reset flag if parsing fails
        }
    }

    private void setupSpinner() {
        // Create an ArrayAdapter for the Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locationList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Set the adapter to the Spinner
        loc_spinner.setAdapter(adapter);

        // Set the listener for selection
        loc_spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // Only process if there's a valid selection
                if (position >= 0 && position < locationList.size()) {
                    String selected = (String) parentView.getItemAtPosition(position);
                    int index = locationList.indexOf(selected);

                    if (index >= 0) {
                        // Save selected LOCATION and LOCDESC
                        savedLocation = locationDescList.get(index);
                        savedLocationDesc = locationFullDescList.get(index);
                    }
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parentView) {
                // Handle the case where nothing is selected, e.g., reset saved values
                savedLocation = "";
                savedLocationDesc = "";
            }
        });
    }

        private void fetchCustomerData(String spid) {
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
            String selectedId = getIntent().getStringExtra("selectedOrgId");
            SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm=" + selectedOrgId;
            Log.e("url", "custname url: " + url);

            JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                try {
                    // Parse the response and extract customer IDs and names
                    for (int i = 0; i < response.length(); i++) {
                        JSONObject customerObject = response.getJSONObject(i);
                        String custId = customerObject.getString("IDCUST").trim();
                        String namecust = customerObject.getString("NAMECUST").trim();

                        // Extract the five CODESLSP fields
//                        String codeSlsp1 = customerObject.getString("CODESLSP1").trim();
//                        String codeSlsp2 = customerObject.getString("CODESLSP2").trim();
//                        String codeSlsp3 = customerObject.getString("CODESLSP3").trim();
//                        String codeSlsp4 = customerObject.getString("CODESLSP4").trim();
//                        String codeSlsp5 = customerObject.getString("CODESLSP5").trim();
//
//                        // Check if the spid matches any of the CODESLSP fields
//                        if (spid.equals(codeSlsp1) || spid.equals(codeSlsp2) || spid.equals(codeSlsp3)
//                                || spid.equals(codeSlsp4) || spid.equals(codeSlsp5)) {
//
//                            // Add customer data to the list
//                            customerList.add(new Customer(custId, namecust));
//                            customerDisplays.add(custId + " - " + namecust);  // Display both IDCUST and NAMECUST
//                        }
                        customerList.add(new Customer(custId, namecust));
                        customerDisplays.add(custId + " - " + namecust);
                    }

                    // Initialize the adapter with the customer display names (both IDCUST and NAMECUST)
                    adapter = new ArrayAdapter<>(Pending_order_activity.this, android.R.layout.simple_dropdown_item_1line, customerDisplays);
                    from_cust_name.setAdapter(adapter);
                    to_cust_name.setAdapter(adapter);

                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(Pending_order_activity.this, "Error parsing response", Toast.LENGTH_LONG).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Toast.makeText(Pending_order_activity.this, "Error fetching data", Toast.LENGTH_LONG).show();
                Log.e("ERROR", "custname", error);
            }
        });

        // Add the request to the Volley queue
        Volley.newRequestQueue(this).add(request);
    }

    // Helper function to get customer name based on the suggestion
    private String getCustomerNameFromSuggestion(String suggestion) {
        // Loop through the suggestions and find the corresponding name
        for (int i = 0; i < customerSuggestions.size(); i++) {
            if (customerSuggestions.get(i).contains(suggestion)) {
                return customerNames.get(i);  // Return NAMEEMPL
            }
        }
        return null;  // Return null if no matching suggestion found
    }

    private void fetchPendingOrders() {
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        // API URL
      //  String url = "http://114.143.151.6:1100/WebSalesappApi/api/reportapi/GETPENDORD?strdbnm=APLTDT";
        String url = ApiConstants.BASE_URL_6 + ApiConstants.get_pend_order + "?strdbnm=" + selectedOrgId;

        // Create a request queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // Create a JsonArrayRequest
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                // Parse the response
                parseResponses(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Handle error
                Toast.makeText(Pending_order_activity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Set the timeout and retry policy
        int socketTimeout = 600000 ;  // 5 seconds timeout
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );
        request.setRetryPolicy(retryPolicy);
        requestQueue.add(request);
    }

    private void parseResponses(JSONArray response) {
        orderCustomerList.clear();  // Clear previous data

        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject order = response.getJSONObject(i);
                String ordno = order.getString("ordno").trim();
                String custid = order.getString("custid").trim();

                // Create a new OrderCustomer object and add to the list
                OrderCustomer orderCustomer = new OrderCustomer(ordno, custid);
                orderCustomerList.add(orderCustomer);
            }

            // Notify the adapters that the data has changed
            ArrayAdapter<OrderCustomer> fromAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, orderCustomerList);
            from_order_no.setAdapter(fromAdapter);
            fromAdapter.notifyDataSetChanged();

            ArrayAdapter<OrderCustomer> toAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, orderCustomerList);
            to_order_no.setAdapter(toAdapter);
            toAdapter.notifyDataSetChanged();

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(Pending_order_activity.this, "Error parsing response", Toast.LENGTH_LONG).show();
        }
    }

    private void fetchItemData() {
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Show a Toast message to inform the user that we are fetching items
        //Toast.makeText(Pending_order_activity.this, "Fetching items, please wait...", Toast.LENGTH_LONG).show();

        // Show a toast indicating that data is being fetched
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Fetching items, please wait...")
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

        // Display the grey overlay to disable the UI
       // showOverlay(true);
        disableUserInteractions();

     //   String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_ITEM_MASTER_ENDPOINT + "?strdbnm=" + selectedOrgId;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            itemList.clear();  // Clear any existing data
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject item = response.getJSONObject(i);
                                String itemNo = item.getString("ITEMNO").trim();
                                String itemName = item.getString("ITEM_NAME").trim();

                                // Add item to the list
                                itemList.add(new Pending_Item_No(itemNo, itemName));
                            }

                            // Set up the AutoCompleteTextView adapter after data is fetched
                            setupAutoCompleteAdapter();
                            enableUserInteractions();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Pending_order_activity.this, "Error parsing data", Toast.LENGTH_LONG).show();
                            enableUserInteractions();
                        } finally {
                            // Hide the overlay and re-enable the UI after fetching is complete
                            //showOverlay(false);
                            enableUserInteractions();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error gracefully
                        Toast.makeText(Pending_order_activity.this, "Error fetching data", Toast.LENGTH_LONG).show();
                        // Hide the overlay and re-enable the UI if an error occurs
                       // showOverlay(false);
                        enableUserInteractions();
                    }
                });

        // Set retry policy for the request
        RetryPolicy retryPolicy = new DefaultRetryPolicy(600000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        request.setRetryPolicy(retryPolicy);

        // Add the request to the Volley request queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }

    private void enableUserInteractions() {
        if (overlayView != null) {
            overlayView.setVisibility(View.GONE); // Hide the overlay
        }

        // Re-enable UI components like customerBox
        form_item_no.setEnabled(true);
        to_item_no.setEnabled(true);
    }

    private void disableUserInteractions() {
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


    // Helper method to show or hide the grey overlay
    private void showOverlay(boolean show) {
        LinearLayout fullLayout = findViewById(R.id.full_layout);

        if (show) {
            // Create the overlay layout if it doesn't exist
            if (overlayLayout == null) {
                overlayLayout = new FrameLayout(this);

                // Use a custom color with alpha for the dim effect
                // The color is a semi-transparent dark gray (RGBA: rgba(0, 0, 0, 0.5))
                overlayLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.black));  // Custom dim color
                overlayLayout.setAlpha(0.5f);  // Set the transparency level (0.0f is fully transparent, 1.0f is fully opaque)

                // Add the overlay layout to the fullLayout
                fullLayout.addView(overlayLayout, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
            }

            // Disable interaction with the entire layout
            setUIEnabled(false);
        } else {
            // Remove the overlay layout if it's already added
            if (overlayLayout != null) {
                fullLayout.removeView(overlayLayout);
                overlayLayout = null;
            }

            // Re-enable UI interaction
            setUIEnabled(true);
        }
    }

    // Helper method to enable or disable the UI
    private void setUIEnabled(boolean enabled) {
        // Disable or enable the entire layout's children
        LinearLayout fullLayout = findViewById(R.id.full_layout);
        setViewsEnabledRecursively(fullLayout, enabled);
    }

    // Recursively enable or disable all interactive views in the layout
    private void setViewsEnabledRecursively(View view, boolean enabled) {
        view.setEnabled(enabled);

        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                setViewsEnabledRecursively(viewGroup.getChildAt(i), enabled);
            }
        }
    }

    // Method to set up AutoCompleteTextView adapter with suggestions
    private void setupAutoCompleteAdapter() {
        List<String> suggestions = new ArrayList<>();
        for (Pending_Item_No item : itemList) {
            // Add both ITEMNO and ITEMNAME to the suggestions list
            suggestions.add(item.getItemNo() + " - " + item.getItemName());
        }

        // Create and set the ArrayAdapter for the AutoCompleteTextView
        itemAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, suggestions) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                // Display only the ITEMNO in the text box
                String suggestion = getItem(position);
                String itemNo = getItemNoFromString(suggestion);
                return super.getView(position, convertView, parent);
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                // Show both ITEMNO and ITEMNAME in the dropdown
                String suggestion = getItem(position);
                String itemNo = getItemNoFromString(suggestion);
                String itemName = getItemNameByItemNo(itemNo);
                return super.getDropDownView(position, convertView, parent);
            }
        };

        form_item_no.setAdapter(itemAdapter);
        to_item_no.setAdapter(itemAdapter);

        // Set default values in AutoCompleteTextViews
        form_item_no.setText(selectedFormItemNo, false);
        to_item_no.setText(selectedToItemNo, false);

        // Set item click listener for form_item_no
        form_item_no.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedText = parent.getItemAtPosition(position).toString().trim();
                selectedFormItemNo = getItemNoFromString(selectedText);  // Extract ITEMNO for form_item_no
                form_item_no.setText(selectedFormItemNo);  // Set only ITEMNO in the field
                String itemName = getItemNameByItemNo(selectedFormItemNo); // Fetch the corresponding ITEM_NAME
                Toast.makeText(Pending_order_activity.this, "Selected Form Item No: " + selectedFormItemNo + " - " + itemName, Toast.LENGTH_LONG).show();
            }
        });

        // Set item click listener for to_item_no
        to_item_no.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedText = parent.getItemAtPosition(position).toString().trim();
                selectedToItemNo = getItemNoFromString(selectedText);  // Extract ITEMNO for to_item_no
                to_item_no.setText(selectedToItemNo);  // Set only ITEMNO in the field
                String itemName = getItemNameByItemNo(selectedToItemNo); // Fetch the corresponding ITEM_NAME
                Toast.makeText(Pending_order_activity.this, "Selected To Item No: " + selectedToItemNo + " - " + itemName, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String getItemNoFromString(String suggestion) {
        // Extract ITEMNO from the suggestion (it's separated by ' - ')
        if (suggestion.contains(" - ")) {
            return suggestion.split(" - ")[0].trim();  // ITEMNO
        }
        return suggestion.trim();
    }

    // Helper method to get the item name by ITEMNO
    private String getItemNameByItemNo(String itemNo) {
        for (Pending_Item_No item : itemList) {
            if (item.getItemNo().equals(itemNo)) {
                return item.getItemName();  // Return the correct ITEM_NAME
            }
        }
        return "";  // Return empty if not found
    }

    @SuppressLint("RestrictedApi")
    private void fetchAndSavePdf() {
        // Show progress bar when fetching PDF
        Log.d(TAG, "Fetching PDF...");

        // Check for network connectivity
        if (!isNetworkConnected()) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_LONG).show();
            btn.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
            return;
        }

        // Check for permissions (only for devices with API 28 and below)
//        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {  // Android 9 and below
//            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
//                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
//                // Request permissions
//                ActivityCompat.requestPermissions(this, new String[]{
//                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                        Manifest.permission.READ_EXTERNAL_STORAGE
//                }, PERMISSION_REQUEST_CODE);
//                return; // Return to wait for permission result
//            }
//        }
        AutoCompleteTextView agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);

        String agntcode = agentNameAutoComplete.getText().toString().trim();
        String fitemno = form_item_no.getText().toString().trim();
        String titemno = to_item_no.getText().toString().trim();
        String forderno = from_order_no.getText().toString().trim();
        String torderno = to_order_no.getText().toString().trim();
        String fcustid = from_cust_id.getText().toString().trim();
        String tcustid = to_cust_id.getText().toString().trim();
        String fcustname = from_cust_name.getText().toString().trim();
        String tcustname = to_cust_name.getText().toString().trim();
        String selectedLocation = loc_spinner.getSelectedItem().toString().trim(); // get selected item from spinner


        // Continue with the PDF fetching and saving if permissions are granted
        RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
        int selectedRadioId = radioGroup.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedRadioId);
        String strWithDetail = selectedRadioButton.getText().toString();
    //    String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

        String urlWithParams = BASE_URL_6 + pending_order_report + "?" +
                "frmitemno=" + fitemno +
                "&toitemno=" + titemno +
                "&frmordno=" + forderno +
                "&toordno=" + torderno +
                "&frmcustnm=" + fcustname +
                "&tocustnm=" + tcustname +
                "&strloc=" + savedLocation +
                "&blamtshow=" + strWithDetail +
                "&frmcustid=" + fcustid +
                "&tocustid=" + tcustid +
                "&stragncd=" + agntcode +
                "&strcompnm=" + selectedCompanyName +
                "&strdbnm=" + selectedOrgId;

        Log.d("URL_DEBUG", "Fetching PDF with URL: " + urlWithParams);

        // Make the network request
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        ByteRequest byteRequest = new ByteRequest(Request.Method.GET, urlWithParams,
                response -> {
                    Log.d("API_RESPONSE", "PDF received, saving to storage");

                    // Save the PDF to external storage
                    File pdfFile = savePdfToStorage(response);
                    if (pdfFile != null) {
                        openPdf(pdfFile);
                        showNotification(pdfFile.getAbsolutePath());
                    }

                    // After operation is complete, show the button again and hide the progress bar
                    Log.d(TAG, "Setting btnFetchPdf visibility to VISIBLE and ProgressBar visibility to GONE");
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);    // Hide the ProgressBar
                },

                error -> {
                    // Handle error
                    handleVolleyError(error);
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                }) {

            @Override
            public RetryPolicy getRetryPolicy() {
                int socketTimeout = 600000; // 30 seconds (in milliseconds)
                int maxRetries = 3; // Retry 3 times in total (including the first attempt)
                float backoffMultiplier = 1.0f; // No backoff multiplier (no increase in time between retries)

                return new DefaultRetryPolicy(
                        socketTimeout,            // Socket timeout (in milliseconds)
                        maxRetries,               // Max retries (including the first attempt)
                        backoffMultiplier         // Backoff multiplier
                );
            }
        };

        requestQueue.add(byteRequest);
    }



    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    private void handleVolleyError(VolleyError error) {
        if (error.networkResponse != null) {
            int statusCode = error.networkResponse.statusCode;
            String errorMsg = new String(error.networkResponse.data);
            Log.e("API_ERROR", "Error Code: " + statusCode + ", Message: " + errorMsg);

            AlertDialog.Builder builde = new AlertDialog.Builder(Pending_order_activity.this);
            builde.setMessage("API_ERROR: Error Code: " + statusCode + ", Message: " + errorMsg) // Concatenate the strings properly
                    .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // Close the dialog when the user clicks OK
                            dialog.dismiss();
                        }
                    });

// Create and show the alert dialog
            AlertDialog aler = builde.create();
            aler.show();
            btn.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            // Handle specific errors
            if (statusCode == 500) {
                // Custom error message for 500 Internal Server Error
                //Toast.makeText(Outstanding_report_activity.this, "Error generating report: Load report failed (500 Internal Server Error).", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                builder.setMessage("Error generating report: Load report failed (500 Internal Server Error).") // Close the string properly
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
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
            } else {
                // Display generic error message
                // Toast.makeText(Outstanding_report_activity.this, "Error " + statusCode + ": " + errorMsg, Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                builder.setMessage("Error " + statusCode + ": " + errorMsg) // Close the string properly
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
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            }
        } else {
            Log.e("API_ERROR", "Unknown error occurred: " + error.getMessage());
            if (error instanceof TimeoutError) {
                Toast.makeText(Pending_order_activity.this, "Request timed out. Please try again.", Toast.LENGTH_LONG).show();
            } else if (error instanceof NoConnectionError) {
               // Toast.makeText(Pending_order_activity.this, "No internet connection", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                builder.setMessage("No internet connection") // Close the string properly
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
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            } else {
                // Toast.makeText(Outstanding_report_activity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                builder.setMessage("Error: " + error.getMessage()) // Close the string properly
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
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            }
        }

}

//    @SuppressLint("RestrictedApi")
//    private void clearFormFields() {
//        // Reset the EditText fields
//        customer_grp.setText("");
//        agentNameAutoComplete.setText("");
//
//        // Reset the AutoCompleteTextView for customer selection
//        cust_id_box.setText("");
//        due_days_box.setText("");
//
//        // Reset the selected customer ID
//        //selectedIdCust = null;
//
//        // Reset the radio button (optional, based on your requirement)
//        RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
//        radioGroup.clearCheck();
//
//        // Optionally reset any other fields as needed
//        Log.d(TAG, "Form fields cleared after PDF download");
//    }

    private File savePdfToStorage(byte[] pdfData) {
        File pdfFile = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // For Android 10 and above, use MediaStore to save PDF
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "Pending_Order_Report_" + System.currentTimeMillis() + ".pdf");
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/PendingOrderReports");

            Uri uri = getContentResolver().insert(MediaStore.Files.getContentUri("external"), contentValues);
            try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                if (outputStream != null) {
                    outputStream.write(pdfData);
                    // Successfully saved the PDF, show the toast on the main thread
                    runOnUiThread(() -> {
                        //Toast.makeText(this, "PDF Download successfully!", Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                        builder.setMessage("PDF Download successfully in your File Manager") // Close the string properly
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
                        btn.setVisibility(View.VISIBLE);  // Show the button again
                        progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                    });
                }
            } catch (IOException e) {
                Log.e("SAVE_PDF_ERROR", "Error saving PDF using MediaStore: " + e.getMessage());
                // Show error message on the main thread
                runOnUiThread(() -> {
                   // Toast.makeText(this, "Error saving the PDF file", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                    builder.setMessage("Error saving the PDF file") // Close the string properly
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
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                });
            }

            // Notify the system about the new file
            sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.parse(uri.toString())));

        } else {
            // For Android 9 and below, use traditional file API
            File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "LedgerReports");
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                   // Toast.makeText(this, "Failed to create directory for saving PDF", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                    builder.setMessage("Failed to create directory for saving PDF") // Close the string properly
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
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                    return null;
                }
            }

            String fileName = "Pending_Order_Report_" + System.currentTimeMillis() + ".pdf";
            pdfFile = new File(directory, fileName);

            try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
                fos.write(pdfData);
                // Successfully saved the PDF, show the toast on the main thread
                runOnUiThread(() -> {
                    //Toast.makeText(this, "PDF saved as " + fileName, Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                    builder.setMessage("PDF saved as " + fileName) // Close the string properly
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
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                });
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(pdfFile)));
            } catch (IOException e) {
                Log.e("SAVE_PDF_ERROR", "Error saving PDF: " + e.getMessage());
                AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                builder.setMessage("Error saving PDF: " + e.getMessage()) // Close the string properly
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
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                // Show error message on the main thread
                runOnUiThread(() -> {
                    //Toast.makeText(this, "Error saving the PDF file", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builders = new AlertDialog.Builder(Pending_order_activity.this);
                    builders.setMessage("Error saving the PDF file") // Close the string properly
                            .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    // Close the dialog when the user clicks OK
                                    dialog.dismiss();
                                }
                            });

// Create and show the alert dialog
                    AlertDialog alerts = builders.create();
                    alerts.show();
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                });
            }
        }

        return pdfFile;
    }

    private void openPdf(File pdfFile) {
        try {
            Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Check if an app is available to handle the Intent
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
               // Toast.makeText(this, "No app available to view PDF files.", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
                builder.setMessage("No app available to view PDF files.") // Close the string properly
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
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
            }
        } catch (ActivityNotFoundException e) {
            Log.e("OPEN_PDF_ERROR", "No application found to open PDF: " + e.getMessage());
            //Toast.makeText(this, "Unable to open the PDF file. Install a PDF viewer.", Toast.LENGTH_LONG).show();
            AlertDialog.Builder builder = new AlertDialog.Builder(Pending_order_activity.this);
            builder.setMessage("Unable to open the PDF file. Install a PDF viewer.") // Close the string properly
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
            btn.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
        } catch (Exception e) {
            Log.e("OPEN_PDF_ERROR", "Error opening PDF: " + e.getMessage());
        }
    }

    private void showNotification(String pdfFilePath) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Ledger Report Notifications", NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        // Create an Intent to open the PDF when the notification is clicked
        File pdfFile = new File(pdfFilePath);

        // Use FileProvider to get the Uri
        Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);

        // Create the intent for opening the PDF
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Grant permission to read the file

        // Create a PendingIntent for the notification
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Pending_Order_Report (PDF_Downloaded_")
                .setSmallIcon(R.drawable.download) // Replace with your own icon
                .setAutoCancel(true)
                .setContentIntent(pendingIntent) // Set the PendingIntent for the notification click action
                .build();

        // Show the notification
        notificationManager.notify(1, notification);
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
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

      //  String token = getIntent().getStringExtra("TOKEN");
       // String spid = getIntent().getStringExtra("SPID");
        //ArrayList<MenuItem> menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedOrgId);
        mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                // Permissions granted, continue with the PDF download
                fetchAndSavePdf();  // Retry fetching the PDF
            } else {
                // Permissions denied
                Toast.makeText(this, "Permission denied. Cannot save PDF.", Toast.LENGTH_LONG).show();
            }
        }
    }

}
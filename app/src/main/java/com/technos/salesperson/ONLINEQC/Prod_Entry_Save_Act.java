package com.technos.salesperson.ONLINEQC;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Activity.Main_Menu;
import com.technos.salesperson.Activity.Trial_Activity;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.Machine;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Prod_Entry_Save_Act extends AppCompatActivity {

    private AutoCompleteTextView s_wstg_uom_box,remarks_box,ewstg_uom_box,target_box,diff_box,system_wstg_box,rm_qty_box,xtra_wstg_box,uomBox,org_job_box,produced_qty_box,bal_qty_box,operator_box,heat_box,uom_box,wire_size_box,batch_no_box,mac_no_box,prod_entry_box,shift_box,process_box,job_card_box,dept_box,item_box,item_desc_box,proc_from_box;
    private TextView rm_uom_box,extended_qty_box,time_to_box, time_from_box,mac_station_box,mac_name_box,job_total,job_pend,job_produced,job_wastage,wire_descbox;
    private String selectedProdRepID;
    private EditText prod_qty_box;
    private String selectedMacID;
    private AutoCompleteTextView macNoBox;
    private TextView machineUIDText, machineDescText;
    private RequestQueue requestQueue;
    private ArrayList<Machine> machineList = new ArrayList<>();
    private ArrayAdapter<String> machineIDAdapter;
    ProgressBar progressBar_uom,progressBar,progressBar_save,progressBar_prod,wstg_progressbar;
    private View overlayView;
    private int hour, minute;
    private Button update_btn,save_btn,update_xtra_wstg_btn,uom_update_btn;
    ArrayList<MenuItem> menuItems;
    private boolean isMethodCalled = false; // Flag to track if the method is already called
    public static final String BASE_URL_8 = "http://172.16.1.106/WebSalesappApi/api/Prodentry"; // REMAINING IN ALL API
  //  public static final String BASE_URL_8 = "https://aplhome.info/WebSalesappApi/api/Prodentry"; // REMAINING IN ALL API
    String token = "-AM7eJooF5rYLhW4bqgwwOgNzvjRxZAIpjxsTQ0hrW1jDnh8N-uOomDU3XzqUnVQLeLPs32YokADtiGEzvqTIkrB_3h5LlXPiMTWmeJlL22BIDv9XbUfMmP3Tun33Ew79U6fG19eENxzJzn3ld-Q0QgfoCO7DHLdN_rjDpKNVTjPOzwHDwVPGpdit9ZHzZAubFg9pYdW9Df2eIieK1RBETeFpEx3koA954mepmcN0PoQNKDc33Y57Z9aWFeb-c3AySZlwKAF-06AZ45wSoF8mMCx6-Fmr1ww9WoAL9LUnBRCAeOGknQS4G-GGmiBJv_wyhrtUZtXRDQdWrqOjvkJ8A";

    @SuppressLint({"MissingInflatedId", "WrongViewCast", "ClickableViewAccessibility"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prod_entry_save);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        prod_entry_box = findViewById(R.id.prod_entry_box);
        shift_box = findViewById(R.id.shift_box);
        process_box = findViewById(R.id.process_box);
        job_card_box = findViewById(R.id.job_card_box);
        dept_box = findViewById(R.id.dept_box);
        item_box = findViewById(R.id.item_box);
        item_desc_box = findViewById(R.id.item_desc_box);
        proc_from_box = findViewById(R.id.proc_from_box);
        job_total = findViewById(R.id.job_total);
        job_pend = findViewById(R.id.job_pend);
        job_produced = findViewById(R.id.job_produced);
        job_wastage = findViewById(R.id.job_wastage);
        mac_no_box = findViewById(R.id.mac_no_box);
        batch_no_box = findViewById(R.id.batch_no_box);
        prod_qty_box = findViewById(R.id.prod_qty_box);
        wire_size_box = findViewById(R.id.wire_size_box);
        heat_box = findViewById(R.id.heat_box);
        uom_box = findViewById(R.id.uom_box);
        wire_descbox = findViewById(R.id.wire_descbox);
        operator_box = findViewById(R.id.operator_box);
        org_job_box = findViewById(R.id.org_job_box);
        produced_qty_box = findViewById(R.id.produced_qty_box);
        bal_qty_box = findViewById(R.id.bal_qty_box);
        extended_qty_box = findViewById(R.id.extended_qty_box);
        uomBox = findViewById(R.id.uom_box);
        mac_station_box = findViewById(R.id.mac_station_box);
        mac_name_box = findViewById(R.id.mac_name_box);
        xtra_wstg_box = findViewById(R.id.xtra_wstg_box);
        rm_qty_box = findViewById(R.id.rm_qty_box);
        system_wstg_box = findViewById(R.id.system_wstg_box);
        target_box = findViewById(R.id.target_box);
        diff_box = findViewById(R.id.diff_box);
        time_from_box = findViewById(R.id.time_from_box);
        time_to_box = findViewById(R.id.time_to_box);
        progressBar = findViewById(R.id.progressBar);
        update_btn = findViewById(R.id.update_btn);
        ewstg_uom_box = findViewById(R.id.ewstg_uom_box);
        remarks_box = findViewById(R.id.remarks_box);
        save_btn = findViewById(R.id.save_btn);
        macNoBox = findViewById(R.id.mac_no_box); // AutoCompleteTextView
        machineUIDText = findViewById(R.id.mac_station_box); // TextView for MachineUID
        machineDescText = findViewById(R.id.mac_name_box); // TextView for MachineDesc
        rm_uom_box = findViewById(R.id.rm_uom_box); // TextView for MachineDesc
        update_xtra_wstg_btn = findViewById(R.id.update_xtra_wstg_btn); // TextView for MachineDesc
        progressBar_save = findViewById(R.id.progressBar_save); // TextView for MachineDesc
        s_wstg_uom_box = findViewById(R.id.s_wstg_uom_box); // TextView for MachineDesc
        progressBar_prod = findViewById(R.id.progressBar_prod); // TextView for MachineDesc
        wstg_progressbar = findViewById(R.id.wstg_progressbar); // TextView for MachineDesc
        uom_update_btn = findViewById(R.id.uom_update_btn); // TextView for MachineDesc
        progressBar_uom = findViewById(R.id.progressBar_uom); // TextView for MachineDesc

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
      // String token = sharedPreferences.getString("TOKEN", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String spname = sharedPreferences.getString("SPNAME", null);

        // Fetch data from API

        String jobCardNo = getIntent().getStringExtra("JOB_CARD_NO");
        String process = getIntent().getStringExtra("PROCESS"); // FG

        String groupid = getIntent().getStringExtra("GRPID");
        String issdate = getIntent().getStringExtra("ISSUEDATE");
        String deptcode = getIntent().getStringExtra("DEPTID");  //TT
        String deptdesc = getIntent().getStringExtra("SELECTED_DEPARTMENT_DESC");
        String itemno = getIntent().getStringExtra("ITEM_NO");
        String itemdesc = getIntent().getStringExtra("ITEM_DESC");
        String plocdesc = getIntent().getStringExtra("PLOCDESC");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        String loc = getIntent().getStringExtra("LOCATION");
        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String deptid = getIntent().getStringExtra("DEPTID");
        String prodtypeid = getIntent().getStringExtra("PRODTYPE");

        String puom1 = getIntent().getStringExtra("PUOM");

        uom_box.setText(puom1);

        if (!"1".equals(process_no)) {
            // Disable the uom_box if process_no is not equal to "1"
            uom_box.setEnabled(false);
        } else {
            // Optionally, you can enable it if needed
            uom_box.setEnabled(true);
        }

        Log.d("PROCESS_NO", "process_no = " + process_no);

        process_box.setText(plocdesc);
        job_card_box.setText(jobCardNo);
        proc_from_box.setText(process);
        item_box.setText(itemno);
        item_desc_box.setText(itemdesc);

        prod_qty_box.setText("0.00");
        extended_qty_box.setText("0.00");
        xtra_wstg_box.setText("0.00");
        rm_qty_box.setText("0.00");
        system_wstg_box.setText("0.00");
        target_box.setText("0");
        diff_box.setText("0");
        remarks_box.setText("NA");
        rm_uom_box.setText("KGS");
        s_wstg_uom_box.setText("KGS");
        ewstg_uom_box.setText("NOS");
        // uomBox.setText("NOS");

//        time_from_box.setText("00:00");
//        time_to_box.setText("00:00");

        uom_box.setOnTouchListener((v, event) -> {
            Log.d("DEBUG_UOM", "uom_box touched");
            uom_update_btn.setVisibility(View.VISIBLE);
            return false; // IMPORTANT
        });

        xtra_wstg_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show the button when xtra_wstg_box is clicked
                update_xtra_wstg_btn.setVisibility(View.VISIBLE);
            }
        });

        fetchuom(token);
        fetchextrawstg(token);
        fetchoperatorlist(token,deptcode);

        fetchseconddtl(token,loc,deptcode,itemno,jobCardNo,prodtype,process_no);
        fetchProdentryno(token,deptcode,groupid,issdate,process);

        // TextWatcher ko add karein
//        prod_qty_box.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//                // Agar koi change hone se pehle kuch tha toh, kuch nahi karna
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
//                // Agar user ne kuch type kiya ho toh, value ko check karna
//                if (charSequence.length() > 0) {
//                    String value = charSequence.toString();
//
//                    // Agar last me .00 nahi hai, toh add karna
//                    if (!value.contains(".")) {
//                        prod_qty_box.removeTextChangedListener(this);
//                        prod_qty_box.setText(value + ".00");
//                        prod_qty_box.setSelection(prod_qty_box.getText().length());  // Cursor ko end pe le jana
//                        prod_qty_box.addTextChangedListener(this);
//                    }
//                }
//            }
//
//            @Override
//            public void afterTextChanged(android.text.Editable s) {
//
//            }
//        });

        update_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //batch_no_box.setEnabled(false);
               // prod_qty_box.setFocusable(false);

                update_btn.setVisibility(View.GONE);
                progressBar_prod.setVisibility(View.VISIBLE);

                updateprodqty(token);
            }
        });

        save_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                save_btn.setVisibility(View.GONE);
                progressBar_save.setVisibility(View.VISIBLE);

               // produpdateqtyuom(token);
                fromtotimeupdate(token);

            }
        });

        update_xtra_wstg_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                update_xtra_wstg_btn.setVisibility(View.GONE);
                wstg_progressbar.setVisibility(View.VISIBLE);

                    //produpdatsecondextrawstg(token);
                    fromtotimesecondupdate(token);

            }
        });

        uom_update_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                uom_update_btn.setVisibility(View.GONE);
                progressBar_uom.setVisibility(View.VISIBLE);

                produpdateqtySeconduom(token);

            }
        });

        Calendar calendar = Calendar.getInstance();
        hour = calendar.get(Calendar.HOUR_OF_DAY);
        minute = calendar.get(Calendar.MINUTE);

        time_from_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePickerDialog(time_from_box);
            }
        });

        // Set onClickListener for the second TextView
        time_to_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePickerDialog(time_to_box);
            }
        });

        requestQueue = Volley.newRequestQueue(this);

        // Set up AutoCompleteTextView
        macNoBox.setThreshold(1); // Show suggestions after 1 character is typed
        macNoBox.setAdapter(machineIDAdapter);

        macNoBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show the dropdown when the AutoCompleteTextView is clicked
                fetchMachine(token, itemno, wsissid, process_no, deptcode, selectedProdRepID, selectedMacID, prodtype, process,prodtypeid);

                if (machineList.isEmpty()) {
                    // Fetch machine data only if the list is empty (data not fetched yet)
                }

                macNoBox.showDropDown();
            }
        });

        batch_no_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show the dropdown when the AutoCompleteTextView is clicked
                callbatchno(token,itemno,wsissid,process_no,deptcode,selectedProdRepID,selectedMacID,prodtype);

                batch_no_box.showDropDown();
            }
        });

// Inside onCreate or your relevant method:
//        macNoBox.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> parentView, View selectedItemView, int position, long id) {
//                // Get the selected MachineID
//                String selectedMachineID = (String) parentView.getItemAtPosition(position);
//
//                // Find the corresponding Machine object using the selected MachineID
//                for (Machine machine : machineList) {
//                    if (machine.getMachineID().equals(selectedMachineID)) {
//                        // Set the corresponding MachineUID and MachineDesc in the TextViews
//                        machineUIDText.setText(machine.getMachineUID());
//                        machineDescText.setText(machine.getMachineDesc());
//                        operator_box.setText(machine.getopname());
//                        break;
//                    }
//                }
//
//                macNoBox.setEnabled(false); // Disables the AutoCompleteTextView
//                macNoBox.setFocusable(false); // Makes it non-focusable (user can't click it again)
//            }
//        });
    }

    private void fromtotimesecondupdate(String token) {
        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        // String prodtype = getIntent().getStringExtra("PRODTYPE");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String puom1 = getIntent().getStringExtra("PUOM");


        // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateTimefromto?tmfrm1=" + timefrom + "&tmto1=" + timeto;
        String url = BASE_URL_8 + "/ProdUpdateTimefromto?tmfrm1=" + timefrom + "&tmto1=" + timeto;


        Log.d("Response", "PROD from to time API_URL" + url);


        // Create the JSON body for the request
        JSONObject jsonBody = new JSONObject();
        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string
            ////////////////////////////////////////////////////////////////////////////////////


            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            //////////////////////////////////////////////////////////////////////////

            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////


            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage);

            rm_qty_box.setText(wireqty);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");

//////////////////////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduce = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");  // Default to "0" if not found
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found
            // Log the value or use it as required
            //Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduce);

            // //////////////////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences sharedPreferencesuom = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseStringuom = sharedPreferencesuom.getString("UpdateQTYUOMApiResponse", "");

            JSONObject savedResponseuom = new JSONObject(savedResponseStringuom);

            String updteprodqtyuom = savedResponseuom.optString("ProdQty", "null");
            String wreqtyuom = savedResponseuom.optString("WireQty", "null");
            String wirewastguom = savedResponseuom.optString("WireWastage", "null");
            String bwireuom = savedResponseuom.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponseuom.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponseuom.optString("CTotProduce", "0.00");  // Default to "0" if not found


            //Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduce);

            //////////////    /////       ////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);


            // st_ProdRepsubtbl1
            JSONObject st_ProdRepsubtbl1 = new JSONObject();

            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC",mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID",wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo",wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty",updteprodqtyuom != null ? updteprodqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime",timefrom);
            st_ProdRepsubtbl1.put("ToTime", timeto);
            st_ProdRepsubtbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator",oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE",venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME",vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", wreqtyuom != null ? wreqtyuom : JSONObject.NULL);
            jsonBody.put("WireWastage", (wirewastguom != null && !wirewastguom.trim().isEmpty()) ? Double.parseDouble(wirewastguom.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("BatchNo",batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno",process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY",prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("WIREDESC",wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal",btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending",cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce",totProduceuom != null ? totProduceuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd",targetprod != null ? targetprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddiff != null ? proddiff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no",line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty",bwireuom != null ? bwireuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("Lprod",lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal",corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("JPend",cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("PLOCDESC", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1",userwst != null ? userwst : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1",uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");

            // Machinetbl1
            JSONObject Machinetbl1 = new JSONObject();
            Machinetbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            Machinetbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            Machinetbl1.put("MachineDesc",mac_desc != null ? mac_desc : JSONObject.NULL);
            Machinetbl1.put("line_no", line_no != null ? line_no : JSONObject.NULL);
            Machinetbl1.put("DtofPurchase", JSONObject.NULL);
            Machinetbl1.put("DtofInstall", JSONObject.NULL);
            Machinetbl1.put("WarrantyDate", JSONObject.NULL);
            Machinetbl1.put("YearsofWarr", JSONObject.NULL);
            Machinetbl1.put("DtOfManf", JSONObject.NULL);
            Machinetbl1.put("Purchase_Value", JSONObject.NULL);
            Machinetbl1.put("DepcPercentage", JSONObject.NULL);
            Machinetbl1.put("DepcType", JSONObject.NULL);
            Machinetbl1.put("AccumulatedDepc", JSONObject.NULL);
            Machinetbl1.put("Part_No", JSONObject.NULL);
            Machinetbl1.put("VendorID", venid != null ? venid : JSONObject.NULL);
            Machinetbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            Machinetbl1.put("ServiceIndays", JSONObject.NULL);
            Machinetbl1.put("Weigth", JSONObject.NULL);
            Machinetbl1.put("UOMofW", JSONObject.NULL);
            Machinetbl1.put("SizeLength", JSONObject.NULL);
            Machinetbl1.put("SizeWidth", JSONObject.NULL);
            Machinetbl1.put("SizeHeight", JSONObject.NULL);
            Machinetbl1.put("LengthUOM", JSONObject.NULL);
            Machinetbl1.put("WidthUOM", JSONObject.NULL);
            Machinetbl1.put("HeightUOM", JSONObject.NULL);
            Machinetbl1.put("INActive", JSONObject.NULL);
            Machinetbl1.put("LocationID", JSONObject.NULL);
            Machinetbl1.put("LocDesc", JSONObject.NULL);
            Machinetbl1.put("UnitID", JSONObject.NULL);
            Machinetbl1.put("DeptID", JSONObject.NULL);
            Machinetbl1.put("DivID", JSONObject.NULL);
            Machinetbl1.put("MCateID",mcatid != null ? mcatid : JSONObject.NULL);
            Machinetbl1.put("MaxSpeed",maxsped != null ? maxsped : JSONObject.NULL);
            Machinetbl1.put("MinSpeed",minsped != null ? minsped : JSONObject.NULL);
            Machinetbl1.put("MachineSrNo", JSONObject.NULL);
            Machinetbl1.put("GroupID", JSONObject.NULL);
            Machinetbl1.put("TargetProd", trgtprod != null ? trgtprod : JSONObject.NULL);
            Machinetbl1.put("TargetHour",trgthr != null ? trgthr : JSONObject.NULL);
            Machinetbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            Machinetbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            Machinetbl1.put("SpeedPM", spedpm != null ? spedpm : JSONObject.NULL);
            Machinetbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            Machinetbl1.put("EMPNAME", oprname != null ? oprname : JSONObject.NULL);
            Machinetbl1.put("ProcessType",processtype != null ? processtype : JSONObject.NULL);
            Machinetbl1.put("IsExport", false);

            // ConvItemTbl1
            JSONObject ConvItemTbl1 = new JSONObject();
            ConvItemTbl1.put("hitem",wireid != null ? wireid : JSONObject.NULL);
            ConvItemTbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            ConvItemTbl1.put("ditem", itemno != null ? itemno : JSONObject.NULL);
            ConvItemTbl1.put("Per_Kgs",perkgs != null ? perkgs : JSONObject.NULL);
            ConvItemTbl1.put("UOM", uom != null ? uom : JSONObject.NULL);
            ConvItemTbl1.put("Org_UOM",orguom != null ? orguom : JSONObject.NULL);
            ConvItemTbl1.put("Conv_Value",conval != null ? conval : JSONObject.NULL);
            ConvItemTbl1.put("WastageVal",wstgval != null ? wstgval : JSONObject.NULL);
            ConvItemTbl1.put("Org_Value",orgvalue != null ? orgvalue : JSONObject.NULL);
            ConvItemTbl1.put("ITEMDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            ConvItemTbl1.put("Ex_In",exin != null ? exin : JSONObject.NULL);
            ConvItemTbl1.put("VENDNAME",vendname != null ? vendname : JSONObject.NULL);
            ConvItemTbl1.put("VENDORID",venid != null ? venid : JSONObject.NULL);
            ConvItemTbl1.put("detITEMDESC",itemdesc != null ? itemdesc : JSONObject.NULL);

            // Combine all data into the final JSON
            jsonBody.put("st_ProdRepsubtbl1", st_ProdRepsubtbl1);
            jsonBody.put("Machinetbl1", Machinetbl1);
            jsonBody.put("ConvItemTbl1", ConvItemTbl1);

            Log.d("RequestBody", "PROD UPDATE FROM TO TIME RESPONSE BODY" + jsonBody.toString());

            // Create the request queue
            // RequestQueue requestQueue = Volley.newRequestQueue(this);

            // Create the JSON request
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {

                            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("FullTimeFromToApiResponse", response.toString());
                            editor.apply();

                            Log.d("fromtotimeresponse", "from to time Response " + response.toString());

                            String errorMsg = response.optString("Errormsg", "");

                            if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                                // ❌ Failure
                                Log.e("API_ERROR", "Error in response from to time: " + errorMsg);
                                //Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                                builder.setTitle("API Error");
                                builder.setMessage("Error in response from to time: " + errorMsg);
                                builder.setPositiveButton("OK", null);
                                builder.show();

                                save_btn.setVisibility(View.VISIBLE);
                                progressBar_save.setVisibility(View.GONE);
                            } else {
                                // ✅ Success
                                Log.d("Response", "PROD UPDATE FROM TO TIME RESPONSE" + response.toString());
                                // Toast.makeText(Prod_Entry_Save_Act.this, "Production Update Qty updated successfully", Toast.LENGTH_SHORT).show();
                                //updatewstguom(token,uom,empid,oprname);
                                produpdatsecondextrawstg(token);

                            }
                            // Handle the response here
                            // Toast.makeText(Prod_Entry_Save_Act.this, "Response: " + response.toString(), Toast.LENGTH_LONG).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            // Handle error response
                            save_btn.setVisibility(View.VISIBLE);
                            progressBar_save.setVisibility(View.GONE);
                            Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                        }
                    }) {

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");

                    Log.d("API_HEADERS", "Authorization: Bearer " + token);
                    return headers;
                }
            };

            // Set the retry policy for the request (optional)
            jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                    700000,  // Timeout in milliseconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Add the request to the Volley request queue
            Volley.newRequestQueue(this).add(jsonObjectRequest);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void produpdateqtySeconduom(String token) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        // String prodtype = getIntent().getStringExtra("PRODTYPE");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String puom1 = getIntent().getStringExtra("PUOM");

        // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateTimefromto?tmfrm1=" + timefrom + "&tmto1=" + timeto;
        String url = BASE_URL_8 + "/ProdUpdateProduom";

        Log.d("Response", "PROD QTY UOM API_URL" + url);

        // Create the JSON body for the request
        JSONObject jsonBody = new JSONObject();
        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string

            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            //////////////////////////////////////////////////////////////////////////

            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////


            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage);

            rm_qty_box.setText(wireqty);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");


            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduce = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found// Default to "0" if not found
            // Log the value or use it as required
            //Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduce);

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);


            // st_ProdRepsubtbl1
            JSONObject st_ProdRepsubtbl1 = new JSONObject();

            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC", mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID", wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo", wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty", extended_qty != null ? extended_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime", "00:00");
            st_ProdRepsubtbl1.put("ToTime", "00:00");
            st_ProdRepsubtbl1.put("HeatNo", heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator", oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE", venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME", vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", rmqty != null ? rmqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireWastage", (wirewastg != null && !wirewastg.trim().isEmpty()) ? Double.parseDouble(wirewastg.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("BatchNo", batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno", process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY", prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("WIREDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal", btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending", cpends != null ? cpends : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce", cTotProduce != null ? cTotProduce : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd", targetprod != null ? targetprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddiff != null ? proddiff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no", line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpends != null ? cpends : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty", bwire != null ? bwire : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("Lprod", lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal", corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("JPend", cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("PLOCDESC", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1", userwst != null ? userwst : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1", uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");

            // Machinetbl1
            JSONObject Machinetbl1 = new JSONObject();
            Machinetbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            Machinetbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            Machinetbl1.put("MachineDesc", mac_desc != null ? mac_desc : JSONObject.NULL);
            Machinetbl1.put("line_no", line_no != null ? line_no : JSONObject.NULL);
            Machinetbl1.put("DtofPurchase", JSONObject.NULL);
            Machinetbl1.put("DtofInstall", JSONObject.NULL);
            Machinetbl1.put("WarrantyDate", JSONObject.NULL);
            Machinetbl1.put("YearsofWarr", JSONObject.NULL);
            Machinetbl1.put("DtOfManf", JSONObject.NULL);
            Machinetbl1.put("Purchase_Value", JSONObject.NULL);
            Machinetbl1.put("DepcPercentage", JSONObject.NULL);
            Machinetbl1.put("DepcType", JSONObject.NULL);
            Machinetbl1.put("AccumulatedDepc", JSONObject.NULL);
            Machinetbl1.put("Part_No", JSONObject.NULL);
            Machinetbl1.put("VendorID", venid != null ? venid : JSONObject.NULL);
            Machinetbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            Machinetbl1.put("ServiceIndays", JSONObject.NULL);
            Machinetbl1.put("Weigth", JSONObject.NULL);
            Machinetbl1.put("UOMofW", JSONObject.NULL);
            Machinetbl1.put("SizeLength", JSONObject.NULL);
            Machinetbl1.put("SizeWidth", JSONObject.NULL);
            Machinetbl1.put("SizeHeight", JSONObject.NULL);
            Machinetbl1.put("LengthUOM", JSONObject.NULL);
            Machinetbl1.put("WidthUOM", JSONObject.NULL);
            Machinetbl1.put("HeightUOM", JSONObject.NULL);
            Machinetbl1.put("INActive", JSONObject.NULL);
            Machinetbl1.put("LocationID", JSONObject.NULL);
            Machinetbl1.put("LocDesc", JSONObject.NULL);
            Machinetbl1.put("UnitID", JSONObject.NULL);
            Machinetbl1.put("DeptID", JSONObject.NULL);
            Machinetbl1.put("DivID", JSONObject.NULL);
            Machinetbl1.put("MCateID", mcatid != null ? mcatid : JSONObject.NULL);
            Machinetbl1.put("MaxSpeed", maxsped != null ? maxsped : JSONObject.NULL);
            Machinetbl1.put("MinSpeed", minsped != null ? minsped : JSONObject.NULL);
            Machinetbl1.put("MachineSrNo", JSONObject.NULL);
            Machinetbl1.put("GroupID", JSONObject.NULL);
            Machinetbl1.put("TargetProd", trgtprod != null ? trgtprod : JSONObject.NULL);
            Machinetbl1.put("TargetHour", trgthr != null ? trgthr : JSONObject.NULL);
            Machinetbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            Machinetbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            Machinetbl1.put("SpeedPM", spedpm != null ? spedpm : JSONObject.NULL);
            Machinetbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            Machinetbl1.put("EMPNAME", oprname != null ? oprname : JSONObject.NULL);
            Machinetbl1.put("ProcessType", processtype != null ? processtype : JSONObject.NULL);
            Machinetbl1.put("IsExport", false);

            // ConvItemTbl1
            JSONObject ConvItemTbl1 = new JSONObject();
            ConvItemTbl1.put("hitem", wireid != null ? wireid : JSONObject.NULL);
            ConvItemTbl1.put("HeatNo", heatno != null ? heatno : JSONObject.NULL);
            ConvItemTbl1.put("ditem", itemno != null ? itemno : JSONObject.NULL);
            ConvItemTbl1.put("Per_Kgs", perkgs != null ? perkgs : JSONObject.NULL);
            ConvItemTbl1.put("UOM", uom != null ? uom : JSONObject.NULL);
            ConvItemTbl1.put("Org_UOM", orguom != null ? orguom : JSONObject.NULL);
            ConvItemTbl1.put("Conv_Value", conval != null ? conval : JSONObject.NULL);
            ConvItemTbl1.put("WastageVal", wstgval != null ? wstgval : JSONObject.NULL);
            ConvItemTbl1.put("Org_Value", orgvalue != null ? orgvalue : JSONObject.NULL);
            ConvItemTbl1.put("ITEMDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            ConvItemTbl1.put("Ex_In", exin != null ? exin : JSONObject.NULL);
            ConvItemTbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            ConvItemTbl1.put("VENDORID", venid != null ? venid : JSONObject.NULL);
            ConvItemTbl1.put("detITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);

            // Combine all data into the final JSON
            jsonBody.put("st_ProdRepsubtbl1", st_ProdRepsubtbl1);
            jsonBody.put("Machinetbl1", Machinetbl1);
            jsonBody.put("ConvItemTbl1", ConvItemTbl1);

            Log.d("RequestBody", "PROD UPDATE QTY UOM REQUEST BODY" + jsonBody.toString());

            // Create the request queue
            // RequestQueue requestQueue = Volley.newRequestQueue(this);

            // Create the JSON request
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {

                            SharedPreferences sharedPreferences = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("UpdateQTYUOMApiResponse", response.toString());
                            editor.apply();

                            Log.d("updaetprodqtyresponse", "Update Prod Qty Response " + response.toString());

                            String errorMsg = response.optString("Errormsg", "");

                            if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                                // ❌ Failure
                                Log.e("API_ERROR", "Error in response from to time: " + errorMsg);
                                //Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                                builder.setTitle("API Error");
                                builder.setMessage("Error in response To Update Prod Qty UOM: " + errorMsg);
                                builder.setPositiveButton("OK", null);
                                builder.show();

                                uom_update_btn.setVisibility(View.VISIBLE);
                                progressBar_uom.setVisibility(View.GONE);

                            } else {

                                uom_update_btn.setVisibility(View.VISIBLE);
                                progressBar_uom.setVisibility(View.GONE);
                                // ✅ Success
                                Log.d("Response", "PROD Qty Update RESPONSE" + response.toString());
                                // Toast.makeText(Prod_Entry_Save_Act.this, "Production Update Qty updated successfully", Toast.LENGTH_SHORT).show();
                                updateqtyseconduom(token);
                                uom_box.setEnabled(false);
                            }
                            // Handle the response here
                            // Toast.makeText(Prod_Entry_Save_Act.this, "Response: " + response.toString(), Toast.LENGTH_LONG).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            // Handle error response
                            uom_update_btn.setVisibility(View.VISIBLE);
                            progressBar_uom.setVisibility(View.GONE);

                            Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                        }
                    }) {

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");

                    Log.d("API_HEADERS", "Authorization: Bearer " + token);
                    return headers;
                }
            };

            // Set the retry policy for the request (optional)
            jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                    700000,  // Timeout in milliseconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Add the request to the Volley request queue
            Volley.newRequestQueue(this).add(jsonObjectRequest);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

        private void updateqtyseconduom(String token) {
            SharedPreferences sharedPreferences = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("UpdateQTYUOMApiResponse", "");

            try {
                // Convert the saved response string back into a JSONObject
                JSONObject savedResponse = new JSONObject(savedResponseString);

                // Extract the value of "CTotProduce" and "CPending"

                String updteprodqtyuom = savedResponse.optString("ProdQty", "null");
                String wreqtyuom = savedResponse.optString("WireQty", "null");
                String wirewastguom = savedResponse.optString("WireWastage", "null");
                String bwireuom = savedResponse.optString("Bwireqty", "0.00");  // Default to "0" if not found
                String cpenduom = savedResponse.optString("CPending", "0.00");  // Default to "0" if not found
                String totProduceuom = savedResponse.optString("CTotProduce", "0.00");  // Default to "0" if not found

                // Log the values
                Log.d("CTotProduce", "Value of CTotProduceuom: " + updteprodqtyuom);
                Log.d("CPending", "Value of CPendinguom: " + cpenduom);
                Log.d("CPending", "Value of Ctotaluom: " + totProduceuom);

                produced_qty_box.setText(totProduceuom);  // Display CTotProduce value
                bal_qty_box.setText(cpenduom);  // Display CPending value
                rm_qty_box.setText(wreqtyuom);  // Display CPending value
                extended_qty_box.setText(updteprodqtyuom);  // Display CPending value

                try {
                    double wireWastageValue = Double.parseDouble(wirewastguom);
                    wirewastguom = String.format("%.2f", wireWastageValue); // Formats to 2 decimal places
                } catch (NumberFormatException e) {
                    // Handle the case where the value is not a valid number
                    wirewastguom = "0.00"; // Or handle it in another appropriate way
                }

                system_wstg_box.setText(wirewastguom);  // Display formatted value

                //  rm_qty_box.setText(wreqtyuom);  // Display CPending value

                //fromtotimeupdate(token);

            } catch (JSONException e) {
                e.printStackTrace();
                Log.e("JSONParseError", "Error parsing the saved JSON response");
            }
        }

    private void produpdateqtyuom(String token) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        // String prodtype = getIntent().getStringExtra("PRODTYPE");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String puom1 = getIntent().getStringExtra("PUOM");


        // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateTimefromto?tmfrm1=" + timefrom + "&tmto1=" + timeto;
        String url = BASE_URL_8 + "/ProdUpdateProduom";


        Log.d("Response", "PROD QTY UOM API_URL" + url);


        // Create the JSON body for the request
        JSONObject jsonBody = new JSONObject();
        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string
            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            //////////////////////////////////////////////////////////////////////////

            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////


            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage);

            rm_qty_box.setText(wireqty);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");


            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduce = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");  // Default to "0" if not found
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found
            // Log the value or use it as required
            //Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduce);

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);


            // st_ProdRepsubtbl1
            JSONObject st_ProdRepsubtbl1 = new JSONObject();

            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC",mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID",wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo",wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty",extended_qty != null ? extended_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime","00:00");
            st_ProdRepsubtbl1.put("ToTime", "00:00");
            st_ProdRepsubtbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator",oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE",venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME",vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", rmqty != null ? rmqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireWastage", (wirewastg != null && !wirewastg.trim().isEmpty()) ? Double.parseDouble(wirewastg.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("BatchNo",batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno",process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY",prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("WIREDESC",wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal",btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending",cpends != null ? cpends : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce",cTotProduce != null ? cTotProduce : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd",targetprod != null ? targetprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddiff != null ? proddiff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no",line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpends != null ? cpends : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty",bwire != null ? bwire : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("Lprod",lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal",corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("JPend",cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("PLOCDESC", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1",userwst != null ? userwst : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1",uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");

            // Machinetbl1
            JSONObject Machinetbl1 = new JSONObject();
            Machinetbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            Machinetbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            Machinetbl1.put("MachineDesc",mac_desc != null ? mac_desc : JSONObject.NULL);
            Machinetbl1.put("line_no", line_no != null ? line_no : JSONObject.NULL);
            Machinetbl1.put("DtofPurchase", JSONObject.NULL);
            Machinetbl1.put("DtofInstall", JSONObject.NULL);
            Machinetbl1.put("WarrantyDate", JSONObject.NULL);
            Machinetbl1.put("YearsofWarr", JSONObject.NULL);
            Machinetbl1.put("DtOfManf", JSONObject.NULL);
            Machinetbl1.put("Purchase_Value", JSONObject.NULL);
            Machinetbl1.put("DepcPercentage", JSONObject.NULL);
            Machinetbl1.put("DepcType", JSONObject.NULL);
            Machinetbl1.put("AccumulatedDepc", JSONObject.NULL);
            Machinetbl1.put("Part_No", JSONObject.NULL);
            Machinetbl1.put("VendorID", venid != null ? venid : JSONObject.NULL);
            Machinetbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            Machinetbl1.put("ServiceIndays", JSONObject.NULL);
            Machinetbl1.put("Weigth", JSONObject.NULL);
            Machinetbl1.put("UOMofW", JSONObject.NULL);
            Machinetbl1.put("SizeLength", JSONObject.NULL);
            Machinetbl1.put("SizeWidth", JSONObject.NULL);
            Machinetbl1.put("SizeHeight", JSONObject.NULL);
            Machinetbl1.put("LengthUOM", JSONObject.NULL);
            Machinetbl1.put("WidthUOM", JSONObject.NULL);
            Machinetbl1.put("HeightUOM", JSONObject.NULL);
            Machinetbl1.put("INActive", JSONObject.NULL);
            Machinetbl1.put("LocationID", JSONObject.NULL);
            Machinetbl1.put("LocDesc", JSONObject.NULL);
            Machinetbl1.put("UnitID", JSONObject.NULL);
            Machinetbl1.put("DeptID", JSONObject.NULL);
            Machinetbl1.put("DivID", JSONObject.NULL);
            Machinetbl1.put("MCateID",mcatid != null ? mcatid : JSONObject.NULL);
            Machinetbl1.put("MaxSpeed",maxsped != null ? maxsped : JSONObject.NULL);
            Machinetbl1.put("MinSpeed",minsped != null ? minsped : JSONObject.NULL);
            Machinetbl1.put("MachineSrNo", JSONObject.NULL);
            Machinetbl1.put("GroupID", JSONObject.NULL);
            Machinetbl1.put("TargetProd", trgtprod != null ? trgtprod : JSONObject.NULL);
            Machinetbl1.put("TargetHour",trgthr != null ? trgthr : JSONObject.NULL);
            Machinetbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            Machinetbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            Machinetbl1.put("SpeedPM", spedpm != null ? spedpm : JSONObject.NULL);
            Machinetbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            Machinetbl1.put("EMPNAME", oprname != null ? oprname : JSONObject.NULL);
            Machinetbl1.put("ProcessType",processtype != null ? processtype : JSONObject.NULL);
            Machinetbl1.put("IsExport", false);

            // ConvItemTbl1
            JSONObject ConvItemTbl1 = new JSONObject();
            ConvItemTbl1.put("hitem",wireid != null ? wireid : JSONObject.NULL);
            ConvItemTbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            ConvItemTbl1.put("ditem", itemno != null ? itemno : JSONObject.NULL);
            ConvItemTbl1.put("Per_Kgs",perkgs != null ? perkgs : JSONObject.NULL);
            ConvItemTbl1.put("UOM", uom != null ? uom : JSONObject.NULL);
            ConvItemTbl1.put("Org_UOM",orguom != null ? orguom : JSONObject.NULL);
            ConvItemTbl1.put("Conv_Value",conval != null ? conval : JSONObject.NULL);
            ConvItemTbl1.put("WastageVal",wstgval != null ? wstgval : JSONObject.NULL);
            ConvItemTbl1.put("Org_Value",orgvalue != null ? orgvalue : JSONObject.NULL);
            ConvItemTbl1.put("ITEMDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            ConvItemTbl1.put("Ex_In",exin != null ? exin : JSONObject.NULL);
            ConvItemTbl1.put("VENDNAME",vendname != null ? vendname : JSONObject.NULL);
            ConvItemTbl1.put("VENDORID",venid != null ? venid : JSONObject.NULL);
            ConvItemTbl1.put("detITEMDESC",itemdesc != null ? itemdesc : JSONObject.NULL);

            // Combine all data into the final JSON
            jsonBody.put("st_ProdRepsubtbl1", st_ProdRepsubtbl1);
            jsonBody.put("Machinetbl1", Machinetbl1);
            jsonBody.put("ConvItemTbl1", ConvItemTbl1);

            Log.d("RequestBody", "PROD UPDATE QTY UOM REQUEST BODY" + jsonBody.toString());

            // Create the request queue
            // RequestQueue requestQueue = Volley.newRequestQueue(this);

            // Create the JSON request
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {

                            SharedPreferences sharedPreferences = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("UpdateQTYUOMApiResponse", response.toString());
                            editor.apply();

                            Log.d("updaetprodqtyresponse", "Update Prod Qty Response " + response.toString());

                            String errorMsg = response.optString("Errormsg", "");

                            if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                                // ❌ Failure
                                Log.e("API_ERROR", "Error in response from to time: " + errorMsg);
                                //Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                                builder.setTitle("API Error");
                                builder.setMessage("Error in response To Update Prod Qty UOM: " + errorMsg);
                                builder.setPositiveButton("OK", null);
                                builder.show();

//                                uom_update_btn.setVisibility(View.VISIBLE);
//                                progressBar_uom.setVisibility(View.GONE);

                            } else {

//                                uom_update_btn.setVisibility(View.VISIBLE);
//                                progressBar_uom.setVisibility(View.GONE);
                                // ✅ Success
                                Log.d("Response", "PROD Qty Update RESPONSE" + response.toString());
                                // Toast.makeText(Prod_Entry_Save_Act.this, "Production Update Qty updated successfully", Toast.LENGTH_SHORT).show();
                                updateqtyuom(token);
                                //uom_box.setEnabled(false);
                            }
                            // Handle the response here
                            // Toast.makeText(Prod_Entry_Save_Act.this, "Response: " + response.toString(), Toast.LENGTH_LONG).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            // Handle error response
//                            uom_update_btn.setVisibility(View.VISIBLE);
//                            progressBar_uom.setVisibility(View.GONE);

                            Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                        }
                    }) {

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");

                    Log.d("API_HEADERS", "Authorization: Bearer " + token);
                    return headers;
                }
            };

            // Set the retry policy for the request (optional)
            jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                    700000,  // Timeout in milliseconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Add the request to the Volley request queue
            Volley.newRequestQueue(this).add(jsonObjectRequest);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateqtyuom(String token) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
        String savedResponseString = sharedPreferences.getString("UpdateQTYUOMApiResponse", "");

        try {
            // Convert the saved response string back into a JSONObject
            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce" and "CPending"

            String updteprodqtyuom = savedResponse.optString("ProdQty", "null");
            String wreqtyuom = savedResponse.optString("WireQty", "null");
            String wirewastguom = savedResponse.optString("WireWastage", "null");
            String bwireuom = savedResponse.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponse.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponse.optString("CTotProduce", "0.00");  // Default to "0" if not found

            // Log the values
            Log.d("CTotProduce", "Value of CTotProduceuom: " + updteprodqtyuom);
            Log.d("CPending", "Value of CPendinguom: " + cpenduom);
            Log.d("CPending", "Value of Ctotaluom: " + totProduceuom);

            produced_qty_box.setText(totProduceuom);  // Display CTotProduce value
            bal_qty_box.setText(cpenduom);  // Display CPending value
            rm_qty_box.setText(wreqtyuom);  // Display CPending value
            extended_qty_box.setText(updteprodqtyuom);  // Display CPending value
          //  rm_qty_box.setText(wreqtyuom);  // Display CPending value

            try {
                double wireWastageValue = Double.parseDouble(wirewastguom);
                wirewastguom = String.format("%.2f", wireWastageValue); // Formats to 2 decimal places
            } catch (NumberFormatException e) {
                // Handle the case where the value is not a valid number
                wirewastguom = "0.00"; // Or handle it in another appropriate way
            }

            system_wstg_box.setText(wirewastguom);  // Display formatted value

            //fromtotimeupdate(token);

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("JSONParseError", "Error parsing the saved JSON response");
        }
    }

    private void produpdatsecondextrawstg(String token) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String xtrawstg = xtra_wstg_box.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        //  String prodtype = getIntent().getStringExtra("PRODTYPE");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        String puom1 = getIntent().getStringExtra("PUOM");

        //String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateExtrawstage?tmfrm1=" + timefrom + "&tmto1=" + timeto;
        String url = BASE_URL_8 + "/ProdUpdateExtrawstage?tmfrm1=" + timefrom + "&tmto1=" + timeto;

// Your JSON body (copy from Postman body)
        JSONObject jsonBody = new JSONObject();
        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string

            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////

            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage + ", RMUOM: " + rmuom);

            rm_uom_box.setText(rmuom);
            rm_qty_box.setText(wireqty);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);

            /////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");

            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduces = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");

            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found// Default to "0" if not found

            // Log the value or use it as required
            Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduces);

            ////////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencesuom = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseStringuom = sharedPreferencesuom.getString("UpdateQTYUOMApiResponse", "");

            JSONObject savedResponseuom = new JSONObject(savedResponseStringuom);

            String updteprodqtyuom = savedResponseuom.optString("ProdQty", "null");
            String wreqtyuom = savedResponseuom.optString("WireQty", "null");
            String wirewastguom = savedResponseuom.optString("WireWastage", "null");
            String bwireuom = savedResponseuom.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponseuom.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponseuom.optString("CTotProduce", "0.00");  // Default to "0" if not found

            //////////////////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencetime = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String savedfromtoResponse = sharedPreferencetime.getString("FullTimeFromToApiResponse", null);

            JSONObject savedfromtotimeResponse = new JSONObject(savedfromtoResponse);

            String trgtprods = savedfromtotimeResponse.optString("TargetProd", "null");
            String proddifff = savedfromtotimeResponse.optString("ProdDiff", "null");

            // Put your full JSON structure here (nested JSON objects like: st_ProdRepsubtbl1, Machinetbl1, ConvItemTbl1)
            // Example:
            JSONObject st_ProdRepsubtbl1 = new JSONObject();
            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC", mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID", wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo", wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty", updteprodqtyuom != null ? updteprodqtyuom: JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime", timefrom);
            st_ProdRepsubtbl1.put("ToTime", timeto);
            st_ProdRepsubtbl1.put("HeatNo", heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator", oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE", venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME", vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", wreqtyuom != null ? wreqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireWastage", (wirewastguom != null && !wirewastguom.trim().isEmpty()) ? Double.parseDouble(wirewastguom.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("BatchNo", batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno", process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes.trim() : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY", prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom.trim() : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("WIREDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal", btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce", totProduceuom != null ? totProduceuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd", trgtprods != null ? trgtprods : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddifff != null ? proddifff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no", line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty", bwireuom != null ? bwireuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("Lprod", lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal", corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("JPend", cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("PLOCDESC", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1", xtrawstg != null ? xtrawstg : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1", uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");


            JSONObject Machinetbl1 = new JSONObject();
            Machinetbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            Machinetbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            Machinetbl1.put("MachineDesc", mac_desc != null ? mac_desc : JSONObject.NULL);
            Machinetbl1.put("line_no", line_no != null ? line_no : JSONObject.NULL);
            Machinetbl1.put("DtofPurchase", JSONObject.NULL);
            Machinetbl1.put("DtofInstall", JSONObject.NULL);
            Machinetbl1.put("WarrantyDate", JSONObject.NULL);
            Machinetbl1.put("YearsofWarr", JSONObject.NULL);
            Machinetbl1.put("DtOfManf", JSONObject.NULL);
            Machinetbl1.put("Purchase_Value", JSONObject.NULL);
            Machinetbl1.put("DepcPercentage", JSONObject.NULL);
            Machinetbl1.put("DepcType", JSONObject.NULL);
            Machinetbl1.put("AccumulatedDepc", JSONObject.NULL);
            Machinetbl1.put("Part_No", JSONObject.NULL);
            Machinetbl1.put("VendorID", venid != null ? venid : JSONObject.NULL);
            Machinetbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            Machinetbl1.put("ServiceIndays", JSONObject.NULL);
            Machinetbl1.put("Weigth", JSONObject.NULL);
            Machinetbl1.put("UOMofW", JSONObject.NULL);
            Machinetbl1.put("SizeLength", JSONObject.NULL);
            Machinetbl1.put("SizeWidth", JSONObject.NULL);
            Machinetbl1.put("SizeHeight", JSONObject.NULL);
            Machinetbl1.put("LengthUOM", JSONObject.NULL);
            Machinetbl1.put("WidthUOM", JSONObject.NULL);
            Machinetbl1.put("HeightUOM", JSONObject.NULL);
            Machinetbl1.put("INActive", JSONObject.NULL);
            Machinetbl1.put("LocationID", JSONObject.NULL);
            Machinetbl1.put("LocDesc", JSONObject.NULL);
            Machinetbl1.put("UnitID", JSONObject.NULL);
            Machinetbl1.put("DeptID", JSONObject.NULL);
            Machinetbl1.put("DivID", JSONObject.NULL);
            Machinetbl1.put("MCateID", mcatid != null ? mcatid : JSONObject.NULL);
            Machinetbl1.put("MaxSpeed", maxsped != null ? maxsped : JSONObject.NULL);
            Machinetbl1.put("MinSpeed", minsped != null ? minsped : JSONObject.NULL);
            Machinetbl1.put("MachineSrNo", JSONObject.NULL);
            Machinetbl1.put("GroupID", JSONObject.NULL);
            Machinetbl1.put("TargetProd", trgtprod != null ? trgtprod : JSONObject.NULL);
            Machinetbl1.put("TargetHour", trgthr != null ? trgthr : JSONObject.NULL);
            Machinetbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            Machinetbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            Machinetbl1.put("SpeedPM", spedpm != null ? spedpm : JSONObject.NULL);
            Machinetbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            Machinetbl1.put("EMPNAME", oprname != null ? oprname : JSONObject.NULL);
            Machinetbl1.put("ProcessType", processtype != null ? processtype : JSONObject.NULL);
            Machinetbl1.put("IsExport", false);

            JSONObject ConvItemTbl1 = new JSONObject();
            ConvItemTbl1.put("hitem", wireid != null ? wireid : JSONObject.NULL);
            ConvItemTbl1.put("HeatNo", heatno != null ? heatno : JSONObject.NULL);
            ConvItemTbl1.put("ditem", itemno != null ? itemno : JSONObject.NULL);
            ConvItemTbl1.put("Per_Kgs", perkgs != null ? perkgs : JSONObject.NULL);
            ConvItemTbl1.put("UOM", uom != null ? uom : JSONObject.NULL);
            ConvItemTbl1.put("Org_UOM", orguom != null ? orguom : JSONObject.NULL);
            ConvItemTbl1.put("Conv_Value", conval != null ? conval : JSONObject.NULL);
            ConvItemTbl1.put("WastageVal", wstgval != null ? wstgval : JSONObject.NULL);
            ConvItemTbl1.put("Org_Value", orgvalue != null ? orgvalue : JSONObject.NULL);
            ConvItemTbl1.put("ITEMDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            ConvItemTbl1.put("Ex_In", exin != null ? exin : JSONObject.NULL);
            ConvItemTbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            ConvItemTbl1.put("VENDORID", venid != null ? venid : JSONObject.NULL);
            ConvItemTbl1.put("detITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);

            // Combine all data into the final JSON
            jsonBody.put("st_ProdRepsubtbl1", st_ProdRepsubtbl1);
            jsonBody.put("Machinetbl1", Machinetbl1);
            jsonBody.put("ConvItemTbl1", ConvItemTbl1);

            Log.d("RequestBody", "Last PROD Extra Wstg RESPONSE BODY" + jsonBody.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("FullUpdatxtrawstgApiResponse", response.toString());
                        editor.apply();

                        String errorMsg = response.optString("Errormsg", "");

                        if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                            // ❌ Failure
                            Log.e("API_ERROR", "Error in response update xtra wstg: " + errorMsg);
                            // Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                            builder.setTitle("API Error");
                            builder.setMessage("Error in response update xtra wstg: " + errorMsg);
                            builder.setPositiveButton("OK", null);
                            builder.show();

                            update_xtra_wstg_btn.setVisibility(View.VISIBLE);
                            wstg_progressbar.setVisibility(View.GONE);

                        } else {
                            // ✅ Success
                            Log.d("API_SUCCESS", "Response OK");
                            //  Toast.makeText(Prod_Entry_Save_Act.this, "Production update Extra Wstg successfully", Toast.LENGTH_SHORT).show();
                            savesecondxtrawstgResponseToSharedPreferences(response, token);
                            //finaladdprodentry(token);


                        }

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error response
                        Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                        save_btn.setVisibility(View.VISIBLE);
                        progressBar_save.setVisibility(View.GONE);
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Set the retry policy for the request (optional)
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }

    private void savesecondxtrawstgResponseToSharedPreferences(JSONObject response, String token) {
        try {
            // Convert JSONObject to string
            String responseString = response.toString();

            // Get SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            // Save the response string
            editor.putString("FullUpdatxtrawstgApiResponse", responseString);
            editor.apply();  // Save the data asynchronously

            updatesecondxtrawstg(token);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updatesecondxtrawstg(String token) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        String savedResponseString = sharedPreferences.getString("FullUpdatxtrawstgApiResponse", "");

        try {
            // Convert the saved response string back into a JSONObject
            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce" and "CPending"
            String finlcpend = savedResponse.optString("CPending", "null");
            //String finaluserwstg = savedResponse.optString("UserWastage", "null");
            String finalrmqty = savedResponse.optString("WireQty", "null");

            // Log the values
            Log.d("CTotProduce", "Value of CTotProduce update xtrawstg: " + finlcpend);
            Log.d("CPending", "Value of CPending update xtrawstg: " + finalrmqty);

            bal_qty_box.setText(finlcpend);  // Display CTotProduce value
            // bal_qty_box.setText(finalrmqty);  // Display CPending value
            rm_qty_box.setText(finalrmqty);  // Display CPending value

            update_xtra_wstg_btn.setVisibility(View.VISIBLE);
            wstg_progressbar.setVisibility(View.GONE);

            // finaladdprodentry(token);

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("JSONParseError", "Error parsing the saved JSON response");
        }
    }

    private void fetchextrawstg(String token) {

        RequestQueue queue = Volley.newRequestQueue(this);

// API URL
       // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/Produomlist";
        String url = BASE_URL_8 + "/Produomlist";

// Create the GET request
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        List<String> uomList = new ArrayList<>();

                        // Parse the response and extract UOM
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject uomObj = response.getJSONObject(i);
                                String uom = uomObj.getString("UOM");
                                uomList.add(uom); // Add the UOM value to the list
                            }

                            // After fetching UOM values, populate AutoCompleteTextView
                            setupAutoCompleteTextViews(uomList);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        error.printStackTrace();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        queue.add(request);

    }

    private void setupAutoCompleteTextViews(List<String> uomList) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, uomList);
        ewstg_uom_box.setAdapter(adapter);

            // Trigger suggestion dropdown on first click
        ewstg_uom_box.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (ewstg_uom_box.getText().length() == 0) {
                        ewstg_uom_box.showDropDown();
                    }
                }
            });
    }

    private void fetchoperatorlist(String token,String deptcode) {
        RequestQueue queue = Volley.newRequestQueue(this);

// API URL
        //String url = "http://172.16.1.106/WebSalesappapi/api/Prodentry/ProdOperatorlist?deptid=TH";
        String url = BASE_URL_8 + "/ProdOperatorlist?deptid=" + deptcode;

// Create the GET request
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        List<String> operatorList = new ArrayList<>();

                        // Parse the response and extract UOM
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject oprObj = response.getJSONObject(i);
                                String opr = oprObj.getString("EMPNAME");
                                operatorList.add(opr); // Add the UOM value to the list
                            }

                            // After fetching UOM values, populate AutoCompleteTextView
                            setupAutoCompleteTextViewopr(operatorList);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        error.printStackTrace();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };


        queue.add(request);

    }
    private void setupAutoCompleteTextViewopr(List<String> uomList) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, uomList);
        operator_box.setAdapter(adapter);

        // Trigger suggestion dropdown on first click
        operator_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (operator_box.getText().length() == 0) {
                    operator_box.showDropDown();
                }
            }
        });
    }

    private void fetchseconddtl(String token,String loc,String deptcode,String itemno,String jobCardNo,String prodtype,String process_no) {
        // String url = ApiConstants.BASE_URL_6 + ApiConstants.ENTRYSECONDTHEADER + "?strloc=" + loc + "&strdept=" + deptcode + "&stritm=" + itemno + "&strjbcrd=" + jobCardNo + "&strprdtyp=" + prodtype + "&prcno=" + process_no;

        //String url = "http://172.16.1.106/WebSalesappapi/api/Prodentry/GetSelProddashdtl?strloc=P&strdept=TT&stritm=S088020520&strjbcrd=PJD/16410-01-01&strprdtyp=D&prcno=3";

        String url = BASE_URL_8 + "/GetSelProddashdtl?strloc=" + loc + "&strdept=" + deptcode + "&stritm=" + itemno + "&strjbcrd=" + jobCardNo + "&strprdtyp=" + prodtype + "&prcno=" + process_no;

        Log.d(TAG, "second header log: " + url);

        // Instantiate the RequestQueue
       // RequestQueue requestQueue = Volley.newRequestQueue(this);

        // Create a GET request to the API
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            // Get the required values from the response JSON
                            JSONObject prodEntry = response.getJSONObject("st_ProdRepsubtbl1");

                            SharedPreferences sharedPreference = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreference.edit();

                            // Save the individual parts (only their content inside the curly braces)
                            Log.d(TAG, "Saving st_ProdRepsubtbl1: " + prodEntry.toString());
                            editor.putString("st_ProdRepsubtbl1", prodEntry.toString());

                            double cOriginal = prodEntry.getDouble("COriginal");
                            double cPending = prodEntry.getDouble("CPending");
                            double cTotProduce = prodEntry.getDouble("CTotProduce");
                            double jobwastage = prodEntry.getDouble("JWastage");

                            // Display the values in TextViews
                            job_total.setText("Job Total: " + cOriginal);
                            job_pend.setText("Job Pending: " + cPending);
                            job_produced.setText("Job Produced: " + cTotProduce);
                            job_wastage.setText("Job Wastage: " + jobwastage);

                            DecimalFormat formatter = new DecimalFormat("#,###");

// Assuming cOriginal, cTotProduce, and cPending are floats or doubles
                            org_job_box.setText(formatter.format((int) cOriginal));
                            produced_qty_box.setText(formatter.format((int) cTotProduce));
                            bal_qty_box.setText(formatter.format((int) cPending));

                            // Commit the changes
                            editor.apply();

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Prod_Entry_Save_Act.this, "Error parsing JSON", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle the error
                        Toast.makeText(Prod_Entry_Save_Act.this, "Error fetching data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                // Replace token with the actual value
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Set the retry policy for the request
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }

    private void fetchProdentryno(String token, String deptcode, String groupid, String issdate, String process) {

        // String url = ApiConstants.BASE_URL_6 + ApiConstants.ENTRYFIRSTHEADER + "?strploc=" + deptcode + "&strwisudt=" + issdate + "&strgrpuid=" + groupid;

        String itemno = getIntent().getStringExtra("ITEM_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        String prodtype = getIntent().getStringExtra("PRODTYPE");

        // Define the API URL
        // String url = "http://172.16.1.106/WebSalesappapi/api/Prodentry/GETPRODENTHEADER/?strploc=TH&strwisudt=14/04/2021&strgrpuid=PU1WATHD";
        String url = BASE_URL_8 + "/GETPRODENTHEADER?strploc=" + process + "&strwisudt=" + issdate + "&strgrpuid=" + groupid;

        Log.d(TAG, "first header log: " + url);

        // Declare a map to store full JSON objects by ProdRepUID
        Map<String, JSONObject> prodRepFullDataMap = new HashMap<>();

        // Request data from API
        // Request data from API
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        // 1️⃣ Declare variables
                        ArrayList<String> prodRepUIDs = new ArrayList<>();
                        Map<String, String[]> prodRepUIDToInfoMap = new HashMap<>();
                        Map<String, JSONObject> prodRepFullDataMap = new HashMap<>();

                        // 2️⃣ Parse JSON
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject prodRep = response.getJSONObject(i);

                                String prodRepUID = prodRep.getString("ProdRepUID");
                                String shift = prodRep.getString("Shift");
                                String prodRepID = prodRep.getString("ProdRepID");
                                String macid = prodRep.getString("MachCateID");
                                String deptdesc = prodRep.getString("Deptdesc");

                                // Add ProdRepUID to list for AutoCompleteTextView
                                prodRepUIDs.add(prodRepUID);

                                // Store Shift and Deptdesc in a String array
                                prodRepUIDToInfoMap.put(prodRepUID, new String[]{shift, deptdesc});

                                // Add the full JSON object to the map
                                prodRepFullDataMap.put(prodRepUID, prodRep);

                                // Debugging the map size and content
                               // Log.d("ProdRepFullDataMap", "Size: " + prodRepFullDataMap.size());
                              //  Log.d("ProdRepFullDataMap", "Added: " + prodRepUID + " -> " + prodRep.toString());
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        // Set up AutoCompleteTextView
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(Prod_Entry_Save_Act.this,
                                android.R.layout.simple_dropdown_item_1line, prodRepUIDs);
                        prod_entry_box.setAdapter(adapter);

                        // Handle item click
                        prod_entry_box.setOnItemClickListener((parent, view, position, id) -> {

                            String selectedProdRepUID = parent.getItemAtPosition(position).toString();

                            // Shift & Deptdesc
                            String[] info = prodRepUIDToInfoMap.get(selectedProdRepUID);
                            if (info != null) {
                                shift_box.setText(info[0]);
                                dept_box.setText(info[1]);
                            }

                            try {
                                // Correct JSON object
                                JSONObject selectedObj = prodRepFullDataMap.get(selectedProdRepUID);

                                if (selectedObj == null) {
                                    Log.e("Error", "No JSON object for UID: " + selectedProdRepUID);
                                    return;
                                }

                                selectedProdRepID = selectedObj.getString("ProdRepID");
                                selectedMacID = selectedObj.getString("MachCateID");

                                Log.d("SelectedProdRepUID", selectedProdRepUID);
                                Log.d("SelectedProdRepID", selectedProdRepID);
                                Log.d("SelectedMacID", selectedMacID);

                                String wsissid = getIntent().getStringExtra("WSIssueID");
                                String prodtypeid = getIntent().getStringExtra("PRODTYPE");

                                fetchMachine(token, itemno, wsissid, process_no, deptcode,
                                        selectedProdRepID, selectedMacID, prodtype, process, prodtypeid);

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        Toast.makeText(Prod_Entry_Save_Act.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Set the retry policy for the request
        request.setRetryPolicy(new DefaultRetryPolicy(
                7000000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(request);
    }

    private void fetchMachine(String token, String itemno, String issdate, String process_no, String deptcode,
                              String selectedProdRepID, String selectedMacID, String prodtype,String process,String prodtypeid) {

        showLoadingOverlay();

        String url = BASE_URL_8 + "/ProdMachinelist?prdentitem=" + itemno + "&prdentitemwsiid=" + issdate +
                "&prdentitemprcno=" + process_no + "&prdentitemploc=" + deptcode +
                "&prdentitembtch=NA&prdrepid=" + selectedProdRepID + "&MCATID=" + selectedMacID +
                "&prodtyid=" + prodtypeid;

        Log.d(TAG, "fetching machine: " + url);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {

                        machineList.clear();

                        ArrayList<String> machineSuggestions = new ArrayList<>();
                        Map<String, String> mapOnlyID = new HashMap<>();

                        try {

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject machineObject = response.getJSONObject(i);

                                String machineID = machineObject.getString("MachineID");
                                String machineUID = machineObject.getString("MachineUID");
                                String machineDesc = machineObject.getString("MachineDesc");
                                String EMPNAME = machineObject.getString("EMPNAME");

                                // Add to list
                                machineList.add(new Machine(machineID, machineUID, machineDesc, EMPNAME));

                                // Dropdown text (ID + Desc)
                                String dropText = machineID + " - " + machineDesc;

                                machineSuggestions.add(dropText);
                                mapOnlyID.put(dropText, machineID);
                            }

                            // Adapter
                            machineIDAdapter = new ArrayAdapter<>(Prod_Entry_Save_Act.this,
                                    android.R.layout.simple_dropdown_item_1line,
                                    machineSuggestions);

                            macNoBox.setAdapter(machineIDAdapter);
                            macNoBox.showDropDown();

                            // Save response
                            SharedPreferences sharedPreference = getSharedPreferences("MachineData", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreference.edit();
                            editor.putString("MachineDataResponse", response.toString());
                            editor.apply();

                            Log.d("MachineDataResponse", "API Response = " + response.toString());

                            String wsissid = getIntent().getStringExtra("WSIssueID");

                            postmachinedtl(token,itemno, wsissid, process_no, deptcode,
                                    selectedProdRepID, selectedMacID, prodtype, process, prodtypeid);

                            // Handle select event
                            macNoBox.setOnItemClickListener((parent, view, position, id) -> {
                                String selectedText = parent.getItemAtPosition(position).toString();
                                String selectedMachineID = mapOnlyID.get(selectedText);

                                macNoBox.setText(selectedMachineID);

                                // Set other fields
                                for (Machine machine : machineList) {
                                    if (machine.getMachineID().equals(selectedMachineID)) {
                                        machineUIDText.setText(machine.getMachineUID());
                                        machineDescText.setText(machine.getMachineDesc());
                                        operator_box.setText(machine.getopname());
                                        break;
                                    }
                                }

                                macNoBox.setEnabled(false);
                                macNoBox.setFocusable(false);
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            hideLoadingOverlay();
                        }
                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                return headers;
            }
        };

        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }


    private void postmachinedtl(String token, String itemno, String issdate, String process_no, String deptcode, String selectedProdRepID, String selectedMacID, String prodtype,String process,String prodtypeid) {
       // String prodtypeid = getIntent().getStringExtra("PRODTYPE");

        // Retrieve the stored object from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("MachineData", MODE_PRIVATE);
        String storedResponseString = sharedPreferences.getString("MachineDataResponse", null);

        if (storedResponseString != null && !storedResponseString.isEmpty()) {
            try {
                // Log the stored JSON string to inspect its content
                Log.d(TAG, "Stored Response String: " + storedResponseString);

                // Parse the stored response string as JSONArray
                JSONArray machineArray = new JSONArray(storedResponseString);

                if (machineArray.length() > 0) {
                    JSONObject machineObject = machineArray.getJSONObject(0);

                    // Log the machine object to check the data
                    Log.d(TAG, "Machine Object sending: " + machineObject.toString());

                    // Prepare the request body directly with the machine data (no nested object)
                    JSONObject requestBody = machineObject; // Directly pass the machine object without wrapping in another key

                    // Add other parameters to the request body
                    // You can add additional fields here as needed, or add them in the URL if preferred

                    requestBody.put("prdentitem", itemno);
                    requestBody.put("prdentitemwsiid", issdate); // You can dynamically pass this if needed
                    requestBody.put("prdentitemprcno", process_no);
                    requestBody.put("prdentitemploc", process);
                    requestBody.put("prdentitembtch", "NA");
                    requestBody.put("prdrepid", selectedProdRepID);
                    requestBody.put("MCATID", selectedMacID); // You can pass this dynamically too
                    requestBody.put("prodtyid", prodtypeid);

//                    requestBody.put("prdentitem", "S088020520");
//                    requestBody.put("prdentitemwsiid", "26496"); // You can dynamically pass this if needed
//                    requestBody.put("prdentitemprcno", "1");
//                    requestBody.put("prdentitemploc", "FG");
//                    requestBody.put("prdentitembtch", "NA");
//                    requestBody.put("prdrepid", "20432");
//                    requestBody.put("MCATID", "2"); // You can pass this dynamically too
//                    requestBody.put("prodtyid", "1");

                    // Log the request body before sending
                    Log.d(TAG, "Request Body: " + requestBody.toString());

                    // Define the URL for the POST request

                      String url = BASE_URL_8 + "/Prodselmacndtl?prdentitem=" + itemno + "&prdentitemwsiid=" + issdate + "&prdentitemprcno=" + process_no + "&prdentitemploc=" + deptcode + "&prdentitembtch=" + "NA" + "&prdrepid=" + selectedProdRepID + "&MCATID=" + selectedMacID + "&prodtyid=" + prodtypeid;

                   // String url = "http://172.16.1.106/WebSalesappapi/api/Prodentry/Prodselmacndtl?prdentitem=S088020520&prdentitemwsiid=26496&prdentitemprcno=1&prdentitemploc=FG&prdentitembtch=NA&prdrepid=20432&MCATID=2&prodtyid=1";

                    // Create a JsonObjectRequest to make the POST request
                    JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, requestBody,
                            new Response.Listener<JSONObject>() {
                                @Override
                                public void onResponse(JSONObject response) {
                                    // Handle the response here
                                    Log.d(TAG, "POST response: " + response.toString());
                                    handlemachinePostResponse(response);
                                    callbatchno(token,itemno,issdate,process_no,deptcode,selectedProdRepID,selectedMacID,prodtype);
                                }
                            },
                            new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    // Handle error here
                                    error.printStackTrace();
                                }
                            }) {

                        @Override
                        public Map<String, String> getHeaders() throws AuthFailureError {
                            Map<String, String> headers = new HashMap<>();
                            headers.put("Authorization", "Bearer " + token);
                            headers.put("Content-Type", "application/json");
                            headers.put("Accept", "application/json");

                            Log.d("API_HEADERS", "Authorization: Bearer " + token);
                            return headers;
                        }
                    };

                    // Set the retry policy for the request (optional)
                    jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                            700000,  // Timeout in milliseconds
                            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

                    // Add the request to the Volley request queue
                    Volley.newRequestQueue(this).add(jsonObjectRequest);


                } else {
                    Log.d(TAG, "'response' array is empty or not found in stored data.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                Log.e(TAG, "Error parsing stored response or preparing POST request: " + e.getMessage());
            }
        } else {
            Log.d(TAG, "No stored response found in SharedPreferences or the stored response is empty.");
        }
    }

    private void callbatchno(String token, String itemno, String issdate, String process_no,String deptcode, String selectedProdRepID, String selectedMacID, String prodtype) {

        showLoadingOverlay(); // Custom method to disable interaction

        String url = BASE_URL_8 + "/Proditembatchqtydtl?prdentitem=" + itemno + "&prdentitemwsiid=" + issdate + "&prdentitemprcno=" + process_no;

        //String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/Proditembatchqtydtl?prdentitem=S088020520&prdentitemwsiid=26496&prdentitemprcno=3";

        Log.d(TAG, "fetching BATCH NO: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        //  Save only the first object to SharedPreferences
                        if (response.length() > 0) {
                            JSONObject singleBatchObject = response.getJSONObject(0);  // Get first object
                            String singleBatchString = singleBatchObject.toString();

                            SharedPreferences sharedPreferences = getSharedPreferences("BatchNoData", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("BatchDataResponse", singleBatchString);
                            editor.apply();

                            Log.d(TAG, "Single Batch Object Saved: " + singleBatchString);
                        }

                        //  Setup BatchNo suggestions & mapping to ProdQty
                        // Populate the map
                        Map<String, String[]> batchProdQtyMap = new HashMap<>();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject batchObject = response.getJSONObject(i);
                            String batchNo = batchObject.getString("BatchNo");
                            String prodQty = batchObject.getString("ProdQty");
                            String ogjbqty = batchObject.getString("BatchQty");
                            String prodqty = batchObject.getString("TotalProdQty");
                            String balqty = batchObject.getString("PendingQty");

                            // Store all values in a String array
                            batchProdQtyMap.put(batchNo, new String[]{prodQty, ogjbqty, prodqty, balqty});

                            Log.d("BATCH_DATA",
                                    "BatchNo = " + batchNo +
                                            " | values = [" +
                                            "0:ProdQty=" + prodQty + ", " +
                                            "1:BatchQty=" + ogjbqty + ", " +
                                            "2:TotalProdQty=" + prodqty + ", " +
                                            "3:PendingQty=" + balqty + "]");

                        }

// Create a list of batch numbers for the adapter
                        List<String> batchNumbers = new ArrayList<>(batchProdQtyMap.keySet());

// Create and attach ArrayAdapter
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                                android.R.layout.simple_dropdown_item_1line, batchNumbers);
                        batch_no_box.setAdapter(adapter);

// Optional: show dropdown immediately (for testing)
                        batch_no_box.showDropDown();

// Set item click listener
                        batch_no_box.setOnItemClickListener((parent, view, position, id) -> {
                            String selectedBatch = parent.getItemAtPosition(position).toString();
                            String[] values = batchProdQtyMap.get(selectedBatch);

                            if (values != null) {
                                prod_qty_box.setText(values[0]);
                                org_job_box.setText(values[1]);
                                produced_qty_box.setText(values[2]);
                                bal_qty_box.setText(values[3]);
                            }

                            Log.d("BATCH_SELECTED",
                                    "Selected BatchNo = " + selectedBatch +
                                            " | Setting UI fields as: " +
                                            "prod_qty_box = " + values[0] +
                                            ", org_job_box = " + values[1] +
                                            ", produced_qty_box = " + values[2] +
                                            ", bal_qty_box = " + values[3]);


                            batch_no_box.setEnabled(false);
                            batch_no_box.setFocusable(false);

                            // Call postitembatchno with selected batch number
                            postitembatchno(token, itemno, issdate, process_no, deptcode, selectedProdRepID, selectedMacID, prodtype, selectedBatch);
                        });


                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        hideLoadingOverlay(); // Re-enable UI after response
                    }
                },
                error -> {
                    error.printStackTrace();
                    // Handle error here
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Retry policy
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add request to queue
        queue.add(jsonArrayRequest);
    }

    private void showLoadingOverlay() {
        ViewGroup rootView = (ViewGroup) findViewById(android.R.id.content);

        // Create a full-screen overlay
        overlayView = new FrameLayout(this);
        overlayView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        overlayView.setBackgroundColor(0x99000000); // Semi-transparent grey

        // Add ProgressBar to center
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleLarge);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER;
        progressBar.setLayoutParams(params);

        ((FrameLayout) overlayView).addView(progressBar);

        // Add overlay to root view
        rootView.addView(overlayView);

        // Disable touch
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }


    private void hideLoadingOverlay() {
        ViewGroup rootView = (ViewGroup) findViewById(android.R.id.content);
        if (overlayView != null) {
            rootView.removeView(overlayView);
            overlayView = null;
        }

        // Enable touch
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    private void postitembatchno(String token,String itemno, String issdate, String processNo, String deptcode, String selectedProdRepID, String selectedMacID, String prodtype, String selectedBatch) {
        SharedPreferences sharedPreferences = getSharedPreferences("BatchNoData", MODE_PRIVATE);
        String storedResponseString = sharedPreferences.getString("BatchDataResponse", null);

        if (storedResponseString != null && !storedResponseString.isEmpty()) {
            try {
                // Log the stored JSON string to inspect its content
                Log.d(TAG, "Stored Response String: " + storedResponseString);

                // Parse the stored response string back to a JSONObject
                JSONObject fullResponse = new JSONObject(storedResponseString);

                // Check if we have the necessary data in the stored response
                if (fullResponse.has("ITEMNO") && fullResponse.has("BatchNo") && fullResponse.has("BatchQty")) {
                    // Extract values from the stored response
                    String itemnoFromResponse = fullResponse.getString("ITEMNO");
                    String batchNo = fullResponse.getString("BatchNo");
                    String batchQty = fullResponse.getString("BatchQty");
                    String totalProdQty = fullResponse.getString("TotalProdQty");
                    String pendingQty = fullResponse.getString("PendingQty");
                    String prodQty = fullResponse.getString("ProdQty");

                    // Log the extracted data
                    Log.d(TAG, "Extracted Batch Data: ITEMNO=" + itemnoFromResponse + ", BatchNo=" + batchNo);

                    // Prepare the request body as a JSON object (this will just contain the batch data)
                    JSONObject requestBody = new JSONObject();
                    requestBody.put("BatchNo", batchNo);
                    requestBody.put("BatchQty", batchQty);
                    requestBody.put("TotalProdQty", totalProdQty);
                    requestBody.put("PendingQty", pendingQty);
                    requestBody.put("ProdQty", prodQty);

                    // Log the request body before sending
                    Log.d(TAG, "Request Body: " + requestBody.toString());

                    // Construct the URL with query parameters
                    //String baseUrl = "http://172.16.1.106/WebSalesappapi/api/Prodentry/Prodselitembatchqty";
                    String urlWithParams = BASE_URL_8  + "/Prodselitembatchqty?prdentitem=" + itemno + "&prdentitemwsiid=" + issdate + "&prdentitemprcno=" + processNo;

                    // Log the final URL
                    Log.d(TAG, "Final URL with Params: " + urlWithParams);

                    // Create a JsonObjectRequest to make the POST request
                    JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, urlWithParams, requestBody,
                            new Response.Listener<JSONObject>() {
                                @Override
                                public void onResponse(JSONObject response) {
                                    // Handle the response here
                                    Log.d(TAG, "POST response: " + response.toString());
                                    handlebatchnoPostResponse(response,token,itemno,issdate,processNo,deptcode,prodtype,selectedBatch);

                                    String process_no = getIntent().getStringExtra("PROCESS_NO");
                                  //  callwiresize(token,itemno, issdate, processNo, deptcode, selectedProdRepID, selectedMacID, prodtype, selectedBatch);

//                                    if (!"1".equals(process_no)) {
//                                        // call this method if process_no is not equal to "1"
//                                        callwiresize(token,itemno, issdate, processNo, deptcode, selectedProdRepID, selectedMacID, prodtype, selectedBatch);
//                                    } else {
//                                        // Optionally, you can enable it if needed
//                                        callwiresizeifitsone(token,itemno, issdate, processNo, deptcode, selectedProdRepID, selectedMacID, prodtype, selectedBatch);
//                                    }
                                }
                            },
                            new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    // Handle error here
                                    error.printStackTrace();
                                }
                            }) {

                        @Override
                        public Map<String, String> getHeaders() throws AuthFailureError {
                            Map<String, String> headers = new HashMap<>();
                            headers.put("Authorization", "Bearer " + token);
                            headers.put("Content-Type", "application/json");
                            headers.put("Accept", "application/json");

                            Log.d("API_HEADERS", "Authorization: Bearer " + token);
                            return headers;
                        }
                    };

                    // Set the retry policy for the request (optional)
                    jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                            700000,  // Timeout in milliseconds
                            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

                    // Add the request to the Volley request queue
                    Volley.newRequestQueue(this).add(jsonObjectRequest);

                } else {
                    Log.d(TAG, "Required data not found in stored response.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                Log.e(TAG, "Error parsing stored response or preparing POST request: " + e.getMessage());
            }
        } else {
            Log.d(TAG, "No stored response found in SharedPreferences or the stored response is empty.");
        }
    }

    private void callwiresizeifitsone(String token,String itemno, String issdate, String processNo, String deptcode, String selectedProdRepID, String selectedMacID, String prodtype,String selectedBatch) {


        showLoadingOverlay();

        wire_size_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Show the dropdown when the AutoCompleteTextView is clicked
                callwiresizeifitsone(token,itemno, issdate, processNo, deptcode, selectedProdRepID, selectedMacID, prodtype, selectedBatch);

                wire_size_box.showDropDown();
            }
        });

        // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdWiresizedtl?prdentitem=" + itemno + "&prdentitemprcno=" + processNo;
        String url = BASE_URL_8  + "/ProdWiresizedtl?prdentitem=" + itemno + "&prdentitemprcno=" + processNo;

        Log.d(TAG, "fetching WIRE SIZE: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);

        int processNoInt = Integer.parseInt(processNo);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.length() > 0) {
                            JSONObject singleBatchObject = response.getJSONObject(0);
                            String wiresize = singleBatchObject.toString();

                            SharedPreferences sharedPreferences = getSharedPreferences("WireSize", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("WireSizeResponse", wiresize);
                            editor.apply();

                            Log.d(TAG, "Single WireSize Object Saved: " + wiresize);
                        }

                        // Create a List for storing wire size and its details
                        List<String> wiresizeList = new ArrayList<>();
                        Map<String, List<String>> wiresizeProdQtyMap = new HashMap<>();

                        // Iterate over the response and populate the map
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject batchObject = response.getJSONObject(i);
                            String wiresize = batchObject.getString("ditem");
                            String wiredesc = batchObject.getString("ITEMDESC");
                            String heatno = batchObject.getString("HeatNo");
                            String uom = batchObject.getString("UOM");

                            // Store the wire size in the list
                            wiresizeList.add(wiresize);

                            // Create a list of details for this wire size and add it to the map
                            List<String> details = new ArrayList<>();
                            details.add(wiredesc);  // Item description
                            details.add(heatno);    // Heat number
                            details.add(uom);       // Unit of measure
                            wiresizeProdQtyMap.put(wiresize, details);
                        }

                        // Set up the adapter for wire size dropdown
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, wiresizeList);
                        wire_size_box.setAdapter(adapter);


                        // When a batch number is selected
                        wire_size_box.setOnItemClickListener((parent, view, position, id) -> {
                            String selectedwiresize = parent.getItemAtPosition(position).toString();
                            List<String> selectedDetails = wiresizeProdQtyMap.get(selectedwiresize);

                            // Retrieve and display the details
                            if (selectedDetails != null) {
                                wire_descbox.setText(selectedDetails.get(0)); // wiredesc
                                heat_box.setText(selectedDetails.get(1));    // heatno
                                //uom_box.setText(selectedDetails.get(2));     // uom

                                wire_size_box.setEnabled(false);
                                wire_size_box.setFocusable(false);
                            }
                        });

                        // Conditional check based on prc value
                        if (processNoInt == 1) {
                            // If prc is 1, call the prc() method
                          //  postwiresizeprc1(token,itemno);

                            String prodtypeid = getIntent().getStringExtra("PRODTYPE");
                            String ploc = getIntent().getStringExtra("PLOCATION");

                            // If prc is not 1, call the condtml() method
                            convitmdtlMethod(token,itemno, issdate, processNo,ploc,selectedProdRepID,selectedMacID,prodtypeid,selectedBatch);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        hideLoadingOverlay(); // Re-enable UI after response
                    }
                },
                error -> {
                    error.printStackTrace();
                    // Handle error here
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // Timeout
                3,     // Retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        queue.add(jsonArrayRequest);
    }

    private void callwiresize(String token,String itemno, String issdate, String processNo, String deptcode, String selectedProdRepID, String selectedMacID, String prodtype,String selectedBatch) {


        //showLoadingOverlay();

        wire_size_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Show the dropdown when the AutoCompleteTextView is clicked
                callwiresize(token,itemno, issdate, processNo, deptcode, selectedProdRepID, selectedMacID, prodtype, selectedBatch);

                wire_size_box.showDropDown();
            }
        });


       // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdWiresizedtl?prdentitem=" + itemno + "&prdentitemprcno=" + processNo;
        String url = BASE_URL_8  + "/ProdWiresizedtl?prdentitem=" + itemno + "&prdentitemprcno=" + processNo;

        Log.d(TAG, "fetching WIRE SIZE: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);

        int processNoInt = Integer.parseInt(processNo);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.length() > 0) {
                            JSONObject singleBatchObject = response.getJSONObject(0);
                            String wiresize = singleBatchObject.toString();

                            SharedPreferences sharedPreferences = getSharedPreferences("WireSize", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("WireSizeResponse", wiresize);
                            editor.apply();

                            Log.d(TAG, "Single WireSize Object Saved: " + wiresize);
                        }

                        // Create a List for storing wire size and its details
                        List<String> wiresizeList = new ArrayList<>();
                        Map<String, List<String>> wiresizeProdQtyMap = new HashMap<>();

                        // Iterate over the response and populate the map
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject batchObject = response.getJSONObject(i);
                            String wiresize = batchObject.getString("hitem");
                            String wiredesc = batchObject.getString("ITEMDESC");
                            String heatno = batchObject.getString("HeatNo");
                            String uom = batchObject.getString("UOM");

                            // Store the wire size with heat number in the list
                            String wireSizeWithHeatNo = wiresize + " - " + heatno;
                            wiresizeList.add(wireSizeWithHeatNo);

                            Log.d(TAG, "WireSizeWithHeatNo: " + wireSizeWithHeatNo);

                            // Create a list of details for this wire size and add it to the map
                            List<String> details = new ArrayList<>();
                            details.add(wiredesc);  // Item description
                            details.add(heatno);    // Heat number
                            details.add(uom);       // Unit of measure
                            wiresizeProdQtyMap.put(wireSizeWithHeatNo, details);
                        }

                        // Set up the adapter for wire size dropdown (show both wire size and heat number)
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, wiresizeList);
                        wire_size_box.setAdapter(adapter);

                        // When a batch number is selected
                        wire_size_box.setOnItemClickListener((parent, view, position, id) -> {
                            String selectedWireSizeWithHeatNo = parent.getItemAtPosition(position).toString();

                            // Extract the wire size from the selected string
                            String selectedWireSize = selectedWireSizeWithHeatNo.split(" - ")[0];  // Only wire size part

                            // Get the corresponding details from the map
                            List<String> selectedDetails = wiresizeProdQtyMap.get(selectedWireSizeWithHeatNo);

                            // Retrieve and display the details
                            if (selectedDetails != null) {
                                wire_size_box.setText(selectedWireSize);  // Display only wire size
                                wire_descbox.setText(selectedDetails.get(0)); // wiredesc
                                heat_box.setText(selectedDetails.get(1));    // heatno
                                // uom_box.setText(selectedDetails.get(2));  // uom

                                wire_size_box.setEnabled(false);
                                wire_size_box.setFocusable(false);
                            }
                        });
                        String ploc = getIntent().getStringExtra("PLOCATION");
                        String prodtypeid = getIntent().getStringExtra("PRODTYPE");
                        String process_no = getIntent().getStringExtra("PROCESS_NO");

                        // Ensure these are not null or empty
//                        if (ploc != null && !ploc.isEmpty() && prodtypeid != null && !prodtypeid.isEmpty()) {
//                            // Call postwiresizeprc1 only after processing wire size
//                            postwiresizeprc1(token,itemno,issdate,processNo,ploc,prodtypeid,selectedBatch);
//                        } else {
//                            Log.e(TAG, "Error: Location or Product Type ID is missing.");
//                        }

                        // Conditional check based on prc value
                        if (processNoInt == 1) {
                            // If prc is 1, call the prc() method
                            postwiresizeprc1(token, itemno, issdate, processNo, ploc, prodtypeid, selectedBatch);
                        }else{
                            // If prc is not 1, call the condtml() method
                            convitmdtlMethod(token,itemno, issdate, processNo,ploc,selectedProdRepID,selectedMacID,prodtypeid,selectedBatch);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                       // hideLoadingOverlay(); // Re-enable UI after response
                    }
                },
                error -> {
                    error.printStackTrace();
                    // Handle error here
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // Timeout
                3,     // Retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        queue.add(jsonArrayRequest);
    }

    private void convitmdtlMethod(String token,String itemno, String issdate, String processNo, String deptcode, String selectedProdRepID, String selectedMacID, String prodtype, String selectedBatch) {

        String process = getIntent().getStringExtra("PROCESS"); // FG

        String url = BASE_URL_8 + "/ProdConvitmdtl?prdentitem=" + itemno + "&prdentitemwsiid=" + issdate  + "&prdentitemprcno=" + processNo  + "&prdentitemploc=" + process  + "&prdentitembtch=" + selectedBatch  + "&prdrepid=" + selectedProdRepID  + "&MCATID=" + selectedMacID  + "&prodtyid=" + prodtype;
        //String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdConvitmdtl?prdentitem=" + "S088020520" + "&prdentitemwsiid=" + "26496"  + "&prdentitemprcno=" + "3"  + "&prdentitemploc=" + "TH"  + "&prdentitembtch=" + "SC-46532"  + "&prdrepid=" + "20461"  + "&MCATID=" + "4"  + "&prodtyid=" + "4";

        Log.d(TAG, "fetching convitmdtl: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);

        // Perform the GET request
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response != null) {
                            // Extract the required parts of the response
                            JSONObject stProcessStock = response.getJSONObject("st_ProcessStock");
                            JSONObject stProdRepSubtbl1 = response.getJSONObject("st_ProdRepsubtbl1");
                            JSONObject convItemTbl1 = response.getJSONObject("ConvItemTbl1");
                            JSONArray machineTbl1 = response.getJSONArray("Machinetbl1");

                            JSONObject combinedResponse = new JSONObject();
                            combinedResponse.put("st_ProdRepsubtbl1", stProdRepSubtbl1);
                            combinedResponse.put("Machinetbl1", machineTbl1);
                            combinedResponse.put("ConvItemTbl1", convItemTbl1);

                            // Convert the combined response into a string
                            String combinedResponseString = combinedResponse.toString();

                            // Save the individual parts (only their content inside the curly braces)
                            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreference.edit();

                            // Store the object content within the curly braces

                            Log.d(TAG, "Saving combined response: " + combinedResponseString);
                            editor.putString("ProdConvitmdtlResponse", combinedResponseString);

                            // Save the individual parts (only their content inside the curly braces)
                            Log.d(TAG, "Saving st_ProcessStock: " + stProcessStock.toString());
                            editor.putString("st_ProcessStock", stProcessStock.toString());

                            Log.d(TAG, "Saving st_ProdRepsubtbl1: " + stProdRepSubtbl1.toString());
                            editor.putString("st_ProdRepsubtbl1", stProdRepSubtbl1.toString());

                            Log.d(TAG, "Saving ConvItemTbl1: " + convItemTbl1.toString());
                            editor.putString("ConvItemTbl1", convItemTbl1.toString());

                            Log.d(TAG, "Saving Machinetbl1: " + machineTbl1.toString());
                            editor.putString("Machinetbl1", machineTbl1.toString());

                            // Commit the changes
                            editor.apply();

                            Log.d(TAG, "Response Saved Successfully with curly braces content.");

                            //updateprodqty(token);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing response", e);
                    }
                },
                error -> {
                    error.printStackTrace();
                    // Handle error here
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // Timeout
                3,     // Retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        queue.add(jsonObjectRequest);
    }

    private void updateprodqty(String token) {

        String prodQty = prod_qty_box.getText().toString().trim();

        extended_qty_box.setText(prodQty);

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        //String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
//        String timefrom = time_from_box.getText().toString().trim();
//        String timeto = time_to_box.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String puom1 = getIntent().getStringExtra("PUOM");


      //  String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateProdqty";
        String url = BASE_URL_8 + "/ProdUpdateProdqty";


        Log.d("Response", "PROD UPDATE PROD QTY API_URL" + url);

        // Create the JSON body for the request
        JSONObject jsonBody = new JSONObject();
        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
                    // 1: Convert the string back into a JSONObject
                    //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
                    Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

                // 2: Convert the string back into a JSONObject
                //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
                String  venid = ConvItemTbl.optString("VENDORID",null);
                String  vendname = ConvItemTbl.optString("VENDNAME", null);
                 Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
                 // STEP 3
           // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
           // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
          //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
           // produced_qty_box.setText(jprod);

          //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
          //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
           // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
           // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string



            ////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            //////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

           // Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////

            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage + " , RMUOM: " + rmuom + " , OPUOM: " + opuom);

            rm_qty_box.setText(wireqty);
            ///////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");

            org_job_box.setText(btchqty);
             produced_qty_box.setText(totlprodqty);
            bal_qty_box.setText(pendingqty);

          //  Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage + " , RMUOM: " + rmuom + " , OPUOM: " + opuom);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");


            // st_ProdRepsubtbl1
            JSONObject st_ProdRepsubtbl1 = new JSONObject();
            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC",mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID",wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo",wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty",extended_qty != null ? extended_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime","00:00");
            st_ProdRepsubtbl1.put("ToTime", "00:00");
            st_ProdRepsubtbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator",oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE",venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME",vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", wireqty != null ? wireqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireWastage", wirewastage != null ? wirewastage : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("BatchNo",batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno",process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY",prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage",userwastage != null ? userwastage : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WIREDESC",wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal",btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending",pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce",totlprodqty != null ? totlprodqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd",targetprod != null ? targetprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddiff != null ? proddiff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no",line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pend1 != null ? pend1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty",bwire != null ? bwire : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Lwireqty",lwire != null ? lwire : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Lprod",lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal",corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JProd", ctotproduce != null ? ctotproduce : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JWastage", jwast != null ? jwast : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JPend",cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CWastage", cwast != null ? cwast : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCDESC", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1",userwst != null ? userwst : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1",uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");

            // Machinetbl1
            JSONObject Machinetbl1 = new JSONObject();
            Machinetbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            Machinetbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            Machinetbl1.put("MachineDesc",mac_desc != null ? mac_desc : JSONObject.NULL);
            Machinetbl1.put("line_no", line_no != null ? line_no : JSONObject.NULL);
            Machinetbl1.put("DtofPurchase", JSONObject.NULL);
            Machinetbl1.put("DtofInstall", JSONObject.NULL);
            Machinetbl1.put("WarrantyDate", JSONObject.NULL);
            Machinetbl1.put("YearsofWarr", JSONObject.NULL);
            Machinetbl1.put("DtOfManf", JSONObject.NULL);
            Machinetbl1.put("Purchase_Value", JSONObject.NULL);
            Machinetbl1.put("DepcPercentage", JSONObject.NULL);
            Machinetbl1.put("DepcType", JSONObject.NULL);
            Machinetbl1.put("AccumulatedDepc", JSONObject.NULL);
            Machinetbl1.put("Part_No", JSONObject.NULL);
            Machinetbl1.put("VendorID", venid != null ? venid : JSONObject.NULL);
            Machinetbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            Machinetbl1.put("ServiceIndays", JSONObject.NULL);
            Machinetbl1.put("Weigth", JSONObject.NULL);
            Machinetbl1.put("UOMofW", JSONObject.NULL);
            Machinetbl1.put("SizeLength", JSONObject.NULL);
            Machinetbl1.put("SizeWidth", JSONObject.NULL);
            Machinetbl1.put("SizeHeight", JSONObject.NULL);
            Machinetbl1.put("LengthUOM", JSONObject.NULL);
            Machinetbl1.put("WidthUOM", JSONObject.NULL);
            Machinetbl1.put("HeightUOM", JSONObject.NULL);
            Machinetbl1.put("INActive", JSONObject.NULL);
            Machinetbl1.put("LocationID", JSONObject.NULL);
            Machinetbl1.put("LocDesc", JSONObject.NULL);
            Machinetbl1.put("UnitID", JSONObject.NULL);
            Machinetbl1.put("DeptID", JSONObject.NULL);
            Machinetbl1.put("DivID", JSONObject.NULL);
            Machinetbl1.put("MCateID",mcatid != null ? mcatid : JSONObject.NULL);
            Machinetbl1.put("MaxSpeed",maxsped != null ? maxsped : JSONObject.NULL);
            Machinetbl1.put("MinSpeed",minsped != null ? minsped : JSONObject.NULL);
            Machinetbl1.put("MachineSrNo", JSONObject.NULL);
            Machinetbl1.put("GroupID", JSONObject.NULL);
            Machinetbl1.put("TargetProd", trgtprod != null ? trgtprod : JSONObject.NULL);
            Machinetbl1.put("TargetHour",trgthr != null ? trgthr : JSONObject.NULL);
            Machinetbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            Machinetbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            Machinetbl1.put("SpeedPM", spedpm != null ? spedpm : JSONObject.NULL);
            Machinetbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            Machinetbl1.put("EMPNAME", oprname != null ? oprname : JSONObject.NULL);
            Machinetbl1.put("ProcessType",processtype != null ? processtype : JSONObject.NULL);
            Machinetbl1.put("IsExport", false);

            // ConvItemTbl1
            JSONObject ConvItemTbl1 = new JSONObject();
            ConvItemTbl1.put("hitem",wireid != null ? wireid : JSONObject.NULL);
            ConvItemTbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            ConvItemTbl1.put("ditem", itemno != null ? itemno : JSONObject.NULL);
            ConvItemTbl1.put("Per_Kgs",perkgs != null ? perkgs : JSONObject.NULL);
            ConvItemTbl1.put("UOM", uom != null ? uom : JSONObject.NULL);
            ConvItemTbl1.put("Org_UOM",orguom != null ? orguom : JSONObject.NULL);
            ConvItemTbl1.put("Conv_Value",conval != null ? conval : JSONObject.NULL);
            ConvItemTbl1.put("WastageVal",wstgval != null ? wstgval : JSONObject.NULL);
            ConvItemTbl1.put("Org_Value",orgvalue != null ? orgvalue : JSONObject.NULL);
            ConvItemTbl1.put("ITEMDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            ConvItemTbl1.put("Ex_In",exin != null ? exin : JSONObject.NULL);
            ConvItemTbl1.put("VENDNAME",vendname != null ? vendname : JSONObject.NULL);
            ConvItemTbl1.put("VENDORID",venid != null ? venid : JSONObject.NULL);
            ConvItemTbl1.put("detITEMDESC",itemdesc != null ? itemdesc : JSONObject.NULL);

            // Combine all data into the final JSON
            jsonBody.put("st_ProdRepsubtbl1", st_ProdRepsubtbl1);
            jsonBody.put("Machinetbl1", Machinetbl1);
            jsonBody.put("ConvItemTbl1", ConvItemTbl1);

            Log.d("RequestBody", "PROD UPDATE QTY REQUEST BODY" + jsonBody.toString());

            // Create the request queue
           // RequestQueue requestQueue = Volley.newRequestQueue(this);

            // Create the JSON request
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {

                            String errorMsg = response.optString("Errormsg", "");

                            if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                                // ❌ Failure
                                Log.e("API_ERROR", "Error in response prod qty: " + errorMsg);
                                //Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                                builder.setTitle("API Error");
                                builder.setMessage("Error in response prod qty: " + errorMsg);
                                builder.setPositiveButton("OK", null);
                                builder.show();

                                update_btn.setVisibility(View.VISIBLE);
                                progressBar_prod.setVisibility(View.GONE);
                            } else {
                                // ✅ Success
                                Log.d("API_SUCCESS", "PROD UPDATE QTY Response Success");

                                update_btn.setVisibility(View.VISIBLE);
                                progressBar_prod.setVisibility(View.GONE);

                                saveResponseToSharedPreferences(response,token);
                               // Toast.makeText(Prod_Entry_Save_Act.this, "Production Update Qty updated successfully", Toast.LENGTH_SHORT).show();
                            }
                            //Log.d("Response", "PROD UPDATE PROD QTY RESPONSE" + response.toString());
                            //fromtotimeupdate(token);
                            // Handle the response here
                           // Toast.makeText(Prod_Entry_Save_Act.this, "Response: " + response.toString(), Toast.LENGTH_LONG).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {

                            update_btn.setVisibility(View.VISIBLE);
                            progressBar_prod.setVisibility(View.GONE);
                            // Handle error response
                            Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                        }
                    }) {

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");

                    Log.d("API_HEADERS", "Authorization: Bearer " + token);
                    return headers;
                }
            };

            // Set the retry policy for the request (optional)
            jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                    700000,  // Timeout in milliseconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Add the request to the Volley request queue
            Volley.newRequestQueue(this).add(jsonObjectRequest);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private String safeZero(String value) {
        if (value == null ||
                value.trim().isEmpty() ||
                value.equalsIgnoreCase("null")) {
            return "0";
        }
        return value;
    }

    private void saveResponseToSharedPreferences(JSONObject response,String token) {
        try {
            // Convert JSONObject to string
            String responseString = response.toString();

            // Get SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            // Save the response string
            editor.putString("PROD_UPDATE_API_RESPONSE", responseString);
            editor.apply();  // Save the data asynchronously

            updateallpend(token);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateallpend(String token) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
        String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

        try {
            // Convert the saved response string back into a JSONObject
            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce" and "CPending"
            String cTotProduce = savedResponse.optString("CTotProduce", "0.00");  // Default to "0" if not found
            String cpends = savedResponse.optString("CPending", "0.00");  // Default to "0" if not found
            String rmqty = savedResponse.optString("WireQty", "0.00");  // Default to "0" if not found

            // Log the values
            Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduce);
            Log.d("CPending", "Value of CPending: " + cpends);

            produced_qty_box.setText(cTotProduce);  // Display CTotProduce value
            bal_qty_box.setText(cpends);  // Display CPending value
            rm_qty_box.setText(rmqty);  // Display CPending value

            //fromtotimeupdate(token);
            produpdateqtyuom(token);

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("JSONParseError", "Error parsing the saved JSON response");
        }
    }

    private void fromtotimeupdate(String token) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
       // String prodtype = getIntent().getStringExtra("PRODTYPE");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String puom1 = getIntent().getStringExtra("PUOM");


        // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateTimefromto?tmfrm1=" + timefrom + "&tmto1=" + timeto;
        String url = BASE_URL_8 + "/ProdUpdateTimefromto?tmfrm1=" + timefrom + "&tmto1=" + timeto;


        Log.d("Response", "PROD from to time API_URL" + url);


        // Create the JSON body for the request
        JSONObject jsonBody = new JSONObject();
        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string

            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            //////////////////////////////////////////////////////////////////////////
            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////


            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage);

            rm_qty_box.setText(wireqty);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");

//////////////////////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
          //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduce = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");  // Default to "0" if not found
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found
            // Log the value or use it as required
           //Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduce);

            // //////////////////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences sharedPreferencesuom = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseStringuom = sharedPreferencesuom.getString("UpdateQTYUOMApiResponse", "");

            JSONObject savedResponseuom = new JSONObject(savedResponseStringuom);

            String updteprodqtyuom = savedResponseuom.optString("ProdQty", "null");
            String wreqtyuom = savedResponseuom.optString("WireQty", "null");
            String wirewastguom = savedResponseuom.optString("WireWastage", "null");
            String bwireuom = savedResponseuom.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponseuom.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponseuom.optString("CTotProduce", "0.00");  // Default to "0" if not found


            //Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduce);

 //////////////    /////       ////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);


            // st_ProdRepsubtbl1
            JSONObject st_ProdRepsubtbl1 = new JSONObject();

            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC",mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID",wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo",wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty",updteprodqtyuom != null ? updteprodqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime",timefrom);
            st_ProdRepsubtbl1.put("ToTime", timeto);
            st_ProdRepsubtbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator",oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE",venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME",vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", wreqtyuom != null ? wreqtyuom : JSONObject.NULL);
            jsonBody.put("WireWastage", (wirewastguom != null && !wirewastguom.trim().isEmpty()) ? Double.parseDouble(wirewastguom.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("BatchNo",batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno",process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY",prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("WIREDESC",wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal",btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending",cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce",totProduceuom != null ? totProduceuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd",targetprod != null ? targetprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddiff != null ? proddiff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no",line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty",bwireuom != null ? bwireuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("Lprod",lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal",corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("JPend",cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("PLOCDESC", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1",userwst != null ? userwst : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1",uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");

            // Machinetbl1
            JSONObject Machinetbl1 = new JSONObject();
            Machinetbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            Machinetbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            Machinetbl1.put("MachineDesc",mac_desc != null ? mac_desc : JSONObject.NULL);
            Machinetbl1.put("line_no", line_no != null ? line_no : JSONObject.NULL);
            Machinetbl1.put("DtofPurchase", JSONObject.NULL);
            Machinetbl1.put("DtofInstall", JSONObject.NULL);
            Machinetbl1.put("WarrantyDate", JSONObject.NULL);
            Machinetbl1.put("YearsofWarr", JSONObject.NULL);
            Machinetbl1.put("DtOfManf", JSONObject.NULL);
            Machinetbl1.put("Purchase_Value", JSONObject.NULL);
            Machinetbl1.put("DepcPercentage", JSONObject.NULL);
            Machinetbl1.put("DepcType", JSONObject.NULL);
            Machinetbl1.put("AccumulatedDepc", JSONObject.NULL);
            Machinetbl1.put("Part_No", JSONObject.NULL);
            Machinetbl1.put("VendorID", venid != null ? venid : JSONObject.NULL);
            Machinetbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            Machinetbl1.put("ServiceIndays", JSONObject.NULL);
            Machinetbl1.put("Weigth", JSONObject.NULL);
            Machinetbl1.put("UOMofW", JSONObject.NULL);
            Machinetbl1.put("SizeLength", JSONObject.NULL);
            Machinetbl1.put("SizeWidth", JSONObject.NULL);
            Machinetbl1.put("SizeHeight", JSONObject.NULL);
            Machinetbl1.put("LengthUOM", JSONObject.NULL);
            Machinetbl1.put("WidthUOM", JSONObject.NULL);
            Machinetbl1.put("HeightUOM", JSONObject.NULL);
            Machinetbl1.put("INActive", JSONObject.NULL);
            Machinetbl1.put("LocationID", JSONObject.NULL);
            Machinetbl1.put("LocDesc", JSONObject.NULL);
            Machinetbl1.put("UnitID", JSONObject.NULL);
            Machinetbl1.put("DeptID", JSONObject.NULL);
            Machinetbl1.put("DivID", JSONObject.NULL);
            Machinetbl1.put("MCateID",mcatid != null ? mcatid : JSONObject.NULL);
            Machinetbl1.put("MaxSpeed",maxsped != null ? maxsped : JSONObject.NULL);
            Machinetbl1.put("MinSpeed",minsped != null ? minsped : JSONObject.NULL);
            Machinetbl1.put("MachineSrNo", JSONObject.NULL);
            Machinetbl1.put("GroupID", JSONObject.NULL);
            Machinetbl1.put("TargetProd", trgtprod != null ? trgtprod : JSONObject.NULL);
            Machinetbl1.put("TargetHour",trgthr != null ? trgthr : JSONObject.NULL);
            Machinetbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            Machinetbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            Machinetbl1.put("SpeedPM", spedpm != null ? spedpm : JSONObject.NULL);
            Machinetbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            Machinetbl1.put("EMPNAME", oprname != null ? oprname : JSONObject.NULL);
            Machinetbl1.put("ProcessType",processtype != null ? processtype : JSONObject.NULL);
            Machinetbl1.put("IsExport", false);

            // ConvItemTbl1
            JSONObject ConvItemTbl1 = new JSONObject();
            ConvItemTbl1.put("hitem",wireid != null ? wireid : JSONObject.NULL);
            ConvItemTbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            ConvItemTbl1.put("ditem", itemno != null ? itemno : JSONObject.NULL);
            ConvItemTbl1.put("Per_Kgs",perkgs != null ? perkgs : JSONObject.NULL);
            ConvItemTbl1.put("UOM", uom != null ? uom : JSONObject.NULL);
            ConvItemTbl1.put("Org_UOM",orguom != null ? orguom : JSONObject.NULL);
            ConvItemTbl1.put("Conv_Value",conval != null ? conval : JSONObject.NULL);
            ConvItemTbl1.put("WastageVal",wstgval != null ? wstgval : JSONObject.NULL);
            ConvItemTbl1.put("Org_Value",orgvalue != null ? orgvalue : JSONObject.NULL);
            ConvItemTbl1.put("ITEMDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            ConvItemTbl1.put("Ex_In",exin != null ? exin : JSONObject.NULL);
            ConvItemTbl1.put("VENDNAME",vendname != null ? vendname : JSONObject.NULL);
            ConvItemTbl1.put("VENDORID",venid != null ? venid : JSONObject.NULL);
            ConvItemTbl1.put("detITEMDESC",itemdesc != null ? itemdesc : JSONObject.NULL);

            // Combine all data into the final JSON
            jsonBody.put("st_ProdRepsubtbl1", st_ProdRepsubtbl1);
            jsonBody.put("Machinetbl1", Machinetbl1);
            jsonBody.put("ConvItemTbl1", ConvItemTbl1);

            Log.d("RequestBody", "PROD UPDATE FROM TO TIME RESPONSE BODY" + jsonBody.toString());

            // Create the request queue
            // RequestQueue requestQueue = Volley.newRequestQueue(this);

            // Create the JSON request
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {

                            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("FullTimeFromToApiResponse", response.toString());
                            editor.apply();

                            Log.d("fromtotimeresponse", "from to time Response " + response.toString());

                            String errorMsg = response.optString("Errormsg", "");

                            if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                                // ❌ Failure
                                Log.e("API_ERROR", "Error in response from to time: " + errorMsg);
                                //Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                                builder.setTitle("API Error");
                                builder.setMessage("Error in response from to time: " + errorMsg);
                                builder.setPositiveButton("OK", null);
                                builder.show();

                                save_btn.setVisibility(View.VISIBLE);
                                progressBar_save.setVisibility(View.GONE);
                            } else {
                                // ✅ Success
                                Log.d("Response", "PROD UPDATE FROM TO TIME RESPONSE" + response.toString());
                                // Toast.makeText(Prod_Entry_Save_Act.this, "Production Update Qty updated successfully", Toast.LENGTH_SHORT).show();
                                updatewstguom(token,uom,empid,oprname);
                            }
                            // Handle the response here
                            // Toast.makeText(Prod_Entry_Save_Act.this, "Response: " + response.toString(), Toast.LENGTH_LONG).show();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            // Handle error response
                            save_btn.setVisibility(View.VISIBLE);
                            progressBar_save.setVisibility(View.GONE);
                            Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                        }
                    }) {

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");

                    Log.d("API_HEADERS", "Authorization: Bearer " + token);
                    return headers;
                }
            };

            // Set the retry policy for the request (optional)
            jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                    700000,  // Timeout in milliseconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Add the request to the Volley request queue
            Volley.newRequestQueue(this).add(jsonObjectRequest);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updatewstguom(String token, String uoms,String empids, String empnames) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
       // String prodtype = getIntent().getStringExtra("PRODTYPE");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String puom1 = getIntent().getStringExtra("PUOM");


        // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateWstgUom?struom=" + uoms;
        String url = BASE_URL_8 + "/ProdUpdateWstgUom?struom=" + uoms;
        Log.d("ProdEntry", "wstguom url: " + url);


        RequestQueue requestQueue = Volley.newRequestQueue(this);

        JSONObject st_ProdRepsubtbl1 = new JSONObject();

        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string


            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

/////////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////

            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage);

            rm_qty_box.setText(wireqty);
            ///////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);                                                                           
//            bal_qty_box.setText(pendingqty);


            /////////////////////////////////////////////////////////////////////////////


            SharedPreferences sharedPreferencesuom = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseStringuom = sharedPreferencesuom.getString("UpdateQTYUOMApiResponse", "");

            JSONObject savedResponseuom = new JSONObject(savedResponseStringuom);

            String updteprodqtyuom = savedResponseuom.optString("ProdQty", "null");
            String wreqtyuom = savedResponseuom.optString("WireQty", "null");
            String wirewastguom = savedResponseuom.optString("WireWastage", "null");
            String bwireuom = savedResponseuom.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponseuom.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponseuom.optString("CTotProduce", "0.00");  // Default to "0" if not found

            //////////////////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");

            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduces = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found
// Default to "0" if not found

            // Log the value or use it as required
            Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduces);

            SharedPreferences sharedPreferencetime = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String savedfromtoResponse = sharedPreferencetime.getString("FullTimeFromToApiResponse", null);

            JSONObject savedfromtotimeResponse = new JSONObject(savedfromtoResponse);

            String trgtprods = savedfromtotimeResponse.optString("TargetProd", "null");
            String proddifff = savedfromtotimeResponse.optString("ProdDiff", "null");

            Log.d("ProdEntry", "TargetProd: " + trgtprods + ", ProdDiff: " + proddifff);

            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC",mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID",wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo",wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty",updteprodqtyuom != null ? updteprodqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime",timefrom);
            st_ProdRepsubtbl1.put("ToTime", timeto);
            st_ProdRepsubtbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator",oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE",venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME",vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", wreqtyuom != null ? wreqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireWastage", (wirewastguom != null && !wirewastguom.trim().isEmpty()) ? Double.parseDouble(wirewastguom.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("BatchNo",batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno",process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY",prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("WIREDESC",wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal",btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending",cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce",totProduceuom != null ? totProduceuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd",trgtprods != null ? trgtprods : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddifff != null ? proddifff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no",line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty",bwireuom != null ? bwireuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("Lprod",lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal",corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("JPend",cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("PLOCDESC", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1",userwst != null ? userwst : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1",uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");

            Log.d("RequestBody", "PROD UPDATE WSTG UOM" + st_ProdRepsubtbl1.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                url,
                st_ProdRepsubtbl1,
                response -> {


                    String errorMsg = response.optString("Errormsg", "");

                    if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                        // ❌ Failure
                        Log.e("API_ERROR", "Error in response update wstg uom: " + errorMsg);
                        //Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                        builder.setTitle("API Error");
                        builder.setMessage("Error in response update wstg uom: " + errorMsg);
                        builder.setPositiveButton("OK", null);
                        builder.show();

                        save_btn.setVisibility(View.VISIBLE);
                        progressBar_save.setVisibility(View.GONE);
                    } else {
                        // ✅ Success
                        Log.d("PROD UPDATE WSTG UOM API_RESPONSE", response.toString());
                        // Toast.makeText(Prod_Entry_Save_Act.this, "Production Update Qty updated successfully", Toast.LENGTH_SHORT).show();
                        produpdateopername(token,empids,empnames);
                    }
                    // ✅ Success

                    //Toast.makeText(getApplicationContext(), "Update Success", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    // ❌ Error
                    Log.e("API_ERROR", error.toString());
                    Toast.makeText(getApplicationContext(), "Update Failed", Toast.LENGTH_SHORT).show();
                    save_btn.setVisibility(View.VISIBLE);
                    progressBar_save.setVisibility(View.GONE);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Set the retry policy for the request (optional)
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        requestQueue.add(jsonObjectRequest);
    }

    private void produpdateopername(String token, String empids, String empnames) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
       // String prodtype = getIntent().getStringExtra("PRODTYPE");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String puom1 = getIntent().getStringExtra("PUOM");


        // String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateOperator?strempuid=" + empids + "&strempnm=" + empnames;
        String url = BASE_URL_8 + "/ProdUpdateOperator?strempuid=" + empids + "&strempnm=" + empnames;


        RequestQueue requestQueue = Volley.newRequestQueue(this);

        JSONObject st_ProdRepsubtbl1 = new JSONObject();

        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string

            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);
//////////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////


            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage);
            rm_qty_box.setText(wireqty);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);

            ///////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");

            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduces = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found
// Default to "0" if not found

            // Log the value or use it as required
            Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduces);

            //////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencesuom = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseStringuom = sharedPreferencesuom.getString("UpdateQTYUOMApiResponse", "");

            JSONObject savedResponseuom = new JSONObject(savedResponseStringuom);

            String updteprodqtyuom = savedResponseuom.optString("ProdQty", "null");
            String wreqtyuom = savedResponseuom.optString("WireQty", "null");
            String wirewastguom = savedResponseuom.optString("WireWastage", "null");
            String bwireuom = savedResponseuom.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponseuom.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponseuom.optString("CTotProduce", "0.00");  // Default to "0" if not found

            //////////////////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencetime = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String savedfromtoResponse = sharedPreferencetime.getString("FullTimeFromToApiResponse", null);

            JSONObject savedfromtotimeResponse = new JSONObject(savedfromtoResponse);

            String trgtprods = savedfromtotimeResponse.optString("TargetProd", "null");
            String proddifff = savedfromtotimeResponse.optString("ProdDiff", "null");

            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC",mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID",wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo",wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty",updteprodqtyuom != null ? updteprodqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime",timefrom);
            st_ProdRepsubtbl1.put("ToTime", timeto);
            st_ProdRepsubtbl1.put("HeatNo",heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator",oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE",venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME",vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", wreqtyuom != null ? wreqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireWastage", (wirewastguom != null && !wirewastguom.trim().isEmpty()) ? Double.parseDouble(wirewastguom.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("BatchNo",batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno",process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY",prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("WIREDESC",wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal",btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending",cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce",totProduceuom != null ? totProduceuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd",trgtprods != null ? trgtprods : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddifff != null ? proddifff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no",line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty",bwireuom != null ? bwireuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("Lprod",lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal",corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("JPend",cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("PLOCDESC", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1",userwst != null ? userwst : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1",uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");

            Log.d("RequestBody", "PROD UPDATE OPERATOR REQUEST" + st_ProdRepsubtbl1.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                url,
                st_ProdRepsubtbl1,
                response -> {
                    String errorMsg = response.optString("Errormsg", "");

                    if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                        // ❌ Failure
                        Log.e("API_ERROR", "Error in response opr name: " + errorMsg);
                       // Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                        builder.setTitle("API Error");
                        builder.setMessage("Error in response opr name: " + errorMsg);
                        builder.setPositiveButton("OK", null);
                        builder.show();
                        save_btn.setVisibility(View.VISIBLE);
                        progressBar_save.setVisibility(View.GONE);
                    } else {
                        // ✅ Success
                        Log.d("PROD UPDATE OPERATOR API_RESPONSE", response.toString());
                        // Toast.makeText(Prod_Entry_Save_Act.this, "Production Update Qty updated successfully", Toast.LENGTH_SHORT).show();
                        produpdatextrawstg(token); // Call your method here
                    }
                    // ✅ Success

                    //Toast.makeText(getApplicationContext(), "Update Success", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    // ❌ Error
                    Log.e("API_ERROR", error.toString());
                    Toast.makeText(getApplicationContext(), "Update Failed", Toast.LENGTH_SHORT).show();
                    save_btn.setVisibility(View.VISIBLE);
                    progressBar_save.setVisibility(View.GONE);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Set the retry policy for the request (optional)
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        requestQueue.add(jsonObjectRequest);
    }

    private void produpdatextrawstg(String token) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String xtrawstg = xtra_wstg_box.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
        //  String prodtype = getIntent().getStringExtra("PRODTYPE");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        String puom1 = getIntent().getStringExtra("PUOM");


        //String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdUpdateExtrawstage?tmfrm1=" + timefrom + "&tmto1=" + timeto;
        String url = BASE_URL_8 + "/ProdUpdateExtrawstage?tmfrm1=" + timefrom + "&tmto1=" + timeto;


// Your JSON body (copy from Postman body)
        JSONObject jsonBody = new JSONObject();
        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

            Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string


            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            ///////////////////////////////////////////////////////////////////////////////////////
            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////

            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage + ", RMUOM: " + rmuom);

            rm_uom_box.setText(rmuom);
            rm_qty_box.setText(wireqty);

            /////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
//            String totlprodqty = batchdatares.optString("TotalProdQty", "null");
           String pendingqty = batchdatares.optString("PendingQty", "null");
//
//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);

            /////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");

            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduces = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String rmqty = savedResponse.optString("WireQty", "0.00");
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found
// Default to "0" if not found

            // Log the value or use it as required
            Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduces);

            ///////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencesuom = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseStringuom = sharedPreferencesuom.getString("UpdateQTYUOMApiResponse", "");

            JSONObject savedResponseuom = new JSONObject(savedResponseStringuom);

            String updteprodqtyuom = savedResponseuom.optString("ProdQty", "null");
            String wreqtyuom = savedResponseuom.optString("WireQty", "null");
            String wirewastguom = savedResponseuom.optString("WireWastage", "null");
            String bwireuom = savedResponseuom.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponseuom.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponseuom.optString("CTotProduce", "0.00");  // Default to "0" if not found

            //////////////////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencetime = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String savedfromtoResponse = sharedPreferencetime.getString("FullTimeFromToApiResponse", null);

            JSONObject savedfromtotimeResponse = new JSONObject(savedfromtoResponse);

            String trgtprods = savedfromtotimeResponse.optString("TargetProd", "null");
            String proddifff = savedfromtotimeResponse.optString("ProdDiff", "null");


            // Put your full JSON structure here (nested JSON objects like: st_ProdRepsubtbl1, Machinetbl1, ConvItemTbl1)
            // Example:
            JSONObject st_ProdRepsubtbl1 = new JSONObject();
            st_ProdRepsubtbl1.put("ProdRepID", selectedProdRepID);
            st_ProdRepsubtbl1.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MachineDESC", mac_desc != null ? mac_desc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueID", wsissid != null ? wsissid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WSIssueNo", wsissno != null ? wsissno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdQty", updteprodqtyuom != null ? updteprodqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PUOM", puom1 != null ? puom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("FromTime", timefrom);
            st_ProdRepsubtbl1.put("ToTime", timeto);
            st_ProdRepsubtbl1.put("HeatNo", heatno != null ? heatno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("MHeatNo", JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireID", wireid != null ? wireid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Operator", oprname != null ? oprname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDCODE", venid != null ? venid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("VDNAME", vendname != null ? vendname : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireQty", wreqtyuom != null ? wreqtyuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WireWastage", (wirewastguom != null && !wirewastguom.trim().isEmpty()) ? Double.parseDouble(wirewastguom.trim()) : JSONObject.NULL);
            st_ProdRepsubtbl1.put("WUOM", wuom != null ? wuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Remarks", remarks != null ? remarks : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("BatchNo", batchno != null ? batchno : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Processno", process_no != null ? process_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Ptype", prodtype != null ? prodtype : JSONObject.NULL);
            st_ProdRepsubtbl1.put("IsExport", false);
            st_ProdRepsubtbl1.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("FactorUOM", factoruom != null ? factoruom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("RMUOM", rmuom != null ? rmuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("OPUOM", uomboxes != null ? uomboxes.trim() : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ORGPRODQTY", prod_qty != null ? prod_qty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM", uwuom != null ? uwuom.trim() : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "UserWastage",
                    userwastage != null
                            ? userwastage
                            : (userwstgprc1 != null ? userwstgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("WIREDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Updflg", JSONObject.NULL);
            st_ProdRepsubtbl1.put("COriginal", btchqty != null ? btchqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CPending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("CTotProduce", totProduceuom != null ? totProduceuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("TargetProd", trgtprods != null ? trgtprods : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdDiff", proddifff != null ? proddifff : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdEntReasonCl", JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeID", prodtypeid != null ? prodtypeid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Iscomplete", false);
            st_ProdRepsubtbl1.put("Line_no", line_no != null ? line_no : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending", cpenduom != null ? cpenduom : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Pending1", pendingqty != null ? pendingqty : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Bwireqty", bwireuom != null ? bwireuom : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("Lprod", lprod != null ? lprod : JSONObject.NULL);
            st_ProdRepsubtbl1.put("JTotal", corg != null ? corg : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );

            st_ProdRepsubtbl1.put("JPend", cpend != null ? cpend : JSONObject.NULL);
            st_ProdRepsubtbl1.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );
            st_ProdRepsubtbl1.put("PLOCDESC", deptdesc != null ? deptdesc : JSONObject.NULL);
            st_ProdRepsubtbl1.put("PLOCATION", deptid != null ? deptid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UserWastage1", xtrawstg != null ? xtrawstg : JSONObject.NULL);
            st_ProdRepsubtbl1.put("UWUOM1", uwuom1 != null ? uwuom1 : JSONObject.NULL);
            st_ProdRepsubtbl1.put("Errormsg", "");


            JSONObject Machinetbl1 = new JSONObject();
            Machinetbl1.put("MachineID", mac_id != null ? mac_id : JSONObject.NULL);
            Machinetbl1.put("MachineUID", mac_uid != null ? mac_uid : JSONObject.NULL);
            Machinetbl1.put("MachineDesc", mac_desc != null ? mac_desc : JSONObject.NULL);
            Machinetbl1.put("line_no", line_no != null ? line_no : JSONObject.NULL);
            Machinetbl1.put("DtofPurchase", JSONObject.NULL);
            Machinetbl1.put("DtofInstall", JSONObject.NULL);
            Machinetbl1.put("WarrantyDate", JSONObject.NULL);
            Machinetbl1.put("YearsofWarr", JSONObject.NULL);
            Machinetbl1.put("DtOfManf", JSONObject.NULL);
            Machinetbl1.put("Purchase_Value", JSONObject.NULL);
            Machinetbl1.put("DepcPercentage", JSONObject.NULL);
            Machinetbl1.put("DepcType", JSONObject.NULL);
            Machinetbl1.put("AccumulatedDepc", JSONObject.NULL);
            Machinetbl1.put("Part_No", JSONObject.NULL);
            Machinetbl1.put("VendorID", venid != null ? venid : JSONObject.NULL);
            Machinetbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            Machinetbl1.put("ServiceIndays", JSONObject.NULL);
            Machinetbl1.put("Weigth", JSONObject.NULL);
            Machinetbl1.put("UOMofW", JSONObject.NULL);
            Machinetbl1.put("SizeLength", JSONObject.NULL);
            Machinetbl1.put("SizeWidth", JSONObject.NULL);
            Machinetbl1.put("SizeHeight", JSONObject.NULL);
            Machinetbl1.put("LengthUOM", JSONObject.NULL);
            Machinetbl1.put("WidthUOM", JSONObject.NULL);
            Machinetbl1.put("HeightUOM", JSONObject.NULL);
            Machinetbl1.put("INActive", JSONObject.NULL);
            Machinetbl1.put("LocationID", JSONObject.NULL);
            Machinetbl1.put("LocDesc", JSONObject.NULL);
            Machinetbl1.put("UnitID", JSONObject.NULL);
            Machinetbl1.put("DeptID", JSONObject.NULL);
            Machinetbl1.put("DivID", JSONObject.NULL);
            Machinetbl1.put("MCateID", mcatid != null ? mcatid : JSONObject.NULL);
            Machinetbl1.put("MaxSpeed", maxsped != null ? maxsped : JSONObject.NULL);
            Machinetbl1.put("MinSpeed", minsped != null ? minsped : JSONObject.NULL);
            Machinetbl1.put("MachineSrNo", JSONObject.NULL);
            Machinetbl1.put("GroupID", JSONObject.NULL);
            Machinetbl1.put("TargetProd", trgtprod != null ? trgtprod : JSONObject.NULL);
            Machinetbl1.put("TargetHour", trgthr != null ? trgthr : JSONObject.NULL);
            Machinetbl1.put("ITEMNO", itemno != null ? itemno : JSONObject.NULL);
            Machinetbl1.put("ITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);
            Machinetbl1.put("SpeedPM", spedpm != null ? spedpm : JSONObject.NULL);
            Machinetbl1.put("EMPUID", empid != null ? empid : JSONObject.NULL);
            Machinetbl1.put("EMPNAME", oprname != null ? oprname : JSONObject.NULL);
            Machinetbl1.put("ProcessType", processtype != null ? processtype : JSONObject.NULL);
            Machinetbl1.put("IsExport", false);

            JSONObject ConvItemTbl1 = new JSONObject();
            ConvItemTbl1.put("hitem", wireid != null ? wireid : JSONObject.NULL);
            ConvItemTbl1.put("HeatNo", heatno != null ? heatno : JSONObject.NULL);
            ConvItemTbl1.put("ditem", itemno != null ? itemno : JSONObject.NULL);
            ConvItemTbl1.put("Per_Kgs", perkgs != null ? perkgs : JSONObject.NULL);
            ConvItemTbl1.put("UOM", uom != null ? uom : JSONObject.NULL);
            ConvItemTbl1.put("Org_UOM", orguom != null ? orguom : JSONObject.NULL);
            ConvItemTbl1.put("Conv_Value", conval != null ? conval : JSONObject.NULL);
            ConvItemTbl1.put("WastageVal", wstgval != null ? wstgval : JSONObject.NULL);
            ConvItemTbl1.put("Org_Value", orgvalue != null ? orgvalue : JSONObject.NULL);
            ConvItemTbl1.put("ITEMDESC", wiredesc != null ? wiredesc : JSONObject.NULL);
            ConvItemTbl1.put("Ex_In", exin != null ? exin : JSONObject.NULL);
            ConvItemTbl1.put("VENDNAME", vendname != null ? vendname : JSONObject.NULL);
            ConvItemTbl1.put("VENDORID", venid != null ? venid : JSONObject.NULL);
            ConvItemTbl1.put("detITEMDESC", itemdesc != null ? itemdesc : JSONObject.NULL);

            // Combine all data into the final JSON
            jsonBody.put("st_ProdRepsubtbl1", st_ProdRepsubtbl1);
            jsonBody.put("Machinetbl1", Machinetbl1);
            jsonBody.put("ConvItemTbl1", ConvItemTbl1);

            Log.d("RequestBody", "Extra Wstg REQUEST BODY" + jsonBody.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("FullUpdatxtrawstgApiResponse", response.toString());
                        editor.apply();

                        String errorMsg = response.optString("Errormsg", "");

                        if (errorMsg != null && !errorMsg.trim().isEmpty()) {
                            // ❌ Failure
                            Log.e("API_ERROR", "Error in response update xtra wstg: " + errorMsg);
                            // Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builder = new AlertDialog.Builder(Prod_Entry_Save_Act.this);
                            builder.setTitle("API Error");
                            builder.setMessage("Error in response update xtra wstg: " + errorMsg);
                            builder.setPositiveButton("OK", null);
                            builder.show();

                            update_xtra_wstg_btn.setVisibility(View.VISIBLE);
                            wstg_progressbar.setVisibility(View.GONE);
                        } else {
                            // ✅ Success
                            Log.d("API_SUCCESS", "Response OK");
                            Log.d("API_SUCCESS", "update xtra wstg response" + response);
                            //  Toast.makeText(Prod_Entry_Save_Act.this, "Production update Extra Wstg successfully", Toast.LENGTH_SHORT).show();
                            savextrawstgResponseToSharedPreferences(response, token);
                            //finaladdprodentry(token);

                        }

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error response
                        Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                        save_btn.setVisibility(View.VISIBLE);
                        progressBar_save.setVisibility(View.GONE);
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Set the retry policy for the request (optional)
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonObjectRequest);

    }

    private void savextrawstgResponseToSharedPreferences(JSONObject response, String token) {
        try {
            // Convert JSONObject to string
            String responseString = response.toString();

            // Get SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            // Save the response string
            editor.putString("FullUpdatxtrawstgApiResponse", responseString);
            editor.apply();  // Save the data asynchronously

            updatextrawstg(token);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updatextrawstg(String token) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        String savedResponseString = sharedPreferences.getString("FullUpdatxtrawstgApiResponse", "");

        try {
            // Convert the saved response string back into a JSONObject
            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce" and "CPending"
            String finlcpend = savedResponse.optString("CPending", "null");
            //String finaluserwstg = savedResponse.optString("UserWastage", "null");
            String finalrmqty = savedResponse.optString("WireQty", "null");

            // Log the values
            Log.d("CTotProduce", "Value of CTotProduce: " + finlcpend);
            Log.d("CPending", "Value of CPending: " + finalrmqty);

            bal_qty_box.setText(finlcpend);  // Display CTotProduce value
           // bal_qty_box.setText(finalrmqty);  // Display CPending value
            rm_qty_box.setText(finalrmqty);  // Display CPending value

//            save_btn.setVisibility(View.VISIBLE);
//            progressBar_save.setVisibility(View.GONE);

            finaladdprodentry(token);

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("JSONParseError", "Error parsing the saved JSON response");
        }
    }

    private void finaladdprodentry(String token) {

        String mac_id = mac_no_box.getText().toString().trim();
        String mac_uid = mac_station_box.getText().toString().trim();
        String mac_desc = mac_name_box.getText().toString().trim();
        String itemno = item_box.getText().toString().trim();
        String itemdesc = item_desc_box.getText().toString().trim();
        String prodqty = prod_qty_box.getText().toString().trim();
        String puom = uom_box.getText().toString().trim();
        String heatno = heat_box.getText().toString().trim();
        String wireid = wire_size_box.getText().toString().trim();
        String oprname = operator_box.getText().toString().trim();
        String batchno = batch_no_box.getText().toString().trim();
        String wiredesc = wire_descbox.getText().toString().trim();
        String extended_qty = extended_qty_box.getText().toString().trim();
        String prod_qty = prod_qty_box.getText().toString().trim();
        String xtrawstg = xtra_wstg_box.getText().toString().trim();
        String timefrom = time_from_box.getText().toString().trim();
        String timeto = time_to_box.getText().toString().trim();
        String prod_entry = prod_entry_box.getText().toString().trim();
        String remark = remarks_box.getText().toString().trim();
        String process = getIntent().getStringExtra("PROCESS"); // FG
        String uomboxes = uom_box.getText().toString().trim();

        String wsissid = getIntent().getStringExtra("WSIssueID");
        String wsissno = getIntent().getStringExtra("JOB_CARD_NO");
        String process_no = getIntent().getStringExtra("PROCESS_NO");
       //    String prodtype = getIntent().getStringExtra("PRODTYPE");
        String deptid = getIntent().getStringExtra("DEPTID");
        String deptdesc = getIntent().getStringExtra("DEPTDESC");
        String prodtype = getIntent().getStringExtra("PRODTYPEUID");
        String puom1 = getIntent().getStringExtra("PUOM");


        //String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/AddProdEntry?prmprodentryno=PPE21/0325";
        String url = BASE_URL_8 + "/AddProdEntry?prmprodentryno=" + prod_entry;

        Log.d("final prod entry url","FINAL_REQUEST_URL " + url);


// Your JSON body (copy from Postman body)
        final JSONObject jsonBody = new JSONObject();

        try {

            SharedPreferences sharedPreference = getSharedPreferences("ProdConvitmdtl", MODE_PRIVATE);

            String stProdRepSubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
            JSONObject stProdRepSubtbl1;

            if (stProdRepSubtbl1String != null && !stProdRepSubtbl1String.trim().isEmpty()) {
                stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            } else {
                stProdRepSubtbl1 = new JSONObject(); // empty JSON
            }

            String ConvItemTbl1String = sharedPreference.getString("ConvItemTbl1", null);
            JSONObject ConvItemTbl;
            if (ConvItemTbl1String != null && !ConvItemTbl1String.trim().isEmpty()) {
                ConvItemTbl = new JSONObject(ConvItemTbl1String);
            } else {
                ConvItemTbl = new JSONObject(); // empty JSON
            }

           // Log.d(TAG, "Fetched ConvItemTbl1 from SharedPreferences: " + ConvItemTbl1String);

//            if (stProdRepSubtbl1String == null || ConvItemTbl1String == null) {
//                Log.e("API_ERROR", "Shared Preferences data missing.");
//                return; // Stop the process if the required data is missing
//            }
            // 1: Convert the string back into a JSONObject
            //JSONObject stProdRepSubtbl1 = new JSONObject(stProdRepSubtbl1String);
            String prodRepSub = stProdRepSubtbl1.optString("ProdRepSub", null);
            Log.d(TAG, "Extracted ProdRepSub: " + prodRepSub);
// 2️⃣ INVALID string ko null bana do (YAHAN likhna hai)
            if ("No value found".equalsIgnoreCase(prodRepSub)) {
                prodRepSub = null;
            }

            // 2: Convert the string back into a JSONObject
            //JSONObject ConvItemTbl = new JSONObject(ConvItemTbl1String);
            String  venid = ConvItemTbl.optString("VENDORID",null);
            String  vendname = ConvItemTbl.optString("VENDNAME", null);
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + venid + ", VENDNAME: " + vendname);

            if ("No value found".equalsIgnoreCase(venid)) {
                venid = null;
            }
            if ("No value found".equalsIgnoreCase(vendname)) {
                vendname = null;
            }
            // STEP 3
            // JSONObject WUOM = new JSONObject(stProdRepSubtbl1String);
            String wuom = stProdRepSubtbl1.optString("WUOM",null);
            Log.d(TAG, "Extracted WUOM: " + wuom);
            if ("No value found".equalsIgnoreCase(wuom)) {
                wuom = null;
            }
            //JSONObject REMARK = new JSONObject(stProdRepSubtbl1String);
            String remarks = stProdRepSubtbl1.optString("Remarks",null);
            Log.d(TAG, "Extracted REMARK: " + remarks);
            if ("No value found".equalsIgnoreCase(remarks)) {
                remarks = null;
            }
            //JSONObject lockstkid = new JSONObject(stProdRepSubtbl1String);
            String lockid = stProdRepSubtbl1.optString("LocStkID",null);
            Log.d(TAG, "Extracted LOCKSTKID: " + lockid);
            if ("No value found".equalsIgnoreCase(lockid)) {
                lockid = null;
            }
            // JSONObject FACTOR1 = new JSONObject(stProdRepSubtbl1String);
            String factor1 = stProdRepSubtbl1.optString("Factor1",null);
            Log.d(TAG, "Extracted FACTOR 1: " + factor1);
            if ("No value found".equalsIgnoreCase(factor1)) {
                factor1 = null;
            }
            //JSONObject FACTOR2 = new JSONObject(stProdRepSubtbl1String);
            String factor2 = stProdRepSubtbl1.optString("Factor2",null);
            Log.d(TAG, "Extracted FACTOR 2: " + factor2);
            if ("No value found".equalsIgnoreCase(factor2)) {
                factor2 = null;
            }
            //JSONObject FACTORUOM = new JSONObject(stProdRepSubtbl1String);
            String factoruom = stProdRepSubtbl1.optString("FactorUOM",null);
            Log.d(TAG, "Extracted FACTOR UOM: " + factoruom);
            if ("No value found".equalsIgnoreCase(factoruom)) {
                factoruom = null;
            }
            //JSONObject BWIRE = new JSONObject(stProdRepSubtbl1String);
            String bwire = stProdRepSubtbl1.optString("Bwireqty",null);
            Log.d(TAG, "Extracted BWIRE: " + bwire);
            if ("No value found".equalsIgnoreCase(bwire)) {
                bwire = null;
            }
            //  rm_qty_box.setText(wi);

            //JSONObject LWIRE = new JSONObject(stProdRepSubtbl1String);
            String lwire = stProdRepSubtbl1.optString("Lwireqty", null);
            Log.d(TAG, "Extracted LWIRE: " + lwire);
            if ("No value found".equalsIgnoreCase(lwire)) {
                lwire = null;
            }
            //JSONObject LPROD = new JSONObject(stProdRepSubtbl1String);
            String lprod = stProdRepSubtbl1.optString("Lprod", null);
            Log.d(TAG, "Extracted LWIRE: " + lprod);
            if ("No value found".equalsIgnoreCase(lprod)) {
                lprod = null;
            }
            //JSONObject JTOTAL = new JSONObject(stProdRepSubtbl1String);
            String jtotal = stProdRepSubtbl1.optString("JTotal",null);
            Log.d(TAG, "Extracted LWIRE: " + jtotal);
            if ("No value found".equalsIgnoreCase(jtotal)) {
                jtotal = null;
            }
            //JSONObject JPROD = new JSONObject(stProdRepSubtbl1String);
            String jprod = stProdRepSubtbl1.optString("JProd", null);
            Log.d(TAG, "Extracted LWIRE: " + jprod);
            if ("No value found".equalsIgnoreCase(jprod)) {
                jprod = null;
            }
            // produced_qty_box.setText(jprod);

            //  JSONObject JWAST = new JSONObject(stProdRepSubtbl1String);
            String jwast = stProdRepSubtbl1.optString("JWastage",null);
            Log.d(TAG, "Extracted LWIRE: " + jwast);
            if ("No value found".equalsIgnoreCase(jwast)) {
                jwast = null;
            }
            //  JSONObject JPEND = new JSONObject(stProdRepSubtbl1String);
            String jpend = stProdRepSubtbl1.optString("JPend",null);
            Log.d(TAG, "Extracted LWIRE: " + jpend);
            if ("No value found".equalsIgnoreCase(jpend)) {
                jpend = null;
            }
            // bal_qty_box.setText(jpend);

            //JSONObject CWAST = new JSONObject(stProdRepSubtbl1String);
            String cwast = stProdRepSubtbl1.optString("CWastage", null);
            Log.d(TAG, "Extracted LWIRE: " + cwast);
            if ("No value found".equalsIgnoreCase(cwast)) {
                cwast = null;
            }
            //JSONObject USERWST = new JSONObject(stProdRepSubtbl1String);
            String userwst = stProdRepSubtbl1.optString("UserWastage1",null);
            Log.d(TAG, "Extracted LWIRE: " + userwst);
            if ("No value found".equalsIgnoreCase(userwst)) {
                userwst = null;
            }
            // JSONObject UWUOM1 = new JSONObject(stProdRepSubtbl1String);
            String uwuom1 = stProdRepSubtbl1.optString("UWUOM1",null);
            Log.d(TAG, "Extracted LWIRE: " + uwuom1);
            if ("No value found".equalsIgnoreCase(uwuom1)) {
                uwuom1 = null;
            }

            String perkgs   = safeZero(ConvItemTbl.optString("Per_Kgs", null));
            String uom      = ConvItemTbl.optString("UOM", null);      // string → OK
            String orguom   = ConvItemTbl.optString("Org_UOM", null);  // string → OK
            String conval   = safeZero(ConvItemTbl.optString("Conv_Value", null));
            String wstgval  = safeZero(ConvItemTbl.optString("WastageVal", null));
            String orgvalue = safeZero(ConvItemTbl.optString("Org_Value", null));
            String exin     = ConvItemTbl.optString("Ex_In", null);    // string

            ////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences machine_post = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            String machine_postString = machine_post.getString("st_ProdRepsubtbl1", null);

            JSONObject machine_postsubtbl1 = new JSONObject(machine_postString);
            String prodrepsub = machine_postsubtbl1.optString("ProdRepSub", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + prodrepsub);

            /////////////////////////////////////////////////////////////////
            SharedPreferences wiresizeprc1_post = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            String wiresizeprc1String = wiresizeprc1_post.getString("WireSizePostResponse", null);

            JSONObject wiresizeprc1subtbl1 = new JSONObject(wiresizeprc1String);
            String factor1prc1 = wiresizeprc1subtbl1.optString("Factor1", "null");
            String factor2prc1 = wiresizeprc1subtbl1.optString("Factor2", "null");
            String lockstkidprc1 = wiresizeprc1subtbl1.optString("LocStkID", "null");

            Log.d("ProdRepSub_Log", "SharedPreferences ProdRepSub value = " + factor1prc1);

            ////////////////////////////////////////////////////////////////////////////////////

            // 4
            SharedPreferences sharedPreferencewire_qty = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
            String Prodst_ProdRepsubtbl1String = sharedPreferencewire_qty.getString("st_ProdRepsubtbl1", null);

            JSONObject Prodst_ProdRepsubtbl1 = new JSONObject(Prodst_ProdRepsubtbl1String);
            String wireqty = Prodst_ProdRepsubtbl1.optString("WireQty", "null");
            String wirewastage = Prodst_ProdRepsubtbl1.optString("WireWastage", "null");
            String rmuom = Prodst_ProdRepsubtbl1.optString("RMUOM", "null");
            String opuom = Prodst_ProdRepsubtbl1.optString("OPUOM", "null");
            String orgprodqty = Prodst_ProdRepsubtbl1.optString("ORGPRODQTY", "null");
            String uwuom = Prodst_ProdRepsubtbl1.optString("UWUOM", "null");
            String userwastage = Prodst_ProdRepsubtbl1.optString("UserWastage", "null");
            String corg = Prodst_ProdRepsubtbl1.optString("COriginal", "null");
            String cpend = Prodst_ProdRepsubtbl1.optString("CPending", "null");
            String ctotproduce = Prodst_ProdRepsubtbl1.optString("CTotProduce", "null");
            String proddiff = Prodst_ProdRepsubtbl1.optString("ProdDiff", "null");
            String prodtypeid = Prodst_ProdRepsubtbl1.optString("ProdTypeID", "null");
            String prodtypeuid = Prodst_ProdRepsubtbl1.optString("ProdTypeUID", "null");
            String prodtypedesc = Prodst_ProdRepsubtbl1.optString("ProdTypeDesc", "null");
            String pend = Prodst_ProdRepsubtbl1.optString("Pending", "null");
            String pend1 = Prodst_ProdRepsubtbl1.optString("Pending1", "null");
            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage + ", RMUOM: " + rmuom);

            rm_qty_box.setText(wireqty);
            //rm_uom_box.setText(rmuom);

            /////////////////////////////////////////////////////////////////////////////

//            SharedPreferences mypre = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//            String fullxtrawstg = mypre.getString("FullUpdatxtrawstgApiResponse", null);
//
//            JSONObject fullupdatextrawstg = new JSONObject(fullxtrawstg);
//            String wireqtys = fullupdatextrawstg.optString("WireQty", "null");
//            String cpends = fullupdatextrawstg.optString("CPending", "null");

//
//            Log.d(TAG, "Extracted ProdRepSub - VENDORID: " + wireqty + ", VENDNAME: " + wirewastage + ", RMUOM: " + rmuom);


            /////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencemachine = getSharedPreferences("MachineData", MODE_PRIVATE);
            String fullMachineResponse = sharedPreferencemachine.getString("MachineDataResponse", null);

            JSONArray jsonArray = new JSONArray(fullMachineResponse);
            JSONObject fullMachineResponse_machine = jsonArray.getJSONObject(0);

            String line_no = fullMachineResponse_machine.optString("line_no", "null");
            String targetprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String empid = fullMachineResponse_machine.optString("EMPUID", "null");
            String mcatid = fullMachineResponse_machine.optString("MCateID", "null");
            String maxsped = fullMachineResponse_machine.optString("MaxSpeed", "null");
            String minsped = fullMachineResponse_machine.optString("MinSpeed", "null");
            String machsrno = fullMachineResponse_machine.optString("MachineSrNo", "null");
            String grpid = fullMachineResponse_machine.optString("GroupID", "null");
            String trgtprod = fullMachineResponse_machine.optString("TargetProd", "null");
            String trgthr = fullMachineResponse_machine.optString("TargetHour", "null");
            String spedpm = fullMachineResponse_machine.optString("SpeedPM", "null");
            String processtype = fullMachineResponse_machine.optString("ProcessType", "null");

            SharedPreferences sharedPreferences = getSharedPreferences("MyAppPreferences", MODE_PRIVATE);
            String savedResponseString = sharedPreferences.getString("PROD_UPDATE_API_RESPONSE", "");

            JSONObject savedResponse = new JSONObject(savedResponseString);

            // Extract the value of "CTotProduce"
            //  double cTotProduce = savedResponse.optDouble("CTotProduce");
            String cTotProduces = savedResponse.optString("CTotProduce", "null");
            String cpends = savedResponse.optString("CPending", "null");
            String wirewastg = savedResponse.optString("WireWastage", "null");
            String userwstgprc1 = savedResponse.optString("UserWastage", "0.00");  // Default to "0" if not found
            String lwireprc1 = savedResponse.optString("Lwireqty", "0.00");  // Default to "0" if not found
            String jprodprc1 = savedResponse.optString("JProd", "0.00");  // Default to "0" if not found
            String jwastgprc1 = savedResponse.optString("JWastage", "0.00");  // Default to "0" if not found
            String cwastgprc1 = savedResponse.optString("CWastage", "0.00");  // Default to "0" if not found
          //  String rmqty = savedResponse.optString("WireQty", "0.00");  // Default to "0" if not found

            // Log the value or use it as required
            Log.d("CTotProduce", "Value of CTotProduce: " + cTotProduces);

            SharedPreferences sharedPreferencetime = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String savedfromtoResponse = sharedPreferencetime.getString("FullTimeFromToApiResponse", null);

            JSONObject savedfromtotimeResponse = new JSONObject(savedfromtoResponse);

            String trgtprods = savedfromtotimeResponse.optString("TargetProd", "null");
            String proddifff = savedfromtotimeResponse.optString("ProdDiff", "null");
            //////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencesuom = getSharedPreferences("MyUpdateUOMPrefs", MODE_PRIVATE);
            String savedResponseStringuom = sharedPreferencesuom.getString("UpdateQTYUOMApiResponse", "");

            JSONObject savedResponseuom = new JSONObject(savedResponseStringuom);

            String updteprodqtyuom = savedResponseuom.optString("ProdQty", "null");
            String wreqtyuom = savedResponseuom.optString("WireQty", "null");
            String wirewastguom = savedResponseuom.optString("WireWastage", "null");
            String bwireuom = savedResponseuom.optString("Bwireqty", "0.00");  // Default to "0" if not found
            String cpenduom = savedResponseuom.optString("CPending", "0.00");  // Default to "0" if not found
            String totProduceuom = savedResponseuom.optString("CTotProduce", "0.00");  // Default to "0" if not found

            Log.d("CTotProduce", "Value of wireqtyuom: " + wreqtyuom);
            Log.d("CTotProduce", "Value of cpend uom: " + cpenduom);

            //////////////////////////////////////////////////////////////////////////////////////////////////////////

            SharedPreferences sharedPreferencextrawstg = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String savedxtrawstgResponse = sharedPreferencextrawstg.getString("FullUpdatxtrawstgApiResponse", null);

            JSONObject savedxtrawstgsResponse = new JSONObject(savedxtrawstgResponse);

            String finlcpend = savedxtrawstgsResponse.optString("CPending", "null");
            String finaluserwstg = savedxtrawstgsResponse.optString("UserWastage", "null");
            String finalrmqty = savedxtrawstgsResponse.optString("WireQty", "null");
            String usrwstg1 = savedxtrawstgsResponse.optString("UserWastage1", "null");
            //String finalrmqty = savedxtrawstgsResponse.optString("CPending", "null");

            // Log the value or use it as required
            Log.d("CTotProduce", "Value of extrawstg cpend: " + finlcpend);
            Log.d("CTotProduce", "Value of extrawstg wireqty: " + finalrmqty);
            Log.d("CTotProduce", "Value of userwstg1: " + usrwstg1);

            SharedPreferences sharedPreference_batch = getSharedPreferences("BatchNoData", MODE_PRIVATE);
            String batchDataResponse = sharedPreference_batch.getString("BatchDataResponse", null);

            JSONObject batchdatares = new JSONObject(batchDataResponse);
            String btchqty = batchdatares.optString("BatchQty", "null");
           // String totlprodqty = batchdatares.optString("TotalProdQty", "null");
            String pendingqty = batchdatares.optString("PendingQty", "null");

//            org_job_box.setText(btchqty);
//            produced_qty_box.setText(totlprodqty);
//            bal_qty_box.setText(pendingqty);

            // Put your full JSON structure here (nested JSON objects like: st_ProdRepsubtbl1, Machinetbl1, ConvItemTbl1)

            jsonBody .put("ProdRepID", (selectedProdRepID != null && !selectedProdRepID.trim().isEmpty()) ? Integer.parseInt(selectedProdRepID.trim()) : JSONObject.NULL);
            jsonBody.put(
                    "ProdRepSub",
                    prodRepSub != null
                            ? prodRepSub
                            : (prodrepsub != null ? prodrepsub : JSONObject.NULL)
            );

            jsonBody.put("MachineID", (mac_id != null && !mac_id.trim().isEmpty()) ? Integer.parseInt(mac_id.trim()) : JSONObject.NULL);
            jsonBody.put("MachineUID", mac_uid != null ? mac_uid.trim() : JSONObject.NULL);
            jsonBody.put("MachineDESC", mac_desc != null ? mac_desc.trim() : JSONObject.NULL);
            jsonBody.put("WSIssueID", (wsissid != null && !wsissid.trim().isEmpty()) ? Integer.parseInt(wsissid.trim()) : JSONObject.NULL);
            jsonBody.put("WSIssueNo", wsissno != null ? wsissno.trim() : JSONObject.NULL);
            jsonBody.put("ITEMNO", itemno != null ? itemno.trim() : JSONObject.NULL);
            jsonBody.put("ITEMDESC", itemdesc != null ? itemdesc.trim() : JSONObject.NULL);
            jsonBody.put("ProdQty",(updteprodqtyuom != null && !updteprodqtyuom.trim().isEmpty()) ? Double.parseDouble(updteprodqtyuom.trim()) : JSONObject.NULL);
            jsonBody.put("PUOM", puom1 != null ? puom1.trim() : JSONObject.NULL);
            jsonBody.put("FromTime", timefrom);
            jsonBody.put("ToTime", timeto);
            jsonBody.put("HeatNo", heatno != null ? heatno.trim() : JSONObject.NULL);
            jsonBody.put("MHeatNo", JSONObject.NULL);
            jsonBody.put("WireID", wireid != null ? wireid.trim() : JSONObject.NULL);
            jsonBody.put("Operator", oprname != null ? oprname.trim() : JSONObject.NULL);
            jsonBody.put("VDCODE", venid != null ? venid.trim() : JSONObject.NULL);
            jsonBody.put("VDNAME", vendname != null ? vendname.trim() : JSONObject.NULL);
            jsonBody.put("WireQty", (wreqtyuom != null && !wreqtyuom.trim().isEmpty()) ? Double.parseDouble(wreqtyuom.trim()) : JSONObject.NULL);
            jsonBody.put("WireWastage", (wirewastguom != null && !wirewastguom.trim().isEmpty()) ? Double.parseDouble(wirewastguom.trim()) : JSONObject.NULL);
            jsonBody.put("WUOM", wuom != null ? wuom.trim() : JSONObject.NULL);
            jsonBody.put("Remarks", (remark != null && !remark.trim().isEmpty()) ? remark.trim() : "NA");
            jsonBody.put(
                    "LocStkID",
                    lockid != null
                            ? lockid
                            : (lockstkidprc1 != null ? lockstkidprc1 : JSONObject.NULL)
            );

            jsonBody.put("BatchNo", batchno != null ? batchno.trim() : JSONObject.NULL);
            jsonBody.put("Processno", (process_no != null && !process_no.trim().isEmpty()) ? Integer.parseInt(process_no.trim()) : JSONObject.NULL);
            jsonBody.put("Ptype", prodtype != null ? prodtype.trim() : JSONObject.NULL);
            jsonBody.put("IsExport", false);
            jsonBody.put(
                    "Factor1",
                    factor1 != null
                            ? factor1
                            : (factor1prc1 != null ? factor1prc1 : JSONObject.NULL)
            );
            jsonBody.put(
                    "Factor2",
                    factor2 != null
                            ? factor2
                            : (factor2prc1 != null ? factor2prc1 : JSONObject.NULL)
            );
            jsonBody.put("FactorUOM", factoruom != null ? factoruom.trim() : JSONObject.NULL);
            jsonBody.put("RMUOM", rmuom != null ? rmuom.trim() : JSONObject.NULL);
            jsonBody.put("OPUOM", uomboxes != null ? uomboxes.trim() : JSONObject.NULL);
            jsonBody.put("ORGPRODQTY", (prod_qty != null && !prod_qty.trim().isEmpty()) ? Double.parseDouble(prod_qty.trim()) : JSONObject.NULL);
            jsonBody.put("UWUOM", uwuom != null ? uwuom.trim() : JSONObject.NULL);
            jsonBody.put(
                    "UserWastage",
                    (finaluserwstg != null && !finaluserwstg.trim().isEmpty())
                            ? Double.parseDouble(finaluserwstg.trim())
                            : JSONObject.NULL
            );
            jsonBody.put("WIREDESC", wiredesc != null ? wiredesc.trim() : JSONObject.NULL);
            jsonBody.put("Updflg", JSONObject.NULL);
            jsonBody.put("COriginal", (btchqty != null && !btchqty.trim().isEmpty()) ? (btchqty.contains(".") ? Double.parseDouble(btchqty.trim()) : Integer.parseInt(btchqty.trim())) : JSONObject.NULL);
            jsonBody.put("CPending", (cpenduom != null && !cpenduom.trim().isEmpty()) ? (cpenduom.contains(".") ? Double.parseDouble(cpenduom.trim()) : Integer.parseInt(cpenduom.trim())) : JSONObject.NULL);
            jsonBody.put("CTotProduce", (totProduceuom != null && !totProduceuom.trim().isEmpty()) ? (totProduceuom.contains(".") ? Double.parseDouble(totProduceuom.trim()) : Integer.parseInt(totProduceuom.trim())) : JSONObject.NULL);
            jsonBody.put("TargetProd", (trgtprods != null && !trgtprods.trim().isEmpty()) ? Integer.parseInt(trgtprods.trim()) : JSONObject.NULL);
            jsonBody.put("ProdDiff", (proddifff != null && !proddifff.trim().isEmpty()) ? Integer.parseInt(proddifff.trim()) : JSONObject.NULL);
            jsonBody.put("ProdEntReasonCl", JSONObject.NULL);
            jsonBody.put("ProdTypeID", (prodtypeid != null && !prodtypeid.trim().isEmpty()) ? Integer.parseInt(prodtypeid.trim()) : JSONObject.NULL);
            jsonBody.put("ProdTypeUID", prodtypeuid != null ? prodtypeuid.trim() : JSONObject.NULL);
            jsonBody.put("ProdTypeDesc", prodtypedesc != null ? prodtypedesc.trim() : JSONObject.NULL);
            jsonBody.put("Iscomplete", false);
            jsonBody.put("Line_no", line_no != null ? line_no.trim() : JSONObject.NULL);
            jsonBody.put("Pending", (cpenduom != null && !cpenduom.trim().isEmpty()) ? Integer.parseInt(cpenduom.trim()) : JSONObject.NULL);
            jsonBody.put("Pending1", (pendingqty != null && !pendingqty.trim().isEmpty()) ? Double.parseDouble(pendingqty.trim()) : JSONObject.NULL);
            jsonBody.put("Bwireqty", (bwireuom != null && !bwireuom.trim().isEmpty()) ? Double.parseDouble(bwireuom.trim()) : JSONObject.NULL);

            jsonBody.put(
                    "Lwireqty",
                    lwire != null
                            ? lwire
                            : (lwireprc1 != null ? lwireprc1 : JSONObject.NULL)
            );
            jsonBody.put(
                    "Lprod",
                    (lprod != null && lprod.trim().matches("\\d+"))
                            ? Integer.parseInt(lprod.trim())
                            : 0
            );
            jsonBody.put("JTotal", (corg != null && !corg.trim().isEmpty()) ? Integer.parseInt(corg.trim()) : JSONObject.NULL);
            jsonBody.put(
                    "JProd",
                    ctotproduce != null
                            ? ctotproduce
                            : (jprodprc1 != null ? jprodprc1 : JSONObject.NULL)
            );
            jsonBody.put(
                    "JWastage",
                    jwast != null
                            ? jwast
                            : (jwastgprc1 != null ? jwastgprc1 : JSONObject.NULL)
            );

            jsonBody.put("JPend", (cpend != null && !cpend.trim().isEmpty()) ? Integer.parseInt(cpend.trim()) : JSONObject.NULL);
            jsonBody.put(
                    "CWastage",
                    cwast != null
                            ? cwast
                            : (cwastgprc1 != null ? cwastgprc1 : JSONObject.NULL)
            );

            jsonBody.put("PLOCDESC", deptdesc != null ? deptdesc.trim() : JSONObject.NULL);
            jsonBody.put("PLOCATION", process != null ? process.trim() : JSONObject.NULL);
            jsonBody.put("EMPUID", empid != null ? empid.trim() : JSONObject.NULL);
            jsonBody.put("UserWastage1", (usrwstg1 != null && !usrwstg1.trim().isEmpty()) ? Double.parseDouble(usrwstg1.trim()) : JSONObject.NULL);
            jsonBody.put("UWUOM1", uwuom1 != null ? uwuom1.trim() : JSONObject.NULL);
            jsonBody.put("Errormsg", "");

// ✅ Print the full request JSON in readable format
            Log.d("FINAL_REQUEST_BODY", jsonBody.toString());


        } catch (JSONException e) {
            e.printStackTrace();
        }

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        // Clean up the response
                        String cleanResponse = response.trim().replace("\"", "");

                        SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                        String spid = sharedPreference.getString("SPID", null);
                        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

                        // ✅ Show AlertDialog with response message
                        new AlertDialog.Builder(Prod_Entry_Save_Act.this)
                                .setTitle("Success ")
                                .setMessage(cleanResponse)
                                .setCancelable(false)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // Go to next activity after OK is pressed
                                       Intent i = new Intent(Prod_Entry_Save_Act.this, ProdEntryAct.class);
                                        i.putExtra("TOKEN", token);
                                        i.putExtra("SPID", spid);
                                        i.putExtra("SELECTED_DEPARTMENT", deptid);
                                        i.putParcelableArrayListExtra("menuItems", menuItems);
                                        startActivity(i);
                                        // finish(); // uncomment if you want to close current activity
                                    }
                                })
                                .show();
                        save_btn.setVisibility(View.VISIBLE);
                        progressBar_save.setVisibility(View.GONE);

                        Log.d("API_SUCCESS", "final prod entry Response: " + cleanResponse);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Prod_Entry_Save_Act.this, "Error: " + error.toString(), Toast.LENGTH_LONG).show();

                        new AlertDialog.Builder(Prod_Entry_Save_Act.this)
                                .setTitle("Error")
                                .setMessage(error.getMessage())
                                .setCancelable(false)
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        // Go to next activity after OK is pressed
//                                        Intent i = new Intent(Prod_Entry_Save_Act.this, ProdEntryAct.class);
//                                        startActivity(i);
                                        // finish(); // uncomment if you want to close current activity
                                    }
                                })
                                .show();

                        save_btn.setVisibility(View.VISIBLE);
                        progressBar_save.setVisibility(View.GONE);
                    }
    }) {

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }

            @Override
            public byte[] getBody() throws AuthFailureError {
                return jsonBody.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

// Set retry policy (optional)
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        //stringRequest.setRetryPolicy();

// Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(stringRequest);
    }

        private void handleupdateproentryPostResponse(JSONObject response) {
        try {
            // Step 1: Convert the JSONObject response to a string
            String responseString = response.toString();

            // Step 2: Save the full response string in SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("ProdUpdateEntryResponseData", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("ProdUpdateEntryPostResponse", responseString);
            editor.apply();

            Log.d(TAG, "Full response saved in SharedPreferences: " + responseString);

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error storing full response: " + e.getMessage());
        }
    }

    private void postwiresizeprc1(String token, String itemno, String issdate, String processno, String ploc, String prodtypeid, String selectedbatch) {
        SharedPreferences sharedPreferences = getSharedPreferences("WireSize", MODE_PRIVATE);
        String storedResponseString = sharedPreferences.getString("WireSizeResponse", null);

        if (storedResponseString != null && !storedResponseString.isEmpty()) {
            try {
                // Log the stored JSON string to inspect its content
                Log.d(TAG, "Stored wiresizeprc1 Response String: " + storedResponseString);

                // Parse the stored response string directly to a JSONObject
                JSONObject fullResponse = new JSONObject(storedResponseString);

                // Prepare the request body with the entire response string (the JSONObject itself)
                JSONObject requestBody = fullResponse; // Directly use the entire JSONObject from the response

                // Log the request body before sending
                Log.d(TAG, "Request Body: " + requestBody.toString());

                // Define the URL for the POST request
                String url = BASE_URL_8 + "/ProdselWiresizeprc1?prdentitem=" + itemno;

                Log.d("wire post url", "wire post url" + url);

                    // Create the JsonObjectRequest to make the POST request
                    JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, requestBody,
                            new Response.Listener<JSONObject>() {
                                @Override
                                public void onResponse(JSONObject response) {
                                    // Handle the response here
                                    Log.d(TAG, "POST response: " + response.toString());
                                    handlewiresizeprc1PostResponse(response, token, itemno, issdate, processno, ploc, prodtypeid, selectedbatch);
                                }
                            },
                            new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    // Handle error here
                                    error.printStackTrace();
                                }
                            }) {

                        @Override
                        public Map<String, String> getHeaders() throws AuthFailureError {
                            Map<String, String> headers = new HashMap<>();
                            headers.put("Authorization", "Bearer " + token);
                            headers.put("Content-Type", "application/json");
                            headers.put("Accept", "application/json");

                            Log.d("API_HEADERS", "Authorization: Bearer " + token);
                            return headers;
                        }
                    };

                    // Set retry policy for the request (optional)
                    jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                            700000,  // Timeout in milliseconds
                            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

                    // Add the request to the Volley request queue
                    Volley.newRequestQueue(this).add(jsonObjectRequest);

            } catch (Exception e) {
                e.printStackTrace();
                Log.e(TAG, "Error parsing stored response or preparing POST request: " + e.getMessage());
            }
        } else {
            Log.d(TAG, "No stored response found in SharedPreferences or the stored response is empty.");
        }
    }

    private void handlewiresizeprc1PostResponse(JSONObject response,String token,String itemno,String issdate,String processNo,String ploc,String prodtypeid,String selectedBatch) {
        try {
            // Step 1: Convert the JSONObject response to a string
            String responseString = response.toString();

            // Step 2: Save the full response string in SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("Wiresizeprc1ResponseData", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("WireSizePostResponse", responseString);
            editor.apply();

            Log.d(TAG, "Full wiresize post response saved in SharedPreferences: " + responseString);

           // convitmdtlMethod(token,itemno, issdate, processNo,ploc,selectedProdRepID,selectedMacID,prodtypeid,selectedBatch);


        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error storing full response: " + e.getMessage());
        }
}

    private void handlebatchnoPostResponse(JSONObject response,String token,String itemno,String issdate,String processNo,String deptcode,String prodtype, String selectedBatch) {
        try {
            // Step 1: Convert the JSONObject response to a string
            String responseString = response.toString();

            // Step 2: Save the full response string in SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MachineResponseData", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("BatchNoPostResponse", responseString);
            editor.apply();

            Log.d(TAG, "Full response saved in SharedPreferences: " + responseString);

            callwiresize(token,itemno, issdate, processNo, deptcode, selectedProdRepID, selectedMacID, prodtype, selectedBatch);


        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error storing full response: " + e.getMessage());
        }
    }

    private void handlemachinePostResponse(JSONObject response) {
        try {
            JSONObject stProcessStock = null;
            JSONObject stProdRepsubtbl1 = null;

            // Check if st_ProcessStock exists and is not null
            if (response.has("st_ProcessStock") && !response.isNull("st_ProcessStock")) {
                stProcessStock = response.getJSONObject("st_ProcessStock");
                Log.d(TAG, "st_ProcessStock: " + stProcessStock.toString());
            } else {
                Log.w(TAG, "st_ProcessStock is null or missing");
            }

            // Check if st_ProdRepsubtbl1 exists and is not null
            if (response.has("st_ProdRepsubtbl1") && !response.isNull("st_ProdRepsubtbl1")) {
                stProdRepsubtbl1 = response.getJSONObject("st_ProdRepsubtbl1");
                Log.d(TAG, "st_ProdRepsubtbl1: " + stProdRepsubtbl1.toString());
            } else {
                Log.w(TAG, "st_ProdRepsubtbl1 is null or missing");
            }

            // Store in SharedPreferences if not null
            SharedPreferences sharedPreferences = getSharedPreferences("APIResponseData", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            if (stProcessStock != null) {
                editor.putString("st_ProcessStock", stProcessStock.toString());
            }
            if (stProdRepsubtbl1 != null) {
                editor.putString("st_ProdRepsubtbl1", stProdRepsubtbl1.toString());
            }

            editor.apply();
            Log.d(TAG, "Data saved to SharedPreferences");

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error storing response data: " + e.getMessage());
        }
    }

    private void fetchuom(String token) {
        // Initialize Volley request queue
        RequestQueue queue = Volley.newRequestQueue(this);

// API URL
        //String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/Produomlist";
        String url = BASE_URL_8 + "/Produomlist";

// Create the GET request
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        List<String> uomList = new ArrayList<>();

                        // Parse the response and extract UOM
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject uomObj = response.getJSONObject(i);
                                String uom = uomObj.getString("UOM");
                                uomList.add(uom); // Add the UOM value to the list
                            }

                            // After fetching UOM values, populate AutoCompleteTextView
                            setupAutoCompleteTextView(uomList);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        error.printStackTrace();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");
                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };


        queue.add(request);

    }
    private void setupAutoCompleteTextView(List<String> uomList) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, uomList);
        uomBox.setAdapter(adapter);

        // Trigger suggestion dropdown on first click
        uomBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (uomBox.getText().length() == 0) {
                    uomBox.showDropDown();
                }
            }
        });
    }

    private void openTimePickerDialog(final TextView textView) {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                Prod_Entry_Save_Act.this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minuteOfHour) {
                        // Check if the selected time is greater than 00:00
//                        if (hourOfDay == 0 && minuteOfHour == 0) {
//                            Toast.makeText(Prod_Entry_Save_Act.this, "Time must be greater than 00:00", Toast.LENGTH_SHORT).show();
//                            return; // Don't set the time
//                        }

                        // Format and set the time
                        String time = String.format("%02d:%02d", hourOfDay, minuteOfHour);
                        textView.setText(time);
                    }
                },
                hour,
                minute,
                true // 24-hour format
        );
        timePickerDialog.show();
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

//    @Override
//    protected void onResume() {
//        super.onResume();
//        // Reset the flag when the activity is resumed (when user returns to the activity)
//        isMethodCalled = false;
//    }

}

//"Production Entry Saved Successfully in : PPE21/0325"
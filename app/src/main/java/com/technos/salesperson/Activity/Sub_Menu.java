package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.MenuItem;  // use this MenuItem
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.ONLINEQC.DispatchDashboard;
import com.technos.salesperson.ONLINEQC.Floor_Dash_Act;
import com.technos.salesperson.ONLINEQC.PendPackDash;
import com.technos.salesperson.ONLINEQC.Pending_Order_Dashboard_Act;
import com.technos.salesperson.ONLINEQC.ProdDash_Act;
import com.technos.salesperson.ONLINEQC.QC_DASH_ACT;
import com.technos.salesperson.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Sub_Menu extends AppCompatActivity {

    private LinearLayout subMenuContainer;  // Container to hold all the CardViews
    private ArrayList<MenuItem> menuItems;  // List to store all menu items
    private ArrayList<MenuItem> mt;  // List to store all menu items
    private ArrayList<MenuItem> allMenuItems;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub_menu);


      //  Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        // Initialize the LinearLayout where we will add CardViews dynamically
        subMenuContainer = findViewById(R.id.subMenuContainer);

       // mt = getIntent().getParcelableArrayListExtra("menuItems");
//        mt = getIntent().getParcelableArrayListExtra("menuItems");
//        Log.d("SubMenu", "✅ Received menuItems from intent: " + (mt != null ? mt.size() : 0));
//
//        // Use the same list for displaying
//        menuItems = mt;
//
//        int parentMenuId = getIntent().getIntExtra("PARENT_MENU_ID", -1);
//
//        if (parentMenuId == -1) {
//            Toast.makeText(this, "Invalid parent menu ID", Toast.LENGTH_SHORT).show();
//            return;
//        }

        allMenuItems = getIntent().getParcelableArrayListExtra("menuItems");

        ArrayList<MenuItem> allMenuItems = getIntent().getParcelableArrayListExtra("menuItems");
        int parentMenuId = getIntent().getIntExtra("PARENT_MENU_ID", -1);

        ArrayList<MenuItem> subMenuItems = filterSubMenuItems(allMenuItems, parentMenuId);

        menuItems = subMenuItems;

        fetchAndDisplaySubMenus(parentMenuId);

        Log.d("SubMenu", "ParentMenuId: " + parentMenuId);
        Log.d("SubMenu", "Total items received: " + allMenuItems.size());
        Log.d("SubMenu", "Total items received: " + allMenuItems);

        for (MenuItem item : allMenuItems) {
            Log.d("SubMenu_Item", "MenuId: " + item.getMenuId() +
                    ", ParentId: " + item.getParentId() +
                    ", Desc: " + item.getMenuDesc());
        }

        // Get the MENUID passed from the Main_Menu activity (Parent Menu ID)
       // int parentMenuId = getIntent().getIntExtra("PARENT_MENU_ID", -1);
        String menuId = getIntent().getStringExtra("MENU_ID");
        String selectedOrgId = getIntent().getStringExtra("selectedOrgId");
        String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");

        // Check if parentMenuId is valid
        if (parentMenuId == -1) {
            Toast.makeText(this, "Invalid parent menu ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch the menu items from the previous activity or API (here we simulate the fetch process)
        if (mt != null && !mt.isEmpty()) {
            menuItems = new ArrayList<>(mt);
            Log.d("SubMenu", "✅ Received menuItems from intent: " + menuItems);
        } else {
            Log.d("SubMenu", "❌ menuItems from intent is null or empty. Using hardcoded fallback.");
            loadMenuDataFromApi();  // Optional fallback
        }
        // Call this method to fetch the actual menu data

        // Fetch and display the sub-menu items
        fetchAndDisplaySubMenus(parentMenuId);
    }

    private ArrayList<MenuItem> filterSubMenuItems(ArrayList<MenuItem> allItems, int parentId) {
        ArrayList<MenuItem> filteredItems = new ArrayList<>();
        for (MenuItem item : allItems) {
            if (item.getParentId() == parentId) {
                filteredItems.add(item);
            }
        }
        return filteredItems;
    }


    // Method to load menu data from the API response (this should be the actual data passed from the API)
    private void loadMenuDataFromApi() {

        if (menuItems == null || menuItems.isEmpty()) {
            menuItems = new ArrayList<>();
        } else {
            menuItems.clear();  // Clear existing items to avoid duplicates
        }
        // This method should load the actual menu data (this example uses hardcoded data for illustration)
        // Replace the hardcoded part with actual API response data
        menuItems.add(new MenuItem("MASTER", 2, 0));
        menuItems.add(new MenuItem("DEALER MASTER", 8, 2));
        menuItems.add(new MenuItem("ONLINE QC", 13, 0));
        menuItems.add(new MenuItem("BOLT SCREW FORG QC", 14, 13));
        menuItems.add(new MenuItem("NUT FORG QC", 15, 13));
        menuItems.add(new MenuItem("SCREW FORG QC", 16, 13));
        menuItems.add(new MenuItem("THREADING QC", 17, 13));
        menuItems.add(new MenuItem("TAPPING QC", 18, 13));
        menuItems.add(new MenuItem("WIRE ANELING QC", 19, 13));
        menuItems.add(new MenuItem("WIRE DRAW QC", 20, 13));
        menuItems.add(new MenuItem("RM INSP QC", 21, 13));
        menuItems.add(new MenuItem("ORDER ENTRY", 5, 3));
        menuItems.add(new MenuItem("PAYMENT ENTRY", 6, 3));
        menuItems.add(new MenuItem("SALES RETURN", 7, 3));
        menuItems.add(new MenuItem("PENDING ORDER", 10, 9));
        menuItems.add(new MenuItem("OUSTNDING REPORT", 11, 9));
        menuItems.add(new MenuItem("LEDGER", 12, 9));
        menuItems.add(new MenuItem("ITEM STOCK", 13, 9));
        menuItems.add(new MenuItem("TEST CERTIFICATE", 22, 9));
        menuItems.add(new MenuItem("INVOICE PRINT", 23, 9));
        menuItems.add(new MenuItem("PRODUCTION DASHBOARD", 26, 25));
        menuItems.add(new MenuItem("SALES ORDER DASHBOARD", 27, 25));
        menuItems.add(new MenuItem("DISPATCH DASHBOARD", 28, 25));
        menuItems.add(new MenuItem("FLOOR IN DASHBOARD", 29, 25));
        menuItems.add(new MenuItem("QC DASHBOARD", 30, 25));
        menuItems.add(new MenuItem("PEND PACKING DASHBOARD", 31, 25));


        // FOR APL TECHNO

//        menuItems.add(new MenuItem("LEDGER", 12, 9));
//        menuItems.add(new MenuItem("INVOICE PRINT", 23, 9));
//        menuItems.add(new MenuItem("ITEM STOCK", 13, 9));
    }

    // Method to filter and display the child menu items based on MENUID
    private void fetchAndDisplaySubMenus(int parentMenuId) {
        Log.d("SubMenu", "Filtering child menus for parentMenuId: " + parentMenuId);


        int count = 0;

        for (MenuItem item : menuItems) {
            if (item.getParentId() == parentMenuId) {
                count++;

                // Create a CardView
                CardView cardView = new CardView(this);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                cardParams.setMargins(16, 16, 16, 16); // Optional: Margin around the card
                cardView.setLayoutParams(cardParams);
                cardView.setCardElevation(8f);
                cardView.setRadius(16f);
                cardView.setCardBackgroundColor(getResources().getColor(R.color.teal_200)); // Set your custom color

                // Inner LinearLayout to center the content
                LinearLayout cardContent = new LinearLayout(this);
                cardContent.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                cardContent.setOrientation(LinearLayout.VERTICAL);
                cardContent.setGravity(Gravity.CENTER); // Center horizontally and vertically
                cardContent.setPadding(32, 32, 32, 32);

                // TextView
                TextView textView = new TextView(this);
                textView.setText(item.getMenuDesc());
                textView.setTextSize(18);
                textView.setTextColor(getResources().getColor(android.R.color.white));
                textView.setGravity(Gravity.CENTER); // Center text inside TextView

                // Add TextView to LinearLayout, and LinearLayout to CardView
                cardContent.addView(textView);
                cardView.addView(cardContent);

                SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
                String token = sharedPreferences.getString("TOKEN", null);
                String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
                String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

                // Log the retrieved values to confirm
                Log.d("SharedPrefs", "SPID: " + spid);
                Log.d("SharedPrefs", "TOKEN: " + token);
                Log.d("SharedPrefs", "selectedOrgId: " + selectedOrgId);
//                String token = getIntent().getStringExtra("TOKEN");
//                String spid = getIntent().getStringExtra("SPID");
//                String selectedOrgId = getIntent().getStringExtra("selectedOrgId");

                // Click listener
//                cardView.setOnClickListener(v -> {
//                    if ("DEALER MASTER".equalsIgnoreCase(item.getMenuDesc())) {
//                        // Intent to start DealerMasterActivity
//                        Intent intent = new Intent(Sub_Menu.this, Dealer_code_Activity.class);
//                        intent.putExtra("MENU_ID", item.getMenuDesc()); // Pass menu ID if needed
//                        intent.putExtra("TOKEN", token); // Pass menu ID if needed
//                        intent.putParcelableArrayListExtra("menuItems", mt);
//                        intent.putExtra("SPID", spid);
//                        intent.putExtra("selectedOrgId", selectedOrgId);
//                        startActivity(intent);
//                    } else {
//                        Toast.makeText(Sub_Menu.this, "Clicked on " + item.getMenuDesc(), Toast.LENGTH_SHORT).show();
//                    }
//                });
                cardView.setOnClickListener(v -> {
                    String menuDesc = item.getMenuDesc();

                    Intent intent = null;

                    if ("ORDER ENTRY".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Order_Entry_Activity.class);
                    }else  if ("DEALER MASTER".equalsIgnoreCase(menuDesc)) {
                            intent = new Intent(Sub_Menu.this, Dealer_code_Activity.class);
                    } else if ("PAYMENT ENTRY".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Cash_Entry_Activity.class);
                    } else if ("SALES RETURN".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Sales_Return_Activity.class);
                    } else if ("PENDING ORDER".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Pending_order_activity.class);
                    } else if ("OUSTNDING REPORT".equalsIgnoreCase(menuDesc.trim())) {
                        intent = new Intent(Sub_Menu.this, Outstanding_report_activity.class);
                    } else if ("LEDGER".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Ledger_activity.class);
                    } else if ("ITEM STOCK".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, ReportActivity.class);
                    } else if ("TEST CERTFICATE".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, TC_ACTIVITY.class);
                    }else if ("INVOICE PRINT".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Gate_Pass_Act.class);
                    }else if ("SALES ORDER DASHBOARD".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Pending_Order_Dashboard_Act.class);
                    }else if ("PRODUCTION DASHBOARD".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, ProdDash_Act.class);
                    }else if ("DISPATCH DASHBOARD".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, DispatchDashboard.class);
                    }else if ("FLOOR IN DASHBOARD".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, Floor_Dash_Act.class);
                    }else if ("QC DASHBOARD".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, QC_DASH_ACT.class);
                    }else if ("PEND PACKING DASHBOARD".equalsIgnoreCase(menuDesc)) {
                        intent = new Intent(Sub_Menu.this, PendPackDash.class);
                    }


                    // FOR APL TECHNO SP008

//                  if ("LEDGER".equalsIgnoreCase(menuDesc)) {
//                    intent = new Intent(Sub_Menu.this, Ledger_activity.class);
//                  } else if ("ITEM STOCK".equalsIgnoreCase(menuDesc)) {
//                      intent = new Intent(Sub_Menu.this, ReportActivity.class);
//                  }else if ("INVOICE PRINT".equalsIgnoreCase(menuDesc)) {
//                      intent = new Intent(Sub_Menu.this, Gate_Pass_Act.class);
//                  }

                    if (intent != null) {
                        intent.putExtra("MENU_ID", menuDesc);
                        intent.putExtra("TOKEN", token);
                        intent.putExtra("SPID", spid);
                        intent.putExtra("selectedOrgId", selectedOrgId);
                        intent.putExtra("selectedCompanyName", selectedCompanyName);
                        intent.putParcelableArrayListExtra("menuItems", allMenuItems);

                        Log.d("MenuItems", "menu to report activity: " + allMenuItems);
                        startActivity(intent);
                    } else {
                        Toast.makeText(Sub_Menu.this, "Clicked on " + menuDesc, Toast.LENGTH_SHORT).show();
                    }
                });

                // Add card to the container
                subMenuContainer.addView(cardView);
            }
        }
        // Show toast/log if no child menus
        if (count == 0) {
            Log.d("SubMenu", "❌ No child menu items found for parentMenuId: " + parentMenuId);
            //Toast.makeText(this, "No sub-menu items found", Toast.LENGTH_SHORT).show();
        } else {
            Log.d("SubMenu", "✅ Total sub-menu items displayed: " + count);
        }
    }

    // MenuItem class to store information about each menu item
//    public static class MenuItem implements Parcelable {
//        private String menuDesc;
//        private int menuId;
//        private int parentId;
//
//        // Constructor
//        public MenuItem(String menuDesc, int menuId, int parentId) {
//            this.menuDesc = menuDesc;
//            this.menuId = menuId;
//            this.parentId = parentId;
//        }
//
//        // Getters
//        public String getMenuDesc() {
//            return menuDesc;
//        }
//
//        public int getMenuId() {
//            return menuId;
//        }
//
//        public int getParentId() {
//            return parentId;
//        }
//
//        // Parcelable implementation
//        protected MenuItem(Parcel in) {
//            menuDesc = in.readString();
//            menuId = in.readInt();
//            parentId = in.readInt();
//        }
//
//        public static final Creator<com.technos.salesperson.Adapter.MenuItem> CREATOR = new Creator<com.technos.salesperson.Adapter.MenuItem>() {
//            @Override
//            public com.technos.salesperson.Adapter.MenuItem createFromParcel(Parcel in) {
//                return new com.technos.salesperson.Adapter.MenuItem(in);
//            }
//
//            @Override
//            public com.technos.salesperson.Adapter.MenuItem[] newArray(int size) {
//                return new com.technos.salesperson.Adapter.MenuItem[size];
//            }
//        };
//
//        @Override
//        public void writeToParcel(Parcel dest, int flags) {
//            dest.writeString(menuDesc);
//            dest.writeInt(menuId);
//            dest.writeInt(parentId);
//        }

//        @Override
//        public String toString() {
//            return "MenuItem{" +
//                    "menuDesc='" + menuDesc + '\'' +
//                    ", menuId=" + menuId +
//                    ", parentId=" + parentId +
//                    '}';
//        }
//
//        @Override
//        public int describeContents() {
//            return 0;
//        }
//    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent intent = getIntent();

        // Retrieve the menuItems list
        mt = intent.getParcelableArrayListExtra("menuItems");
        String selectedOrgId = getIntent().getStringExtra("selectedOrgId");
        String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");

        String token = getIntent().getStringExtra("TOKEN");
        String spid = getIntent().getStringExtra("SPID");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedOrgId);
        mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
        mainIntent.putParcelableArrayListExtra("menuItems", mt);
        Log.d("MenuItems", "sub menu to main menu: " + mt.toString());
//        if (availableModules != null) {
//            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
//        }
        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }
}

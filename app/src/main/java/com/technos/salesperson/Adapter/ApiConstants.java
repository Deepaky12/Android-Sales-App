package com.technos.salesperson.Adapter;

public class ApiConstants {

    // BASE_URL OF APIs
  public static final String BASE_URL_6 = "https://aplhome.info/WebSalesappApi/api/"; // REMAINING IN ALL API
   public static final String BASE_URL_7 = "https://aplhome.info/WebSalesappApi/";  // GENERATE TOKEN
   // public static final String BASE_URL_7 = "http://172.16.1.106/WebSalesappApi/";  // GENERATE TOKEN
  //public static final String BASE_URL_6 = "http://172.16.1.106/WebSalesappApi/api/"; // REMAINING IN ALL API  /////////HO/////

 //public static final String BASE_URL_8 = "http://172.16.1.106/WebSalesappApi/api/Prodentry"; // REMAINING IN ALL API

 //public static final String BASE_URL_7 = "http://172.16.1.106/WebSalesappApi/";  // GENERATE TOKEN
  //  public static final String BASE_URL_8 = "http://114.143.151.6:901/WebSalesappApi/";  // GENERATE TOKEN
    //public static final String BASE_URL_7 = "http://172.16.1.110/WebSalesappApi/";  // GENERATE TOKEN
    //public static final String BASE_URL_6 = "http://114.143.151.6:1100/WebSalesappApi/api/"; // REMAINING IN ALL API

    // ENDPOINTS
    public static final String APLTARRCPTALL_ENDPOINT = "apltarrcptall/AddPayentry";   //  CASH ENTRY POST END POINT
    public static final String GETBRAND_ENDPOINT = "ApltArRcptall/GETBRAND";   //   GET BRAND END POINT
    public static final String CALIST_ENDPOINT = "ApltOrdall/GETCATLIST";   // CAT LIST END POINT
    public static final String ORDER_ENDPOINT = "apltordall/AddOrder";   //  ORDER ENTRY POST END POINT
    public static final String SALES_ENDPOINT = "ApltSalesrtn/AddSalesReturn";   //  SALES ENTRY POST END POINT  WITH AUTH

    //public static final String SALES_ENDPOINT = "ApltSalesrtn/AddSalesReturn1";   //  SALES ENTRY POST END POINT WITHOUT AUTH
    public static final String DEALER_ENDPOINT = "Apltdlr/AddDealer";   //  DEALER CODE POST END POINT WITH AUTH
    //public static final String DEALER_ENDPOINT = "Apltdlr/AddDealer1";   //  DEALER CODE POST END POINT WITHOUT AUTH
    public static final String GET_ITEM_MASTER_ENDPOINT = "ApltOrdall/GETITEMLIST"; // GET PRODUCT NAME END POINT
   // public static final String GET_INVOICES_BY_CUST_ID_ENDPOINT = "getInvoicesByCustId"; // CUSTOMER PENDING INVOICES
    public static final String GET_INVOICES_BY_CUST_ID_ENDPOINT = "ApltArRcptall/GETCUSTINV"; // CUSTOMER PENDING INVOICES
    public static final String GET_CUSTOMERS_ENDPOINT = "getCustomers";  // FETCHING CUSTOMERS NAME LIST
    public static final String GET_CUSTOMERS_PAYMENT = "ApltOrdall/GETCUSLIST";  // FETCHING CUSTOMERS NAME LIST
    public static final String GET_ITEM_MASTER_UOM_ENDPOINT = "ApltOrdall/GETUOMLIST"; // FETCHING UOM
    public static final String GET_LOC = "ApltOrdall/GETLOC"; // FETCHING LOCATION
    public static final String FETCHING_INV_SALES = "ApltArRcptall/GETINVITM"; // FETCHING INV ITEM AS PER THE CUSTID
    public static final String LOGIN = "Apltsalep/GetSpauth"; // LOGIN CREDENTIALS
    public static final String GET_COMPNY_LIST = "AdminApi/GETCOMPMST"; // FETCHING COMPANY LIST
    public static final String GENERATE_TOKEN = "token"; // GENERATING TOKEN
    public static final String UPDATE_TOKEN = "Adminapi/UPDATETOKEN"; // UPDATING TOKEN
    public static final String USER_RIGHTS = "Adminapi/GETSLPUSRRGHT"; // USER RIGHTS
    public static final String ACTIVE_ACCPAC = "Adminapi/GETSLPUSR"; // USER IS ACTIVE OR NOT IN ACCPAC
    public static final String FOR_EMAIL1_EMAIL2 = "ApltArRcptall/GETARCUS"; // EMAIL1 AND EMAIL2 AS PER THE SELECTED CUSTOMER
    public static final String ledger_report = "Reportapi/GetLedgerReportinpdf"; // LEDGER REPORT
    public static final String outstnding_report = "Reportapi/GetArOutstandReportinpdf"; // OUTSTANDING REPORT
    public static final String pending_order_report = "Reportapi/GetPendOrdReportinpdf"; // PENDING ORDER REPORT
    public static final String get_pend_order = "reportapi/GETPENDORD"; // GET PENDING ORDER
    public static final String fetch_agent = "reportapi/GETAGENTALL"; // GET FETCH AGENT
    public static final String get_cust_grp = "reportapi/GETCUSTGRPLIST"; // GET CUST GROUP
    public static final String get_today_token = "Adminapi/GETTODAYTOKEN"; // GET TODAY TOKEN
    public static final String getitemuom = "ApltOrdall/GETITEMUOMLIST"; // GET UOM WHICH IS BASED ON ITEM
    public static final String fetching_stocks = "Reportapi/GetSelectedItemStock"; // FETCHING STOCKS
    public static final String generatingstockpdf = "Reportapi/GetItemStockinpdf"; // GENERATING STOCK PDF
    public static final String salesprsn_yrlyamnt = "Apltsalep/GetSalespersonsumall"; // OVERALL YEARLY AMNOUNT
    public static final String batchwise_pdf = "Reportapi/GetTCBatchwiseinpdf"; // BATCH WSE PDF
    public static final String batchwise_no = "Reportapi/GETTCQCBATCH"; // GET BATCH NO
    public static final String invoice_2 = "Reportapi/GETTCINVOICE"; // GET INVOICE
    public static final String invoicewise_pdf = "Reportapi/GetTCInvoicewiseinpdf"; // GET INVOICE WISE PDF
    public static final String custinvoicewise_pdf = "Reportapi/GetTCPartyInvoicewiseinpdf"; // GET CUSTOMER INVOICE WISE PDF
    public static final String customerfortc = "Reportapi/GETTCSELPARTYINVLIST"; // GET LIST AS PER THE CUSTOMERS
    public static final String custpartlist = "Reportapi/GETTCPARTYLIST"; // GET CUSTOMERS
    public static final String gate_pass_pdf = "Reportapi/GetInvoiceinpdf"; // GET gates pass pdf
    public static final String QCPDF = "reportapi/GetOnlineqcreportpdf"; // GET gates pass pdf
    public static final String GETQCIDNO = "reportapi/GetOnqcno"; // GET gates pass pdf


 // BASE URL FOR QC
 //public static final String BASE_URL_1 = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/"; // REMAINING IN ALL API
 //public static final String BASE_URL_1 = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/"; // REMAINING IN ALL API
 public static final String BASE_URL_1 = "https://aplhome.info/WebSalesappApi/api/OnlineQcapi/"; // REMAINING IN ALL API
 //public static final String BASE_URL_2 = "http://114.143.151.6:901/WebSalesappApi/";  // GENERATE TOKEN
     
    // END POINTS For QC BOLT/SCREW FORGING

    public static final String qclogin = "GetQCUserByUIDPW"; // qc login
    //public static final String getitemdin = "GETITEMDININSP"; // qc fetching din
    public static final String getitemdin = "GETITEMQCMST"; // qc fetching din
    public static final String ppcloc = "OnlineQcapi/Getppcloc"; // GET LOC FOR ONLINE QC
    public static final String ppclocs = "Getppcloc"; // GET LOC FOR ONLINE QC
    //public static final String postnewentry = "AddOnQcBltScwFrg"; // qc post new entry
    public static final String postnewentry = "AddOnQcEntry"; // qc post new entry
    //public static final String GETALLDATABYUID = "GETOnQcBltScwFrgDatabyuid"; // qc get all data by uid
    public static final String GETALLDATABYUID = "GETOnQcAllDatabyuid"; // qc get all data by uid
   // public static final String updateapi = "UpdateOnQcBltScwFrg"; // qc update all data
    public static final String updateapi = "UpdateOnQcEntry"; // qc update all data
   // public static final String getqcdata = "GETOnQcBltScwFrgData"; // qc existing data
    public static final String getqcdata = "GETOnQcAllData"; // qc existing data
    public static final String jobcard = "GetJobcard"; // qc jobcard
    public static final String GETISO = "GETISOONQCDOC"; // qc fetching ISO
    //public static final String GETMACHINE = "GETMachinedtl"; // qc machine
    public static final String GETMACHINE = "GETMachinedtlnew"; // qc machine
    public static final String GETJCITEM = "GetJobcardItem"; // qc job card item
    public static final String PENDORDRDASHBOARD = "Dashboard/GETPENDORDDASH"; // PEND ORDER DASH
    public static final String DISPATCHDASHBOARD = "Dashboard/GETDISPDASH"; // DISPATCH DASH
    public static final String FLOORDASHBOARD = "Dashboard/GetFloordash"; // FLOOR DASH
    public static final String QCDASH = "Dashboard/GetQcdash"; // QC DASH
    public static final String PACKDASH = "Dashboard/GetPackDash"; // PEND FOR PACK DASH
    public static final String PRODDASH = "Dashboard/GetProddash"; // PROD DASH
    public static final String PRODDASH_OG = "GetProddash"; // PROD DASH
    //public static final String getqcitemimage = "GetItemDinImagewithdeptprocess"; // PROD DASH
    public static final String getqcitemimage = "GetItemDInImage"; // PROD DASH
    public static final String ENTRYFIRSTHEADER = "Prodentry/GETPRODENTHEADER"; // PROD ENTRY HEADER
    public static final String ENTRYSECONDTHEADER = "Prodentry/GetSelProddashdtl"; // PROD ENTRY HEADER
    public static final String GETBATCHNO = "Prodentry/Proditembatchqtydtl"; // PROD ENTRY HEADER
    public static final String POSTBATCHNO = "Prodentry/Prodselitembatchqty"; // PROD ENTRY HEADER
    public static final String POSTMACHINEDTL = "Prodentry/Prodselmacndtl"; // PROD ENTRY HEADER

    // END POINTS For SCREW FORGING

    public static final String scwpostnewentry = "AddOnQcScwFrg"; // qc post new entry
    public static final String scwGETALLDATABYUID = "GETOnQcScwFrgDatabyuid"; // qc get all data by uid
    public static final String scwupdateapi = "UpdateOnQcScwFrg"; // qc update all data
    public static final String scwgetqcdata = "GETOnQcScwFrgData"; // qc existing data


    // END POINTS For NUT FORGING

    public static final String nutpostnewentry = "AddOnQcNutFrg"; // qc post new entry
    public static final String nutGETALLDATABYUID = "GETOnQcNutFrgDatabyuid"; // qc get all data by uid
    public static final String nutupdateapi = "UpdateOnQcNutFrg"; // qc update all data
    public static final String nutgetqcdata = "GETOnQcNutFrgData"; // qc existing data


    // END POINTS For RM INSPECTION

    public static final String rmpostnewentry = "AddOnQcRmInsp"; // qc post new entry
    public static final String rmgetqcdata = "GETOnQcRmInspData"; // qc existing data
}

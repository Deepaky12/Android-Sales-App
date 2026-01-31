package com.technos.salesperson.Adapter;

import com.technos.salesperson.R;

public class ProductAdapter {
//    private List<ProductData> productList;
//
//    public ProductAdapter(ArrayList<ProductDetails> productList) {
//        this.productList = productList;
//    }
//
//    @Override
//    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext())
//                .inflate(R.layout.add_product_single_view, parent, false); // Your item layout
//        return new ViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(ViewHolder holder, int position) {
////        ProductData product = productList.get(position);
////        holder.productName.setText(product.getProductName());
////        holder.invoiceNo.setText(product.getInvoiceNo());
////        holder.returnQuantity.setText(product.getReturnQuantity().toString());
////        holder.remark.setText(product.getRemark());
////        holder.date.setText(product.getDate());
////
////        // Set click listener for the cancel button
////        holder.cancel.setOnClickListener(v -> {
////            // Show a Toast message
////            Toast.makeText(v.getContext(), "Product canceled: " + product.getProductName(), Toast.LENGTH_SHORT).show();
////
////            // Remove the item from the list
////            productList.remove(position);
////            notifyItemRemoved(position); // Notify adapter of item removal
////            notifyItemRangeChanged(position, productList.size()); // Notify the range change
////        });
//    }
//
//    @Override
//    public int getItemCount() {
//        return productList.size();
//    }
//
//    public static class ViewHolder extends RecyclerView.ViewHolder {
//        TextView productName, invoiceNo, returnQuantity, remark, date;
//        ImageView cancel; // Add this line
//
//        public ViewHolder(View itemView) {
//            super(itemView);
//            productName = itemView.findViewById(R.id.product_box);
//            invoiceNo = itemView.findViewById(R.id.invoice_data);
//            returnQuantity = itemView.findViewById(R.id.qty_data);
//            remark = itemView.findViewById(R.id.remark_data);
//            date = itemView.findViewById(R.id.date_data); // Initialize date TextView
//            cancel = itemView.findViewById(R.id.cancel); // Initialize the cancel ImageView
//        }
//    }
}

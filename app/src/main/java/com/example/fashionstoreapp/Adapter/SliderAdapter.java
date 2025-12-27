package com.example.fashionstoreapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.fashionstoreapp.Model.ProductImage;
import com.example.fashionstoreapp.R;
import com.smarteist.autoimageslider.SliderViewAdapter;

import java.util.List;

public class SliderAdapter extends SliderViewAdapter<SliderAdapter.SliderAdapterVH> {

    private Context context;
    private List<ProductImage> productImages;

    public SliderAdapter(Context context, List<ProductImage> productImages) {
        this.context = context;
        this.productImages = productImages;
    }

    public void renewItems(List<ProductImage> sliderItems) {
        this.productImages = sliderItems;
        notifyDataSetChanged();
    }

    public void deleteItem(int position) {
        this.productImages.remove(position);
        notifyDataSetChanged();
    }

    public void addItem(ProductImage productImage) {
        this.productImages.add(productImage);
        notifyDataSetChanged();
    }

    @Override
    public SliderAdapterVH onCreateViewHolder(ViewGroup parent) {
        View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_slide_image, null);
        return new SliderAdapterVH(inflate);
    }

    @Override
    public void onBindViewHolder(SliderAdapterVH viewHolder, final int position) {
        ProductImage productImage = productImages.get(position);

        // Load ảnh trực tiếp bằng Glide
        Glide.with(viewHolder.itemView.getContext())
                .load(productImage.getUrl_Image())
                .apply(new RequestOptions()
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop()
                        .timeout(10000)
                        .error(android.R.drawable.ic_menu_gallery)) // fallback khi lỗi
                .into(viewHolder.imageViewBackground);
    }

    @Override
    public int getCount() {
        return productImages.size();
    }

    class SliderAdapterVH extends SliderViewAdapter.ViewHolder {

        View itemView;
        ImageView imageViewBackground;

        public SliderAdapterVH(View itemView) {
            super(itemView);
            imageViewBackground = itemView.findViewById(R.id.iv_auto_image_slider);
            this.itemView = itemView;
        }
    }
}

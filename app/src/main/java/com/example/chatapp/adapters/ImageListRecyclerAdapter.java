package com.example.chatapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.chatapp.R;
import com.example.chatapp.util.Avatars;

import java.util.List;

/** Grid of avatar pictures, identified by drawable name. */
public class ImageListRecyclerAdapter extends RecyclerView.Adapter<ImageListRecyclerAdapter.ViewHolder> {

    private final Context mContext;
    private final List<String> mImages;
    private final ImageListRecyclerClickListener mClickListener;

    public ImageListRecyclerAdapter(Context context, List<String> images, ImageListRecyclerClickListener clickListener) {
        mContext = context;
        mImages = images;
        mClickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_image_list_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Glide.with(mContext)
                .load(Avatars.resolve(mContext, mImages.get(position)))
                .placeholder(R.drawable.cwm_logo)
                .into(holder.image);
    }

    @Override
    public int getItemCount() {
        return mImages.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;

        public ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.image);
            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    mClickListener.onImageSelected(position);
                }
            });
        }
    }

    public interface ImageListRecyclerClickListener {
        void onImageSelected(int position);
    }
}

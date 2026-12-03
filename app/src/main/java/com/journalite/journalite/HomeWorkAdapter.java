// Hecho por Paola
package com.journalite.journalite;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeWorkAdapter extends RecyclerView.Adapter<HomeWorkAdapter.ViewHolder> {

    public interface OnHomeWorkClickListener {
        void onHomeWorkClick(HomeWork homeWork);
    }

    private final OnHomeWorkClickListener listener;
    private List<HomeWork> homeWorks = new ArrayList<>();

    private final SimpleDateFormat dbFormat =
            new SimpleDateFormat(Constants.DATE_FORMAT_ISO, Locale.US);
    private final SimpleDateFormat screenFormat =
            new SimpleDateFormat("dd/MM/yyyy - hh:mm a", Locale.US);

    public HomeWorkAdapter(OnHomeWorkClickListener listener) {
        this.listener = listener;
    }

    public void setHomeWorks(List<HomeWork> newHomeWorks) {
        this.homeWorks = newHomeWorks;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivStatus, ivBell, ivEvidence;
        final TextView tvTitle, tvSubject, tvDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivStatus = itemView.findViewById(R.id.ivEstado);
            ivBell = itemView.findViewById(R.id.ivCampana);
            ivEvidence = itemView.findViewById(R.id.ivEvidencia);
            tvTitle = itemView.findViewById(R.id.tvTitulo);
            tvSubject = itemView.findViewById(R.id.tvMateria);
            tvDate = itemView.findViewById(R.id.tvFecha);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_homework, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return homeWorks.size();
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HomeWork homeWork = homeWorks.get(position);
        Context context = holder.itemView.getContext();
        boolean completed = HomeWork.STATUS_COMPLETED.equals(homeWork.getStatus());

        holder.tvTitle.setText(homeWork.getTitle());
        holder.tvSubject.setText(homeWork.getSubject());
        holder.tvDate.setText(formatDate(homeWork.getReviewDate()));
        holder.ivBell.setVisibility(homeWork.hasNotifications() ? View.VISIBLE : View.GONE);

        int color = ContextCompat.getColor(context, completed ? R.color.jl_verde : R.color.jl_rojo);
        holder.ivStatus.setBackgroundTintList(ColorStateList.valueOf(color));
        holder.ivStatus.setImageResource(completed ? R.drawable.ic_main_flecha : R.drawable.ic_main_candado);

        Bitmap thumbnail = null;
        if (completed && homeWork.getPhotoPath() != null) {
            thumbnail = loadThumbnail(homeWork.getPhotoPath(), 160);
        }
        if (thumbnail != null) {
            holder.ivEvidence.setImageBitmap(thumbnail);
            holder.ivEvidence.setScaleType(ImageView.ScaleType.CENTER_CROP);
            holder.ivEvidence.setPadding(0, 0, 0, 0);
        } else {
            int padding = (int) (14 * context.getResources().getDisplayMetrics().density);
            holder.ivEvidence.setImageResource(R.drawable.ic_main_candado);
            holder.ivEvidence.setScaleType(ImageView.ScaleType.FIT_CENTER);
            holder.ivEvidence.setPadding(padding, padding, padding, padding);
        }

        holder.itemView.setOnClickListener(v -> listener.onHomeWorkClick(homeWork));
    }

    private String formatDate(String rawDate) {
        if (rawDate == null) return "";
        try {
            Date date = dbFormat.parse(rawDate);
            return date != null ? screenFormat.format(date) : rawDate;
        } catch (ParseException e) {
            return rawDate;
        }
    }

    /** Carga la foto reducida (lado mayor cercano a maxSide px) y la gira según su EXIF. */
    private Bitmap loadThumbnail(String path, int maxSide) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0) return null;

        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap = BitmapFactory.decodeFile(path, options);
        if (bitmap == null) return null;

        float degrees = 0f;
        try {
            int orientation = new ExifInterface(path)
                    .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) degrees = 90f;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) degrees = 180f;
            else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) degrees = 270f;
        } catch (Exception ignored) {
        }
        if (degrees == 0f) return bitmap;

        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }
}

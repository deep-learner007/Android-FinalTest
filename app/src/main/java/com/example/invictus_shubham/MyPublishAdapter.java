package com.example.invictus_shubham;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.bumptech.glide.Glide;

public class MyPublishAdapter extends RecyclerView.Adapter<MyPublishAdapter.ViewHolder> {

    private Context context;
    private List<com.example.invictus_shubham.domain.model.Book> bookList;
    private OnItemClickListener listener;
    private boolean showEditDeleteButtons = true;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public MyPublishAdapter(Context context, List<com.example.invictus_shubham.domain.model.Book> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_my_publish, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        com.example.invictus_shubham.domain.model.Book book = bookList.get(position);

        holder.tvTitle.setText(book.getTitle());
        holder.tvPrice.setText("¥ " + book.getPrice());

        // 显示作者/出版社信息
        if (book.getAuthor() != null && !book.getAuthor().isEmpty()) {
            holder.tvAuthor.setText("作者: " + book.getAuthor());
        } else {
            holder.tvAuthor.setText("作者: 未提供");
        }

        // 显示发布时间
        if (book.getPublishDate() != null && !book.getPublishDate().isEmpty()) {
            holder.tvPublishDate.setText("发布于: " + formatDate(book.getPublishDate()));
        } else {
            holder.tvPublishDate.setText("发布于: " + getCurrentDate());
        }

        // 显示专业和学期信息
        if (book.getBranch() != null && !book.getBranch().isEmpty()) {
            holder.tvBranch.setText(book.getBranch());
        } else {
            holder.tvBranch.setText("未指定专业");
        }

        if (book.getSemester() != null && !book.getSemester().isEmpty()) {
            holder.tvSemester.setText(book.getSemester());
        } else {
            holder.tvSemester.setText("未指定学期");
        }

        // 设置状态
        String status = book.isSold() ? "已售出" : "待售中";
        holder.tvStatus.setText(status);

        // 根据状态设置不同的颜色
        if (book.isSold()) {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        }

        // 加载书籍图片
        Glide.with(context)
                .load(book.getImageUrl())
                .centerCrop()
                .into(holder.ivBookImage);

        // 点击事件 - 整个item点击
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    int adapterPosition = holder.getAdapterPosition();
                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        listener.onItemClick(adapterPosition);
                    }
                }
            }
        });

        // 控制编辑和删除按钮的显示
        holder.btnEdit.setVisibility(showEditDeleteButtons ? View.VISIBLE : View.GONE);
        holder.btnDelete.setVisibility(showEditDeleteButtons ? View.VISIBLE : View.GONE);

        // 编辑按钮点击事件
        holder.btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    int adapterPosition = holder.getAdapterPosition();
                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        listener.onEditClick(adapterPosition);
                    }
                }
            }
        });

        // 删除按钮点击事件
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    int adapterPosition = holder.getAdapterPosition();
                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(adapterPosition);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookList == null ? 0 : bookList.size();
    }

    public void updateData(List<com.example.invictus_shubham.domain.model.Book> newList) {
        bookList = newList;
        notifyDataSetChanged();
    }
    
    // 设置是否显示编辑和删除按钮
    public void setShowEditDeleteButtons(boolean show) {
        showEditDeleteButtons = show;
        notifyDataSetChanged();
    }

    // 格式化日期
    private String formatDate(String dateString) {
        try {
            // 假设日期格式是 yyyy-MM-dd HH:mm:ss
            if (dateString.length() >= 10) {
                return dateString.substring(0, 10); // 只显示年月日
            }
            return dateString;
        } catch (Exception e) {
            return dateString;
        }
    }

    // 获取当前日期
    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvPrice;
        TextView tvStatus;
        TextView tvPublishDate;
        TextView tvAuthor;      // 新增：作者/出版社
        TextView tvBranch;      // 新增：专业
        TextView tvSemester;    // 新增：学期
        ImageView btnEdit;
        ImageView btnDelete;    // 新增：删除按钮
        ImageView ivBookImage;  // 新增：书籍图片

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPublishDate = itemView.findViewById(R.id.tvPublishDate);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);      // 初始化作者
            tvBranch = itemView.findViewById(R.id.tvBranch);      // 初始化专业
            tvSemester = itemView.findViewById(R.id.tvSemester);  // 初始化学期
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);    // 初始化删除按钮
            ivBookImage = itemView.findViewById(R.id.ivBookImage);  // 初始化书籍图片
        }
    }
}

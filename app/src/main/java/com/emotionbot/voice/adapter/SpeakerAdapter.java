package com.emotionbot.voice.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.emotionbot.voice.R;
import com.emotionbot.voice.model.Speaker;

import java.util.List;

public class SpeakerAdapter extends RecyclerView.Adapter<SpeakerAdapter.ViewHolder> {

    private List<Speaker> speakerList;
    private OnDeleteCallback onDeleteCallback;

    public SpeakerAdapter(List<Speaker> speakerList) {
        this.speakerList = speakerList;
    }

    public interface OnDeleteCallback {
        void onDelete(Speaker speaker);
    }

    public OnDeleteCallback getOnDeleteCallback() {
        return onDeleteCallback;
    }

    public void setOnDeleteCallback(OnDeleteCallback onDeleteCallback) {
        this.onDeleteCallback = onDeleteCallback;
    }

    public List<Speaker> getSpeakerList() {
        return speakerList;
    }

    public void setSpeakerList(List<Speaker> speakerList) {
        this.speakerList = speakerList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_speaker, parent, false);
        ViewHolder viewHolder = new ViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Speaker speaker = speakerList.get(position);
        holder.txtName.setText(speaker.getName());
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onDeleteCallback.onDelete(speaker);
            }
        });

    }

    @Override
    public int getItemCount() {
        return speakerList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        public ImageButton btnDelete;
        public TextView txtName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            txtName = itemView.findViewById(R.id.txtName);
        }
    }
}

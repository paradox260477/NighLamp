package com.example.bluetoothesp32;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public final class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.ViewHolder> {
    private DataViewModel dataViewModel;
    private ArrayList<Event.Data> deviceList;
    private int item;
    private ArrayList<String> list;
    private String typePage = "";

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view;
        switch (this.typePage) {
            case "device":
                view = inflater.inflate(R.layout.devices_item, parent, false);
                break;
            case "effect":
                view = inflater.inflate(R.layout.effect_item, parent, false);
                break;
            case "palette":
                view = inflater.inflate(R.layout.palette_item, parent, false);
                break;
            default:
                throw new IllegalStateException("Unknown typePage: " + this.typePage);
        }
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        switch (this.typePage) {
            case "device":
                holder.getTextViewDevice().setText(this.deviceList.get(position).getNameDevice());
                break;
            case "effect":
                holder.getTextViewEffect().setText(this.list.get(position));
                break;
            case "palette":
                holder.getImageViewPalette().setImageResource(Integer.parseInt(this.list.get(position)));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return this.item;
    }

    public void addItems(String typePage, ArrayList<Event.Data> device, ArrayList<String> list, DataViewModel dataViewModel) {
        this.dataViewModel = dataViewModel;
        this.typePage = typePage;
        this.deviceList = device;
        this.list = list;
        if ("device".equals(typePage)) {
            this.item = device.size();
        } else if ("effect".equals(typePage) || "palette".equals(typePage)) {
            this.item = list.size();
        }
    }

    public final class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        private ImageView imageViewPalette;
        private TextView textViewDevice;
        private TextView textViewEffect;

        public ViewHolder(View itemView) {
            super(itemView);
            switch (RecyclerViewAdapter.this.typePage) {
                case "device":
                    this.textViewDevice = itemView.findViewById(R.id.textViewDevice);
                    this.textViewDevice.setOnClickListener(this);
                    this.textViewDevice.setOnLongClickListener(this);
                    break;
                case "effect":
                    this.textViewEffect = itemView.findViewById(R.id.textViewEffect);
                    this.textViewEffect.setOnClickListener(this);
                    break;
                case "palette":
                    this.imageViewPalette = itemView.findViewById(R.id.imageViewPalette);
                    this.imageViewPalette.setOnClickListener(this);
                    break;
            }
        }

        public TextView getTextViewEffect() {
            return this.textViewEffect;
        }

        public ImageView getImageViewPalette() {
            return this.imageViewPalette;
        }

        public TextView getTextViewDevice() {
            return this.textViewDevice;
        }

        @Override
        public void onClick(View view) {
            int id = view.getId();
            if (id == R.id.textViewDevice) {
                Event.Data data = RecyclerViewAdapter.this.deviceList.get(getAdapterPosition());
                Log.d("MyTag", "Отправляем выбранное устройство в MainActivity " + RecyclerViewAdapter.this.deviceList);
                RecyclerViewAdapter.this.dataViewModel.getDeviceList().setValue(new Event.DeviceList("getDevice", data.getMacAddressDevice(), data.getNameDevice(), RecyclerViewAdapter.this.deviceList));
            } else if (id == R.id.textViewEffect) {
                RecyclerViewAdapter.this.dataViewModel.getEffect().setValue(new Event.SelectEffect(getAdapterPosition()));
            } else if (id == R.id.imageViewPalette) {
                RecyclerViewAdapter.this.dataViewModel.getPalette().setValue(new Event.SelectPalette(getAdapterPosition()));
            }
        }

        @Override
        public boolean onLongClick(View v) {
            Event.Data data = RecyclerViewAdapter.this.deviceList.get(getAdapterPosition());
            RecyclerViewAdapter.this.dataViewModel.getDeviceList().setValue(new Event.DeviceList("renameDevice", data.getMacAddressDevice(), data.getNameDevice(), RecyclerViewAdapter.this.deviceList));
            return true;
        }
    }
}

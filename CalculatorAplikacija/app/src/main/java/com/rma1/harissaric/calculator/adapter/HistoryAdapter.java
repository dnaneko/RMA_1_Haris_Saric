package com.rma1.harissaric.calculator.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.rma1.harissaric.calculator.R;
import com.rma1.harissaric.calculator.model.HistoryItem;

import java.util.List;

public class HistoryAdapter extends BaseAdapter {
    private Context context;
    private List<HistoryItem> historyList;

    public HistoryAdapter(Context context, List<HistoryItem> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @Override
    public int getCount() {
        return historyList.size();
    }

    @Override
    public Object getItem(int position) {
        return historyList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        }

        HistoryItem item = historyList.get(position);

        TextView operationView = convertView.findViewById(R.id.textViewOperation);
        TextView resultView = convertView.findViewById(R.id.textViewResultHistory);

        operationView.setText(item.getOperation());
        resultView.setText(item.getResult());

        return convertView;
    }
}

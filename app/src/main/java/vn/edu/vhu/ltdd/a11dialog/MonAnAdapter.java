package vn.edu.vhu.ltdd.a11dialog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

/** Adapter cho ListView thực đơn, dùng ViewHolder + setTag/getTag (Lab A9). */
public class MonAnAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<MonAn> duLieu;

    public MonAnAdapter(Context context, List<MonAn> duLieu) {
        this.inflater = LayoutInflater.from(context);
        this.duLieu = duLieu;
    }

    @Override
    public int getCount() { return duLieu.size(); }

    @Override
    public MonAn getItem(int position) { return duLieu.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    static class ViewHolder {
        ImageView imgMon;
        TextView tvTen;
        TextView tvMoTa;
        TextView tvGia;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_mon_an, parent, false);
            holder = new ViewHolder();
            holder.imgMon = convertView.findViewById(R.id.imgMon);
            holder.tvTen = convertView.findViewById(R.id.tvTen);
            holder.tvMoTa = convertView.findViewById(R.id.tvMoTa);
            holder.tvGia = convertView.findViewById(R.id.tvGia);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        MonAn mon = duLieu.get(position);
        holder.imgMon.setImageResource(mon.getAnh());
        holder.tvTen.setText(mon.getTen());
        holder.tvMoTa.setText(mon.getMoTa());
        holder.tvGia.setText(MonAn.dinhDangGia(mon.getGia()));
        return convertView;
    }
}

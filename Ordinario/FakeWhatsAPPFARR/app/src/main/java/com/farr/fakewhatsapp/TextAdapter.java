package com.farr.fakewhatsapp;
import android.view.*;import android.widget.*;import androidx.recyclerview.widget.RecyclerView;import java.util.*;
public class TextAdapter extends RecyclerView.Adapter<TextAdapter.Holder>{
 public interface Click {void select(int index);}
 private final List<String> items=new ArrayList<>();private final Click click;
 public TextAdapter(Click click){this.click=click;}
 public void update(List<String> data){items.clear();items.addAll(data);notifyDataSetChanged();}
 @Override public Holder onCreateViewHolder(ViewGroup p,int t){return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_text,p,false));}
 @Override public void onBindViewHolder(Holder h,int i){h.text.setText(items.get(i));h.itemView.setOnClickListener(v->{int pos=h.getBindingAdapterPosition();if(pos!=RecyclerView.NO_POSITION&&click!=null)click.select(pos);});}
 @Override public int getItemCount(){return items.size();}
 static class Holder extends RecyclerView.ViewHolder {TextView text;Holder(View v){super(v);text=v.findViewById(R.id.rowText);}}
}

package com.prabhat.contentprovider

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prabhat.contentprovider.databinding.ViewHolderMainBinding

class MainAdapter(private val list: List<String>): RecyclerView.Adapter<MainAdapter.MyViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        val binding = ViewHolderMainBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        val binding = holder.viewDataBinding
        binding.tvname.text = list[position]
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class MyViewHolder(val viewDataBinding: ViewHolderMainBinding): RecyclerView.ViewHolder(viewDataBinding.root)

}
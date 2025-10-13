package com.example.cryptoapp.presentation.adapters

import androidx.recyclerview.widget.RecyclerView
import com.example.cryptoapp.databinding.ItemCoinInfoBinding
import javax.inject.Inject

class CoinInfoViewHolder @Inject constructor(
    val binding: ItemCoinInfoBinding
) : RecyclerView.ViewHolder(binding.root)
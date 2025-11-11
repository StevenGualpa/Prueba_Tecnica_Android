package com.example.prueba_tecnica.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.prueba_tecnica.R
import com.example.prueba_tecnica.data.api.models.AbilityBasic
import com.example.prueba_tecnica.databinding.ItemAbilityBinding

/**
 * Adapter para mostrar la lista de habilidades en RecyclerView
 * Implementa DiffUtil para optimizar las actualizaciones
 */
class AbilityAdapter(
    private val onItemClick: (AbilityBasic) -> Unit
) : RecyclerView.Adapter<AbilityAdapter.AbilityViewHolder>() {
    
    private var abilities = listOf<AbilityBasic>()
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AbilityViewHolder {
        val binding = ItemAbilityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AbilityViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: AbilityViewHolder, position: Int) {
        holder.bind(abilities[position])
    }
    
    override fun getItemCount(): Int = abilities.size
    
    /**
     * Actualiza la lista de habilidades usando DiffUtil
     */
    fun submitList(newAbilities: List<AbilityBasic>) {
        val diffCallback = AbilityDiffCallback(abilities, newAbilities)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        
        abilities = newAbilities
        diffResult.dispatchUpdatesTo(this)
    }
    
    inner class AbilityViewHolder(
        private val binding: ItemAbilityBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(ability: AbilityBasic) {
            binding.apply {
                // Capitalizar el nombre
                tvAbilityName.text = ability.name.replaceFirstChar { 
                    if (it.isLowerCase()) it.titlecase() else it.toString() 
                }
                
                // Mostrar ID en texto secundario
                tvAbilityId.text = root.context.getString(
                    R.string.ability_id, 
                    ability.getId()
                )
                
                // Mostrar ID en badge
                tvBadgeId.text = "#${ability.getId()}"
                
                // Click listener
                root.setOnClickListener {
                    onItemClick(ability)
                }
            }
        }
    }
    
    /**
     * DiffUtil Callback para optimizar actualizaciones del RecyclerView
     */
    private class AbilityDiffCallback(
        private val oldList: List<AbilityBasic>,
        private val newList: List<AbilityBasic>
    ) : DiffUtil.Callback() {
        
        override fun getOldListSize(): Int = oldList.size
        
        override fun getNewListSize(): Int = newList.size
        
        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].url == newList[newItemPosition].url
        }
        
        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }
}


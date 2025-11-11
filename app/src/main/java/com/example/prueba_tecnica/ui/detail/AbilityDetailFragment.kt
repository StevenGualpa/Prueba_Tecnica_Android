package com.example.prueba_tecnica.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.prueba_tecnica.R
import com.example.prueba_tecnica.databinding.FragmentAbilityDetailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AbilityDetailFragment : Fragment() {
    
    private var _binding: FragmentAbilityDetailBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AbilityDetailViewModel by viewModels()
    private val args: AbilityDetailFragmentArgs by navArgs()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAbilityDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupObservers()
        setupListeners()
        viewModel.loadAbilityDetail(args.abilityId)
    }
    
    private fun setupToolbar() {
        binding.toolbar.apply {
            title = args.abilityName.replaceFirstChar { 
                if (it.isLowerCase()) it.titlecase() else it.toString() 
            }
            
            setNavigationOnClickListener {
                findNavController().navigateUp()
            }
        }
    }
    
    private fun setupObservers() {
        viewModel.abilityDetail.observe(viewLifecycleOwner) { detail ->
            detail?.let {
                binding.scrollView.visibility = View.VISIBLE
                
                binding.tvAbilityName.text = it.getSpanishName()
                binding.tvAbilityId.text = getString(R.string.ability_id, it.id)
                binding.tvGeneration.text = getString(
                    R.string.generation, 
                    it.generation.name.uppercase()
                )
                
                binding.tvEffect.text = it.getSpanishEffect()
                
                if (it.pokemon.isNotEmpty()) {
                    binding.cardPokemon.visibility = View.VISIBLE
                    binding.tvPokemonCount.text = getString(
                        R.string.pokemon_count,
                        it.pokemon.size
                    )
                    
                    val pokemonList = it.pokemon.take(10).joinToString("\n") { pokemon ->
                        "• ${pokemon.pokemon.name.replaceFirstChar { char ->
                            if (char.isLowerCase()) char.titlecase() else char.toString()
                        }}"
                    }
                    
                    binding.tvPokemonList.text = if (it.pokemon.size > 10) {
                        "$pokemonList\n• ..."
                    } else {
                        pokemonList
                    }
                } else {
                    binding.cardPokemon.visibility = View.GONE
                }
            }
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingCard.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.scrollView.visibility = if (isLoading) View.GONE else {
                if (viewModel.abilityDetail.value != null) View.VISIBLE else View.GONE
            }
        }
        
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                binding.errorCard.visibility = View.VISIBLE
                binding.scrollView.visibility = View.GONE
                binding.tvError.text = it
                
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            } ?: run {
                binding.errorCard.visibility = View.GONE
            }
        }
    }
    
    private fun setupListeners() {
        binding.btnRetry.setOnClickListener {
            binding.errorCard.visibility = View.GONE
            viewModel.retry(args.abilityId)
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


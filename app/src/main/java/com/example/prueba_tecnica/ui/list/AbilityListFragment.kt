package com.example.prueba_tecnica.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.prueba_tecnica.databinding.FragmentAbilityListBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AbilityListFragment : Fragment() {
    
    private var _binding: FragmentAbilityListBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AbilityListViewModel by viewModels()
    private lateinit var abilityAdapter: AbilityAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAbilityListBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }
    
    private fun setupRecyclerView() {
        abilityAdapter = AbilityAdapter { ability ->
            val action = AbilityListFragmentDirections
                .actionAbilityListFragmentToAbilityDetailFragment(
                    abilityId = ability.getId(),
                    abilityName = ability.name
                )
            findNavController().navigate(action)
        }
        
        binding.recyclerView.apply {
            adapter = abilityAdapter
            layoutManager = LinearLayoutManager(context)
            
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    
                    if (dy <= 0) return
                    
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()
                    val totalItemCount = layoutManager.itemCount
                    
                    if (lastVisibleItemPosition >= totalItemCount - 2 
                        && totalItemCount > 0
                        && viewModel.isLoadingMore.value != true
                    ) {
                        viewModel.loadMoreAbilities()
                    }
                }
            })
        }
    }
    
    private fun setupObservers() {
        viewModel.abilities.observe(viewLifecycleOwner) { abilities ->
            abilityAdapter.submitList(abilities)
        }
        
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingCard.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.recyclerView.visibility = if (isLoading) View.GONE else View.VISIBLE
        }
        
        viewModel.isLoadingMore.observe(viewLifecycleOwner) { isLoadingMore ->
            binding.loadingMoreLayout.visibility = if (isLoadingMore) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                binding.errorCard.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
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
            viewModel.retry()
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


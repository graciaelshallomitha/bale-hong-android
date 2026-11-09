package com.example.balehong.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.balehong.MainActivity
import com.example.balehong.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupNavigation()
        setupRoomCards()
    }

    private fun setupNavigation() {

        // Shortcut Rooms
        binding.shortcutRooms.setOnClickListener {
            (activity as? MainActivity)?.openRoomsPage()
        }

        // Shortcut Review
        binding.shortcutReview.setOnClickListener {
            (activity as? MainActivity)?.openReviewPage()
        }

        // Shortcut Favorite
        binding.shortcutFavorite.setOnClickListener {
            (activity as? MainActivity)?.openFavoritePage()
        }

        // Shortcut Booking
        binding.shortcutBooking.setOnClickListener {
            (activity as? MainActivity)?.openBookPage()
        }

        // Action All Rooms
        binding.actionAllRooms.setOnClickListener {
            (activity as? MainActivity)?.openRoomsPage()
        }
    }

    private fun setupRoomCards() {

        // Signature Room
        binding.cardSignature.setOnClickListener {
            (activity as? MainActivity)
                ?.openRoomDetail("signature")
        }

        // Deluxe Room
        binding.cardDeluxe.setOnClickListener {
            (activity as? MainActivity)
                ?.openRoomDetail("deluxe")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
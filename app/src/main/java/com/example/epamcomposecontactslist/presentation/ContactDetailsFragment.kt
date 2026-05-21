package com.example.epamcomposecontactslist.presentation

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.example.epamcomposecontactslist.R
import com.example.epamcomposecontactslist.databinding.FragmentContactDetailsBinding
import com.example.epamcomposecontactslist.ui.theme.EPAMComposeContactsListTheme
import kotlin.properties.Delegates

class ContactDetailsFragment : Fragment() {

    private var _binding: FragmentContactDetailsBinding? = null
    private val binding get() = _binding!!
    private var id by Delegates.notNull<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        id = requireArguments().getInt(ID_KEY)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentContactDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                EPAMComposeContactsListTheme {

                }
            }
        }
    }

    companion object {
        fun newInstance(id: Int): ContactDetailsFragment {
            val args = Bundle().apply {
                putInt(ID_KEY, id)
            }
            val fragment = ContactDetailsFragment()
            fragment.arguments = args
            return fragment
        }
    }

}

const val ID_KEY = "CONTACT_DETAILS_FRAGMENT_ID_KEY"
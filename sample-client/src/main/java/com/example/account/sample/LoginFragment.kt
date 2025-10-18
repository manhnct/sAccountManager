package com.example.account.sample

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.account.sample.databinding.FragmentLoginBinding
import com.example.account.sdk.model.DomainConfigParcel

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val vm: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.loginButton.setOnClickListener {
            val user = binding.username.text.toString()
            val pass = binding.password.text.toString()
            val domain = binding.domain.text.toString()
            val baseUrl = binding.baseUrl.text.toString()
            vm.login(user, pass, DomainConfigParcel(domain, baseUrl))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

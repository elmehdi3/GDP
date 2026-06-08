package com.example.gdp.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.gdp.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class SignupFragment : Fragment() {

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_signup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        val emailEditText = view.findViewById<TextInputEditText>(R.id.emailEditText)
        val passwordEditText = view.findViewById<TextInputEditText>(R.id.passwordEditText)
        val confirmPasswordEditText = view.findViewById<TextInputEditText>(R.id.confirmPasswordEditText)
        val signupButton = view.findViewById<Button>(R.id.signupButton)
        val loginTextView = view.findViewById<TextView>(R.id.loginTextView)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        
        val emailLayout = view.findViewById<TextInputLayout>(R.id.emailInputLayout)
        val passwordLayout = view.findViewById<TextInputLayout>(R.id.passwordInputLayout)
        val confirmLayout = view.findViewById<TextInputLayout>(R.id.confirmPasswordInputLayout)

        signupButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirm = confirmPasswordEditText.text.toString().trim()

            if (validateInput(email, password, confirm, emailLayout, passwordLayout, confirmLayout)) {
                progressBar.visibility = View.VISIBLE
                signupButton.isEnabled = false

                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        progressBar.visibility = View.GONE
                        signupButton.isEnabled = true
                        if (task.isSuccessful) {
                            Toast.makeText(requireContext(), "Account created!", Toast.LENGTH_SHORT).show()
                            findNavController().navigate(R.id.action_signupFragment_to_homeFragment)
                        } else {
                            Toast.makeText(requireContext(), "Signup failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }

        loginTextView.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun validateInput(
        email: String, 
        pass: String, 
        confirm: String,
        emailLayout: TextInputLayout, 
        passLayout: TextInputLayout,
        confirmLayout: TextInputLayout
    ): Boolean {
        var isValid = true
        
        if (email.isEmpty()) {
            emailLayout.error = "Email is required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.error = "Invalid email format"
            isValid = false
        } else {
            emailLayout.error = null
        }

        if (pass.isEmpty()) {
            passLayout.error = "Password is required"
            isValid = false
        } else if (pass.length < 6) {
            passLayout.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            passLayout.error = null
        }

        if (confirm != pass) {
            confirmLayout.error = "Passwords do not match"
            isValid = false
        } else {
            confirmLayout.error = null
        }

        return isValid
    }
}

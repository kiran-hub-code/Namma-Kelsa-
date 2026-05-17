package com.nammakelsa.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {

    private lateinit var txtName: TextView
    private lateinit var txtSkill: TextView
    private lateinit var txtPhone: TextView
    private lateinit var txtLocation: TextView
    private lateinit var txtWage: TextView
    private lateinit var txtAvailable: TextView
    private lateinit var btnLogout: Button
    private lateinit var btnEditProfile: Button
    private lateinit var btnLoginProfile: Button
    private lateinit var cardProfileInfo: CardView
    private lateinit var layoutNotLoggedIn: LinearLayout

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        txtName = view.findViewById(R.id.txtName)
        txtSkill = view.findViewById(R.id.txtSkill)
        txtPhone = view.findViewById(R.id.txtPhone)
        txtLocation = view.findViewById(R.id.txtLocation)
        txtWage = view.findViewById(R.id.txtWage)
        txtAvailable = view.findViewById(R.id.txtAvailable)
        btnLogout = view.findViewById(R.id.btnLogoutProfile)
        btnEditProfile = view.findViewById(R.id.btnEditProfile)
        btnLoginProfile = view.findViewById(R.id.btnLoginProfile)
        cardProfileInfo = view.findViewById(R.id.cardProfileInfo)
        layoutNotLoggedIn = view.findViewById(R.id.layoutNotLoggedIn)

        checkUserStatus()

        btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
            checkUserStatus()
        }

        btnLoginProfile.setOnClickListener {
            startActivity(Intent(activity, LoginActivity::class.java))
        }

        btnEditProfile.setOnClickListener {
            startActivity(Intent(activity, WorkerProfileActivity::class.java))
        }

        return view
    }

    private fun checkUserStatus() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            layoutNotLoggedIn.visibility = View.GONE
            cardProfileInfo.visibility = View.VISIBLE
            btnEditProfile.visibility = View.VISIBLE
            btnLogout.visibility = View.VISIBLE
            loadWorkerData(currentUser.uid)
        } else {
            layoutNotLoggedIn.visibility = View.VISIBLE
            cardProfileInfo.visibility = View.GONE
            btnEditProfile.visibility = View.GONE
            btnLogout.visibility = View.GONE
        }
    }

    private fun loadWorkerData(userId: String) {
        firestore.collection("workers").document(userId)
            .addSnapshotListener { document, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                if (document != null && document.exists()) {
                    txtName.text = "Name: ${document.getString("name")}"
                    txtSkill.text = "Skill: ${document.getString("skill")}"
                    txtPhone.text = "Phone: ${document.getString("phone")}"
                    txtLocation.text = "Location: ${document.getString("location")}"
                    txtWage.text = "Daily Wage: ₹${document.getString("wage")}"
                    
                    val available = document.getBoolean("available") ?: false
                    txtAvailable.text = if (available) "Available for Work" else "Not Available"
                    txtAvailable.setTextColor(if (available) 0xFF4CAF50.toInt() else 0xFFFF5252.toInt())
                }
            }
    }
}

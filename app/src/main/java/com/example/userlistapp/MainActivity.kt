package com.example.userlistapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.JsonHttpResponseHandler
import cz.msebera.android.httpclient.Header
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var button: Button
    private val userList = mutableListOf<User>()
    private val client = AsyncHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        button = findViewById(R.id.button)
        recyclerView.layoutManager = LinearLayoutManager(this)

        button.setOnClickListener {
            fetchUsers()
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun fetchUsers() {
        val url = "https://jsonplaceholder.typicode.com/users"

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.VISIBLE

        client.get(url, object : JsonHttpResponseHandler() {

            override fun onSuccess(
                statusCode: Int,
                headers: Array<Header>?,
                response: JSONArray?
            ) {
                progressBar.visibility = View.GONE
                userList.clear()

                if (response != null) {
                    for (i in 0 until response.length()) {
                        val obj: JSONObject = response.getJSONObject(i)
                        val name = obj.getString("name")
                        val email = obj.getString("email")
                        val phone = obj.getString("phone")

                        userList.add(User(name, email, phone))
                    }

                    recyclerView.adapter = UserAdapter(this@MainActivity, userList)

                    Toast.makeText(
                        this@MainActivity,
                        "Fetched ${userList.size} users!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                statusCode: Int,
                headers: Array<Header>?,
                throwable: Throwable?,
                errorResponse: JSONObject?
            ) {
                progressBar.visibility = View.GONE
                Toast.makeText(
                    this@MainActivity,
                    "Failed to fetch data.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}

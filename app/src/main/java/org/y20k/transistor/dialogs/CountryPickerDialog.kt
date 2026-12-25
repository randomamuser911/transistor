package org.y20k.transistor.dialogs

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import org.y20k.transistor.R
import org.y20k.transistor.helpers.Countries

class CountryPickerDialog(
    private val context: Context,
    private val selectedCountryCode: String,
    private val listener: Listener
) {

    fun interface Listener {
        fun onCountrySelected(countryCode: String)
    }

    private val allCountries: List<Countries.Country> by lazy {
        listOf(Countries.Country(String(), context.getString(R.string.discover_country_all))) + Countries.all()
    }
    private var visibleCountries: List<Countries.Country> = emptyList()
    private var dialog: AlertDialog? = null

    fun show() {
        val view: View = LayoutInflater.from(context).inflate(R.layout.dialog_country_picker, null)
        val searchInput: TextInputEditText = view.findViewById(R.id.country_search_input)
        val recyclerView: RecyclerView = view.findViewById(R.id.country_list)
        val adapter: CountryAdapter = CountryAdapter()
        visibleCountries = allCountries
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) { }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { }
            override fun afterTextChanged(s: Editable?) {
                val query: String = s?.toString()?.trim().orEmpty()
                visibleCountries = if (query.isEmpty()) {
                    allCountries
                } else {
                    allCountries.filter { country ->
                        country.name.contains(query, ignoreCase = true) || country.code.equals(query, ignoreCase = true)
                    }
                }
                adapter.notifyDataSetChanged()
            }
        })
        dialog = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.discover_country_filter_title)
            .setView(view)
            .setNegativeButton(R.string.dialog_generic_button_cancel, null)
            .create()
        dialog?.show()
    }

    private inner class CountryAdapter : RecyclerView.Adapter<CountryAdapter.CountryViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountryViewHolder {
            val view: View = LayoutInflater.from(parent.context).inflate(R.layout.element_country_row, parent, false)
            return CountryViewHolder(view)
        }

        override fun onBindViewHolder(holder: CountryViewHolder, position: Int) {
            val country: Countries.Country = visibleCountries[position]
            holder.nameView.text = country.name
            holder.checkView.visibility = if (country.code == selectedCountryCode) View.VISIBLE else View.GONE
            holder.itemView.setOnClickListener {
                listener.onCountrySelected(country.code)
                dialog?.dismiss()
            }
        }

        override fun getItemCount(): Int = visibleCountries.size

        inner class CountryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val nameView: MaterialTextView = itemView.findViewById(R.id.country_row_name)
            val checkView: ImageView = itemView.findViewById(R.id.country_row_check)
        }
    }
}

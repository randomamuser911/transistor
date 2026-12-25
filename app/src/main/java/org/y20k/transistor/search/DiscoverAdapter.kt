/*
 * DiscoverAdapter.kt
 * Implements the DiscoverAdapter class
 * A DiscoverAdapter provides the station list of the Discover tab - results
 * come straight from the radio-browser.info directory and can be added to
 * the collection with one tap
 *
 * This file is part of
 * TRANSISTOR - Radio App for Android
 *
 * Copyright (c) 2015-26 - Y20K.org
 * Licensed under the MIT-License
 * http://opensource.org/licenses/MIT
 */


package org.y20k.transistor.search

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.color.MaterialColors
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.textview.MaterialTextView
import org.y20k.transistor.R
import org.y20k.transistor.helpers.Countries


/*
 * DiscoverAdapter class
 */
class DiscoverAdapter(private val listener: DiscoverAdapterListener): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    /* Listener Interface */
    interface DiscoverAdapterListener {
        fun onDiscoverResultTapped(result: RadioBrowserResult)
        fun onDiscoverPreviewTapped(result: RadioBrowserResult)
    }


    /* Main class variables */
    private var results: List<RadioBrowserResult> = listOf()
    private var addedStationUuids: Set<String> = emptySet()
    private var previewStreamUri: String? = null


    /* Updates the list of results */
    fun setResults(newResults: List<RadioBrowserResult>) {
        results = newResults
        notifyDataSetChanged()
    }


    /* Updates the set of stations that are already in the collection */
    fun setAddedStationUuids(uuids: Set<String>) {
        addedStationUuids = uuids
        if (results.isNotEmpty()) notifyDataSetChanged()
    }


    /* Sets the stream that is currently being previewed - its row shows a stop button */
    fun setPreviewStreamUri(streamUri: String?) {
        if (previewStreamUri == streamUri) return
        previewStreamUri = streamUri
        if (results.isNotEmpty()) notifyDataSetChanged()
    }


    /* Overrides onCreateViewHolder from RecyclerView.Adapter */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val v: View = LayoutInflater.from(parent.context).inflate(R.layout.element_discover_result, parent, false)
        return DiscoverViewHolder(v)
    }


    /* Overrides getItemCount from RecyclerView.Adapter */
    override fun getItemCount(): Int {
        return results.size
    }


    /* Overrides onBindViewHolder from RecyclerView.Adapter */
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val discoverViewHolder: DiscoverViewHolder = holder as DiscoverViewHolder
        val result: RadioBrowserResult = results[position]
        discoverViewHolder.nameView.text = result.name
        val metaParts: MutableList<String> = mutableListOf()
        val countryName: String = Countries.nameForCode(result.countrycode)
        if (countryName.isNotEmpty()) metaParts.add(countryName)
        if (result.codec.isNotEmpty()) {
            val codecText: String = if (result.bitrate > 0) {
                "${result.codec.uppercase()} ${result.bitrate} kbps"
            } else {
                result.codec.uppercase()
            }
            metaParts.add(codecText)
        }
        discoverViewHolder.metaView.text = metaParts.joinToString(" · ")
        if (result.favicon.isNotEmpty()) {
            Glide.with(discoverViewHolder.iconView)
                .load(result.favicon)
                .placeholder(R.drawable.ic_default_station_image_64dp)
                .error(R.drawable.ic_default_station_image_64dp)
                .into(discoverViewHolder.iconView)
        } else {
            discoverViewHolder.iconView.setImageResource(R.drawable.ic_default_station_image_64dp)
        }
        val context = discoverViewHolder.itemView.context
        val alreadyAdded: Boolean = addedStationUuids.contains(result.stationuuid)
        discoverViewHolder.addStateIcon.setImageResource(if (alreadyAdded) R.drawable.ic_check_18dp else R.drawable.ic_add_18dp)
        discoverViewHolder.addStateIcon.isVisible = true
        val isPreviewing: Boolean = previewStreamUri != null && previewStreamUri == result.url_resolved
        discoverViewHolder.previewButton.setImageResource(if (isPreviewing) R.drawable.ic_stop_24dp else R.drawable.ic_play_24dp)
        val previewBgAttr: Int = if (isPreviewing) {
            androidx.appcompat.R.attr.colorPrimary
        } else {
            com.google.android.material.R.attr.colorPrimaryContainer
        }
        discoverViewHolder.previewButton.backgroundTintList = ColorStateList.valueOf(MaterialColors.getColor(context, previewBgAttr, 0))
        discoverViewHolder.previewButton.setOnClickListener {
            listener.onDiscoverPreviewTapped(result)
        }
        discoverViewHolder.itemView.setOnClickListener {
            listener.onDiscoverResultTapped(result)
        }
    }


    /*
     * Inner class: ViewHolder for a discover result
     */
    private inner class DiscoverViewHolder (resultRowLayout: View): RecyclerView.ViewHolder(resultRowLayout) {
        val iconView: ShapeableImageView = resultRowLayout.findViewById(R.id.discover_station_icon)
        val nameView: MaterialTextView = resultRowLayout.findViewById(R.id.discover_station_name)
        val metaView: MaterialTextView = resultRowLayout.findViewById(R.id.discover_station_meta)
        val previewButton: ImageButton = resultRowLayout.findViewById(R.id.discover_preview_button)
        val addStateIcon: ImageView = resultRowLayout.findViewById(R.id.discover_add_state_icon)
    }
    /*
     * End of inner class
     */

}

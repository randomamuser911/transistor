/*
 * CollectionAdapter.kt
 * Implements the CollectionAdapter class
 * A CollectionAdapter is a custom adapter providing station card views for a RecyclerView
 *
 * This file is part of
 * TRANSISTOR - Radio App for Android
 *
 * Copyright (c) 2015-26 - Y20K.org
 * Licensed under the MIT-License
 * http://opensource.org/licenses/MIT
 */


package org.y20k.transistor.collection

import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.Group
import androidx.core.net.toUri
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.y20k.transistor.Keys
import org.y20k.transistor.R
import org.y20k.transistor.core.Collection
import org.y20k.transistor.core.Station
import org.y20k.transistor.dialogs.YesNoDialog
import org.y20k.transistor.helpers.CollectionHelper
import org.y20k.transistor.helpers.Countries
import org.y20k.transistor.helpers.FileHelper
import org.y20k.transistor.helpers.NetworkHelper
import org.y20k.transistor.helpers.PreferencesHelper
import org.y20k.transistor.helpers.ShortcutHelper
import org.y20k.transistor.helpers.UiHelper
import org.y20k.transistor.helpers.UpdateHelper
import java.io.File
import java.util.GregorianCalendar
import java.util.Locale


/*
 * CollectionAdapter class
 */
class CollectionAdapter(private val context: Context, private val collectionAdapterListener: CollectionAdapterListener, private val yesNoDialogListener: YesNoDialog.YesNoDialogListener) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), UpdateHelper.UpdateHelperListener {

    /* Define log tag */
    private val TAG: String = CollectionAdapter::class.java.simpleName


    /* Main class variables */
    private lateinit var collectionViewModel: CollectionViewModel
    private var collection: Collection = Collection()
    private var editStationsEnabled: Boolean = PreferencesHelper.loadEditStationsEnabled()
    private var tapAnywherePlaybackEnabled: Boolean = PreferencesHelper.loadTapAnyWherePlayback()
    private var editStationStreamsEnabled: Boolean = PreferencesHelper.loadEditStreamUrisEnabled()
    private var expandedStationUuid: String = PreferencesHelper.loadStationListStreamUuid()
    private var expandedStationPosition: Int = -1
    private var favoritesOnly: Boolean = false
    private var displayIndices: MutableList<Int> = mutableListOf()


    /* Listener Interface */
    interface CollectionAdapterListener {
        fun onPlayButtonTapped(stationPosition: Int)
        fun onAddNewButtonTapped()
        fun onChangeImageButtonTapped(stationUuid: String)
        fun onStationCardTapped()
    }


    /* Toggles between all stations and favorites only - returns the number of displayed stations */
    fun setFavoritesOnly(enabled: Boolean): Int {
        favoritesOnly = enabled
        expandedStationPosition = -1
        expandedStationUuid = String()
        rebuildDisplayIndices()
        notifyDataSetChanged()
        return displayIndices.size
    }


    /* Tells whether the favorites filter is active */
    fun isFavoritesOnly(): Boolean {
        return favoritesOnly
    }


    /* Rebuilds the list of collection indices that are currently displayed */
    private fun rebuildDisplayIndices() {
        displayIndices.clear()
        collection.stations.forEachIndexed { index, station ->
            if (!favoritesOnly || station.starred) {
                displayIndices.add(index)
            }
        }
    }


    /* Returns the station displayed at the given adapter position */
    private fun stationForPosition(position: Int): Station {
        return collection.stations[displayIndices[position]]
    }


    /* Translates an adapter position into a position within the full collection */
    private fun originalPosition(displayPosition: Int): Int {
        return if (displayPosition in displayIndices.indices) displayIndices[displayPosition] else displayPosition
    }


    /* Translates an adapter position into a position within the full collection - public for touch helpers */
    fun getOriginalPosition(displayPosition: Int): Int {
        return originalPosition(displayPosition)
    }


    /* Translates a position within the full collection into an adapter position - returns -1 if the station is not displayed */
    fun getDisplayPosition(originalPosition: Int): Int {
        return displayIndices.indexOf(originalPosition)
    }


    /* Resets the swipe state of the card at the given original position */
    fun resetStationSwipe(originalPosition: Int) {
        val displayPosition: Int = getDisplayPosition(originalPosition)
        if (displayPosition != -1) {
            notifyItemChanged(displayPosition)
        }
    }


    /* Overrides onAttachedToRecyclerView */
    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        // create view model and observe changes in collection view model
        collectionViewModel = ViewModelProvider(context as AppCompatActivity).get(CollectionViewModel::class.java)
        observeCollectionViewModel(context as LifecycleOwner)
        // start listening for changes in shared preferences
        PreferencesHelper.registerPreferenceChangeListener(sharedPreferenceChangeListener)
    }


    /* Overrides onDetachedFromRecyclerView */
    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        // stop listening for changes in shared preferences
        PreferencesHelper.unregisterPreferenceChangeListener(sharedPreferenceChangeListener)
    }

    /* Overrides onCreateViewHolder */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        when (viewType) {
            Keys.VIEW_TYPE_ADD_NEW -> {
                // get view, put view into holder and return
                val v = LayoutInflater.from(parent.context).inflate(R.layout.card_add_new_station, parent, false)
                return AddNewViewHolder(v)
            }
            else -> {
                // get view, put view into holder and return
                val v = LayoutInflater.from(parent.context).inflate(R.layout.card_station, parent, false)
                return StationViewHolder(v)
            }
        }
    }


    /* Overrides onBindViewHolder */
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        when (holder) {

            is AddNewViewHolder -> {
                val addNewViewHolder: AddNewViewHolder = holder
                addNewViewHolder.addNewStationView.setOnClickListener {
                    collectionAdapterListener.onAddNewButtonTapped()
                }
            }

            // CASE STATION CARD
            is StationViewHolder -> {
                // get station from position
                val station: Station = stationForPosition(position)

                // get reference to StationViewHolder
                val stationViewHolder: StationViewHolder = holder

                setStationName(stationViewHolder, station, position)
                setStationMeta(stationViewHolder, station)
                setStationImage(stationViewHolder, station, position)
                setStationButtons(stationViewHolder, station)
                setEditViews(stationViewHolder, station)

                when {
                    expandedStationUuid.isNotEmpty() && station.uuid == expandedStationUuid -> {
                        stationViewHolder.stationNameView.isVisible = false
                        stationViewHolder.stationMetaView.isVisible = false
                        stationViewHolder.nowPlayingIndicatorView.isGone = true
                        stationViewHolder.playButtonView.isGone = true
                        stationViewHolder.starredToggleView.isGone = true
                        stationViewHolder.editViews.isVisible = true
                        if (editStationStreamsEnabled) {
                            stationViewHolder.stationUriEditView.isVisible = true
                            stationViewHolder.stationUriEditView.imeOptions = EditorInfo.IME_ACTION_DONE
                        } else {
                            stationViewHolder.stationUriEditView.isGone = true
                            stationViewHolder.stationNameEditView.imeOptions = EditorInfo.IME_ACTION_DONE
                        }
                    }
                    else -> {
                        stationViewHolder.stationNameView.isVisible = true
                        stationViewHolder.stationMetaView.isVisible = true
                        stationViewHolder.nowPlayingIndicatorView.isVisible = station.isPlaying
                        stationViewHolder.playButtonView.isVisible = true
                        stationViewHolder.starredToggleView.isVisible = true
                        stationViewHolder.editViews.isGone = true
                        stationViewHolder.stationUriEditView.isGone = true
                    }
                }
            }
        }
    }


    /* Overrides onStationUpdated from UpdateHelperListener */
    override fun onStationUpdated(collection: Collection, positionPriorUpdate: Int, positionAfterUpdate: Int) {
        if (favoritesOnly) {
            // the filter changes positions - redraw the whole list
            rebuildDisplayIndices()
            notifyDataSetChanged()
            return
        }
        // check if position has changed after update and move stations around if necessary
        if (positionPriorUpdate != positionAfterUpdate && positionPriorUpdate != -1 && positionAfterUpdate != -1) {
            notifyItemMoved(positionPriorUpdate, positionAfterUpdate)
            notifyItemChanged(positionPriorUpdate)
        }
        // update station (e.g. name)
        notifyItemChanged(positionAfterUpdate)
    }


    /* Sets the station name view */
    private fun setStationName(stationViewHolder: StationViewHolder, station: Station, position: Int) {
        stationViewHolder.stationNameView.text = station.name
    }


    private fun setStationMeta(stationViewHolder: StationViewHolder, station: Station) {
        val parts: MutableList<String> = mutableListOf()
        val countryName: String = Countries.nameForCode(station.countryCode)
        if (countryName.isNotEmpty()) parts.add(countryName)
        if (station.codec.isNotEmpty()) {
            val codecText: String = if (station.bitrate > 0) {
                "${station.codec.uppercase(Locale.getDefault())} ${station.bitrate} kbps"
            } else {
                station.codec.uppercase(Locale.getDefault())
            }
            parts.add(codecText)
        }
        stationViewHolder.stationMetaView.text = if (parts.isEmpty()) {
            context.getString(R.string.station_meta_live_radio)
        } else {
            parts.joinToString(" · ")
        }
    }


    /* Sets the edit views */
    private fun setEditViews(stationViewHolder: StationViewHolder, station: Station) {
        stationViewHolder.stationNameEditView.setText(station.name, TextView.BufferType.EDITABLE)
        stationViewHolder.stationUriEditView.setText(station.getStreamUri(), TextView.BufferType.EDITABLE)
        stationViewHolder.stationUriEditView.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                handleStationUriInput(stationViewHolder, s, station)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {  }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {  }
        })
        stationViewHolder.cancelButton.setOnClickListener {
            val position: Int = stationViewHolder.adapterPosition
            toggleEditViews(position, station.uuid)
            UiHelper.hideSoftKeyboard(context, stationViewHolder.stationNameEditView)
        }
        stationViewHolder.saveButton.setOnClickListener {
            val position: Int = stationViewHolder.adapterPosition
            toggleEditViews(position, station.uuid)
            val streamContent: String = stationViewHolder.saveButton.getTag(R.id.station_stream_content_type) as? String ?: station.streamContent
            saveStation(station, originalPosition(position), stationViewHolder.stationNameEditView.text.toString(), stationViewHolder.stationUriEditView.text.toString(), streamContent = streamContent)
            UiHelper.hideSoftKeyboard(context, stationViewHolder.stationNameEditView)
        }
        stationViewHolder.placeOnHomeScreenButton.setOnClickListener {
            val position: Int = stationViewHolder.adapterPosition
            ShortcutHelper.placeShortcut(context, station)
            toggleEditViews(position, station.uuid)
            UiHelper.hideSoftKeyboard(context, stationViewHolder.stationNameEditView)
        }
        stationViewHolder.stationImageChangeView.setOnClickListener {
            val position: Int = stationViewHolder.adapterPosition
            collectionAdapterListener.onChangeImageButtonTapped(station.uuid)
            toggleEditViews(position, station.uuid)
            UiHelper.hideSoftKeyboard(context, stationViewHolder.stationNameEditView)
        }
    }


    /* Shows / hides the edit view for a station */
    private fun toggleEditViews(position: Int, stationUuid: String) {
        when (stationUuid) {
            // CASE: this station's edit view is already expanded
            expandedStationUuid -> {
                // reset currently expanded info (both uuid and position)
                saveStationListExpandedState()
                // update station view
                notifyItemChanged(position)
            }
            // CASE: this station's edit view is not yet expanded
            else -> {
                // remember previously expanded position
                val previousExpandedStationPosition: Int = expandedStationPosition
                // if station was expanded - collapse it
                if (previousExpandedStationPosition > -1 && previousExpandedStationPosition < collection.stations.size) notifyItemChanged(previousExpandedStationPosition)
                // store current station as the expanded one
                saveStationListExpandedState(position, stationUuid)
                // update station view
                notifyItemChanged(expandedStationPosition)
            }
        }
    }


    /* Sets the station image view */
    private fun setStationImage(stationViewHolder: StationViewHolder, station: Station, position: Int) {
        val stationImageFile = File(station.image.toUri().path ?: "")
        Glide.with(context)
            .load(station.image)
            .signature(ObjectKey(stationImageFile.lastModified()))
            .placeholder(R.drawable.ic_default_station_image_64dp)
            .error(R.drawable.ic_default_station_image_64dp)
            .into(stationViewHolder.stationImageView)
        if (station.imageColor != -1) {
            stationViewHolder.stationImageView.setBackgroundColor(station.imageColor)
        }
        stationViewHolder.stationImageView.contentDescription = "${context.getString(R.string.descr_player_station_image)}: ${station.name}"
    }


    private fun resolveColor(attrRes: Int): Int {
        return MaterialColors.getColor(context, attrRes, 0)
    }


    private fun setStationButtons(stationViewHolder: StationViewHolder, station: Station) {
        val density: Float = context.resources.displayMetrics.density
        if (station.isPlaying) {
            stationViewHolder.playButtonView.setImageResource(R.drawable.ic_stop_24dp)
            stationViewHolder.playButtonView.backgroundTintList = ColorStateList.valueOf(resolveColor(androidx.appcompat.R.attr.colorPrimary))
            stationViewHolder.stationCardView.strokeWidth = (2 * density).toInt()
            stationViewHolder.stationCardView.strokeColor = resolveColor(androidx.appcompat.R.attr.colorPrimary)
        } else {
            stationViewHolder.playButtonView.setImageResource(R.drawable.ic_play_24dp)
            stationViewHolder.playButtonView.backgroundTintList = ColorStateList.valueOf(resolveColor(com.google.android.material.R.attr.colorPrimaryContainer))
            stationViewHolder.stationCardView.strokeWidth = (1 * density).toInt()
            stationViewHolder.stationCardView.strokeColor = resolveColor(com.google.android.material.R.attr.colorOutlineVariant)
        }
        stationViewHolder.nowPlayingIndicatorView.isVisible = station.isPlaying
        when (station.starred) {
            true -> {
                stationViewHolder.starredToggleView.setImageResource(R.drawable.ic_star_default_24dp)
                stationViewHolder.starredToggleView.setColorFilter(resolveColor(androidx.appcompat.R.attr.colorPrimary))
            }
            false -> {
                stationViewHolder.starredToggleView.setImageResource(R.drawable.ic_star_outline_24dp)
                stationViewHolder.starredToggleView.setColorFilter(resolveColor(com.google.android.material.R.attr.colorOnSurfaceVariant))
            }
        }
        stationViewHolder.starredToggleView.setOnClickListener {
            toggleStarredStation(context, originalPosition(stationViewHolder.adapterPosition))
        }
        stationViewHolder.playButtonView.setOnClickListener {
                collectionAdapterListener.onPlayButtonTapped(originalPosition(stationViewHolder.adapterPosition))
        }
        stationViewHolder.stationCardView.setOnClickListener {
            if (tapAnywherePlaybackEnabled) {
                stationViewHolder.playButtonView.performClick()
            } else {
                collectionAdapterListener.onStationCardTapped()
            }
        }
        stationViewHolder.stationCardView.setOnLongClickListener {
            if (editStationsEnabled) {
                val position: Int = stationViewHolder.adapterPosition
                toggleEditViews(position, station.uuid)
                return@setOnLongClickListener true
            } else {
                return@setOnLongClickListener false
            }
        }
        stationViewHolder.stationCardView.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        toggleStarredStation(context, originalPosition(stationViewHolder.adapterPosition))
                        return@setOnKeyListener true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        showDeleteStationDialog(yesNoDialogListener, originalPosition(stationViewHolder.adapterPosition))
                        return@setOnKeyListener true
                    }
                    else -> return@setOnKeyListener false
                }
            } else return@setOnKeyListener false
        }
    }


    /* Checks if stream uri input is valid - a bit hacky: attach the detected content type as a tag to the save button */
    private fun handleStationUriInput(stationViewHolder: StationViewHolder, s: Editable?, station: Station) {
        if (editStationStreamsEnabled) {
            val input: String = s.toString()
            if (input == station.getStreamUri()) {
                // enable save button
                stationViewHolder.saveButton.isEnabled = true
                stationViewHolder.saveButton.setTag(R.id.station_stream_content_type, station.streamContent)
            } else {
                // 1. disable save button
                stationViewHolder.saveButton.isEnabled = false
                stationViewHolder.saveButton.setTag(R.id.station_stream_content_type, String())
                // 2. check for valid station uri - and re-enable button
                if (input.startsWith("http")) {
                    // detect content type on background thread
                    CoroutineScope(IO).launch {
                        val contentType: String = NetworkHelper.detectContentType(input).type.lowercase(Locale.getDefault())
                        // CASE: stream address detected
                        if (Keys.MIME_TYPES_MPEG.contains(contentType) or
                                Keys.MIME_TYPES_OGG.contains(contentType) or
                                Keys.MIME_TYPES_AAC.contains(contentType) or
                                Keys.MIME_TYPES_HLS.contains(contentType)) {
                            // re-enable save button
                            withContext(Main) {
                                stationViewHolder.saveButton.isEnabled = true
                                stationViewHolder.saveButton.setTag(R.id.station_stream_content_type, contentType)
                            }
                        }
                    }
                }
            }
        }
    }


    /* Overrides onBindViewHolder */
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int, payloads: List<Any>) {

        if (payloads.isEmpty()) {
            // call regular onBindViewHolder method
            onBindViewHolder(holder, position)

        } else if (holder is StationViewHolder) {
            // get station from position
            val station = if (holder.adapterPosition in displayIndices.indices) stationForPosition(holder.adapterPosition) else return

            // get reference to StationViewHolder
            val stationViewHolder = holder

            for (data in payloads) {
                when (data as Int) {
                    Keys.HOLDER_UPDATE_COVER -> {
                        // todo implement
                    }
                    Keys.HOLDER_UPDATE_NAME -> {
                        // todo implement
                    }
                    Keys.HOLDER_UPDATE_PLAYBACK_STATE -> {
                        // todo implement
                    }
                    Keys.HOLDER_UPDATE_PLAYBACK_PROGRESS -> {
                        // todo implement
                    }
                    Keys.HOLDER_UPDATE_DOWNLOAD_STATE -> {
                        // todo implement
                    }
                }
            }
        }
    }


    /* Overrides getItemViewType */
    override fun getItemViewType(position: Int): Int {
        when (isPositionFooter(position)) {
            true -> return Keys.VIEW_TYPE_ADD_NEW
            false -> return Keys.VIEW_TYPE_STATION
        }
    }


    /* Overrides getItemCount */
    override fun getItemCount(): Int {
        // +1 ==> the add station card (stations tab only)
        return displayIndices.size + if (favoritesOnly) 0 else 1
    }


    /* Removes a station from collection */
    fun removeStation(context: Context, position: Int) {
        if (position !in collection.stations.indices) return
        val newCollection = collection.deepCopy()
        // delete images assets
        CollectionHelper.deleteStationImages(context, newCollection.stations[position])
        // remove station from collection
        newCollection.stations.removeAt(position)
        collection = newCollection
        // rebuild the position map BEFORE notifying - the adapter reports its item count from it
        // and notifyItemRemoved against a stale count crashes the next RecyclerView layout pass
        rebuildDisplayIndices()
        // update list
        when (favoritesOnly) {
            true -> notifyDataSetChanged()
            false -> notifyItemRemoved(position)
        }
        // save collection and broadcast changes
        CollectionHelper.saveCollection(context, newCollection, async = false)
    }


    /* Show the delete station dialog */
    fun showDeleteStationDialog(yesNoDialogListener: YesNoDialog.YesNoDialogListener, position: Int) {
        val station: Station = collection.stations.getOrNull(position) ?: return
        val dialogMessage: String = "${context.getString(R.string.dialog_yes_no_message_remove_station)}\n\n- ${station.name}"
        YesNoDialog(yesNoDialogListener).show(context = context, type = Keys.DIALOG_REMOVE_STATION, messageString = dialogMessage, yesButton = R.string.dialog_yes_no_positive_button_remove_station, payload = position)
    }


    /* Toggles starred status of a station */
    fun toggleStarredStation(context: Context, position: Int) {
        if (position !in collection.stations.indices) return
        // update view (reset "swipe" state of station card)
        resetStationSwipe(position)
        // mark starred
        val stationUuid: String = collection.stations[position].uuid
        collection.stations[position].apply { starred = !starred }
        // sort collection
        collection = CollectionHelper.sortCollection(collection)
        // update list
        when (favoritesOnly) {
            true -> {
                rebuildDisplayIndices()
                notifyDataSetChanged()
            }
            false -> {
                rebuildDisplayIndices()
                notifyItemMoved(position, CollectionHelper.getStationPosition(collection, stationUuid))
            }
        }
        // save collection and broadcast changes
        CollectionHelper.saveCollection(context, collection)
    }


    /* Saves edited station */
    private fun saveStation(station: Station, position: Int, stationName:String, streamUri: String, streamContent: String) {
        // update station name and stream uri
        collection.stations.forEach {
            if (it.uuid == station.uuid) {
                it.modificationDate = GregorianCalendar.getInstance().time
                if (stationName.isNotEmpty()) {
                    it.name = stationName
                    it.nameManuallySet = true
                }
                if (streamUri.isNotEmpty()) {
                    it.streamUris[0] = streamUri
                }
                it.streamContent = streamContent
            }
        }
        // sort and save collection
        collection = CollectionHelper.sortCollection(collection)
        // update list
        when (favoritesOnly) {
            true -> {
                rebuildDisplayIndices()
                notifyDataSetChanged()
            }
            false -> {
                val newPosition: Int = CollectionHelper.getStationPosition(collection, station.uuid)
                if (position != newPosition && newPosition != -1) {
                    notifyItemMoved(position, newPosition)
                    notifyItemChanged(position)
                }
            }
        }
        // save collection and broadcast changes
        CollectionHelper.saveCollection(context, collection)
    }


//    /* Initiates update of a station's information */ // todo move to CollectionHelper
//    private fun updateStation(context: Context, station: Station) {
//        if (station.radioBrowserStationUuid.isNotEmpty()) {
//            // get updated station from radio browser - results are handled by onRadioBrowserSearchResults
//            val radioBrowserSearch: RadioBrowserSearch = RadioBrowserSearch(context, this)
//            radioBrowserSearch.searchStation(context, station.radioBrowserStationUuid, Keys.SEARCH_TYPE_BY_UUID)
//        } else if (station.remoteStationLocation.isNotEmpty()) {
//            // download playlist // todo check content type detection is necessary here
//            DownloadHelper.downloadPlaylists(context, arrayOf(station.remoteStationLocation))
//        } else {
//            Log.w(TAG, "Unable to update station: ${station.name}.")
//        }
//    }



    /* Determines if position is last */
    private fun isPositionFooter(position: Int): Boolean {
        return !favoritesOnly && position == displayIndices.size
    }


    /* Updates the station list - redraws the views with changed content */
    private fun updateRecyclerView(oldCollection: Collection, newCollection: Collection) {
        collection = newCollection
        rebuildDisplayIndices()
        if (favoritesOnly) {
            // the filter changes positions - redraw the whole list
            notifyDataSetChanged()
        } else if (oldCollection.stations.size == 0 && newCollection.stations.size > 0) {
            // data set has been initialized - redraw the whole list
            notifyDataSetChanged()
        } else {
            // calculate differences between current collection and new collection - and inform this adapter about the changes
            val diffResult = DiffUtil.calculateDiff(CollectionDiffCallback(oldCollection, newCollection), true)
            diffResult.dispatchUpdatesTo(this@CollectionAdapter)
        }
    }


    /* Updates and saves state of expanded station edit view in list */
    private fun saveStationListExpandedState(position: Int = -1, stationStreamUri: String = String()) {
        expandedStationUuid = stationStreamUri
        expandedStationPosition = position
        PreferencesHelper.saveStationListStreamUuid(expandedStationUuid)
    }


    /* Observe view model of station collection*/
    private fun observeCollectionViewModel(owner: LifecycleOwner) {
        collectionViewModel.collectionLiveData.observe(owner, Observer<Collection> { newCollection ->
            updateRecyclerView(collection, newCollection)
        })
    }


    /*
     * Defines the listener for changes in shared preferences
     */
    private val sharedPreferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
        when (key) {
            Keys.PREF_EDIT_STATIONS -> editStationsEnabled = PreferencesHelper.loadEditStationsEnabled()
            Keys.PREF_EDIT_STREAMS_URIS -> editStationStreamsEnabled = PreferencesHelper.loadEditStreamUrisEnabled()
            Keys.PREF_TAP_ANYWHERE_PLAYBACK -> tapAnywherePlaybackEnabled = PreferencesHelper.loadTapAnyWherePlayback()
        }
    }
    /*
     * End of declaration
     */


    /*
     * Inner class: ViewHolder for the Add New Station action
     */
    private inner class AddNewViewHolder (listItemAddNewLayout: View) : RecyclerView.ViewHolder(listItemAddNewLayout) {
        val addNewStationView: MaterialButton = listItemAddNewLayout.findViewById(R.id.card_add_new_station)
    }
    /*
     * End of inner class
     */


    /*
     * Inner class: ViewHolder for a station
     */
    private inner class StationViewHolder (stationCardLayout: View): RecyclerView.ViewHolder(stationCardLayout) {
        val stationCardView: MaterialCardView = stationCardLayout.findViewById(R.id.station_card)
        val stationImageView: ImageView = stationCardLayout.findViewById(R.id.station_icon)
        val stationNameView: TextView = stationCardLayout.findViewById(R.id.station_name)
        val stationMetaView: TextView = stationCardLayout.findViewById(R.id.station_meta)
        val starredToggleView: ImageButton = stationCardLayout.findViewById(R.id.starred_toggle)
        val nowPlayingIndicatorView: ImageView = stationCardLayout.findViewById(R.id.now_playing_indicator)
//        val menuButtonView: ImageView = stationCardLayout.findViewById(R.id.menu_button)
        val playButtonView: ImageButton = stationCardLayout.findViewById(R.id.playback_button)
        val editViews: Group = stationCardLayout.findViewById(R.id.default_edit_views)
        val stationImageChangeView: ImageView = stationCardLayout.findViewById(R.id.change_image_view)
        val stationNameEditView: TextInputEditText = stationCardLayout.findViewById(R.id.edit_station_name)
        val stationUriEditView: TextInputEditText = stationCardLayout.findViewById(R.id.edit_stream_uri)
        val placeOnHomeScreenButton: MaterialButton = stationCardLayout.findViewById(R.id.place_on_home_screen_button)
        val cancelButton: MaterialButton = stationCardLayout.findViewById(R.id.cancel_button)
        val saveButton: MaterialButton = stationCardLayout.findViewById(R.id.save_button)
        var streamContent: String = Keys.MIME_TYPE_UNSUPPORTED
    }
    /*
     * End of inner class
     */


    /*
     * Inner class: DiffUtil.Callback that determines changes in data - improves list performance
     */
    private inner class CollectionDiffCallback(val oldCollection: Collection, val newCollection: Collection): DiffUtil.Callback() {

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldStation: Station = oldCollection.stations[oldItemPosition]
            val newStation: Station = newCollection.stations[newItemPosition]
            return oldStation.uuid == newStation.uuid
        }

        override fun getOldListSize(): Int {
            return oldCollection.stations.size
        }

        override fun getNewListSize(): Int {
            return newCollection.stations.size
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldStation: Station = oldCollection.stations[oldItemPosition]
            val newStation: Station = newCollection.stations[newItemPosition]

            // compare relevant contents of a station
            if (oldStation.isPlaying != newStation.isPlaying) return false
            if (oldStation.uuid != newStation.uuid) return false
            if (oldStation.starred != newStation.starred) return false
            if (oldStation.name != newStation.name) return false
            if (oldStation.stream != newStation.stream) return false
            if (oldStation.remoteImageLocation != newStation.remoteImageLocation) return false
            if (oldStation.remoteStationLocation != newStation.remoteStationLocation) return false
            if (!oldStation.streamUris.containsAll(newStation.streamUris)) return false
            if (oldStation.imageColor != newStation.imageColor) return false
            if (oldStation.codec != newStation.codec) return false
            if (oldStation.bitrate != newStation.bitrate) return false
            if (oldStation.countryCode != newStation.countryCode) return false
            if (FileHelper.getFileSize(context, oldStation.image.toUri()) != FileHelper.getFileSize(context, newStation.image.toUri())) return false
            if (FileHelper.getFileSize(context, oldStation.smallImage.toUri()) != FileHelper.getFileSize(context, newStation.smallImage.toUri())) return false

            // none of the above -> contents are the same
            return true
        }
    }
    /*
     * End of inner class
     */
}

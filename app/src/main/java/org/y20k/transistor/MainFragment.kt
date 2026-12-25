/*
 * MainFragment.kt
 * Implements the MainFragment class
 * MainFragment is the fragment that hosts Transistor's three list pages:
 * Discover, Favorites and Saved Radios
 *
 * This file is part of
 * TRANSISTOR - Radio App for Android
 *
 * Copyright (c) 2015-26 - Y20K.org
 * Licensed under the MIT-License
 * http://opensource.org/licenses/MIT
 */


package org.y20k.transistor

import android.Manifest
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.transition.MaterialSharedAxis
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.view.isVisible
import org.y20k.transistor.collection.CollectionAdapter
import org.y20k.transistor.collection.CollectionViewModel
import org.y20k.transistor.core.Collection
import org.y20k.transistor.core.Station
import org.y20k.transistor.dialogs.AddStationDialog
import org.y20k.transistor.dialogs.CountryPickerDialog
import org.y20k.transistor.dialogs.FindStationDialog
import org.y20k.transistor.dialogs.YesNoDialog
import org.y20k.transistor.helpers.BackupHelper
import org.y20k.transistor.helpers.CollectionHelper
import org.y20k.transistor.helpers.Countries
import org.y20k.transistor.helpers.DownloadHelper
import org.y20k.transistor.helpers.FileHelper
import org.y20k.transistor.helpers.NetworkHelper
import org.y20k.transistor.helpers.PreferencesHelper
import org.y20k.transistor.helpers.UiHelper
import org.y20k.transistor.helpers.UpdateHelper
import org.y20k.transistor.search.DiscoverAdapter
import org.y20k.transistor.search.RadioBrowserResult
import org.y20k.transistor.search.RadioBrowserSearch
import org.y20k.transistor.ui.MainFragmentLayoutHolder


/*
 * MainFragment class
 */
class MainFragment: Fragment(),
    FindStationDialog.FindStationDialogListener,
    AddStationDialog.AddStationDialogListener,
    CollectionAdapter.CollectionAdapterListener,
    YesNoDialog.YesNoDialogListener,
    RadioBrowserSearch.RadioBrowserSearchListener,
    DiscoverAdapter.DiscoverAdapterListener {

    /* Define log tag */
    private val TAG: String = MainFragment::class.java.simpleName


    /* Main class variables */
    lateinit var layout: MainFragmentLayoutHolder
    private lateinit var collectionViewModel: CollectionViewModel
    private lateinit var savedStationsAdapter: CollectionAdapter
    private lateinit var favoritesAdapter: CollectionAdapter
    private lateinit var discoverAdapter: DiscoverAdapter
    private var pendingDeleteAdapter: CollectionAdapter? = null
    private var radioBrowserSearch: RadioBrowserSearch? = null
    private var discoverLoaded: Boolean = false
    private var selectedDiscoverGenre: String = PreferencesHelper.loadDiscoverGenre()
    private var selectedDiscoverCountry: String = PreferencesHelper.loadDiscoverCountry()
    private var collection: Collection = Collection()
    private var listLayoutState: Parcelable? = null
    private var tempStationUuid: String = String()


    /* Overrides onCreate from Fragment */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // handle back tap/gesture
        requireActivity().onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (isEnabled) {
                        isEnabled = false
                        activity?.onBackPressed()
                    }
                }
            })

        // Set exit transition for MainFragment
        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ true)
        reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, /* forward= */ false)

        // create view model and observe changes in collection view model
        collectionViewModel = ViewModelProvider(this)[CollectionViewModel::class.java]

        // create the adapters of the two station list pages
        savedStationsAdapter = CollectionAdapter(requireContext(), this as CollectionAdapter.CollectionAdapterListener, this as YesNoDialog.YesNoDialogListener)
        favoritesAdapter = CollectionAdapter(requireContext(), this as CollectionAdapter.CollectionAdapterListener, this as YesNoDialog.YesNoDialogListener)
    }


    /* Overrides onCreate from Fragment*/
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // find views and set them up
        val rootView: View = inflater.inflate(R.layout.fragment_main, container, false);
        layout = MainFragmentLayoutHolder(rootView)
        initializeViews()
        // hide action bar
        (activity as AppCompatActivity).supportActionBar?.hide()
        return rootView
    }


    /* Overrides onSaveInstanceState from Fragment */
    override fun onSaveInstanceState(outState: Bundle) {
        if (this::layout.isInitialized) {
            // save current state of station list
            listLayoutState = layout.layoutManager.onSaveInstanceState()
            outState.putParcelable(Keys.KEY_SAVE_INSTANCE_STATE_STATION_LIST, listLayoutState)
        }
        // always call the superclass so it can save the view hierarchy state
        super.onSaveInstanceState(outState)
    }


    /* Overrides onRestoreInstanceState from Activity */
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        // always call the superclass so it can restore the view hierarchy
        super.onActivityCreated(savedInstanceState)
        // restore state of station list
        listLayoutState = savedInstanceState?.getParcelable(Keys.KEY_SAVE_INSTANCE_STATE_STATION_LIST)
    }


    /* Overrides onResume from Fragment */
    override fun onResume() {
        super.onResume()
        // update station list state
        updateStationListState()
        // begin looking for changes in collection
        observeCollectionViewModel()
        // handle navigation arguments
        handleNavigationArguments()
        // handle start intent
        handleStartIntent()
        // set up list drag listener
        val mainActivity = activity as? BaseMainActivity
        if (mainActivity != null) {
            layout.setListDragListener(mainActivity.layout as MainFragmentLayoutHolder.StationListDragListener)
            // layout.setListDragListener(mainActivity as SettingsFragment.SettingsListDragListener)
        }
    }


    /* Register the ActivityResultLauncher */
    private val requestLoadImageLauncher =
        registerForActivityResult(StartActivityForResult(), this::requestLoadImageResult)


    /* Pass the activity result */
    private fun requestLoadImageResult(result: ActivityResult) {
        if (result.resultCode == RESULT_OK && result.data != null) {
            val imageUri: Uri? = result.data?.data
            if (imageUri != null) {
                CollectionHelper.setStationImageWithStationUuid(requireContext(), collection, imageUri.toString(), tempStationUuid, imageManuallySet = true)
                tempStationUuid = String()
            }
        }
    }


    /* Register permission launcher */
    private val requestPermissionLauncher = registerForActivityResult(RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // permission granted
                pickImage()
            } else {
                // permission denied
                Toast.makeText(requireContext(), R.string.toast_message_error_missing_storage_permission, Toast.LENGTH_LONG).show()
            }
        }


    /* Overrides onFindStationDialog from FindStationDialog */
    override fun onFindStationDialog(station: Station) {
        if (station.streamContent.isNotEmpty() && station.streamContent != Keys.MIME_TYPE_UNSUPPORTED) {
            // add station and save collection
            collection = CollectionHelper.addStation(requireContext(), collection, station)
        } else {
            // detect content type on background thread
            CoroutineScope(IO).launch {
                val contentType: NetworkHelper.ContentType = NetworkHelper.detectContentType(station.getStreamUri())
                // set content type
                station.streamContent = contentType.type
                // add station and save collection
                withContext(Main) {
                    CollectionHelper.addStation(requireContext(), collection, station) // todo check if should be moved to adapter (like removeStation)
                }
            }
        }
    }


    /* Overrides onAddStationDialog from AddDialog */
    override fun onAddStationDialog(station: Station) {
        if (station.streamContent.isNotEmpty() && station.streamContent != Keys.MIME_TYPE_UNSUPPORTED) {
            // add station and save collection
            CollectionHelper.addStation(requireContext(), collection, station) // todo check if should be moved to adapter (like removeStation)
        }
    }


    /* Overrides onPlayButtonTapped from CollectionAdapterListener */
    override fun onPlayButtonTapped(stationPosition: Int) {
        val mainActivity = activity as? BaseMainActivity
        val stationUuid: String? = collection.stations.getOrNull(stationPosition)?.uuid
        mainActivity?.onPlayButtonTapped(stationPosition, stationUuid)
    }


    /* Overrides onAddNewButtonTapped from CollectionAdapterListener */
    override fun onAddNewButtonTapped() {
        FindStationDialog(activity as Activity, this as FindStationDialog.FindStationDialogListener).show()
    }


    /* Overrides onChangeImageButtonTapped from CollectionAdapterListener */
    override fun onChangeImageButtonTapped(stationUuid: String) {
        tempStationUuid = stationUuid
        pickImage()
    }


    /* Overrides onStationCardTapped from CollectionAdapterListener */
    override fun onStationCardTapped() {
        val mainActivity = activity as? BaseMainActivity
        mainActivity?.layout?.hidePlayerSheetIfVisible()
    }


    /* Overrides onYesNoDialog from YesNoDialogListener */
    override fun onYesNoDialog(type: Int, dialogResult: Boolean, payload: Int, payloadString: String) {
        super.onYesNoDialog(type, dialogResult, payload, payloadString)
        when (type) {
            // handle result of remove dialog
            Keys.DIALOG_REMOVE_STATION -> {
                when (dialogResult) {
                    // user tapped remove station
                    true -> {
                        pendingDeleteAdapter?.removeStation(requireContext(), payload)
                        pendingDeleteAdapter = null
                        // stop playback if the removed station is the one currently playing
                        (activity as? BaseMainActivity)?.stopPlaybackIfPlaying(payload)
                    }
                    // user tapped cancel
                    false -> {
                        pendingDeleteAdapter?.resetStationSwipe(payload)
                        pendingDeleteAdapter = null
                    }
                }
            }
            // handle result from the restore collection dialog
            Keys.DIALOG_RESTORE_COLLECTION -> {
                when (dialogResult) {
                    // user tapped restore
                    true -> BackupHelper.restore(requireContext(), payloadString.toUri())
                    // user tapped cancel
                    false -> { /* do nothing */
                    }
                }
            }
        }
    }


    private fun initializeViews() {
        layout.headerSettingsButton.setOnClickListener {
            it.findNavController().navigate(R.id.action_player_destination_to_settings_destination)
        }
        layout.savedRecyclerView.adapter = savedStationsAdapter
        layout.favoritesRecyclerView.adapter = favoritesAdapter
        favoritesAdapter.setFavoritesOnly(true)

        // enable swipe to delete and swipe to mark starred on both station lists
        attachSwipeHelpers(layout.savedRecyclerView, savedStationsAdapter)
        attachSwipeHelpers(layout.favoritesRecyclerView, favoritesAdapter)

        // touches that start on a station card belong to the card swipe gestures - keep the pager from stealing them
        attachCardSwipeGuard(layout.savedRecyclerView)
        attachCardSwipeGuard(layout.favoritesRecyclerView)

        // hand the pre-built pages to the pager and keep all three pages alive
        layout.viewPager.adapter = StationPagesAdapter()
        layout.viewPager.offscreenPageLimit = 2

        // tabs and pager stay in sync - swiping a page switches the tab and vice versa
        TabLayoutMediator(layout.stationTabs, layout.viewPager) { tab, position ->
            when (position) {
                Keys.PAGE_DISCOVER -> tab.setText(R.string.tab_discover)
                Keys.PAGE_FAVORITES -> tab.setText(R.string.tab_station_favorites)
                else -> tab.setText(R.string.tab_station_list)
            }
        }.attach()

        // remember the selected page and refresh the page content on switches
        layout.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                PreferencesHelper.saveStationListTab(position)
                updateTabViews()
            }
        })

        // the browse button in the favorites empty state switches to the saved radios
        layout.favoritesEmptyBrowseButton.setOnClickListener {
            layout.viewPager.setCurrentItem(Keys.PAGE_SAVED, true)
        }

        initializeDiscover()
        updateDiscoverCountryLabel()
        layout.discoverCountryFilter.setOnClickListener { showCountryFilterDialog() }

        // restore last selected page
        val savedPage: Int = PreferencesHelper.loadStationListTab().coerceIn(Keys.PAGE_DISCOVER, Keys.PAGE_SAVED)
        layout.viewPager.setCurrentItem(savedPage, false)
        updateTabViews()
    }


    /* Attaches the swipe-to-delete and swipe-to-star helpers to one of the station lists */
    private fun attachSwipeHelpers(recyclerView: RecyclerView, adapter: CollectionAdapter) {
        // swipe to delete
        val swipeToDeleteHandler = object : UiHelper.SwipeToDeleteCallback(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // ignore stale callbacks - the view holder is already gone
                if (viewHolder.adapterPosition == RecyclerView.NO_POSITION) return
                // remember the list that was swiped and ask the user
                pendingDeleteAdapter = adapter
                adapter.showDeleteStationDialog(this@MainFragment as YesNoDialog.YesNoDialogListener, adapter.getOriginalPosition(viewHolder.adapterPosition))
            }
        }
        ItemTouchHelper(swipeToDeleteHandler).attachToRecyclerView(recyclerView)

        // swipe to mark starred
        val swipeToMarkStarredHandler = object : UiHelper.SwipeToMarkStarredCallback(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // ignore stale callbacks - the view holder is already gone
                if (viewHolder.adapterPosition == RecyclerView.NO_POSITION) return
                // mark card starred
                adapter.toggleStarredStation(requireContext(), adapter.getOriginalPosition(viewHolder.adapterPosition))
            }
        }
        ItemTouchHelper(swipeToMarkStarredHandler).attachToRecyclerView(recyclerView)
    }


    /* Blocks the ViewPager2 from intercepting touches that start on a station card - those belong to the card swipe gestures. Swiping elsewhere on a page switches pages. */
    private fun attachCardSwipeGuard(recyclerView: RecyclerView) {
        recyclerView.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(recyclerView: RecyclerView, event: MotionEvent): Boolean {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                        val child: View? = recyclerView.findChildViewUnder(event.x, event.y)
                        val isStationCard: Boolean = child != null && recyclerView.getChildViewHolder(child).itemViewType == Keys.VIEW_TYPE_STATION
                        recyclerView.parent.requestDisallowInterceptTouchEvent(isStationCard)
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> recyclerView.parent.requestDisallowInterceptTouchEvent(false)
                }
                // never intercept - only manage the disallow flag for the parent
                return false
            }

            override fun onTouchEvent(recyclerView: RecyclerView, event: MotionEvent) { /* do nothing */ }

            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) { /* do nothing */ }
        })
    }


    /* Sets up the Discover page - genre chips and the list of results */
    private fun initializeDiscover() {
        // adapter and list
        discoverAdapter = DiscoverAdapter(this)
        layout.discoverRecyclerView.adapter = discoverAdapter
        updateDiscoverAddedUuids()
        // build one chip per genre
        Keys.DISCOVER_GENRES.forEach { genre ->
            val chip: Chip = layoutInflater.inflate(R.layout.item_discover_chip, layout.discoverChipGroup, false) as Chip
            chip.text = genre
            chip.id = View.generateViewId()
            chip.isChecked = genre == selectedDiscoverGenre
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedDiscoverGenre = genre
                    PreferencesHelper.saveDiscoverGenre(genre)
                    loadDiscoverResults()
                }
            }
            layout.discoverChipGroup.addView(chip)
        }
        // tapping the error text retries the last request
        layout.discoverError.setOnClickListener { loadDiscoverResults() }
    }


    private fun showCountryFilterDialog() {
        CountryPickerDialog(requireContext(), selectedDiscoverCountry) { countryCode ->
            selectedDiscoverCountry = countryCode
            PreferencesHelper.saveDiscoverCountry(countryCode)
            updateDiscoverCountryLabel()
            loadDiscoverResults()
        }.show()
    }


    private fun updateDiscoverCountryLabel() {
        layout.discoverCountryLabel.text = if (selectedDiscoverCountry.isEmpty()) {
            getString(R.string.discover_country_all)
        } else {
            Countries.nameForCode(selectedDiscoverCountry)
        }
    }


    private fun loadDiscoverResults() {
        val tag: String = if (selectedDiscoverGenre == Keys.DISCOVER_GENRES.first()) String() else selectedDiscoverGenre.lowercase()
        layout.discoverProgress.isVisible = true
        layout.discoverError.isVisible = false
        radioBrowserSearch?.stopSearchRequest()
        if (radioBrowserSearch == null) radioBrowserSearch = RadioBrowserSearch(this)
        radioBrowserSearch?.searchStation(requireContext(), tag, Keys.SEARCH_TYPE_BY_TAG, selectedDiscoverCountry)
    }


    /* Updates the set of discover results that are already in the collection */
    private fun updateDiscoverAddedUuids() {
        if (this::discoverAdapter.isInitialized) {
            discoverAdapter.setAddedStationUuids(collection.stations.map { it.radioBrowserStationUuid }.filter { it.isNotEmpty() }.toSet())
        }
    }


    /* Overrides onRadioBrowserSearchResults from RadioBrowserSearchListener */
    override fun onRadioBrowserSearchResults(results: Array<RadioBrowserResult>) {
        if (!this::layout.isInitialized) return
        // keep only stations with a playable stream that were online at the last check
        discoverAdapter.setResults(results.filter { it.url_resolved.isNotEmpty() && it.lastcheckok == 1 })
        discoverLoaded = true
        layout.discoverProgress.isVisible = false
        layout.discoverError.isVisible = false
        updateDiscoverAddedUuids()
    }


    /* Overrides onRadioBrowserSearchError from RadioBrowserSearchListener */
    override fun onRadioBrowserSearchError() {
        if (!this::layout.isInitialized) return
        layout.discoverProgress.isVisible = false
        layout.discoverError.isVisible = true
    }


    /* Overrides onDiscoverResultTapped from DiscoverAdapterListener - adds the station to the collection */
    override fun onDiscoverResultTapped(result: RadioBrowserResult) {
        // stations already in the collection are not added twice
        if (collection.stations.any { it.radioBrowserStationUuid.isNotEmpty() && it.radioBrowserStationUuid == result.stationuuid }) return
        Toast.makeText(context, getString(R.string.discover_station_added, result.name), Toast.LENGTH_SHORT).show()
        // reuse the add flow of the find-station dialog (detects the stream content type if necessary)
        onFindStationDialog(result.toStation())
    }


    /* Overrides onDiscoverPreviewTapped from DiscoverAdapterListener - plays the stream without saving it */
    override fun onDiscoverPreviewTapped(result: RadioBrowserResult) {
        val mainActivity = activity as? BaseMainActivity ?: return
        if (mainActivity.getCurrentPreviewStreamUri() == result.url_resolved) {
            // tapping the preview button of a running preview stops it
            mainActivity.stopPreviewStream()
            discoverAdapter.setPreviewStreamUri(null)
        } else {
            mainActivity.playPreviewStream(result.name, result.url_resolved)
            discoverAdapter.setPreviewStreamUri(result.url_resolved)
        }
    }


    /* Toggles the views of the three pages depending on the selected page and the collection state */
    fun updateTabViews() {
        if (!this::layout.isInitialized) return
        val currentPage: Int = layout.viewPager.currentItem
        val favoritesCount: Int = collection.stations.count { it.starred }
        layout.stationTabs.isVisible = collection.stations.isNotEmpty()
        layout.favoritesEmptyLayout.isVisible = currentPage == Keys.PAGE_FAVORITES && favoritesCount == 0 && collection.stations.isNotEmpty()
        updateDiscoverAddedUuids()
        // keep the preview button state in sync with actual playback
        if (this::discoverAdapter.isInitialized) {
            discoverAdapter.setPreviewStreamUri((activity as? BaseMainActivity)?.getCurrentPreviewStreamUri())
        }
        // load the discover list the first time the page becomes visible
        if (currentPage == Keys.PAGE_DISCOVER && !discoverLoaded) {
            loadDiscoverResults()
        }
    }


    /* Sets up state of list station list */
    private fun updateStationListState() {
        if (listLayoutState != null) {
            layout.layoutManager.onRestoreInstanceState(listLayoutState)
        }
    }


    /* Check permissions and start image picker */
    private fun pickImage() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // permission READ_EXTERNAL_STORAGE not granted - request permission
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else {
            // permission READ_EXTERNAL_STORAGE granted - get system picker for images
            val pickImageIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            try {
                requestLoadImageLauncher.launch(pickImageIntent)
            } catch (e: Exception) {
                Log.e(TAG, "Unable to select image. Probably no image picker available.")
                Toast.makeText(context, R.string.toast_message_no_image_picker, Toast.LENGTH_LONG).show()
            }
        }
    }


    /* Handles this activity's start intent */
    private fun handleStartIntent() {
        if ((activity as Activity).intent.action != null) {
            when ((activity as Activity).intent.action) {
                Intent.ACTION_VIEW -> handleViewIntent()
                Intent.ACTION_SEND -> handleSendIntent()
                // Keys.ACTION_START is handled in BaseMainActivity
            }
        }
    }


    /* Handles ACTION_SEND request to add Station */
    private fun handleSendIntent() {
        // get intent data
        val intentUriString: String? = (activity as Activity).intent.getStringExtra(Intent.EXTRA_TEXT)
        if (intentUriString.isNullOrEmpty()) {
            return
        }
        // attempt to parse given string into a Uri
        val intentUri: Uri? = try {
            intentUriString.toUri()
        } catch (e: Exception) {
            Log.e(TAG, "Could not parse the intent string as a URI: $intentUriString")
            null
        }
        // clear intent action to prevent double calls
        (activity as Activity).intent.action = ""
        // add station from intent, if it ends with a supported file extension
        if (intentUri != null) {
            val lowercaseIntentUriString: String = intentUri.toString().lowercase()
            val isPlaylistUri: Boolean = Keys.FILE_EXTENSIONS_PLAYLIST.any { extension ->
                lowercaseIntentUriString.endsWith(extension) ||
                lowercaseIntentUriString.contains("$extension?") ||
                lowercaseIntentUriString.contains("$extension#") }
            if (isPlaylistUri) {
                addStationFromIntent(intentUri)
            }
        }
    }


    /* Handles ACTION_VIEW request to add Station */
    private fun handleViewIntent() {
        // get intent data
        val intentUri: Uri? = (activity as Activity).intent.data
        // clear intent action to prevent double calls
        (activity as Activity).intent.action = ""
        if (intentUri != null) {
            addStationFromIntent(intentUri)
        }
    }


    /* Handles add station requests that come in via intent */
    private fun addStationFromIntent(intentUri: Uri) {
        CoroutineScope(IO).launch {
            // get station list from intent source
            val stationList: MutableList<Station> = mutableListOf()
            val scheme: String = intentUri.scheme ?: String()
            // CASE: intent is a web link
            if (scheme.startsWith("http")) {
                Log.i(TAG, "Transistor was started to handle a web link.")
                stationList.addAll(CollectionHelper.createStationsFromUrl(intentUri.toString()))
            }
            // CASE: intent is a local file
            else if (scheme.startsWith("content")) {
                Log.i(TAG, "Transistor was started to handle a local audio playlist.")
                stationList.addAll(CollectionHelper.createStationListFromContentUri(requireContext(), intentUri))
            }
            withContext(Main) {
                if (stationList.isNotEmpty()) {
                    AddStationDialog(activity as Activity, stationList, this@MainFragment as AddStationDialog.AddStationDialogListener).show()
                } else {
                    // invalid address
                    Toast.makeText(context, R.string.toast_message_station_not_valid, Toast.LENGTH_LONG).show()
                }
            }
        }
    }


    /* Observe view model of collection of stations */
    private fun observeCollectionViewModel() {
        collectionViewModel.collectionLiveData.observe(this, Observer<Collection> { updatedCollection ->
                // get BaseMainActivity instance
                val mainActivity = activity as? BaseMainActivity

                // update collection
                collection = updatedCollection
                
                // toggle the onboarding view if necessary and export the collection
                layout.toggleOnboarding(collection.stations.size)
                updateTabViews()
                if (collection.stations.size > 0) {
                    CoroutineScope(IO).launch {
                        FileHelper.backupCollectionAsM3u(requireContext(), collection)
                    }
                }
                
                // notify the activity about the updated collection
                if (mainActivity != null && collection.stations.isNotEmpty()) {
                    if (!mainActivity.isPreviewActive()) {
                        val currentStation: Station = collection.stations[PreferencesHelper.loadLastPlayedStationPosition().coerceIn(0, collection.stations.size - 1)]
                        mainActivity.updatePlayerViews(currentStation)
                    }
                    mainActivity.layout.showPlayer()
                } else if (mainActivity != null && collection.stations.isEmpty()) {
                    mainActivity.layout.hidePlayer()
                }
            })
    }


    /* Handles arguments handed over by navigation (from SettingsFragment) */
    private fun handleNavigationArguments() {
        // get arguments
        val updateCollection: Boolean = arguments?.getBoolean(Keys.ARG_UPDATE_COLLECTION, false) ?: false
        val updateStationImages: Boolean = arguments?.getBoolean(Keys.ARG_UPDATE_IMAGES, false) ?: false
        val restoreCollectionFileString: String? = arguments?.getString(Keys.ARG_RESTORE_COLLECTION)

        if (updateCollection) {
            arguments?.putBoolean(Keys.ARG_UPDATE_COLLECTION, false)
            val updateHelper: UpdateHelper = UpdateHelper(requireContext(), savedStationsAdapter, collection)
            updateHelper.updateCollection()
        }
        if (updateStationImages) {
            arguments?.putBoolean(Keys.ARG_UPDATE_IMAGES, false)
            DownloadHelper.updateStationImages(requireContext())
        }
        if (!restoreCollectionFileString.isNullOrEmpty()) {
            arguments?.putString(Keys.ARG_RESTORE_COLLECTION, null)
            when (collection.stations.isNotEmpty()) {
                true -> {
                    YesNoDialog(this as YesNoDialog.YesNoDialogListener).show(context = requireContext(), type = Keys.DIALOG_RESTORE_COLLECTION, messageString = getString(R.string.dialog_restore_collection_replace_existing), payloadString = restoreCollectionFileString)
                }

                false -> {
                    BackupHelper.restore(requireContext(), restoreCollectionFileString.toUri())
                }
            }
        }
    }


    /*
     * Inner class: Adapter that hands the three pre-built pages to the ViewPager2
     */
    private inner class StationPagesAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        /* Overrides onCreateViewHolder */
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val page: View = when (viewType) {
                Keys.PAGE_DISCOVER -> layout.discoverPage
                Keys.PAGE_FAVORITES -> layout.favoritesPage
                else -> layout.savedPage
            }
            return object : RecyclerView.ViewHolder(page) {}
        }

        /* Overrides onBindViewHolder */
        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            // nothing to bind - the pages are static containers
        }

        /* Overrides getItemViewType */
        override fun getItemViewType(position: Int): Int {
            return position
        }

        /* Overrides getItemCount */
        override fun getItemCount(): Int {
            return 3
        }
    }
    /*
     * End of inner class
     */

}

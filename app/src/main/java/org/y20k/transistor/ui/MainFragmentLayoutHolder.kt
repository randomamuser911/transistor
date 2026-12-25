/*
 * MainFragmentLayoutHolder.kt
 * Implements the MainFragmentLayoutHolder class
 * A MainFragmentLayoutHolder hold references to the views used in MainFragment
 *
 * This file is part of
 * TRANSISTOR - Radio App for Android
 *
 * Copyright (c) 2015-26 - Y20K.org
 * Licensed under the MIT-License
 * http://opensource.org/licenses/MIT
 */


package org.y20k.transistor.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Group
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textview.MaterialTextView
import org.y20k.transistor.Keys
import org.y20k.transistor.R
import org.y20k.transistor.helpers.PreferencesHelper
import org.y20k.transistor.helpers.UiHelper


/*
 * MainFragmentLayoutHolder class
 */
data class MainFragmentLayoutHolder(var rootView: View) {

    /* Define log tag */
    private val TAG: String = MainFragmentLayoutHolder::class.java.simpleName


    /* Interfaces for list events */
    interface StationListDragListener {
        fun onStationListDragStateChanged(newState: Int)
    }


    /* Main class variables */
    private lateinit var systemBars: Insets
    private val headerLayout: View
    val headerSettingsButton: ImageButton
    val stationTabs: TabLayout
    val viewPager: ViewPager2

    /* The three pages of the pager - inflated here once and handed to the pager adapter */
    val discoverPage: View
    val favoritesPage: View
    val savedPage: View

    /* Views within the pages */
    val discoverCountryFilter: View
    val discoverCountryLabel: MaterialTextView
    val discoverChipGroup: ChipGroup
    val discoverRecyclerView: RecyclerView
    val discoverProgress: View
    val discoverError: View
    val favoritesRecyclerView: RecyclerView
    val favoritesEmptyLayout: View
    val favoritesEmptyBrowseButton: MaterialButton
    val savedRecyclerView: RecyclerView
    val layoutManager: LinearLayoutManager
    val favoritesLayoutManager: LinearLayoutManager

    private var onboardingLayout: ConstraintLayout
    private var onboardingQuoteViews: Group
    private var onboardingImportViews: Group
    private var stationListDragListener: StationListDragListener? = null


    /* Init block */
    init {
        // find views
        headerLayout = rootView.findViewById(R.id.header_layout)
        headerSettingsButton = rootView.findViewById(R.id.header_settings_button)
        stationTabs = rootView.findViewById(R.id.station_tabs)
        viewPager = rootView.findViewById(R.id.station_pages)
        onboardingLayout = rootView.findViewById(R.id.onboarding_layout)
        onboardingQuoteViews = rootView.findViewById(R.id.onboarding_quote_views)
        onboardingImportViews = rootView.findViewById(R.id.onboarding_import_views)

        // inflate the three pages once - the pager adapter wraps these views
        val inflater: LayoutInflater = LayoutInflater.from(rootView.context)
        discoverPage = inflater.inflate(R.layout.element_discover, viewPager, false)
        favoritesPage = inflater.inflate(R.layout.page_station_list, viewPager, false)
        savedPage = inflater.inflate(R.layout.page_station_list, viewPager, false)

        // find views - Discover page
        discoverCountryFilter = discoverPage.findViewById(R.id.discover_country_filter)
        discoverCountryLabel = discoverPage.findViewById(R.id.discover_country_label)
        discoverChipGroup = discoverPage.findViewById(R.id.discover_chip_group)
        discoverRecyclerView = discoverPage.findViewById(R.id.discover_list)
        discoverProgress = discoverPage.findViewById(R.id.discover_progress)
        discoverError = discoverPage.findViewById(R.id.discover_error)
        discoverRecyclerView.layoutManager = LinearLayoutManager(rootView.context)
        discoverRecyclerView.itemAnimator = DefaultItemAnimator()

        // find views - Favorites page
        favoritesRecyclerView = favoritesPage.findViewById(R.id.station_list)
        favoritesEmptyLayout = favoritesPage.findViewById(R.id.favorites_empty_layout)
        favoritesEmptyBrowseButton = favoritesPage.findViewById(R.id.favorites_empty_browse_button)
        favoritesLayoutManager = CustomLayoutManager(rootView.context)
        favoritesRecyclerView.layoutManager = favoritesLayoutManager
        favoritesRecyclerView.itemAnimator = DefaultItemAnimator()

        // find views - Saved Radios page
        savedRecyclerView = savedPage.findViewById(R.id.station_list)
        layoutManager = CustomLayoutManager(rootView.context)
        savedRecyclerView.layoutManager = layoutManager
        savedRecyclerView.itemAnimator = DefaultItemAnimator()

        // add scroll listener to detect when one of the station lists is being dragged
        val scrollListener = object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                stationListDragListener?.onStationListDragStateChanged(newState)
            }
        }
        savedRecyclerView.addOnScrollListener(scrollListener)
        favoritesRecyclerView.addOnScrollListener(scrollListener)

        // set up edge to edge display
        setupEdgeToEdge()
    }
    
    /* Sets the list drag listener */
    fun setListDragListener(listener: StationListDragListener) {
        stationListDragListener = listener
    }


    /* Toggles visibility of the onboarding screen */
    fun toggleOnboarding(collectionSize: Int): Boolean {
        if (collectionSize == 0 && PreferencesHelper.loadCollectionSize() <= 0) {
            onboardingLayout.isVisible = true
            return true
        } else {
            onboardingLayout.isGone = true
            return false
        }
    }


    /* Sets up margins/paddings for edge to edge view */
    private fun setupEdgeToEdge() {
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            // get measurements for status and navigation bar
            systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val density: Float = UiHelper.getDensityScalingFactor(rootView.context)
            headerLayout.updatePadding(
                left = systemBars.left + (20 * density).toInt(),
                top = systemBars.top + (12 * density).toInt(),
                right = systemBars.right + (16 * density).toInt()
            )
            stationTabs.updatePadding(
                left = systemBars.left,
                right = systemBars.right
            )
            // update the list padding - the first item sits right below the tabs and there is enough room at the bottom to show the player
            val bottomPadding: Int = systemBars.bottom + ((Keys.PLAYER_HEIGHT + Keys.PLAYER_BOTTOM_MARGIN) * UiHelper.getDensityScalingFactor(rootView.context)).toInt()
            savedRecyclerView.updatePadding(
                left = systemBars.left,
                right = systemBars.right,
                bottom = bottomPadding
            )
            favoritesRecyclerView.updatePadding(
                left = systemBars.left,
                right = systemBars.right,
                bottom = bottomPadding
            )
            // same bottom padding for the Discover list
            discoverRecyclerView.updatePadding(
                left = systemBars.left,
                right = systemBars.right,
                bottom = bottomPadding
            )
            insets
        }
    }


    /*
     * Inner class: Custom LinearLayoutManager
     */
    private inner class CustomLayoutManager(context: Context): LinearLayoutManager(context, VERTICAL, false) {
        override fun supportsPredictiveItemAnimations(): Boolean {
            return true
        }
    }
    /*
     * End of inner class
     */

}

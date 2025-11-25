package com.example.yamikani_chanza.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yamikani_chanza.data.Attraction
import com.example.yamikani_chanza.data.AttractionViewModel
import com.example.yamikani_chanza.ui.screens.home.components.AttractionCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    attractionViewModel: AttractionViewModel = viewModel(),
    onAttractionClick: (Attraction) -> Unit,
    onAddAttractionClick: () -> Unit
) {
    val attractions by attractionViewModel.attractions.collectAsState()
    // **FIX:** Hardcode categories for a cleaner header bar
    val categories = listOf("Beach", "Mountain", "National Park") 
    val pagerState = rememberPagerState { categories.size + 1 }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        floatingActionButton = { 
            FloatingActionButton(onClick = onAddAttractionClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Attraction")
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(it)) {
            TabRow(selectedTabIndex = pagerState.currentPage) {
                Tab(
                    selected = pagerState.currentPage == 0,
                    onClick = { coroutineScope.launch { pagerState.animateScrollToPage(0) } },
                    text = { Text("All") }
                )
                categories.forEachIndexed { index, category ->
                    Tab(
                        selected = pagerState.currentPage == index + 1,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index + 1) } },
                        text = { Text(category) }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val attractionsToDisplay = if (page == 0) {
                    attractions
                } else {
                    attractions.filter { it.category == categories[page - 1] }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(attractionsToDisplay) { attraction ->
                        AttractionCard(attraction = attraction, onClick = { onAttractionClick(attraction) })
                    }
                }
            }
        }
    }
}
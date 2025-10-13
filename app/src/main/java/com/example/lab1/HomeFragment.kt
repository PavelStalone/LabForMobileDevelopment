package com.example.lab1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.compose.content
import androidx.navigation.fragment.navArgs
import com.example.lab1.domain.model.starwars.asResponse
import com.example.lab1.network.StarWarsApi
import com.example.lab1.network.ktor.KtorStarWarsApi
import com.example.lab1.ui.component.ApiResponse
import com.example.lab1.ui.theme.AppTheme

class HomeFragment : Fragment() {

    val args: HomeFragmentArgs by navArgs()

    private val ktorStarWarsApi: StarWarsApi = KtorStarWarsApi()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = content {
        AppTheme {
            Scaffold { innerPadding ->
                HomeScreen(
                    starWarsApi = ktorStarWarsApi,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

private enum class Pages(name: String) {

    PEOPLE("People"),
    PLANET("Planet"),
    STARSHIP("Starship"),
    VEHICLE("Vehicle"),
    ;
}

@Composable
private fun HomeScreen(
    starWarsApi: StarWarsApi,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val responsesState = remember { mutableStateListOf<ApiResponse>() }
    var isLoading by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(1) }

    var selectedTab by remember { mutableStateOf(Pages.PEOPLE) }

    suspend fun loadData(page: Int) {
        isLoading = true

        val newItems = when (selectedTab) {
            Pages.PEOPLE -> starWarsApi.getPeoples(page)
            Pages.PLANET -> starWarsApi.getPlanets(page)
            Pages.STARSHIP -> starWarsApi.getStarships(page)
            Pages.VEHICLE -> starWarsApi.getVehicles(page)
        }

        newItems.onSuccess { newItems ->
            responsesState.addAll(newItems.map { it.asResponse() })
            currentPage++
        }

        isLoading = false
    }

    LaunchedEffect(selectedTab) {
        isLoading = true
        responsesState.clear()
        currentPage = 1
        loadData(1)
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { index ->
                if (index >= responsesState.size - 5 && !isLoading) {
                    loadData(currentPage + 1)
                }
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "tabs") {
            TabRow(
                modifier = Modifier.fillMaxWidth(),
                selectedTabIndex = selectedTab.ordinal
            ) {
                Pages.entries.forEach { page ->
                    Tab(
                        selected = selectedTab == page,
                        onClick = { selectedTab = page },
                        text = {
                            Text(
                                text = page.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }

        items(
            count = responsesState.count(),
            key = { index -> responsesState[index].id }
        ) { index ->
            val response = responsesState[index]

            response.Content()
        }
        if (isLoading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

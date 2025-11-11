package com.example.jokegenerator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JokeGeneratorScreen(
    viewModel: JokeViewModel = viewModel()
) {
    val jokeState by viewModel.jokeState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Random Joke Generator") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Joke Display Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (val state = jokeState) {
                        is JokeState.Initial -> {
                            Text(
                                text = "😄\n\nPress the button below to get a random joke!",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        is JokeState.Loading -> {
                            CircularProgressIndicator()
                        }
                        is JokeState.Success -> {
                            JokeContent(joke = state.joke)
                        }
                        is JokeState.Error -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "😢",
                                    style = MaterialTheme.typography.displayMedium
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Oops! Something went wrong.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Get Joke Button
            Button(
                onClick = { viewModel.fetchRandomJoke() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = jokeState !is JokeState.Loading
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Get new joke",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Get Random Joke",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
fun JokeContent(joke: JokeResponse) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Emoji based on joke type
            Text(
                text = when {
                    joke.type == "twopart" -> "🎭"
                    joke.category == "Programming" -> "💻"
                    joke.category == "Dark" -> "🌑"
                    joke.category == "Pun" -> "🤓"
                    else -> "😂"
                },
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Display joke based on type
            when (joke.type) {
                "single" -> {

                    joke.joke?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                        )
                    }
                }
                "twopart" -> {

                    joke.setup?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    joke.delivery?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category badge
            joke.category?.let { category ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = category,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Warning flags display
            joke.flags?.let { flags ->
                // Check if any flag is true
                val hasFlags = flags.nsfw || flags.racist || flags.sexist ||
                        flags.religious || flags.political || flags.explicit

                if (hasFlags) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Warning icon
                    Text(
                        text = "⚠️",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Flag badges
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        if (flags.nsfw) FlagBadge("NSFW")
                        if (flags.racist) FlagBadge("Racist")
                        if (flags.sexist) FlagBadge("Sexist")
                        if (flags.religious) FlagBadge("Religious")
                        if (flags.political) FlagBadge("Political")
                        if (flags.explicit) FlagBadge("Explicit")
                    }
                }
            }
        }
    }
}

@Composable
fun FlagBadge(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            fontWeight = FontWeight.Bold
        )
    }
}
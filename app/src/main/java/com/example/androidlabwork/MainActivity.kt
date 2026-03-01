package com.example.androidlabwork

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.androidlabwork.ui.theme.AndroidLabworkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidLabworkTheme {
                Scaffold(containerColor = Color.Transparent) { innerPadding ->
                    WeatherLauncherScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
private fun WeatherLauncherScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Сохраняем выбор пользователя при повороте экрана и пересоздании activity.
    var selectedCityIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedPeriod by rememberSaveable { mutableStateOf(ForecastPeriod.TODAY) }
    val selectedCity = remember(selectedCityIndex) { CITIES[selectedCityIndex] }

    val screenBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFE8F4FF),
            Color(0xFFF2FAFF),
            Color(0xFFFFF4E9)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.screen_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF123A6B)
            )
            Text(
                text = stringResource(R.string.screen_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF355A88)
            )

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.city_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF1A4A7A)
                    )
                    CitySelector(
                        selectedCityIndex = selectedCityIndex,
                        onCitySelected = { selectedCityIndex = it }
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.period_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF1A4A7A)
                    )

                    ForecastPeriod.entries.forEach { period ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPeriod == period,
                                onClick = { selectedPeriod = period }
                            )
                            Text(
                                text = stringResource(period.titleRes),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1462C9)),
                onClick = {
                    val url = buildWeatherUrl(selectedCity, selectedPeriod)
                    openInBrowser(context, url)
                }
            ) {
                Text(text = stringResource(R.string.launch_button))
            }
        }
    }
}

@Composable
private fun CitySelector(
    selectedCityIndex: Int,
    onCitySelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = stringResource(R.string.city_selected, stringResource(CITIES[selectedCityIndex].nameRes)))
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            CITIES.forEachIndexed { index, city ->
                DropdownMenuItem(
                    text = { Text(stringResource(city.nameRes)) },
                    onClick = {
                        onCitySelected(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun buildWeatherUrl(city: CityOption, period: ForecastPeriod): String {
    // На Gismeteo период задается хвостом URL для конкретного города.
    return "https://www.gismeteo.ru/${city.path}${period.pathSuffix}"
}

private fun openInBrowser(context: Context, url: String) {
    val uri = url.toUri()

    // Сначала пробуем популярные браузеры, если они есть на устройстве.
    val preferredPackages = listOf(
//        "com.android.chrome",
//        "org.mozilla.firefox",
//        "com.microsoft.emmx",
//        "com.sec.android.app.sbrowser",
//        "com.android.browser",
        "com.android.unknown"
    )

    preferredPackages.forEach { packageName ->
        val packageIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            setPackage(packageName)
        }
        if (tryStartActivity(context, packageIntent)) {
            return
        }
    }

    // Если конкретные браузеры не подошли, отдаём выбор системе.
    val chooserIntent = Intent.createChooser(
        Intent(Intent.ACTION_VIEW, uri).apply { addCategory(Intent.CATEGORY_BROWSABLE) },
        context.getString(R.string.browser_chooser_title)
    )

    if (tryStartActivity(context, chooserIntent)) {
        return
    }

    Toast.makeText(context, context.getString(R.string.no_browser_error), Toast.LENGTH_LONG).show()
}

private fun tryStartActivity(context: Context, intent: Intent): Boolean {
    // На некоторых прошивках проверка resolveActivity дает ложный null,
    // поэтому пробуем реальный запуск и обрабатываем исключения.
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

private data class CityOption(
    val nameRes: Int,
    val path: String
)

private enum class ForecastPeriod(val titleRes: Int, val pathSuffix: String) {
    TODAY(R.string.period_today, ""),
    TOMORROW(R.string.period_tomorrow, "tomorrow/"),
    THREE_DAYS(R.string.period_three_days, "3-days/"),
    TEN_DAYS(R.string.period_ten_days, "10-days/")
}

private val CITIES = listOf(
    CityOption(R.string.city_moscow, "weather-moscow-4368/"),
    CityOption(R.string.city_spb, "weather-sankt-peterburg-4079/"),
    CityOption(R.string.city_kazan, "weather-kazan-4364/"),
    CityOption(R.string.city_nizhny_novgorod, "weather-nizhny-novgorod-4355/"),
    CityOption(R.string.city_ekaterinburg, "weather-yekaterinburg-4517/"),
    CityOption(R.string.city_sochi, "weather-sochi-5233/")
)

@Preview(showBackground = true)
@Composable
private fun WeatherLauncherPreview() {
    AndroidLabworkTheme {
        WeatherLauncherScreen()
    }
}

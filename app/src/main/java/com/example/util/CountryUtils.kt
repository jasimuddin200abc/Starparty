package com.example.util

import android.content.Context
import android.telephony.TelephonyManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.util.Locale

data class CountryInfo(
    val code: String, // 2-letter ISO-3166-1 alpha-2 uppercase, e.g. "BD"
    val name: String,
    val flag: String,
)

object CountryUtils {
    private val priorityCodes = listOf("BD", "IN", "PK", "MY", "SG", "SA", "AE", "GB", "US", "CA", "AU", "PH", "ID", "QA", "OM", "KW")

    fun flagEmoji(countryCode: String): String {
        val code = countryCode.uppercase(Locale.US)
        if (code.length != 2 || code.any { it !in 'A'..'Z' }) return "\uD83C\uDF10"
        val first = Character.codePointAt(code, 0) - 0x41 + 0x1F1E6
        val second = Character.codePointAt(code, 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    fun infoForCode(rawCode: String): CountryInfo {
        val clean = rawCode.trim().uppercase(Locale.US)
        val valid = if (clean.length == 2 && clean.all { it in 'A'..'Z' }) clean else "BD"
        val name = Locale("", valid).getDisplayCountry(Locale.ENGLISH).ifBlank { valid }
        return CountryInfo(code = valid, name = name, flag = flagEmoji(valid))
    }

    private val dialCodeMap = mapOf(
        "BD" to "+880",
        "IN" to "+91",
        "PK" to "+92",
        "MY" to "+60",
        "SG" to "+65",
        "SA" to "+966",
        "AE" to "+971",
        "GB" to "+44",
        "US" to "+1",
        "CA" to "+1",
        "AU" to "+61",
        "PH" to "+63",
        "ID" to "+62",
        "QA" to "+974",
        "OM" to "+968",
        "KW" to "+965",
        "BH" to "+973",
        "NP" to "+977",
        "LK" to "+94",
        "EG" to "+20",
        "TR" to "+90",
        "DE" to "+49",
        "FR" to "+33",
        "IT" to "+39",
        "ES" to "+34",
        "JP" to "+81",
        "KR" to "+82",
        "CN" to "+86",
        "TH" to "+66",
        "VN" to "+84",
        "NG" to "+234",
        "ZA" to "+27",
        "BR" to "+55",
        "MX" to "+52",
        "RU" to "+7",
    )

    fun dialCodeForCode(rawCode: String): String {
        val clean = rawCode.trim().uppercase(Locale.US)
        return dialCodeMap[clean] ?: "+880"
    }

    /**
     * Detects the user's country without requiring invasive GPS permissions.
     * Checks cellular network ISO -> SIM ISO -> device Locale country -> defaults to BD.
     */
    fun detectDeviceCountry(context: Context): CountryInfo {
        val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val candidates = listOfNotNull(
            telephony?.networkCountryIso,
            telephony?.simCountryIso,
            Locale.getDefault().country,
        )
        for (raw in candidates) {
            val clean = raw.trim().uppercase(Locale.US)
            if (clean.length == 2 && clean.all { it in 'A'..'Z' }) {
                return infoForCode(clean)
            }
        }
        return infoForCode("BD")
    }

    val allCountries: List<CountryInfo> by lazy {
        val isoList = Locale.getISOCountries()
            .filter { it.length == 2 && it.all { c -> c in 'A'..'Z' } }
            .map { infoForCode(it) }
        val prioritySet = priorityCodes.toSet()
        val top = priorityCodes.mapNotNull { code -> isoList.firstOrNull { it.code == code } }
        val rest = isoList.filterNot { it.code in prioritySet }.sortedBy { it.name }
        top + rest
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryPickerSheet(
    selectedCode: String,
    detectedCountry: CountryInfo,
    onDismiss: () -> Unit,
    onSelect: (CountryInfo) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) CountryUtils.allCountries
        else CountryUtils.allCountries.filter {
            it.name.contains(q, ignoreCase = true) || it.code.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Select Country / Region",
                style = MaterialTheme.typography.titleLarge,
                color = StarInk,
            )
            Text(
                text = "Detected: ${detectedCountry.flag} ${detectedCountry.name} (${detectedCountry.code})",
                style = MaterialTheme.typography.bodySmall,
                color = StarTealDark,
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Bangladesh, India, USA, Saudi...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("country_search_input"),
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(filtered, key = { it.code }) { country ->
                    val isSelected = country.code == selectedCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFFDFF9F1) else Color.Transparent)
                            .clickable {
                                onSelect(country)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("country_option_${country.code}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(text = country.flag, fontSize = 22.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = country.name, style = MaterialTheme.typography.titleSmall, color = StarInk)
                            Text(text = country.code, style = MaterialTheme.typography.bodySmall, color = StarInkMuted)
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = StarMint)
                        }
                    }
                }
            }
        }
    }
}

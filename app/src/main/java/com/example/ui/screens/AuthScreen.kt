package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.components.BundledImage
import com.example.ui.theme.*
import com.example.util.CountryInfo
import com.example.util.CountryPickerSheet
import com.example.util.CountryUtils
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun normalizeE164Phone(dialCode: String, rawNumber: String): String {
    val trimmed = rawNumber.trim().replace(" ", "").replace("-", "")
    if (trimmed.startsWith("+")) return trimmed
    val cleanDial = dialCode.trim().let { if (it.startsWith("+")) it else "+$it" }
        .filter { it.isDigit() || it == '+' }
    val digits = trimmed.filter { it.isDigit() }.trimStart('0')
    return "$cleanDial$digits"
}

private fun friendlyPhoneAuthError(exception: Exception): String {
    val code = (exception as? FirebaseAuthException)?.errorCode
    return when (code) {
        "ERROR_OPERATION_NOT_ALLOWED" ->
            "Phone sign-in is not enabled yet in Firebase Console. Enable Authentication → Sign-in method → Phone."
        "ERROR_INVALID_PHONE_NUMBER" ->
            "Please enter a valid mobile number with country code (e.g. +88017XXXXXXXX)."
        "ERROR_QUOTA_EXCEEDED" ->
            "SMS quota exceeded. Please try again later."
        "ERROR_INVALID_VERIFICATION_CODE" ->
            "Invalid OTP code. Please check the 6-digit code and try again."
        "ERROR_SESSION_EXPIRED" ->
            "OTP expired. Please request a new code."
        "ERROR_TOO_MANY_REQUESTS" ->
            "Too many attempts. Please wait a moment before trying again."
        else -> exception.localizedMessage ?: "Mobile verification failed."
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

private fun startPhoneVerification(
    context: Context,
    phoneNumberE164: String,
    resendToken: PhoneAuthProvider.ForceResendingToken?,
    scope: CoroutineScope,
    onCodeSent: (String, PhoneAuthProvider.ForceResendingToken) -> Unit,
    onInstantSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val activity = context.findActivity() ?: run {
        onError("Unable to start phone verification without an Activity context.")
        return
    }
    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            scope.launch {
                try {
                    Firebase.auth.signInWithCredential(credential).await()
                    onInstantSuccess()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("Auth", "Phone auto sign-in failed", e)
                    onError(friendlyPhoneAuthError(e))
                }
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e("Auth", "Phone verification failed", e)
            onError(friendlyPhoneAuthError(e))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken,
        ) {
            onCodeSent(verificationId, token)
        }
    }
    val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
        .setPhoneNumber(phoneNumberE164)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)
    if (resendToken != null) {
        builder.setForceResendingToken(resendToken)
    }
    PhoneAuthProvider.verifyPhoneNumber(builder.build())
}

fun signOutStarParty(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    selectedCountry: CountryInfo,
    detectedCountry: CountryInfo,
    onSelectCountry: (CountryInfo) -> Unit,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showPhoneSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StageMidnight),
    ) {
        BundledImage(
            resId = R.drawable.img_room_stage_bg,
            contentDescription = "STAR Party Stage",
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x880B081B), Color(0xAA160E33), Color(0xEE090616))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0C0B2B))
                    .border(3.dp, Brush.linearGradient(listOf(StarGoldBright, StarCoral, StarMint)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                BundledImage(
                    resId = R.drawable.ic_star_party_fg,
                    contentDescription = "STAR Party logo",
                    modifier = Modifier.size(92.dp).clip(CircleShape),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "STAR Party",
                color = StarGoldBright,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Real voice boards opened by real players worldwide",
                color = StageTextSecondary,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Country / Location Selector
            Surface(
                color = Color(0x991C153A),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .clickable { showCountryPicker = true }
                    .testTag("auth_country_selector"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = selectedCountry.flag, fontSize = 26.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Your Location", color = StageTextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "${selectedCountry.name} (${selectedCountry.code})",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Icon(Icons.Rounded.Public, contentDescription = "Change country", tint = StarGoldBright)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        },
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = StarInk),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = StarMint,
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = StarMint)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sign in with Google",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.22f))
                Text(
                    text = stringResource(R.string.auth_or),
                    color = StageTextSecondary,
                    style = MaterialTheme.typography.labelSmall,
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.22f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    errorMessage = null
                    showPhoneSheet = true
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StarMint,
                    contentColor = StarInk,
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("phone_sign_in_button"),
            ) {
                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = StarInk)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.auth_phone_button),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }

            errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = StarRose.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = msg,
                        color = Color(0xFFFFD6DF),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "No pre-made rooms. Create your ID to open a live board from ${selectedCountry.name} or any country.",
                color = StageTextSecondary.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }

    if (showCountryPicker) {
        CountryPickerSheet(
            selectedCode = selectedCountry.code,
            detectedCountry = detectedCountry,
            onDismiss = { showCountryPicker = false },
            onSelect = onSelectCountry,
        )
    }

    if (showPhoneSheet) {
        PhoneSignInSheet(
            selectedCountry = selectedCountry,
            scope = scope,
            onDismiss = { showPhoneSheet = false },
            onAuthSuccess = {
                showPhoneSheet = false
                onAuthSuccess()
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhoneSignInSheet(
    selectedCountry: CountryInfo,
    scope: CoroutineScope,
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    var dialCode by remember(selectedCountry.code) { mutableStateOf(CountryUtils.dialCodeForCode(selectedCountry.code)) }
    var rawPhone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var sentPhoneDisplay by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var sheetError by remember { mutableStateOf<String?>(null) }
    var resendSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(resendSeconds) {
        if (resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    fun requestOtp(isResend: Boolean) {
        val e164 = normalizeE164Phone(dialCode, rawPhone)
        val digitsCount = e164.count { it.isDigit() }
        if (digitsCount < 8 || digitsCount > 15) {
            sheetError = "Please enter a valid mobile number."
            return
        }
        isBusy = true
        sheetError = null
        sentPhoneDisplay = e164
        startPhoneVerification(
            context = context,
            phoneNumberE164 = e164,
            resendToken = if (isResend) resendToken else null,
            scope = scope,
            onCodeSent = { verId, token ->
                verificationId = verId
                resendToken = token
                resendSeconds = 60
                isBusy = false
            },
            onInstantSuccess = {
                isBusy = false
                onAuthSuccess()
            },
            onError = { msg ->
                isBusy = false
                sheetError = msg
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = StageMidnight,
        contentColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = StarMint)
                Text(
                    text = stringResource(R.string.auth_phone_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
            }

            if (verificationId == null) {
                Text(
                    text = stringResource(R.string.auth_phone_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = StageTextSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = dialCode,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() || it == '+' }.take(5)
                            dialCode = filtered
                        },
                        label = { Text(stringResource(R.string.auth_phone_code_label)) },
                        prefix = { Text("${selectedCountry.flag} ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = StarMint,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                            focusedLabelColor = StarMint,
                            unfocusedLabelColor = StageTextSecondary,
                        ),
                        modifier = Modifier.width(120.dp).testTag("phone_dial_code_input"),
                    )
                    OutlinedTextField(
                        value = rawPhone,
                        onValueChange = { input ->
                            rawPhone = input.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.take(18)
                        },
                        label = { Text(stringResource(R.string.auth_phone_number_label)) },
                        placeholder = { Text("017XXXXXXXX") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = StarMint,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                            focusedLabelColor = StarMint,
                            unfocusedLabelColor = StageTextSecondary,
                        ),
                        modifier = Modifier.weight(1f).testTag("phone_number_input"),
                    )
                }

                Button(
                    onClick = { requestOtp(isResend = false) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StarMint, contentColor = StarInk),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("send_otp_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = StarInk,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.auth_send_otp),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.auth_otp_subtitle, sentPhoneDisplay),
                    style = MaterialTheme.typography.bodyMedium,
                    color = StageTextSecondary,
                )
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { input ->
                        otpCode = input.filter { it.isDigit() }.take(6)
                    },
                    label = { Text(stringResource(R.string.auth_otp_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = StarGoldBright,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                        focusedLabelColor = StarGoldBright,
                        unfocusedLabelColor = StageTextSecondary,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("otp_code_input"),
                )

                Button(
                    onClick = {
                        val verId = verificationId ?: return@Button
                        if (otpCode.length != 6) {
                            sheetError = "Please enter the 6-digit OTP code."
                            return@Button
                        }
                        isBusy = true
                        sheetError = null
                        scope.launch {
                            try {
                                val credential = PhoneAuthProvider.getCredential(verId, otpCode)
                                Firebase.auth.signInWithCredential(credential).await()
                                isBusy = false
                                onAuthSuccess()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                isBusy = false
                                sheetError = friendlyPhoneAuthError(e)
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = StarGoldBright, contentColor = StarInk),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("verify_otp_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = StarInk,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.auth_verify_otp),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = {
                            verificationId = null
                            otpCode = ""
                            sheetError = null
                        },
                        enabled = !isBusy,
                        modifier = Modifier.testTag("change_phone_button"),
                    ) {
                        Text(stringResource(R.string.auth_change_number), color = StageTextSecondary)
                    }
                    TextButton(
                        onClick = { requestOtp(isResend = true) },
                        enabled = !isBusy && resendSeconds == 0,
                        modifier = Modifier.testTag("resend_otp_button"),
                    ) {
                        Text(
                            text = if (resendSeconds > 0) {
                                stringResource(R.string.auth_resend_wait, resendSeconds)
                            } else {
                                stringResource(R.string.auth_resend_otp)
                            },
                            color = if (resendSeconds == 0) StarMint else StageTextSecondary,
                        )
                    }
                }
            }

            sheetError?.let { msg ->
                Surface(
                    color = StarRose.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = msg,
                        color = Color(0xFFFFD6DF),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

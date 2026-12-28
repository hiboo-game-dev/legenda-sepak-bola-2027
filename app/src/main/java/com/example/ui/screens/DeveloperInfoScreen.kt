package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.GameSettingsEntity
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCyan
import com.example.ui.theme.StadiumNavy
import com.example.ui.theme.StadiumVoid
import com.example.ui.theme.TekoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DeveloperInfoScreen(
    settings: GameSettingsEntity,
    onSaveDeveloperIdentity: (name: String, email: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var devName by remember(settings.developerName) { mutableStateOf(settings.developerName) }
    var devEmail by remember(settings.developerEmail) { mutableStateOf(settings.developerEmail) }
    var savedBanner by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("dev_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextPrimary)
                }
                Text("PENGEMBANG, HAK CIPTA & PRIVASI", fontFamily = TekoFontFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            }

            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Left: Developer Ownership & Editable Studio Identity
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumNavy,
                    modifier = Modifier.weight(1f).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("IDENTITAS PEMILIK GAME", color = GoldBright, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Surface(shape = RoundedCornerShape(10.dp), color = StadiumCard) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Legenda Sepak Bola 2027", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("© 2027 ${devName.ifBlank { "[Nama Developer]" }}", color = GoldPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text("Versi ${BuildConfig.VERSION_NAME} (Kode ${BuildConfig.VERSION_CODE}) • ${BuildConfig.APPLICATION_ID}", color = TextSecondary, fontSize = 10.sp)
                            }
                        }

                        OutlinedTextField(
                            value = devName,
                            onValueChange = { devName = it; savedBanner = false },
                            label = { Text("Nama Developer / Studio Anda", fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = StadiumBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("dev_name_input")
                        )

                        OutlinedTextField(
                            value = devEmail,
                            onValueChange = { devEmail = it; savedBanner = false },
                            label = { Text("Email Dukungan Resmi", fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = StadiumBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("dev_email_input")
                        )

                        Button(
                            onClick = {
                                onSaveDeveloperIdentity(devName.trim().ifBlank { "hiboo" }, devEmail.trim())
                                savedBanner = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumVoid),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dev_save_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.padding(start = 6.dp))
                            Text(if (savedBanner) "TERSIMPAN ✓" else "SIMPAN IDENTITAS", fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                // Right: Original License Notice, Privacy Policy & Data Safety Summary
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumNavy,
                    modifier = Modifier.weight(1.1f).border(1.dp, StadiumBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("LISENSI ORISINAL & KEBIJAKAN PRIVASI", color = StadiumCyan, fontFamily = BarlowCondensedFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        LegalBlock(
                            title = "1. Kepemilikan & Aset Orisinal",
                            body = "Seluruh nama klub, pemain, stadion, logo, ikon, ilustrasi, dan efek suara prosedural di game ini dibuat orisinal dan fiktif untuk Legenda Sepak Bola 2027 tanpa menggunakan merek atau logo klub berhak cipta pihak ketiga."
                        )
                        LegalBlock(
                            title = "2. Penyimpanan Data Lokal (Offline)",
                            body = "Progres karier, turnamen, riwayat pertandingan, pengaturan, dan item kosmetik disimpan secara lokal di perangkat Anda (Room Database) dan tidak dijual atau dikirim ke server eksternal."
                        )
                        LegalBlock(
                            title = "3. Iklan & Pembelian (Saat Diaktifkan)",
                            body = "Versi pengembangan saat ini hanya menggunakan Google AdMob Test Mode. Jika iklan produksi AdMob atau Google Play Billing diaktifkan setelah rilis resmi, layanan pihak ketiga Google dapat memproses ID iklan perangkat & status transaksi sesuai Kebijakan Privasi Google."
                        )
                        LegalBlock(
                            title = "4. Rating Usia & Keamanan Data",
                            body = "Kategori: Olahraga • Cocok untuk semua usia (Everyone / IARC 3+). Tidak meminta izin kamera, lokasi, mikrofon, atau galeri pribadi."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalBlock(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = PitchEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(body, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

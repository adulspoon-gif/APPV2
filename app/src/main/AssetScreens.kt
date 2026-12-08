package id.kasirpribadi.kasir.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.kasirpribadi.kasir.core.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import kotlin.math.min
import kotlin.math.roundToLong

@Composable
fun WorkspacePickerScreen(app: AppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Pilih Laman Kerja", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = ThemeColors.Title)
        Spacer(Modifier.height(6.dp))
        Text("Halo ${app.me?.name ?: "Admin"}, pilih area yang ingin dibuka.", fontSize = 13.sp, color = ThemeColors.Muted)
        Spacer(Modifier.height(24.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth().clickable { app.workspace = WorkspaceMode.Kasir },
            padding = 20.dp,
            radius = 22.dp
        ) {
            Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = ThemeColors.Blue3, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(10.dp))
            Text("Kasir", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ThemeColors.Title)
            Spacer(Modifier.height(4.dp))
            Text("Transaksi penjualan, data pelanggan, produk kasir, nota thermal, dan laporan omzet.", fontSize = 13.sp, color = ThemeColors.Muted)
            Spacer(Modifier.height(10.dp))
            Text("Buka Kasir →", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ThemeColors.Blue3)
        }

        Spacer(Modifier.height(14.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth().clickable { app.workspace = WorkspaceMode.Asset },
            padding = 20.dp,
            radius = 22.dp
        ) {
            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = ThemeColors.Cyan, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(10.dp))
            Text("Dana Asset", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ThemeColors.Title)
            Spacer(Modifier.height(4.dp))
            Text("Saldo bank & e-wallet pribadi (GoPay, DANA, Blue, BCA, SeaBank, ShopeePay, Tunai), pengeluaran, PayLater Aziz & Mila, hutang, & produk asset.", fontSize = 13.sp, color = ThemeColors.Muted)
            Spacer(Modifier.height(10.dp))
            Text("Buka Dana Asset →", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ThemeColors.Cyan)
        }
    }
}

@Composable
fun AssetShell(app: AppState) {
    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        when (app.assetTab) {
            AssetTab.Dashboard -> AssetDashboardScreen(app)
            AssetTab.Expenses -> AssetExpensesScreen(app)
            AssetTab.Products -> AssetProductsScreen(app)
            AssetTab.Paylater -> AssetPaylaterScreen(app)
            AssetTab.Debts -> AssetDebtsScreen(app)
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            AssetFloatingTabBar(current = app.assetTab, onSelect = { app.assetTab = it })
        }
    }
}

@Composable
private fun AssetFloatingTabBar(current: AssetTab, onSelect: (AssetTab) -> Unit) {
    val items = listOf(
        AssetTab.Dashboard to Icons.Rounded.AccountBalanceWallet,
        AssetTab.Expenses to Icons.Rounded.Payments,
        AssetTab.Products to Icons.Rounded.PhotoLibrary,
        AssetTab.Paylater to Icons.Rounded.CreditScore,
        AssetTab.Debts to Icons.Rounded.Handshake
    )
    Box(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(18.dp, CircleShape)
                .clip(CircleShape)
                .background(ThemeColors.Pine)
                .border(1.dp, ThemeColors.Line, CircleShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { (tab, icon) ->
                val sel = current == tab
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(if (sel) ThemeColors.PrimaryBrush else SolidColor(Color.Transparent))
                        .clickable { onSelect(tab) }
                        .padding(horizontal = if (sel) 12.dp else 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(icon, contentDescription = tab.title, tint = if (sel) Color(0xFF1F2D2A) else Color.White.copy(alpha = 0.75f), modifier = Modifier.size(19.dp))
                    if (sel) Text(tab.title, color = Color(0xFF1F2D2A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AssetDashboardScreen(app: AppState) {
    var editingWallet by remember { mutableStateOf<AssetAccount?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { app.loadAssetDashboard() }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Dana Asset", "Saldo pribadi di luar kasir") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftButton("Ke Kasir", onClick = { app.workspace = WorkspaceMode.Kasir }, tint = ThemeColors.Blue3)
                CircleIconButton(Icons.Rounded.Refresh, onClick = { scope.launch { app.loadAssetDashboard() } })
            }
        }
        val s = app.assetSummary
        if (s == null) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = ThemeColors.Blue3) }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KPICard("Saldo pribadi", s.totalBalance, true, Icons.Rounded.AccountBalanceWallet, "${s.accounts.size} akun aktif", ThemeColors.Cyan, Modifier.weight(1f))
                KPICard("PayLater (-)", s.paylaterTotal, true, Icons.Rounded.CreditScore, "Aziz & Mila", ThemeColors.Red, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KPICard("Hutang", s.debtsTotal, true, Icons.Rounded.Handshake, "${s.debtsCount} belum lunas", ThemeColors.Amber, Modifier.weight(1f))
                KPICard("Keluar bln ini", s.expensesMonth, true, Icons.Rounded.Payments, "${s.expensesMonthCount} transaksi", ThemeColors.Violet, Modifier.weight(1f))
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                SectionTitle("Bank, E-Wallet & Tunai", "Ketuk akun untuk ubah / top-up saldo")
                Spacer(Modifier.height(10.dp))
                s.accounts.forEachIndexed { idx, a ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { editingWallet = a }.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(a.name, color = ThemeColors.Title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(a.type, color = ThemeColors.Muted, fontSize = 11.sp)
                        }
                        Text(Fmt.money(a.balance), color = if (a.balance < 0) ThemeColors.Red else ThemeColors.Blue3, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    if (idx < s.accounts.lastIndex) HorizontalDivider(color = ThemeColors.Line)
                }
            }
        }
        Spacer(Modifier.height(92.dp))
    }

    editingWallet?.let { acc ->
        var amount by remember { mutableStateOf(acc.balance.roundToLong().toString()) }
        var addMode by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { editingWallet = null },
            containerColor = ThemeColors.Card,
            title = { Text("Saldo ${acc.name}", color = ThemeColors.Title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Saat ini: ${Fmt.money(acc.balance)}", color = ThemeColors.Muted, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SoftButton("Atur saldo", onClick = { addMode = false }, tint = if (!addMode) ThemeColors.Blue3 else ThemeColors.Muted, modifier = Modifier.weight(1f))
                        SoftButton("+ Top-Up", onClick = { addMode = true; amount = "" }, tint = if (addMode) ThemeColors.Green else ThemeColors.Muted, modifier = Modifier.weight(1f))
                    }
                    DarkField(amount, { amount = it }, "0", label = if (addMode) "NOMINAL TAMBAH (RP)" else "SALDO BARU (RP)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = amount.toDoubleOrNull() ?: 0.0
                    scope.launch {
                        try {
                            val body = if (addMode) WalletUpdateBody(delta = v) else WalletUpdateBody(balance = v)
                            app.api.sendNoResult("PUT", "/asset/accounts/${acc.id}", body)
                            app.show("Saldo ${acc.name} diperbarui.")
                            app.loadAssetDashboard()
                            editingWallet = null
                        } catch (e: Exception) { app.show(e.message ?: "Gagal menyimpan.", true) }
                    }
                }) { Text("Simpan", color = ThemeColors.Blue3, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editingWallet = null }) { Text("Batal", color = ThemeColors.Muted) } }
        )
    }
}

@Composable
private fun AssetExpensesScreen(app: AppState) {
    var showForm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { app.loadAssetExpenses() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader("Pengeluaran", "Pribadi, Jualan & Hutang") {
            SoftButton("Catat", onClick = { showForm = true }, tint = ThemeColors.Blue3, icon = Icons.Rounded.Add)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.weight(1f)) {
            items(app.assetExpenses, key = { it.id }) { e ->
                GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp, radius = 16.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(e.title, color = ThemeColors.Title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${e.category.uppercase()} · ${e.paymentMethod}", color = ThemeColors.Muted, fontSize = 12.sp)
                            if (e.tenorMonths > 0) Text("${e.tenorMonths} bln × ${Fmt.money(e.monthlyAmount)}", color = ThemeColors.Amber, fontSize = 11.sp)
                        }
                        Text("-${Fmt.money(e.amount)}", color = ThemeColors.Red, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    if (showForm) {
        var cat by remember { mutableStateOf("pribadi") }
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var selectedProd by remember { mutableStateOf<AssetProduct?>(app.assetProducts.firstOrNull()) }
        var buyPrice by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("1") }
        var buyLink by remember { mutableStateOf("") }
        var debtor by remember { mutableStateOf("") }
        var purpose by remember { mutableStateOf("") }
        var payType by remember { mutableStateOf("account") }
        var selectedAcc by remember { mutableStateOf<AssetAccount?>(app.assetAccounts.firstOrNull()) }
        var paylaterAcc by remember { mutableStateOf("Aziz") }
        var tenor by remember { mutableStateOf("3") }
        var accMenu by remember { mutableStateOf(false) }
        var prodMenu by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            containerColor = ThemeColors.Bg1,
            title = { Text("Catat Pengeluaran", color = ThemeColors.Title, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("pribadi" to "Pribadi", "jualan" to "Jualan", "hutang" to "Hutang").forEach { (k, label) ->
                            SoftButton(label, onClick = { cat = k; if (k == "hutang") payType = "account" }, tint = if (cat == k) ThemeColors.Blue3 else ThemeColors.Muted, modifier = Modifier.weight(1f))
                        }
                    }
                    when (cat) {
                        "pribadi" -> {
                            DarkField(title, { title = it }, "Uraian pengeluaran", label = "URAIAN *")
                            DarkField(amount, { amount = it }, "0", label = "HARGA (RP) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            DarkField(desc, { desc = it }, "Opsional", label = "KETERANGAN")
                        }
                        "jualan" -> {
                            Box {
                                SoftButton(selectedProd?.name ?: "Pilih produk asset", onClick = { prodMenu = true }, modifier = Modifier.fillMaxWidth())
                                DropdownMenu(expanded = prodMenu, onDismissRequest = { prodMenu = false }) {
                                    app.assetProducts.forEach { p -> DropdownMenuItem(text = { Text(p.name) }, onClick = { selectedProd = p; prodMenu = false }) }
                                }
                            }
                            DarkField(buyPrice, { buyPrice = it }, "0", label = "HARGA BELI SATUAN (RP) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            DarkField(qty, { qty = it }, "1", label = "QTY *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            DarkField(buyLink, { buyLink = it }, "Link / beli ke siapa", label = "LINK PEMBELIAN / SUPPLIER")
                        }
                        "hutang" -> {
                            DarkField(debtor, { debtor = it }, "Nama peminjam", label = "SIAPA YANG HUTANG *")
                            DarkField(amount, { amount = it }, "0", label = "NOMINAL (RP) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            DarkField(purpose, { purpose = it }, "Untuk keperluan apa", label = "UNTUK APA *")
                        }
                    }

                    Box {
                        val payLabel = if (payType == "paylater") "PayLater ($paylaterAcc)" else (selectedAcc?.name ?: "Pilih sumber dana")
                        SoftButton("Via: $payLabel", onClick = { accMenu = true }, modifier = Modifier.fillMaxWidth())
                        DropdownMenu(expanded = accMenu, onDismissRequest = { accMenu = false }) {
                            app.assetAccounts.forEach { a ->
                                DropdownMenuItem(text = { Text("${a.name} (${Fmt.money(a.balance)})") }, onClick = { payType = "account"; selectedAcc = a; accMenu = false })
                            }
                            if (cat != "hutang") {
                                DropdownMenuItem(text = { Text("PayLater — Aziz") }, onClick = { payType = "paylater"; paylaterAcc = "Aziz"; accMenu = false })
                                DropdownMenuItem(text = { Text("PayLater — Mila") }, onClick = { payType = "paylater"; paylaterAcc = "Mila"; accMenu = false })
                            }
                        }
                    }

                    if (payType == "paylater" && cat != "hutang") {
                        DarkField(tenor, { tenor = it }, "3", label = "TAGIHAN BERAPA BULAN *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        val tVal = (tenor.toIntOrNull() ?: 1).coerceAtLeast(1)
                        val tot = if (cat == "jualan") (buyPrice.toDoubleOrNull() ?: 0.0) * (qty.toDoubleOrNull() ?: 1.0) else (amount.toDoubleOrNull() ?: 0.0)
                        Text("Cicilan: ${Fmt.money(tot / tVal)} / bulan", color = ThemeColors.Amber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            app.api.sendNoResult(
                                "POST",
                                "/asset/expenses",
                                AssetExpenseBody(
                                    category = cat,
                                    title = title.trim(),
                                    amount = amount.toDoubleOrNull() ?: 0.0,
                                    description = desc.trim(),
                                    paymentType = payType,
                                    accountId = if (payType == "account") selectedAcc?.id else null,
                                    paylaterAccount = if (payType == "paylater") paylaterAcc else "",
                                    tenorMonths = if (payType == "paylater") (tenor.toIntOrNull() ?: 1) else 0,
                                    productId = selectedProd?.id,
                                    buyPrice = buyPrice.toDoubleOrNull() ?: 0.0,
                                    qty = qty.toDoubleOrNull() ?: 1.0,
                                    buyLink = buyLink.trim(),
                                    debtorName = debtor.trim(),
                                    debtPurpose = purpose.trim()
                                )
                            )
                            app.show("Pengeluaran tersimpan.")
                            app.loadAssetExpenses()
                            app.loadAssetDashboard()
                            showForm = false
                        } catch (e: Exception) { app.show(e.message ?: "Gagal menyimpan.", true) }
                    }
                }) { Text("Simpan", color = ThemeColors.Blue3, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal", color = ThemeColors.Muted) } }
        )
    }
}

@Composable
private fun AssetProductsScreen(app: AppState) {
    var editing by remember { mutableStateOf<AssetProduct?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    LaunchedEffect(Unit) { app.loadAssetProducts() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader("Produk Asset", "${app.assetProducts.size} produk tersimpan") {
            SoftButton("Tambah", onClick = { editing = null; showForm = true }, tint = ThemeColors.Blue3, icon = Icons.Rounded.Add)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.weight(1f)) {
            items(app.assetProducts, key = { it.id }) { p ->
                GlassCard(modifier = Modifier.fillMaxWidth().clickable { editing = p; showForm = true }, padding = 14.dp, radius = 16.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, color = ThemeColors.Title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Stok: ${Fmt.qty(p.stock)} · ${p.photos.size} foto" + if (p.imei.isNotBlank()) " · IMEI: ${p.imei}" else "", color = ThemeColors.Muted, fontSize = 12.sp)
                        }
                        Text(Fmt.money(p.price), color = ThemeColors.Blue3, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    if (showForm) {
        var name by remember { mutableStateOf(editing?.name ?: "") }
        var price by remember { mutableStateOf(editing?.price?.roundToLong()?.toString() ?: "") }
        var stock by remember { mutableStateOf((editing?.stock ?: 1.0).roundToLong().toString()) }
        var imei by remember { mutableStateOf(editing?.imei ?: "") }
        var desc by remember { mutableStateOf(editing?.description ?: "") }
        var photos by remember { mutableStateOf<List<String>>(editing?.photos ?: emptyList()) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
            val next = photos.toMutableList()
            for (u in uris) {
                if (next.size >= 10) break
                try {
                    context.contentResolver.openInputStream(u)?.use { stream ->
                        val bmp = BitmapFactory.decodeStream(stream) ?: return@use
                        val scale = min(1f, 1080f / maxOf(bmp.width, bmp.height).toFloat())
                        val scaled = Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
                        val out = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
                        val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                        next.add("data:image/jpeg;base64,$b64")
                    }
                } catch (_: Exception) {}
            }
            photos = next
        }

        AlertDialog(
            onDismissRequest = { showForm = false },
            containerColor = ThemeColors.Card,
            title = { Text(if (editing == null) "Tambah produk asset" else "Edit produk asset", color = ThemeColors.Title, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DarkField(name, { name = it }, "Nama produk", label = "NAMA PRODUK *")
                    DarkField(price, { price = it }, "0", label = "HARGA (RP) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    DarkField(stock, { stock = it }, "1", label = "STOK *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    DarkField(imei, { imei = it }, "Opsional", label = "IMEI (OPSIONAL)")
                    DarkField(desc, { desc = it }, "Deskripsi produk", label = "DESKRIPSI", singleLine = false)
                    SoftButton("Pilih foto (${photos.size}/10) *", onClick = { picker.launch("image/*") }, icon = Icons.Rounded.PhotoLibrary, modifier = Modifier.fillMaxWidth())
                    if (photos.isNotEmpty()) {
                        Text("${photos.size} foto siap diunggah (min 1, max 10).", color = ThemeColors.Green, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.trim().isEmpty() || photos.isEmpty()) {
                        app.show("Nama produk dan minimal 1 foto wajib diisi.", true)
                        return@TextButton
                    }
                    scope.launch {
                        try {
                            val body = AssetProductBody(name.trim(), desc.trim(), price.toDoubleOrNull() ?: 0.0, imei.trim(), stock.toDoubleOrNull() ?: 0.0, photos)
                            if (editing != null) app.api.sendNoResult("PUT", "/asset/products/${editing!!.id}", body)
                            else app.api.sendNoResult("POST", "/asset/products", body)
                            app.show("Produk asset tersimpan.")
                            app.loadAssetProducts()
                            showForm = false
                        } catch (e: Exception) { app.show(e.message ?: "Gagal menyimpan.", true) }
                    }
                }) { Text("Simpan", color = ThemeColors.Blue3, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal", color = ThemeColors.Muted) } }
        )
    }
}

@Composable
private fun AssetPaylaterScreen(app: AppState) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { app.loadAssetPaylater() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader("PayLater", "Pinjaman pribadi Aziz & Mila (-)")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.weight(1f)) {
            items(app.assetPaylater, key = { it.id }) { pl ->
                val rem = min(0.0, pl.totalAmount + pl.paidMonths * pl.monthlyAmount)
                GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp, radius = 16.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${pl.accountName} · ${pl.title}", color = ThemeColors.Title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Cicilan ${Fmt.money(pl.monthlyAmount)}/bln (${pl.paidMonths}/${pl.tenorMonths} bln)", color = ThemeColors.Muted, fontSize = 12.sp)
                        }
                        Text(if (pl.status == "lunas") "Lunas" else Fmt.money(rem), color = if (pl.status == "lunas") ThemeColors.Green else ThemeColors.Red, fontWeight = FontWeight.Bold)
                    }
                    if (pl.status == "aktif") {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SoftButton("+1 Bulan", onClick = {
                                scope.launch {
                                    app.api.sendNoResult("PUT", "/asset/paylater/${pl.id}", ActionBody("pay_month"))
                                    app.loadAssetPaylater()
                                }
                            }, modifier = Modifier.weight(1f))
                            SoftButton("Lunas", onClick = {
                                scope.launch {
                                    app.api.sendNoResult("PUT", "/asset/paylater/${pl.id}", ActionBody("lunas"))
                                    app.loadAssetPaylater()
                                }
                            }, tint = ThemeColors.Green, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetDebtsScreen(app: AppState) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { app.loadAssetDebts() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader("Hutang", "Pinjaman orang lain ke Anda")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp), modifier = Modifier.weight(1f)) {
            items(app.assetDebts, key = { it.id }) { d ->
                GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp, radius = 16.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.debtorName, color = ThemeColors.Title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${d.purpose.ifBlank { "-" }} · Via ${d.accountName}", color = ThemeColors.Muted, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Fmt.money(d.amount), color = ThemeColors.Amber, fontWeight = FontWeight.Bold)
                            PillBadge(if (d.status == "lunas") "Lunas" else "Belum lunas", if (d.status == "lunas") ThemeColors.Green else ThemeColors.Amber)
                        }
                    }
                    if (d.status != "lunas") {
                        Spacer(Modifier.height(8.dp))
                        SoftButton("Tandai Lunas", onClick = {
                            scope.launch {
                                app.api.sendNoResult("PUT", "/asset/debts/${d.id}", ActionBody("lunas"))
                                app.show("Hutang ditandai lunas & saldo dikembalikan.")
                                app.loadAssetDebts()
                            }
                        }, tint = ThemeColors.Green, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
fun AutoUpdateDialog(info: AppVersionInfo, serverUrl: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ThemeColors.Card,
        title = { Text("Pembaruan Tersedia (v${info.versionName})", color = ThemeColors.Title, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                info.notes.ifBlank { "Versi terbaru aplikasi Kasir tersedia di server Anda. Unduh dan pasang sekarang agar selalu sinkron." },
                color = ThemeColors.Text,
                fontSize = 13.sp
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val url = serverUrl.trimEnd('/') + info.downloadUrl
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                onDismiss()
            }) { Text("Unduh & Pasang", color = ThemeColors.Blue3, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Nanti", color = ThemeColors.Muted) } }
    )
}

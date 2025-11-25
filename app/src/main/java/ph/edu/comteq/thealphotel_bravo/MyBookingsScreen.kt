package ph.edu.comteq.thealphotel_bravo

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(navController: NavController? = null) {

    val bookings = remember { BookingManager.getBookings() }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "My Bookings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        context.startActivity(intent)
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF1565C0))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
        ) {
            Text(
                "List of my bookings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32),
                modifier = Modifier.padding(16.dp)
            )

            if (bookings.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📋", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No bookings yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(bookings) { index, b ->
                        BookingItem(
                            index = index + 1,
                            fullName = "${b.firstName} ${b.lastName}",
                            hotelName = b.hotelName,
                            roomType = b.roomType,
                            checkIn = b.checkInDate,
                            checkOut = b.checkOutDate,
                            adults = b.adults,
                            children = b.children,
                            rooms = b.totalRooms,
                            paymentType = b.paymentMethod,
                            bookingType = b.bookingType,
                            price = b.totalPrice
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingItem(
    index: Int,
    fullName: String,
    hotelName: String,
    roomType: String,
    checkIn: String,
    checkOut: String,
    adults: Int,
    children: Int,
    rooms: Int,
    bookingType: String,
    paymentType: String,
    price: Double
) {
    val lightGreen = Color(0xFF4CAF50)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("#$index BOOKING", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

            Spacer(modifier = Modifier.height(12.dp))
            InfoRow("GUEST", fullName, Color(0xFF2196F3))
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("HOTEL", hotelName, lightGreen)
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("ROOM TYPE", roomType, Color.Gray)
            InfoRow("TOTAL ROOMS", "$rooms", lightGreen)
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("CHECK-IN", checkIn, lightGreen)
            InfoRow("CHECK-OUT", checkOut, Color(0xFFF44336))
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("GUESTS", "$adults Adults, $children Children", Color(0xFFFF9800))
            InfoRow("PURPOSE", bookingType.replaceFirstChar { it.uppercase() }, Color(0xFF9C27B0))
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow("PAYMENT", paymentType.replaceFirstChar { it.uppercase() }, Color(0xFF607D8B))
            InfoRow("TOTAL AMOUNT", "₱${String.format("%.0f", price)}", lightGreen)
        }
    }
}

@Composable
fun InfoRow(title: String, value: String, titleColor: Color) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = titleColor)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

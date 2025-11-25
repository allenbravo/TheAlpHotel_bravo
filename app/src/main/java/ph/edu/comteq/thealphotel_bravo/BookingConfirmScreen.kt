package ph.edu.comteq.thealphotel_bravo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlin.math.ceil
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmScreen(navController: NavController, hotel: Hotel, roomId: Int?, details: HotelDetails?) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var checkInDate by remember { mutableStateOf("") }
    var checkOutDate by remember { mutableStateOf("") }
    var adults by remember { mutableStateOf("1") }
    var children by remember { mutableStateOf("0") }
    var travelPurpose by remember { mutableStateOf("sightseeing") }
    var paymentMethod by remember { mutableStateOf("cash") }

    var showConfirmationDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val room = details?.rooms?.find { it.room_id == roomId }
    val totalGuests = remember(adults, children) {
        val adultsCount = adults.toIntOrNull() ?: 1
        val childrenCount = children.toIntOrNull() ?: 0
        adultsCount + childrenCount
    }
    val calculatedRooms = remember(totalGuests, room) {
        if (room != null && room.room_total_number_of_guests > 0) {
            ceil(totalGuests.toDouble() / room.room_total_number_of_guests).toInt()
        } else 1
    }
    val totalPrice = remember(calculatedRooms, room, travelPurpose) {
        var price = (room?.room_price_for_one_night ?: 0.0) * calculatedRooms
        if (travelPurpose == "business") price += 150
        price
    }

    val lightGreen = Color(0xFF4CAF50)

    fun isValidDateFormat(date: String): Boolean {
        val patterns = listOf(
            "\\d{1,2}/\\d{1,2}/\\d{2,4}",
            "\\d{1,2}-\\d{1,2}-\\d{2,4}",
            "[A-Za-z]{3} \\d{1,2}, \\d{4}",
            "[A-Za-z]{3}, [A-Za-z]{3} \\d{1,2}, \\d{4}"
        )
        return patterns.any { pattern -> date.matches(Regex(pattern)) }
    }

    fun formatDate(input: String): String {
        val formats = listOf(
            "MM/dd/yy", "MM/dd/yyyy", "MM-dd-yy", "MM-dd-yyyy",
            "MMM dd, yyyy", "MMM dd yyyy", "EEE, MMM dd, yyyy"
        )
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.US)
                sdf.isLenient = false
                if (format == "MM/dd/yy" || format == "MM-dd-yy") {
                    sdf.set2DigitYearStart(Calendar.getInstance().apply { set(2000, 0, 1) }.time)
                }
                val parsedDate = sdf.parse(input)
                if (parsedDate != null) {
                    val outputFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US)
                    return outputFormat.format(parsedDate)
                }
            } catch (_: Exception) {}
        }
        return input
    }

    fun areDatesValid(checkIn: String, checkOut: String): Boolean {
        return try {
            val checkInFormatted = if (isValidDateFormat(checkIn)) formatDate(checkIn) else checkIn
            val checkOutFormatted = if (isValidDateFormat(checkOut)) formatDate(checkOut) else checkOut
            val inputFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US)
            val checkInDateParsed = inputFormat.parse(checkInFormatted)
            val checkOutDateParsed = inputFormat.parse(checkOutFormatted)
            checkOutDateParsed != null && checkInDateParsed != null && checkOutDateParsed.after(checkInDateParsed)
        } catch (_: Exception) { false }
    }

    fun validateBooking(): Boolean {
        return when {
            firstName.isEmpty() -> { errorMessage = "Please enter your first name"; false }
            lastName.isEmpty() -> { errorMessage = "Please enter your last name"; false }
            checkInDate.isEmpty() -> { errorMessage = "Please enter check-in date"; false }
            checkOutDate.isEmpty() -> { errorMessage = "Please enter check-out date"; false }
            !isValidDateFormat(checkInDate) -> { errorMessage = "Invalid check-in date format"; false }
            !isValidDateFormat(checkOutDate) -> { errorMessage = "Invalid check-out date format"; false }
            !areDatesValid(checkInDate, checkOutDate) -> { errorMessage = "Check-out date must be after check-in date"; false }
            adults.toIntOrNull() == null || adults.toInt() <= 0 -> { errorMessage = "Please enter valid number of adults"; false }
            children.toIntOrNull() == null || children.toInt() < 0 -> { errorMessage = "Please enter valid number of children"; false }
            else -> true
        }
    }

    fun handleDateInput(newValue: String, isCheckIn: Boolean = true) {
        if (isCheckIn) checkInDate = if (isValidDateFormat(newValue)) formatDate(newValue) else newValue
        else checkOutDate = if (isValidDateFormat(newValue)) formatDate(newValue) else newValue
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Booking Confirm", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF1565C0))
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF8F8F8))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                item {
                    Text("You are going to reserve:", fontSize = 14.sp, textAlign = TextAlign.Center, color = Color.Gray, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                    Text(hotel.hotel_name, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color.Black, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        Text(room?.room_type ?: "Room", fontSize = 16.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Text("Bed: ${room?.room_bed_type ?: "N/A"}", fontSize = 14.sp, color = Color.Gray)
                            Text("Guests: ${room?.room_total_number_of_guests ?: 0}", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }

                item {
                    Text("First Name", fontWeight = FontWeight.Bold, color = Color.Black)
                    SimpleWhiteTextField(firstName, { firstName = it }, "Enter first name")
                    Text("Last Name", fontWeight = FontWeight.Bold, color = Color.Black)
                    SimpleWhiteTextField(lastName, { lastName = it }, "Enter last name")
                }

                item {
                    Text("Check-in date", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Accepted formats: 09/10/24, 09-10-2024, Sep 10, 2024, Tue, Sep 10, 2024", fontSize = 12.sp, color = Color.Gray)
                    SimpleWhiteTextField(checkInDate, { handleDateInput(it, true) }, "e.g., 09/10/24, 09-10-2024")
                    Text("Check-out date", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Accepted formats: 09/10/24, 09-10-2024, Sep 10, 2024, Tue, Sep 10, 2024", fontSize = 12.sp, color = Color.Gray)
                    SimpleWhiteTextField(checkOutDate, { handleDateInput(it, false) }, "e.g., 09/15/24, 09-15-2024")
                }

                item {
                    Text("Occupants", fontWeight = FontWeight.Bold, color = Color.Black)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Adults", fontWeight = FontWeight.Medium, color = Color.Black)
                            SimpleWhiteTextField(adults, { if(it.all{c->c.isDigit()}) adults=it }, "0", KeyboardType.Number)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Children", fontWeight = FontWeight.Medium, color = Color.Black)
                            SimpleWhiteTextField(children, { if(it.all{c->c.isDigit()}) children=it }, "0", KeyboardType.Number)
                        }
                    }
                    Text("Total Rooms: $calculatedRooms", fontWeight = FontWeight.Bold, color = Color.Black)
                }

                item {
                    Text("Travel for business?", fontWeight = FontWeight.Bold, color = Color.Black)
                    Column {
                        RadioButtonItem(travelPurpose=="sightseeing",{ travelPurpose="sightseeing"},"For sightseeing")
                        RadioButtonItem(travelPurpose=="business",{ travelPurpose="business"},"+₱150 for business with a meeting room")
                    }
                }

                item {
                    Text("Which way to pay?", fontWeight = FontWeight.Bold, color = Color.Black)
                    Column {
                        RadioButtonItem(paymentMethod=="cash",{paymentMethod="cash"},"Cash")
                        RadioButtonItem(paymentMethod=="credit",{paymentMethod="credit"},"Credit card")
                        RadioButtonItem(paymentMethod=="epay",{paymentMethod="epay"},"E-pay")
                    }
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total: ₱${String.format("%.0f", totalPrice)}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(bottom = 16.dp))
                        Button(onClick = { if(validateBooking()) showConfirmationDialog=true else showErrorDialog=true },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = lightGreen)
                        ) { Text("Book Now", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White) }
                    }
                }
            }

            if(showErrorDialog) {
                AlertDialog(
                    onDismissRequest={showErrorDialog=false},
                    title={ Text("Error") },
                    text={ Text(errorMessage) },
                    confirmButton={ Button(onClick={showErrorDialog=false}, colors=ButtonDefaults.buttonColors(containerColor=lightGreen)){ Text("OK", color=Color.White) } }
                )
            }

            if(showConfirmationDialog) {
                AlertDialog(
                    onDismissRequest={showConfirmationDialog=false},
                    title={ Text("Confirm Booking") },
                    text={ Text("Are you going to book this room?") },
                    confirmButton={ Button(onClick={
                        val booking=Booking(
                            id=0,
                            hotelName=hotel.hotel_name,
                            roomType=room?.room_type ?: "Room",
                            firstName=firstName,
                            lastName=lastName,
                            checkInDate=formatDate(checkInDate),
                            checkOutDate=formatDate(checkOutDate),
                            adults=adults.toInt(),
                            children=children.toInt(),
                            totalRooms=calculatedRooms,
                            totalPrice=totalPrice,
                            paymentMethod=paymentMethod,
                            bookingType=travelPurpose
                        )
                        BookingManager.addBooking(booking)
                        showConfirmationDialog=false
                        navController.navigate("my_bookings")
                    }, colors=ButtonDefaults.buttonColors(containerColor=lightGreen)){ Text("Yes", color=Color.White) } },
                    dismissButton={ TextButton(onClick={showConfirmationDialog=false}) { Text("No", color=lightGreen) } }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleWhiteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
){
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        placeholder = { Text(text = placeholder, color = Color.White) },
        textStyle = LocalTextStyle.current.copy(color = Color.Black),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
fun RadioButtonItem(selected:Boolean, onClick:()->Unit, text:String){
    val lightGreen = Color(0xFF4CAF50)
    Row(modifier=Modifier.fillMaxWidth().clickable{onClick()}.padding(vertical=8.dp), verticalAlignment=Alignment.CenterVertically){
        RadioButton(selected=selected, onClick=onClick, colors=RadioButtonDefaults.colors(selectedColor = lightGreen))
        Spacer(modifier=Modifier.width(8.dp))
        Text(text,color=Color.Black)
    }
}

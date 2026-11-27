package com.myhappyplace.app

import android.os.Bundle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import coil.compose.AsyncImage
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF251B3A)
private val Purple = Color(0xFF8B5CF6)
private val Pink = Color(0xFFFF7EB6)
private val Lavender = Color(0xFFF5F0FF)
private val Muted = Color(0xFF8B8298)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HappyPlaceApp() }
    }
}

private data class ChatMessage(
    val id: Long,
    val text: String,
    val isFromMe: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

private enum class RoomMood(
    val label: String,
    val cardColor: Color,
    val icon: ImageVector
) {
    HAPPY("Happy", Color(0xFFE87A5D), Icons.Default.SentimentVerySatisfied),
    CHILL("Chill", Color(0xFFE58AAE), Icons.Default.LocalCafe),
    ENERGETIC("Energetic", Color(0xFF7555B8), Icons.Default.Bolt),
    COZY("Cozy", Color(0xFF5C9DAD), Icons.Default.Bedtime),
    MUSIC("Music", Color(0xFF5B6EE1), Icons.Default.MusicNote)
}

private data class VoiceRoom(
    val id: String,
    val title: String,
    val detail: String,
    val mood: RoomMood,
    val color: Color,
    val listeners: Int,
    val speakers: List<String>
)

private data class GiftRecord(
    val id: Long,
    val giftName: String,
    val emoji: String,
    val price: Int,
    val isSent: Boolean,
    val peerName: String,
    val timestamp: Long
)

private data class KhmerGift(val name: String, val price: Int, val emoji: String, val note: String)

private val KhmerGiftCatalog = listOf(
    KhmerGift("នំអន្សមចេក", 29, "🫔", "នំអន្សមខ្ចប់ស្លឹកចេក"),
    KhmerGift("នំអន្សមជ្រូក", 49, "🍙", "រសជាតិប្រពៃណី"),
    KhmerGift("នំគ្រក់", 19, "🥥", "នំដូងខ្មែរ"),
    KhmerGift("នំអាកោ", 25, "🍮", "នំអាកោផ្អែម"),
    KhmerGift("នំផ្លែអាយ", 15, "🍡", "បង្អែមខ្មែរ"),
    KhmerGift("នំចាក់ចាន់", 35, "🍰", "នំស្រទាប់ចម្រុះ"),
    KhmerGift("នំគម", 22, "🥮", "នំអង្ករដំណើប"),
    KhmerGift("នំល្ពៅ", 39, "🎃", "នំល្ពៅចំហុយ")
)

private fun formatTimestamp(timestamp: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))

@Composable
fun HappyPlaceApp() {
    var selected by remember { mutableStateOf(0) }
    var openedChat by remember { mutableStateOf<String?>(null) }
    var activeVoiceRoom by remember { mutableStateOf<VoiceRoom?>(null) }
    var diamonds by remember { mutableIntStateOf(5000) }
    val giftHistory = remember {
        val now = System.currentTimeMillis()
        mutableStateListOf(
            GiftRecord(1L, "នំអន្សមជ្រូក", "🍙", 49, false, "Sophy", now - 3_600_000L),
            GiftRecord(2L, "នំអន្សមចេក", "🫔", 29, true, "Mina", now - 7_200_000L),
            GiftRecord(3L, "នំគ្រក់", "🥥", 19, false, "Dara", now - 86_400_000L),
            GiftRecord(4L, "នំចាក់ចាន់", "🍰", 35, true, "Sophy", now - 172_800_000L)
        )
    }
    val voiceRooms = remember {
        mutableStateListOf(
            VoiceRoom("late-night", "Late Night Talk 🌙", "128 people · 6 speakers", RoomMood.COZY, RoomMood.COZY.cardColor, 128, listOf("Mina", "Dara", "Sokha", "Sophy", "Alex", "Nita")),
            VoiceRoom("music-chill", "Music & Chill 🎧", "64 people · 4 speakers", RoomMood.CHILL, RoomMood.CHILL.cardColor, 64, listOf("Sophy", "Maly", "Dara", "Vannak")),
            VoiceRoom("khmer-friends", "Khmer Friends 🇰🇭", "32 people · 3 speakers", RoomMood.HAPPY, RoomMood.HAPPY.cardColor, 32, listOf("Sokha", "Mina", "Vannak"))
        )
    }
    val conversations = remember {
        val now = System.currentTimeMillis()
        mutableStateMapOf(
            "Mina" to listOf(
                ChatMessage(1L, "Hi! Welcome to MY HAPPY PLACE 💜", false, now - 180_000L),
                ChatMessage(2L, "How is your day going?", false, now - 120_000L)
            ),
            "Dara" to listOf(
                ChatMessage(3L, "Hey! Ready for Voice Party later? 🎙️", false, now - 1_500_000L)
            ),
            "Sophy" to listOf(
                ChatMessage(4L, "Just sent you a Khmer dessert gift 🫔", false, now - 86_400_000L)
            ),
            "Alex" to listOf(
                ChatMessage(5L, "Nice to meet you here ✨", false, now - 86_400_000L)
            )
        )
    }
    val scope = rememberCoroutineScope()

    val sendMessage: (String, String) -> Unit = { friendName, rawText ->
        val trimmed = rawText.trim()
        if (trimmed.isNotEmpty()) {
            val currentList = conversations[friendName].orEmpty()
            val nextId = (currentList.maxOfOrNull { it.id } ?: 0L) + 1L
            conversations[friendName] = currentList + ChatMessage(
                id = nextId,
                text = trimmed,
                isFromMe = true,
                timestamp = System.currentTimeMillis()
            )
            scope.launch {
                delay(700)
                val updated = conversations[friendName].orEmpty()
                val replyId = (updated.maxOfOrNull { it.id } ?: 0L) + 1L
                val replies = listOf(
                    "Love that! 😊",
                    "Haha totally agree 💜",
                    "Tell me more!",
                    "Sounds awesome ✨"
                )
                conversations[friendName] = updated + ChatMessage(
                    id = replyId,
                    text = replies[(replyId % replies.size).toInt()],
                    isFromMe = false,
                    timestamp = System.currentTimeMillis()
                )
            }
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Purple, secondary = Pink, background = Color(0xFFFFFBFF),
            surface = Color.White, onSurface = Ink
        )
    ) {
        if (openedChat != null) {
            val activeFriend = openedChat!!
            ChatScreen(
                name = activeFriend,
                messages = conversations[activeFriend].orEmpty(),
                onSendMessage = { text -> sendMessage(activeFriend, text) },
                onClearMessages = { conversations[activeFriend] = emptyList() },
                onBack = { openedChat = null }
            )
        } else if (activeVoiceRoom != null) {
            VoicePartyRoomScreen(
                room = activeVoiceRoom!!,
                diamonds = diamonds,
                onSendGift = { gift, recipient ->
                    diamonds -= gift.price
                    val nextId = (giftHistory.maxOfOrNull { it.id } ?: 0L) + 1L
                    giftHistory.add(
                        0,
                        GiftRecord(
                            id = nextId,
                            giftName = gift.name,
                            emoji = gift.emoji,
                            price = gift.price,
                            isSent = true,
                            peerName = recipient,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                },
                onLeave = { activeVoiceRoom = null }
            )
        } else {
            Scaffold(
                containerColor = Color(0xFFFFFBFF),
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        val tabs = listOf(
                            "Home" to Icons.Default.Home,
                            "Match" to Icons.Default.Favorite,
                            "Party" to Icons.Default.Headphones,
                            "Chat" to Icons.Default.ChatBubble,
                            "Me" to Icons.Default.Person,
                            "Game" to Icons.Default.EmojiEvents,
                            "Gifts" to Icons.Default.CardGiftcard
                        )
                        tabs.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = selected == index,
                                onClick = { selected = index },
                                icon = { Icon(item.second, contentDescription = item.first) },
                                label = { Text(item.first, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.padding(padding)) {
                    when (selected) {
                        0 -> HomeScreen(
                            rooms = voiceRooms.take(2),
                            onChat = { openedChat = it },
                            onJoinRoom = { activeVoiceRoom = it }
                        )
                        1 -> MatchScreen()
                        2 -> PartyScreen(
                            rooms = voiceRooms,
                            onJoinRoom = { activeVoiceRoom = it },
                            onCreateRoom = { title, mood ->
                                val created = VoiceRoom(
                                    id = "room-${System.currentTimeMillis()}",
                                    title = title,
                                    detail = "1 person · 1 speaker",
                                    mood = mood,
                                    color = mood.cardColor,
                                    listeners = 1,
                                    speakers = listOf("You")
                                )
                                voiceRooms.add(0, created)
                                activeVoiceRoom = created
                            }
                        )
                        3 -> ChatListScreen(
                            conversations = conversations,
                            onChat = { openedChat = it }
                        )
                        4 -> ProfileScreen(giftHistory = giftHistory)
                        5 -> HumanBattleScreen()
                        else -> KhmerGiftShopScreen(
                            diamonds = diamonds,
                            onSendGift = { gift, recipient ->
                                diamonds -= gift.price
                                val nextId = (giftHistory.maxOfOrNull { it.id } ?: 0L) + 1L
                                giftHistory.add(
                                    0,
                                    GiftRecord(
                                        id = nextId,
                                        giftName = gift.name,
                                        emoji = gift.emoji,
                                        price = gift.price,
                                        isSent = true,
                                        peerName = recipient,
                                        timestamp = System.currentTimeMillis()
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String? = null) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        if (subtitle != null) Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun HomeScreen(
    rooms: List<VoiceRoom>,
    onChat: (String) -> Unit,
    onJoinRoom: (VoiceRoom) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("MY HAPPY PLACE", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Find your happy people ✨", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(Modifier.size(44.dp).clip(CircleShape).background(Lavender), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Notifications, null, tint = Purple)
                }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF9C6BFA), Color(0xFFFF8BB8))))
                .padding(20.dp)) {
                Column {
                    Text("A little place for big connections 💜", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Meet someone new today.", color = Color.White.copy(alpha = .9f))
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { }, colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                        Text("Explore friends", color = Purple)
                    }
                }
            }
        }
        item { SectionTitle("People you may like", "See all") }
        items(listOf("Mina", "Dara", "Sophy", "Alex")) { name ->
            PersonRow(name, "Online · Say hello", onClick = { onChat(name) })
        }
        item { SectionTitle("Popular rooms", "View all") }
        items(rooms, key = { it.id }) { room ->
            RoomCard(room.title, room.detail, room.mood, room.color, onClick = { onJoinRoom(room) })
        }
    }
}

@Composable
fun SectionTitle(title: String, action: String) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
        Text(action, color = Purple, fontSize = 12.sp)
    }
}

@Composable
fun PersonRow(name: String, detail: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(50.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Pink, Purple))),
            contentAlignment = Alignment.Center) {
            Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(name, color = Ink, fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChatBubbleOutline, null, tint = Purple)
    }
}

@Composable
private fun RoomCard(
    title: String,
    detail: String,
    mood: RoomMood,
    color: Color,
    onClick: () -> Unit = {}
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Headphones, null, tint = Color.White, modifier = Modifier.size(30.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    mood.icon,
                    contentDescription = mood.label,
                    tint = color,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            Text("$detail · ${mood.label}", color = Color.White.copy(alpha = .88f), fontSize = 12.sp)
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.2f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("JOIN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun MatchScreen() {
    Column(Modifier.fillMaxSize().background(Lavender), horizontalAlignment = Alignment.CenterHorizontally) {
        Header("Soul Match", "A new friend could be one tap away")
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(190.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Pink, Purple))),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Favorite, null, tint = Color.White, modifier = Modifier.size(82.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Ready to meet someone?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Find a person to share a little moment with.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        Button(onClick = {}, shape = RoundedCornerShape(24.dp), modifier = Modifier.padding(horizontal = 32.dp).fillMaxWidth()) {
            Icon(Icons.Default.AutoAwesome, null)
            Spacer(Modifier.width(8.dp))
            Text("Start matching")
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun PartyScreen(
    rooms: List<VoiceRoom>,
    onJoinRoom: (VoiceRoom) -> Unit,
    onCreateRoom: (String, RoomMood) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var newRoomTitle by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf(RoomMood.HAPPY) }
    var moodFilter by remember { mutableStateOf<RoomMood?>(null) }

    val filteredRooms = remember(rooms.size, moodFilter) {
        if (moodFilter == null) rooms else rooms.filter { it.mood == moodFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Header("Voice Party 🎙️", "Join a room and make new friends")
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val allSelected = moodFilter == null
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (allSelected) Purple else Lavender)
                        .clickable { moodFilter = null }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "All",
                        color = if (allSelected) Color.White else Ink,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
                RoomMood.entries.forEach { mood ->
                    val selected = moodFilter == mood
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (selected) mood.cardColor else Lavender)
                            .clickable { moodFilter = if (selected) null else mood }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            mood.icon,
                            contentDescription = null,
                            tint = if (selected) Color.White else mood.cardColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            mood.label,
                            color = if (selected) Color.White else Ink,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (filteredRooms.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Lavender)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "No ${moodFilter?.label ?: ""} rooms right now",
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Start a new room with this vibe or view all rooms.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { moodFilter = null }) {
                        Text("Show all rooms", color = Purple, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(filteredRooms, key = { it.id }) { room ->
                RoomCard(room.title, room.detail, room.mood, room.color, onClick = { onJoinRoom(room) })
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Create a room")
            }
            Text(
                "Voice rooms are demo screens. Live audio needs a voice service connection.",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(20.dp)
            )
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Voice Room", fontWeight = FontWeight.Bold, color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newRoomTitle,
                        onValueChange = { newRoomTitle = it },
                        placeholder = { Text("Room name (e.g. Chill Vibes ☕)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Pick a mood", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Ink)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoomMood.entries.chunked(2).forEach { rowMoods ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowMoods.forEach { mood ->
                                    val isSelected = selectedMood == mood
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (isSelected) mood.cardColor else Lavender)
                                            .clickable { selectedMood = mood }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            mood.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else mood.cardColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            mood.label,
                                            color = if (isSelected) Color.White else Ink,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                                if (rowMoods.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newRoomTitle.trim()
                        if (trimmed.isNotEmpty()) {
                            onCreateRoom(trimmed, selectedMood)
                            newRoomTitle = ""
                            selectedMood = RoomMood.HAPPY
                            showCreateDialog = false
                        }
                    }
                ) {
                    Text("Join Room")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun VoicePartyRoomScreen(
    room: VoiceRoom,
    diamonds: Int,
    onSendGift: (KhmerGift, String) -> Unit,
    onLeave: () -> Unit
) {
    var onStage by remember { mutableStateOf(room.speakers.contains("You")) }
    var isMuted by remember { mutableStateOf(true) }
    var roomInput by remember { mutableStateOf("") }
    var lastReaction by remember { mutableStateOf<String?>(null) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var selectedGift by remember { mutableStateOf(KhmerGiftCatalog.first()) }
    val giftRecipients = remember(room.speakers) {
        room.speakers.filter { it != "You" }.ifEmpty { listOf("Mina", "Dara", "Sophy") }
    }
    var selectedRecipient by remember(giftRecipients) { mutableStateOf(giftRecipients.first()) }
    var lastGiftBanner by remember { mutableStateOf<String?>(null) }

    val roomChat = remember(room.id) {
        mutableStateListOf(
            "Mina" to "Welcome to ${room.title}! 💜",
            "Dara" to "Grab a mic seat or send a gift 🎙️🎁"
        )
    }

    val displayedSpeakers = remember(room.speakers, onStage) {
        if (onStage && !room.speakers.contains("You")) {
            listOf("You") + room.speakers
        } else {
            room.speakers
        }
    }

    Scaffold(
        containerColor = Color(0xFF1A142D),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onLeave) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(room.mood.cardColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        room.mood.icon,
                        contentDescription = room.mood.label,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(room.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("${room.listeners + 1} listening · ${room.mood.label} · 💎 $diamonds", color = Color(0xFFCBBEE6), fontSize = 11.sp)
                }
                Button(
                    onClick = onLeave,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5C8A)),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Leave", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF241C3D))
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = roomInput,
                        onValueChange = { roomInput = it },
                        placeholder = { Text("Say something in room...", color = Color(0xFFA799C4), fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Purple,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilledIconButton(
                        onClick = {
                            val trimmed = roomInput.trim()
                            if (trimmed.isNotEmpty()) {
                                roomChat.add("You" to trimmed)
                                roomInput = ""
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Purple)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (!onStage) {
                                onStage = true
                                isMuted = false
                            } else {
                                isMuted = !isMuted
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (onStage && !isMuted) Purple else Color(0xFF392E5C)
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (onStage && !isMuted) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (!onStage) "Take Mic" else if (isMuted) "Unmute" else "Mic Live",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    if (onStage) {
                        OutlinedButton(
                            onClick = {
                                onStage = false
                                isMuted = true
                            },
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Text("Leave Mic", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD16B))
                            .clickable { showGiftSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = "Send Gift", tint = Color(0xFF24152F))
                    }
                    listOf("❤️", "👏", "🔥").forEach { emoji ->
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF392E5C))
                                .clickable {
                                    lastReaction = emoji
                                    roomChat.add("You" to "Sent $emoji")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            if (lastGiftBanner != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF68468E), Color(0xFF3F2B63))))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(lastGiftBanner!!, color = Color(0xFFFFD77A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        "✕",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { lastGiftBanner = null }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Speakers on stage", color = Color(0xFFFFD77A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (lastReaction != null) {
                    Text("Reaction: $lastReaction", color = Pink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayedSpeakers) { speaker ->
                    val isMe = speaker == "You"
                    val speaking = if (isMe) onStage && !isMuted else speaker == displayedSpeakers.firstOrNull()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF281F44))
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            if (speaking) listOf(Pink, Purple) else listOf(Color(0xFF56477E), Color(0xFF3C315D))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(speaker.take(1), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (speaking) Color(0xFF22C55E) else Color(0xFF1A142D)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (speaking) Icons.Default.Mic else Icons.Default.MicOff,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            speaker,
                            color = if (isMe) Color(0xFFFFD77A) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            if (speaking) "Speaking" else "Listening",
                            color = Color(0xFFCBBEE6),
                            fontSize = 10.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Room chat", color = Color(0xFFCBBEE6), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(roomChat) { entry ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF261D40))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("${entry.first}: ", color = Pink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(entry.second, color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    if (showGiftSheet) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x990A0712))
                .clickable { showGiftSheet = false },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(Color(0xFF211938))
                    .clickable(enabled = false) {}
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Send Party Gift 🎁", color = Color(0xFFFFD68A), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("💎 $diamonds", color = Color(0xFF70D9FF), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("To:", color = Color(0xFFCBBEE6), fontSize = 12.sp)
                    giftRecipients.take(4).forEach { person ->
                        val active = selectedRecipient == person
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) Color(0xFFFFD16B) else Color(0xFF392E5C))
                                .clickable { selectedRecipient = person }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                person,
                                color = if (active) Color(0xFF24152F) else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth().height(190.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(KhmerGiftCatalog) { gift ->
                        val active = selectedGift == gift
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) Color(0xFF594078) else Color(0xFF2C2347))
                                .clickable { selectedGift = gift }
                                .padding(8.dp)
                        ) {
                            Text(gift.emoji, fontSize = 26.sp)
                            Text(gift.name, color = Color.White, fontSize = 10.sp, maxLines = 1)
                            Text("💎 ${gift.price}", color = Color(0xFF71D9FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (diamonds >= selectedGift.price) {
                            onSendGift(selectedGift, selectedRecipient)
                            roomChat.add("You" to "Sent ${selectedGift.emoji} ${selectedGift.name} to $selectedRecipient!")
                            lastGiftBanner = "🎉 Sent ${selectedGift.emoji} ${selectedGift.name} to $selectedRecipient!"
                            showGiftSheet = false
                        } else {
                            lastGiftBanner = "ពេជ្រមិនគ្រប់គ្រាន់ទេ!"
                            showGiftSheet = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Purple),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CardGiftcard, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Send ${selectedGift.name} (💎 ${selectedGift.price})", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ChatListScreen(
    conversations: Map<String, List<ChatMessage>>,
    onChat: (String) -> Unit
) {
    Column {
        Header("Messages", "Your conversations")
        listOf("Mina", "Dara", "Sophy").forEach { name ->
            val preview = conversations[name]?.lastOrNull()?.text ?: "Tap to open conversation"
            PersonRow(name, preview, onClick = { onChat(name) })
        }
    }
}

@Composable
private fun ChatScreen(
    name: String,
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit,
    onClearMessages: () -> Unit,
    onBack: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val submitCurrentMessage = {
        if (message.isNotBlank()) {
            onSendMessage(message)
            message = ""
        }
    }

    Scaffold(
        containerColor = Color(0xFFFFFBFF),
        topBar = {
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Ink)
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Pink, Purple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name.take(1),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(name, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
                        Text("Online", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Muted)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Clear messages") },
                                onClick = {
                                    onClearMessages()
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...", color = Muted) },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submitCurrentMessage() })
                    )
                    FilledIconButton(
                        onClick = submitCurrentMessage,
                        enabled = message.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Purple,
                            contentColor = Color.White,
                            disabledContainerColor = Lavender,
                            disabledContentColor = Muted
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Say hello to $name 👋",
                    color = Muted,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg)
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isFromMe) 18.dp else 4.dp,
                        bottomEnd = if (message.isFromMe) 4.dp else 18.dp
                    )
                )
                .background(if (message.isFromMe) Purple else Lavender)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.text,
                color = if (message.isFromMe) Color.White else Ink,
                fontSize = 14.sp
            )
        }
        Text(
            text = formatTimestamp(message.timestamp),
            color = Muted,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}



@Composable
fun HumanBattleScreen() {
    val people = listOf(
        Triple("Sokha", "13", "https://i.pravatar.cc/400?img=47"),
        Triple("Dara", "63", "https://i.pravatar.cc/400?img=12"),
        Triple("Maly", "19", "https://i.pravatar.cc/400?img=44"),
        Triple("Vannak", "10", "https://i.pravatar.cc/400?img= men"),
        Triple("Sophy", "60", "https://i.pravatar.cc/400?img=32"),
        Triple("Alex", "7", "https://i.pravatar.cc/400?img=11"),
        Triple("Nita", "4", "https://i.pravatar.cc/400?img=49"),
        Triple("Mina", "3", "https://i.pravatar.cc/400?img=5")
    )
    var selectedBet by remember { mutableStateOf(100) }
    var seconds by remember { mutableStateOf(21) }
    var joined by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Color(0xFF101A3B))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("HUMAN BATTLE", color = Color(0xFFFFD77A), fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                Text("Real people · Live competition", color = Color.White.copy(alpha = .75f), fontSize = 11.sp)
            }
            Text("⋯", color = Color.White, fontSize = 26.sp)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF243A70)).padding(14.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Timer, null, tint = Color(0xFFFFD77A))
            Spacer(Modifier.width(8.dp))
            Text("ROUND STARTS IN 00:$seconds", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Text("Choose a person to support", color = Color.White, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 8.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            people.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { person ->
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1C2D59)).clickable { joined = true }.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Box {
                                AsyncImage(model = person.third, contentDescription = "Photo of ${person.first}",
                                    modifier = Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(14.dp)))
                                Text("${person.second} supporters", color = Color.White, fontSize = 10.sp,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(4.dp)
                                        .clip(RoundedCornerShape(10.dp)).background(Color(0x990B1535)).padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                            Text(person.first, color = Color.White, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 5.dp))
                            Text("Live participant", color = Color(0xFFBFCBEB), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        Text("Support points", color = Color.White, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 6.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(1, 10, 100, 1000, 10000).forEach { value ->
                val active = selectedBet == value
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .background(if (active) Color(0xFFFFC94A) else Color(0xFF263D79))
                    .clickable { selectedBet = value }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center) {
                    Text(value.toString(), color = if (active) Color(0xFF33234C) else Color.White,
                        fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { joined = false }, modifier = Modifier.weight(1f)) {
                Text("Back", color = Color.White)
            }
            Button(onClick = { joined = true }, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC94A))) {
                Text(if (joined) "Joined ✓" else "Support", color = Color(0xFF33234C), fontWeight = FontWeight.Bold)
            }
        }
        Text("Demo screen: people, points and live results are sample data.", color = Color(0xFFBFCBEB),
            fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 6.dp))
    }
}


@Composable
private fun KhmerGiftShopScreen(
    diamonds: Int,
    onSendGift: (KhmerGift, String) -> Unit
) {
    Image(
        painter = painterResource(id = R.drawable.khmer_food_gifts),
        contentDescription = "Khmer traditional food gifts",
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .height(190.dp).clip(RoundedCornerShape(18.dp)),
        contentScale = androidx.compose.ui.layout.ContentScale.Crop
    )

    val gifts = KhmerGiftCatalog
    var selectedGift by remember { mutableStateOf(gifts.first()) }
    var recipient by remember { mutableStateOf("Mina") }
    var showReceived by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("ជ្រើសរើសនំខ្មែរដើម្បីផ្ញើជាកាដូ") }

    Column(Modifier.fillMaxSize().background(Color(0xFF171421))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("KHMER TRADITIONAL GIFTS 🇰🇭", color = Color(0xFFFFD68A),
                    fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("ផ្ញើនំខ្មែរជូនមិត្តភក្តិ", color = Color.White.copy(alpha = .75f), fontSize = 12.sp)
            }
            Text("💎 $diamonds", color = Color(0xFF70D9FF), fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF302743)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("ផ្ញើជូន:", color = Color.White)
            Spacer(Modifier.width(10.dp))
            listOf("Mina", "Dara", "Sophy").forEach { name ->
                val active = recipient == name
                Text(name, color = if (active) Color(0xFF24152F) else Color.White,
                    fontSize = 12.sp, modifier = Modifier.padding(end = 6.dp).clip(RoundedCornerShape(18.dp))
                        .background(if (active) Color(0xFFFFD16B) else Color(0xFF514364))
                        .clickable { recipient = name }.padding(horizontal = 11.dp, vertical = 7.dp))
            }
        }
        Text("ជ្រើសរើសកាដូ", color = Color.White, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(gifts) { gift ->
                val active = selectedGift == gift
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(if (active) Color(0xFF594078) else Color(0xFF292337))
                    .clickable { selectedGift = gift }.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.fillMaxWidth().height(94.dp).clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF61467D), Color(0xFF302A48)))),
                        contentAlignment = Alignment.Center) {
                        Text(gift.emoji, fontSize = 53.sp)
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(gift.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(gift.note, color = Color(0xFFC8BDD7), fontSize = 10.sp)
                    Text("💎 ${gift.price}", color = Color(0xFF71D9FF), fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 5.dp))
                    if (active) Text("✓ បានជ្រើសរើស", color = Color(0xFFFFD16B), fontSize = 11.sp)
                }
            }
        }
        Text(status, color = Color(0xFFFFD68A), fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 7.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Text("${selectedGift.name}", color = Color.White, fontWeight = FontWeight.Bold)
                Text("តម្លៃ 💎 ${selectedGift.price}", color = Color(0xFF70D9FF), fontSize = 12.sp)
            }
            Button(onClick = {
                if (diamonds >= selectedGift.price) {
                    onSendGift(selectedGift, recipient)
                    status = "អ្នកបានផ្ញើ ${selectedGift.name} ទៅ $recipient ហើយ!"
                    showReceived = true
                } else {
                    status = "ពេជ្រមិនគ្រប់គ្រាន់ទេ!"
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9B70F5)),
                shape = RoundedCornerShape(24.dp)) {
                Icon(Icons.Default.Send, null)
                Spacer(Modifier.width(6.dp))
                Text("Send")
            }
        }
    }
    AnimatedVisibility(visible = showReceived, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
        Box(Modifier.fillMaxSize().background(Color(0x990A0712)).clickable { showReceived = false },
            contentAlignment = Alignment.Center) {
            Column(Modifier.padding(28.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF68468E), Color(0xFF342447))))
                .padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎉 💖 ✨", fontSize = 28.sp)
                Text("ទទួលបានកាដូ!", color = Color(0xFFFFD77A), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(selectedGift.emoji, fontSize = 76.sp)
                Text("${selectedGift.name}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("ពីអ្នក ទៅកាន់ $recipient", color = Color.White.copy(alpha = .85f))
                Spacer(Modifier.height(14.dp))
                Button(onClick = { showReceived = false }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD16B))) {
                    Text("អស្ចារ្យ!", color = Color(0xFF352344))
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(giftHistory: List<GiftRecord>) {
    var profilePhoto by remember { mutableStateOf<android.net.Uri?>(null) }
    var coverPhoto by remember { mutableStateOf<android.net.Uri?>(null) }
    var displayName by remember { mutableStateOf("My Happy Place Member") }
    var bio by remember { mutableStateOf("Here to make happy memories ✨") }
    var historyFilter by remember { mutableStateOf("All") }

    val pickProfile = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        profilePhoto = it
    }
    val pickCover = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        coverPhoto = it
    }

    val filteredHistory = remember(giftHistory.size, historyFilter) {
        when (historyFilter) {
            "Sent" -> giftHistory.filter { it.isSent }
            "Received" -> giftHistory.filter { !it.isSent }
            else -> giftHistory
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Header("My Profile", "Your space, your identity")
        Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(130.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Pink, Purple)))
            .clickable { pickCover.launch("image/*") }, contentAlignment = Alignment.Center) {
            if (coverPhoto != null) {
                AsyncImage(model = coverPhoto, contentDescription = "Profile cover",
                    modifier = Modifier.fillMaxSize())
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddPhotoAlternate, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    Text("Tap to add cover photo", color = Color.White, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(112.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Pink, Purple)))
                .clickable { pickProfile.launch("image/*") }, contentAlignment = Alignment.Center) {
                if (profilePhoto != null) {
                    AsyncImage(model = profilePhoto, contentDescription = "Your profile photo",
                        modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Default.AddAPhoto, null, tint = Color.White, modifier = Modifier.size(42.dp))
                }
            }
        }
        Text("Tap photo to choose from Gallery", color = Muted, fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp))
        OutlinedTextField(value = displayName, onValueChange = { displayName = it },
            label = { Text("Your name") }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            singleLine = true)
        OutlinedTextField(value = bio, onValueChange = { bio = it },
            label = { Text("Bio") }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            minLines = 2)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Icon(Icons.Default.Save, null)
            Spacer(Modifier.width(8.dp))
            Text("Save profile")
        }

        // Gift History Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Gift History", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
                Text("Khmer traditional gifts sent & received", color = Muted, fontSize = 11.sp)
            }
            Text("${filteredHistory.size} items", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Sent", "Received").forEach { tab ->
                val active = historyFilter == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (active) Purple else Lavender)
                        .clickable { historyFilter = tab }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (active) Color.White else Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filteredHistory.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Lavender),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.emoji, fontSize = 24.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(item.giftName, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = if (item.isSent) "Sent to ${item.peerName} · ${formatTimestamp(item.timestamp)}"
                            else "Received from ${item.peerName} · ${formatTimestamp(item.timestamp)}",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (item.isSent) "-💎 ${item.price}" else "+💎 ${item.price}",
                            color = if (item.isSent) Pink else Purple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = if (item.isSent) "Sent" else "Received",
                            color = Muted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        Text("រូបភាពបង្ហាញក្នុង App បច្ចុប្បន្ន។ ការរក្សាទុក Online ត្រូវភ្ជាប់ Firebase Storage បន្ថែម។",
            color = Muted, fontSize = 11.sp, modifier = Modifier.padding(20.dp))
    }
}

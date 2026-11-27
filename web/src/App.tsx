import { useEffect, useRef, useState } from 'react';
import {
  ArrowLeft,
  Bell,
  Camera,
  Coffee,
  Gift,
  Headphones,
  Heart,
  Home,
  ImagePlus,
  MessageCircle,
  Mic,
  MicOff,
  Moon,
  MoreHorizontal,
  MoreVertical,
  Music,
  Plus,
  Save,
  Send,
  Smile,
  Sparkles,
  Timer,
  Trophy,
  User,
  Zap,
  Check,
  X,
} from 'lucide-react';

type TabId = 'home' | 'match' | 'party' | 'chat' | 'me' | 'game' | 'gifts';

interface ChatMessage {
  id: number;
  text: string;
  isFromMe: boolean;
  timestamp: number;
}

type RoomMoodId = 'happy' | 'chill' | 'energetic' | 'cozy' | 'music';

interface RoomMood {
  id: RoomMoodId;
  label: string;
  description: string;
  color: string;
  icon: typeof Smile;
}

interface VoiceRoom {
  id: string;
  title: string;
  detail: string;
  mood: RoomMoodId;
  color: string;
  listeners: number;
  speakers: string[];
}

interface KhmerGift {
  id: string;
  name: string;
  price: number;
  emoji: string;
  note: string;
}

interface GiftRecord {
  id: number;
  giftName: string;
  emoji: string;
  price: number;
  isSent: boolean;
  peerName: string;
  timestamp: number;
}

interface BattleParticipant {
  id: string;
  name: string;
  supporters: number;
  shirtColor: string;
  hairColor: string;
  skinColor: string;
  bgStart: string;
  bgEnd: string;
}

const TABS: { id: TabId; label: string; icon: typeof Home }[] = [
  { id: 'home', label: 'Home', icon: Home },
  { id: 'match', label: 'Match', icon: Heart },
  { id: 'party', label: 'Party', icon: Headphones },
  { id: 'chat', label: 'Chat', icon: MessageCircle },
  { id: 'me', label: 'Me', icon: User },
  { id: 'game', label: 'Game', icon: Trophy },
  { id: 'gifts', label: 'Gifts', icon: Gift },
];

const SUGGESTED_PEOPLE = ['Mina', 'Dara', 'Sophy', 'Alex'];

const ROOM_MOODS: RoomMood[] = [
  { id: 'happy', label: 'Happy', description: 'Upbeat & cheerful hangout', color: '#E87A5D', icon: Smile },
  { id: 'chill', label: 'Chill', description: 'Laid-back chats & easy vibes', color: '#E58AAE', icon: Coffee },
  { id: 'energetic', label: 'Energetic', description: 'Lively talks & high energy', color: '#7555B8', icon: Zap },
  { id: 'cozy', label: 'Cozy', description: 'Warm, quiet late-night talks', color: '#5C9DAD', icon: Moon },
  { id: 'music', label: 'Music', description: 'Live tunes & jam sessions', color: '#5B6EE1', icon: Music },
];

function getRoomMood(moodId: RoomMoodId): RoomMood {
  return ROOM_MOODS.find((m) => m.id === moodId) ?? ROOM_MOODS[0];
}

const INITIAL_ROOMS: VoiceRoom[] = [
  { id: 'late-night', title: 'Late Night Talk 🌙', detail: '128 people · 6 speakers', mood: 'cozy', color: '#5C9DAD', listeners: 128, speakers: ['Mina', 'Dara', 'Sokha', 'Sophy', 'Alex', 'Nita'] },
  { id: 'music-chill', title: 'Music & Chill 🎧', detail: '64 people · 4 speakers', mood: 'chill', color: '#E58AAE', listeners: 64, speakers: ['Sophy', 'Maly', 'Dara', 'Vannak'] },
  { id: 'khmer-friends', title: 'Khmer Friends 🇰🇭', detail: '32 people · 3 speakers', mood: 'happy', color: '#E87A5D', listeners: 32, speakers: ['Sokha', 'Mina', 'Vannak'] },
];

const BATTLE_PARTICIPANTS: BattleParticipant[] = [
  { id: 'sokha', name: 'Sokha', supporters: 13, shirtColor: '#8B5CF6', hairColor: '#1E1B2E', skinColor: '#F1C6A6', bgStart: '#3B4D8C', bgEnd: '#232F5C' },
  { id: 'dara', name: 'Dara', supporters: 63, shirtColor: '#38BDF8', hairColor: '#29223B', skinColor: '#E8B896', bgStart: '#2A4E7A', bgEnd: '#1B3052' },
  { id: 'maly', name: 'Maly', supporters: 19, shirtColor: '#FF7EB6', hairColor: '#2B1F2D', skinColor: '#F5CEB2', bgStart: '#5E3872', bgEnd: '#2F224F' },
  { id: 'vannak', name: 'Vannak', supporters: 10, shirtColor: '#F59E0B', hairColor: '#181826', skinColor: '#DFA882', bgStart: '#34497A', bgEnd: '#1E2C52' },
  { id: 'sophy', name: 'Sophy', supporters: 60, shirtColor: '#EC4899', hairColor: '#33202A', skinColor: '#F2C5A5', bgStart: '#54356E', bgEnd: '#2B1E47' },
  { id: 'alex', name: 'Alex', supporters: 7, shirtColor: '#6366F1', hairColor: '#4A3123', skinColor: '#F5D2B8', bgStart: '#2F467A', bgEnd: '#1C2A4D' },
  { id: 'nita', name: 'Nita', supporters: 4, shirtColor: '#A855F7', hairColor: '#201A2B', skinColor: '#ECC1A1', bgStart: '#493775', bgEnd: '#241F4A' },
  { id: 'mina', name: 'Mina', supporters: 3, shirtColor: '#FB7185', hairColor: '#271C24', skinColor: '#F7D5BC', bgStart: '#5C3A6B', bgEnd: '#2B2145' },
];

const KHMER_GIFTS: KhmerGift[] = [
  { id: 'ansom-chek', name: 'នំអន្សមចេក', price: 29, emoji: '🫔', note: 'នំអន្សមខ្ចប់ស្លឹកចេក' },
  { id: 'ansom-chrouk', name: 'នំអន្សមជ្រូក', price: 49, emoji: '🍙', note: 'រសជាតិប្រពៃណី' },
  { id: 'krok', name: 'នំគ្រក់', price: 19, emoji: '🥥', note: 'នំដូងខ្មែរ' },
  { id: 'akor', name: 'នំអាកោ', price: 25, emoji: '🍮', note: 'នំអាកោផ្អែម' },
  { id: 'plae-ai', name: 'នំផ្លែអាយ', price: 15, emoji: '🍡', note: 'បង្អែមខ្មែរ' },
  { id: 'chak-chan', name: 'នំចាក់ចាន់', price: 35, emoji: '🍰', note: 'នំស្រទាប់ចម្រុះ' },
  { id: 'kom', name: 'នំគម', price: 22, emoji: '🥮', note: 'នំអង្ករដំណើប' },
  { id: 'lpov', name: 'នំល្ពៅ', price: 39, emoji: '🎃', note: 'នំល្ពៅចំហុយ' },
];

function formatTimestamp(timestamp: number): string {
  return new Date(timestamp).toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' });
}

function AvatarBadge({ name, size = 'md' }: { name: string; size?: 'sm' | 'md' | 'lg' }) {
  const cls =
    size === 'sm'
      ? 'w-10 h-10 text-base'
      : size === 'lg'
        ? 'w-14 h-14 text-2xl'
        : 'w-[50px] h-[50px] text-xl';
  return (
    <div
      className={`${cls} rounded-full flex items-center justify-center text-white font-bold shrink-0`}
      style={{ background: 'linear-gradient(135deg, #FF7EB6 0%, #8B5CF6 100%)' }}
    >
      {name.slice(0, 1)}
    </div>
  );
}

export default function App() {
  const [selectedTab, setSelectedTab] = useState<TabId>('home');
  const [openedChat, setOpenedChat] = useState<string | null>(null);
  const [activeVoiceRoom, setActiveVoiceRoom] = useState<VoiceRoom | null>(null);
  const [conversations, setConversations] = useState<Record<string, ChatMessage[]>>(() => {
    const now = Date.now();
    return {
      Mina: [
        { id: 1, text: 'Hi! Welcome to MY HAPPY PLACE 💜', isFromMe: false, timestamp: now - 180_000 },
        { id: 2, text: 'How is your day going?', isFromMe: false, timestamp: now - 120_000 },
      ],
      Dara: [{ id: 3, text: 'Hey! Ready for Voice Party later? 🎙️', isFromMe: false, timestamp: now - 1_500_000 }],
      Sophy: [{ id: 4, text: 'Just sent you a Khmer dessert gift 🫔', isFromMe: false, timestamp: now - 86_400_000 }],
      Alex: [{ id: 5, text: 'Nice to meet you here ✨', isFromMe: false, timestamp: now - 86_400_000 }],
    };
  });

  const [rooms, setRooms] = useState<VoiceRoom[]>(INITIAL_ROOMS);
  const [diamonds, setDiamonds] = useState(5000);
  const [giftHistory, setGiftHistory] = useState<GiftRecord[]>(() => {
    const now = Date.now();
    return [
      { id: 1, giftName: 'នំអន្សមជ្រូក', emoji: '🍙', price: 49, isSent: false, peerName: 'Sophy', timestamp: now - 3_600_000 },
      { id: 2, giftName: 'នំអន្សមចេក', emoji: '🫔', price: 29, isSent: true, peerName: 'Mina', timestamp: now - 7_200_000 },
      { id: 3, giftName: 'នំគ្រក់', emoji: '🥥', price: 19, isSent: false, peerName: 'Dara', timestamp: now - 86_400_000 },
      { id: 4, giftName: 'នំចាក់ចាន់', emoji: '🍰', price: 35, isSent: true, peerName: 'Sophy', timestamp: now - 172_800_000 },
    ];
  });
  const [displayName, setDisplayName] = useState('My Happy Place Member');
  const [bio, setBio] = useState('Here to make happy memories ✨');
  const [profilePhoto, setProfilePhoto] = useState<string | null>(null);
  const [coverPhoto, setCoverPhoto] = useState<string | null>(null);

  const sendMessage = (friendName: string, rawText: string) => {
    const trimmed = rawText.trim();
    if (!trimmed) return;
    setConversations((prev) => {
      const current = prev[friendName] ?? [];
      const nextId = (current.reduce((max, m) => Math.max(max, m.id), 0) || 0) + 1;
      return {
        ...prev,
        [friendName]: [...current, { id: nextId, text: trimmed, isFromMe: true, timestamp: Date.now() }],
      };
    });

    window.setTimeout(() => {
      const replies = ['Love that! 😊', 'Haha totally agree 💜', 'Tell me more!', 'Sounds awesome ✨'];
      setConversations((prev) => {
        const current = prev[friendName] ?? [];
        const replyId = (current.reduce((max, m) => Math.max(max, m.id), 0) || 0) + 1;
        return {
          ...prev,
          [friendName]: [
            ...current,
            {
              id: replyId,
              text: replies[replyId % replies.length],
              isFromMe: false,
              timestamp: Date.now(),
            },
          ],
        };
      });
    }, 700);
  };

  if (openedChat) {
    return (
      <ChatScreen
        name={openedChat}
        messages={conversations[openedChat] ?? []}
        onSendMessage={(text) => sendMessage(openedChat, text)}
        onClearMessages={() => setConversations((prev) => ({ ...prev, [openedChat]: [] }))}
        onBack={() => setOpenedChat(null)}
      />
    );
  }

  if (activeVoiceRoom) {
    return (
      <VoicePartyRoomView
        room={activeVoiceRoom}
        diamonds={diamonds}
        onSendGift={(gift, recipientName) => {
          setDiamonds((d) => d - gift.price);
          setGiftHistory((prev) => [
            {
              id: Date.now(),
              giftName: gift.name,
              emoji: gift.emoji,
              price: gift.price,
              isSent: true,
              peerName: recipientName,
              timestamp: Date.now(),
            },
            ...prev,
          ]);
        }}
        onLeave={() => setActiveVoiceRoom(null)}
      />
    );
  }

  const isDarkTab = selectedTab === 'game' || selectedTab === 'gifts';
  const bgClass =
    selectedTab === 'game'
      ? 'bg-[#101A3B]'
      : selectedTab === 'gifts'
        ? 'bg-[#171421]'
        : selectedTab === 'match'
          ? 'bg-[#F5F0FF]'
          : 'bg-[#FFFBFF]';

  return (
    <div className={`min-h-screen flex flex-col md:flex-row ${bgClass}`}>
      <aside
        className={`hidden md:flex md:flex-col md:w-56 lg:w-64 shrink-0 border-r p-4 sticky top-0 h-screen ${
          isDarkTab ? 'bg-[#131120] border-white/10 text-white' : 'bg-white border-[#F5F0FF] text-[#251B3A]'
        }`}
      >
        <div className="px-3 py-3 mb-4">
          <div className="text-[#8B5CF6] text-[11px] font-bold tracking-[2px]">MY HAPPY PLACE</div>
          <div className="text-xs opacity-65 mt-0.5 truncate">{displayName}</div>
        </div>
        <nav className="flex-1 space-y-1">
          {TABS.map((tab) => {
            const Icon = tab.icon;
            const active = selectedTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setSelectedTab(tab.id)}
                className={`w-full min-h-[44px] px-3.5 py-2.5 rounded-xl flex items-center gap-3 text-sm font-semibold transition-colors cursor-pointer ${
                  active
                    ? isDarkTab
                      ? 'bg-[#8B5CF6] text-white'
                      : 'bg-[#F5F0FF] text-[#8B5CF6]'
                    : isDarkTab
                      ? 'text-white/75 hover:bg-white/10 hover:text-white'
                      : 'text-[#8B8298] hover:bg-[#F5F0FF]/50 hover:text-[#251B3A]'
                }`}
              >
                <Icon className="w-5 h-5 shrink-0" />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </nav>
        <div
          className={`mt-auto px-3 py-2.5 rounded-xl text-xs font-bold tabular-nums ${
            isDarkTab ? 'bg-white/5 text-[#70D9FF]' : 'bg-[#F5F0FF] text-[#8B5CF6]'
          }`}
        >
          💎 {diamonds} Diamonds
        </div>
      </aside>

      <main className="flex-1 min-w-0 pb-20 md:pb-0">
        <div className="max-w-5xl mx-auto min-h-full">
          {selectedTab === 'home' && (
            <HomeView
              rooms={rooms.slice(0, 2)}
              onChat={setOpenedChat}
              onTab={setSelectedTab}
              onJoinRoom={setActiveVoiceRoom}
            />
          )}
          {selectedTab === 'match' && <MatchView onChat={setOpenedChat} />}
          {selectedTab === 'party' && (
            <PartyView
              rooms={rooms}
              onJoinRoom={setActiveVoiceRoom}
              onCreateRoom={(title, moodId) => {
                const moodMeta = getRoomMood(moodId);
                const created: VoiceRoom = {
                  id: `room-${Date.now()}`,
                  title,
                  detail: '1 person · 1 speaker',
                  mood: moodId,
                  color: moodMeta.color,
                  listeners: 1,
                  speakers: ['You'],
                };
                setRooms((prev) => [created, ...prev]);
                setActiveVoiceRoom(created);
              }}
            />
          )}
          {selectedTab === 'chat' && (
            <div className="pb-8">
              <div className="px-5 py-4">
                <h1 className="text-[27px] font-extrabold text-[#251B3A]">Messages</h1>
                <p className="text-[13px] text-[#8B8298]">Your conversations</p>
              </div>
              <div className="max-w-2xl space-y-0.5">
                {['Mina', 'Dara', 'Sophy'].map((name) => {
                  const preview = conversations[name]?.at(-1)?.text ?? 'Tap to open conversation';
                  return (
                    <button
                      key={name}
                      type="button"
                      onClick={() => setOpenedChat(name)}
                      className="w-full flex items-center gap-3 px-5 py-2.5 text-left hover:bg-[#F5F0FF]/70 rounded-xl cursor-pointer min-h-[62px]"
                    >
                      <AvatarBadge name={name} />
                      <div className="flex-1 min-w-0">
                        <div className="text-[#251B3A] font-bold text-[15px] truncate">{name}</div>
                        <div className="text-[#8B8298] text-xs truncate">{preview}</div>
                      </div>
                      <MessageCircle className="w-5 h-5 text-[#8B5CF6] shrink-0" />
                    </button>
                  );
                })}
              </div>
            </div>
          )}
          {selectedTab === 'me' && (
            <ProfileView
              displayName={displayName}
              bio={bio}
              profilePhoto={profilePhoto}
              coverPhoto={coverPhoto}
              giftHistory={giftHistory}
              onSave={(next) => {
                setDisplayName(next.displayName);
                setBio(next.bio);
                setProfilePhoto(next.profilePhoto);
                setCoverPhoto(next.coverPhoto);
              }}
            />
          )}
          {selectedTab === 'game' && <HumanBattleView />}
          {selectedTab === 'gifts' && (
            <KhmerGiftShopView
              diamonds={diamonds}
              onSpend={(gift, recipientName) => {
                setDiamonds((d) => d - gift.price);
                setGiftHistory((prev) => [
                  {
                    id: Date.now(),
                    giftName: gift.name,
                    emoji: gift.emoji,
                    price: gift.price,
                    isSent: true,
                    peerName: recipientName,
                    timestamp: Date.now(),
                  },
                  ...prev,
                ]);
              }}
            />
          )}
        </div>
      </main>

      <nav className="md:hidden fixed bottom-0 left-0 right-0 z-40 bg-white border-t border-[#F5F0FF] grid grid-cols-7 h-16 px-1">
        {TABS.map((tab) => {
          const Icon = tab.icon;
          const active = selectedTab === tab.id;
          return (
            <button
              key={tab.id}
              type="button"
              onClick={() => setSelectedTab(tab.id)}
              className={`flex flex-col items-center justify-center min-h-[44px] cursor-pointer ${
                active ? 'text-[#8B5CF6]' : 'text-[#8B8298]'
              }`}
            >
              <div className={`px-2.5 py-0.5 rounded-full ${active ? 'bg-[#F5F0FF]' : ''}`}>
                <Icon className="w-5 h-5" />
              </div>
              <span className="text-[10px] font-medium mt-0.5 leading-none">{tab.label}</span>
            </button>
          );
        })}
      </nav>
    </div>
  );
}

function ChatScreen({
  name,
  messages,
  onSendMessage,
  onClearMessages,
  onBack,
}: {
  name: string;
  messages: ChatMessage[];
  onSendMessage: (text: string) => void;
  onClearMessages: () => void;
  onBack: () => void;
}) {
  const [message, setMessage] = useState('');
  const [menuOpen, setMenuOpen] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!message.trim()) return;
    onSendMessage(message);
    setMessage('');
  };

  return (
    <div className="min-h-screen bg-[#FFFBFF] flex flex-col">
      <header className="bg-white border-b border-[#F5F0FF] px-3 py-2.5 flex items-center gap-3 sticky top-0 z-20">
        <button
          type="button"
          onClick={onBack}
          aria-label="Back"
          className="w-11 h-11 rounded-full flex items-center justify-center text-[#251B3A] hover:bg-[#F5F0FF] cursor-pointer"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>
        <AvatarBadge name={name} size="sm" />
        <div className="flex-1 min-w-0">
          <div className="font-bold text-[#251B3A] text-[17px] truncate">{name}</div>
          <div className="text-[11px] text-[#8B5CF6] font-medium">Online</div>
        </div>
        <div className="relative">
          <button
            type="button"
            onClick={() => setMenuOpen((o) => !o)}
            aria-label="Options"
            className="w-11 h-11 rounded-full flex items-center justify-center text-[#8B8298] hover:bg-[#F5F0FF] cursor-pointer"
          >
            <MoreVertical className="w-5 h-5" />
          </button>
          {menuOpen && (
            <div className="absolute right-0 top-12 w-40 rounded-xl bg-white shadow-lg border border-[#F5F0FF] py-1 z-30">
              <button
                type="button"
                onClick={() => {
                  onClearMessages();
                  setMenuOpen(false);
                }}
                className="w-full text-left px-4 py-2 text-sm text-[#251B3A] hover:bg-[#F5F0FF] cursor-pointer"
              >
                Clear messages
              </button>
            </div>
          )}
        </div>
      </header>

      <div className="flex-1 max-w-3xl w-full mx-auto px-4 py-3.5 space-y-2.5 overflow-y-auto">
        <p className="text-center text-xs text-[#8B8298] pb-1.5">Say hello to {name} 👋</p>
        {messages.map((msg) => (
          <div key={msg.id} className={`flex flex-col ${msg.isFromMe ? 'items-end' : 'items-start'}`}>
            <div
              className={`max-w-[280px] sm:max-w-md px-3.5 py-2.5 text-sm ${
                msg.isFromMe
                  ? 'bg-[#8B5CF6] text-white rounded-[18px] rounded-br-[4px]'
                  : 'bg-[#F5F0FF] text-[#251B3A] rounded-[18px] rounded-bl-[4px]'
              }`}
            >
              {msg.text}
            </div>
            <span className="text-[10px] text-[#8B8298] px-1 pt-0.5 tabular-nums">
              {formatTimestamp(msg.timestamp)}
            </span>
          </div>
        ))}
        <div ref={bottomRef} />
      </div>

      <form onSubmit={handleSubmit} className="bg-white border-t border-[#F5F0FF] px-3 py-2.5 sticky bottom-0">
        <div className="max-w-3xl mx-auto flex items-center gap-2">
          <input
            type="text"
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            placeholder="Type a message..."
            className="flex-1 h-11 px-4 rounded-3xl border border-[#8B8298]/40 bg-white text-sm text-[#251B3A] placeholder:text-[#8B8298] focus:outline-none focus:border-[#8B5CF6]"
          />
          <button
            type="submit"
            disabled={!message.trim()}
            aria-label="Send"
            className={`w-12 h-12 rounded-full flex items-center justify-center transition-colors cursor-pointer ${
              message.trim() ? 'bg-[#8B5CF6] text-white' : 'bg-[#F5F0FF] text-[#8B8298]'
            }`}
          >
            <Send className="w-5 h-5" />
          </button>
        </div>
      </form>
    </div>
  );
}

function HomeView({
  rooms,
  onChat,
  onTab,
  onJoinRoom,
}: {
  rooms: VoiceRoom[];
  onChat: (name: string) => void;
  onTab: (tab: TabId) => void;
  onJoinRoom: (room: VoiceRoom) => void;
}) {
  const [notifOpen, setNotifOpen] = useState(false);

  return (
    <div className="pb-8">
      <div className="flex items-center justify-between px-5 py-[18px] relative">
        <div>
          <p className="text-[#8B5CF6] text-xs font-bold tracking-[2px]">MY HAPPY PLACE</p>
          <h1 className="text-[#251B3A] text-[23px] font-extrabold">Find your happy people ✨</h1>
        </div>
        <button
          type="button"
          onClick={() => setNotifOpen((p) => !p)}
          aria-label="Notifications"
          className="w-11 h-11 rounded-full bg-[#F5F0FF] flex items-center justify-center text-[#8B5CF6] cursor-pointer"
        >
          <Bell className="w-5 h-5" />
        </button>
        {notifOpen && (
          <div className="absolute right-5 top-16 z-30 w-64 rounded-2xl bg-white shadow-lg border border-[#F5F0FF] p-3.5 text-xs">
            <div className="flex items-center justify-between mb-2">
              <span className="font-bold text-[#251B3A]">Notifications</span>
              <button type="button" onClick={() => setNotifOpen(false)} className="text-[#8B8298] cursor-pointer">
                <X className="w-4 h-4" />
              </button>
            </div>
            <p className="text-[#8B8298]">Welcome to MY HAPPY PLACE 💜</p>
          </div>
        )}
      </div>

      <div className="px-[18px]">
        <div
          className="rounded-[26px] p-5 md:p-7 text-white"
          style={{ background: 'linear-gradient(135deg, #9C6BFA 0%, #FF8BB8 100%)' }}
        >
          <h2 className="text-xl font-bold">A little place for big connections 💜</h2>
          <p className="text-white/90 text-sm mt-1.5">Meet someone new today.</p>
          <button
            type="button"
            onClick={() => onTab('match')}
            className="mt-3.5 px-5 py-2.5 min-h-[44px] rounded-full bg-white text-[#8B5CF6] font-bold text-sm cursor-pointer"
          >
            Explore friends
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 mt-2">
        <section className="lg:col-span-7">
          <div className="flex items-center justify-between px-5 pt-6 pb-2">
            <h2 className="font-bold text-[#251B3A] text-[17px]">People you may like</h2>
            <button type="button" onClick={() => onTab('chat')} className="text-[#8B5CF6] text-xs cursor-pointer">
              See all
            </button>
          </div>
          {SUGGESTED_PEOPLE.map((name) => (
            <button
              key={name}
              type="button"
              onClick={() => onChat(name)}
              className="w-full flex items-center gap-3 px-5 py-2.5 text-left hover:bg-[#F5F0FF]/70 rounded-xl cursor-pointer"
            >
              <AvatarBadge name={name} />
              <div className="flex-1 min-w-0">
                <div className="text-[#251B3A] font-bold text-[15px]">{name}</div>
                <div className="text-[#8B8298] text-xs">Online · Say hello</div>
              </div>
              <MessageCircle className="w-5 h-5 text-[#8B5CF6]" />
            </button>
          ))}
        </section>

        <section className="lg:col-span-5">
          <div className="flex items-center justify-between px-5 pt-6 pb-2">
            <h2 className="font-bold text-[#251B3A] text-[17px]">Popular rooms</h2>
            <button type="button" onClick={() => onTab('party')} className="text-[#8B5CF6] text-xs cursor-pointer">
              View all
            </button>
          </div>
          <div className="px-5 space-y-3">
            {rooms.map((room) => (
              <VoiceRoomCard key={room.id} room={room} onClick={() => onJoinRoom(room)} />
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}

function MatchView({ onChat }: { onChat: (name: string) => void }) {
  const [matched, setMatched] = useState<string | null>(null);
  return (
    <div className="min-h-full bg-[#F5F0FF] flex flex-col">
      <div className="px-5 py-4">
        <h1 className="text-[27px] font-extrabold text-[#251B3A]">Soul Match</h1>
        <p className="text-[13px] text-[#8B8298]">A new friend could be one tap away</p>
      </div>
      <div className="flex-1 flex flex-col items-center justify-center px-6 py-10 text-center">
        <div
          className="w-[190px] h-[190px] rounded-full flex items-center justify-center"
          style={{ background: 'linear-gradient(135deg, #FF7EB6 0%, #8B5CF6 100%)' }}
        >
          <Heart className="w-[82px] h-[82px] text-white fill-white" />
        </div>
        <h2 className="text-[#251B3A] font-bold text-xl mt-6">
          {matched ? `Matched with ${matched} 💜` : 'Ready to meet someone?'}
        </h2>
        <p className="text-[#8B8298] text-[13px] mt-1">
          Find a person to share a little moment with.
        </p>
        <div className="flex gap-3 mt-6">
          <button
            type="button"
            onClick={() => setMatched(SUGGESTED_PEOPLE[Math.floor(Math.random() * SUGGESTED_PEOPLE.length)])}
            className="min-h-[48px] px-7 rounded-3xl bg-[#8B5CF6] text-white font-bold text-sm flex items-center gap-2 cursor-pointer"
          >
            <Sparkles className="w-5 h-5" />
            <span>Start matching</span>
          </button>
          {matched && (
            <button
              type="button"
              onClick={() => onChat(matched)}
              className="min-h-[48px] px-5 rounded-3xl bg-white text-[#8B5CF6] font-bold text-sm cursor-pointer"
            >
              Chat
            </button>
          )}
        </div>
      </div>
    </div>
  );
}

function VoiceRoomCard({ room, onClick }: { room: VoiceRoom; onClick: () => void }) {
  const mood = getRoomMood(room.mood);
  const MoodIcon = mood.icon;
  return (
    <button
      type="button"
      onClick={onClick}
      className="VoiceRoomCard group/card w-full text-left rounded-[18px] p-4 flex items-center gap-3 cursor-pointer transition-[transform,box-shadow] duration-200 ease-[cubic-bezier(0.16,1,0.3,1)] hover:scale-[1.015] hover:shadow-md active:scale-[0.985] motion-reduce:transform-none motion-reduce:transition-none focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#8B5CF6] focus-visible:ring-offset-2"
      style={{ backgroundColor: room.color }}
    >
      <div className="relative w-11 h-11 flex items-center justify-center shrink-0">
        <Headphones className="w-8 h-8 text-white" />
        <span
          role="img"
          aria-label={`${mood.label} mood: ${mood.description}`}
          className="group/mood absolute -bottom-0.5 -right-0.5 w-5 h-5 rounded-full bg-white flex items-center justify-center shadow-sm"
        >
          <MoodIcon className="w-3 h-3" style={{ color: room.color }} />
          <span
            role="tooltip"
            className="pointer-events-none absolute left-0 bottom-full mb-2 z-30 w-max max-w-[210px] rounded-lg bg-[#1A142D] px-2.5 py-1.5 text-left text-[11px] leading-snug text-white shadow-lg ring-1 ring-white/15 opacity-0 translate-y-1 transition-[opacity,transform] duration-150 ease-out group-hover/mood:opacity-100 group-hover/mood:translate-y-0 group-focus-visible/card:opacity-100 group-focus-visible/card:translate-y-0 motion-reduce:transition-none"
          >
            <span className="font-bold">{mood.label}</span>
            <span className="text-white/80"> — {mood.description}</span>
          </span>
        </span>
      </div>
      <div className="flex-1 min-w-0">
        <div className="text-white font-bold text-[15px] truncate">{room.title}</div>
        <div className="text-white/90 text-xs truncate tabular-nums">
          {room.detail} · {mood.label}
        </div>
      </div>
      <span className="text-white font-bold text-xs px-3 py-1 rounded-full bg-white/20 whitespace-nowrap shrink-0">
        JOIN
      </span>
    </button>
  );
}

function PartyView({
  rooms,
  onJoinRoom,
  onCreateRoom,
}: {
  rooms: VoiceRoom[];
  onJoinRoom: (room: VoiceRoom) => void;
  onCreateRoom: (title: string, mood: RoomMoodId) => void;
}) {
  const [title, setTitle] = useState('');
  const [selectedMood, setSelectedMood] = useState<RoomMoodId>('happy');
  const [moodFilter, setMoodFilter] = useState<RoomMoodId | 'all'>('all');
  const [creating, setCreating] = useState(false);

  const visibleRooms = moodFilter === 'all' ? rooms : rooms.filter((r) => r.mood === moodFilter);

  return (
    <div className="pb-8">
      <div className="px-5 py-4">
        <h1 className="text-[27px] font-extrabold text-[#251B3A]">Voice Party 🎙️</h1>
        <p className="text-[13px] text-[#8B8298]">Join a room and make new friends</p>
      </div>

      <div className="px-5 pb-4 flex items-center gap-2 overflow-x-auto">
        <button
          type="button"
          onClick={() => setMoodFilter('all')}
          className={`min-h-[44px] px-4 rounded-full text-xs font-bold whitespace-nowrap shrink-0 cursor-pointer transition-colors ${
            moodFilter === 'all'
              ? 'bg-[#8B5CF6] text-white'
              : 'bg-[#F5F0FF] text-[#251B3A] hover:bg-[#EAE0FF]'
          }`}
        >
          All
        </button>
        {ROOM_MOODS.map((mood) => {
          const MoodIcon = mood.icon;
          const active = moodFilter === mood.id;
          return (
            <button
              key={mood.id}
              type="button"
              onClick={() => setMoodFilter(active ? 'all' : mood.id)}
              className={`min-h-[44px] px-4 rounded-full text-xs font-bold flex items-center gap-1.5 whitespace-nowrap shrink-0 cursor-pointer transition-colors ${
                active ? 'text-white' : 'bg-[#F5F0FF] text-[#251B3A] hover:bg-[#EAE0FF]'
              }`}
              style={active ? { backgroundColor: mood.color } : undefined}
            >
              <MoodIcon className="w-4 h-4 shrink-0" style={active ? undefined : { color: mood.color }} />
              <span>{mood.label}</span>
            </button>
          );
        })}
      </div>

      {visibleRooms.length === 0 ? (
        <div className="mx-5 rounded-2xl bg-[#F5F0FF] p-6 text-center max-w-md">
          <div className="text-[#251B3A] font-bold text-sm">
            No {getRoomMood(moodFilter === 'all' ? 'happy' : moodFilter).label.toLowerCase()} rooms live right now
          </div>
          <p className="text-xs text-[#8B8298] mt-1">Create one with this mood or show all rooms.</p>
          <div className="flex items-center justify-center gap-2 mt-4">
            <button
              type="button"
              onClick={() => setMoodFilter('all')}
              className="min-h-[44px] px-4 rounded-xl bg-white text-[#8B5CF6] font-bold text-xs cursor-pointer"
            >
              Show all
            </button>
            <button
              type="button"
              onClick={() => {
                if (moodFilter !== 'all') setSelectedMood(moodFilter);
                setCreating(true);
              }}
              className="min-h-[44px] px-4 rounded-xl bg-[#8B5CF6] text-white font-bold text-xs cursor-pointer"
            >
              Create room
            </button>
          </div>
        </div>
      ) : (
        <div className="px-5 grid grid-cols-1 md:grid-cols-2 gap-3">
          {visibleRooms.map((room) => (
            <VoiceRoomCard key={room.id} room={room} onClick={() => onJoinRoom(room)} />
          ))}
        </div>
      )}

      <div className="px-5 mt-5 max-w-lg">
        {creating ? (
          <form
            onSubmit={(e) => {
              e.preventDefault();
              if (!title.trim()) return;
              onCreateRoom(title.trim(), selectedMood);
              setTitle('');
              setSelectedMood('happy');
              setCreating(false);
            }}
            className="rounded-2xl bg-white border border-[#8B5CF6]/20 p-4 space-y-3 shadow-sm"
          >
            <div className="flex items-center justify-between">
              <span className="text-sm font-bold text-[#251B3A]">Create Voice Room</span>
              <button
                type="button"
                onClick={() => setCreating(false)}
                className="min-h-[44px] min-w-[44px] -mr-2 flex items-center justify-center text-[#8B8298] hover:text-[#251B3A] cursor-pointer"
                aria-label="Close form"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Room name (e.g. Chill Vibes ☕)"
              className="w-full min-h-[44px] px-3.5 rounded-xl border border-[#8B5CF6]/30 bg-white text-sm text-[#251B3A] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#8B5CF6]"
            />
            <div>
              <div className="text-xs font-bold text-[#251B3A] mb-2">Pick a mood tag</div>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                {ROOM_MOODS.map((mood) => {
                  const MoodIcon = mood.icon;
                  const active = selectedMood === mood.id;
                  return (
                    <button
                      key={mood.id}
                      type="button"
                      onClick={() => setSelectedMood(mood.id)}
                      className={`min-h-[44px] px-3 py-2 rounded-xl flex items-center gap-2 text-xs font-bold whitespace-nowrap cursor-pointer transition-colors ${
                        active
                          ? 'text-white shadow-sm'
                          : 'bg-[#F5F0FF] text-[#251B3A] hover:bg-[#EAE0FF]'
                      }`}
                      style={active ? { backgroundColor: mood.color } : undefined}
                    >
                      <MoodIcon className="w-4 h-4 shrink-0" style={active ? undefined : { color: mood.color }} />
                      <span>{mood.label}</span>
                    </button>
                  );
                })}
              </div>
            </div>
            <div className="flex items-center gap-2 pt-1">
              <button
                type="button"
                onClick={() => setCreating(false)}
                className="min-h-[44px] px-4 rounded-xl bg-[#F5F0FF] text-[#251B3A] font-semibold text-sm cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="flex-1 min-h-[44px] px-4 rounded-xl bg-[#8B5CF6] text-white font-bold text-sm cursor-pointer"
              >
                Join Room
              </button>
            </div>
          </form>
        ) : (
          <button
            type="button"
            onClick={() => setCreating(true)}
            className="w-full min-h-[48px] rounded-full bg-[#8B5CF6] text-white font-bold text-sm flex items-center justify-center gap-2 cursor-pointer"
          >
            <Plus className="w-5 h-5" />
            <span>Create a room</span>
          </button>
        )}
      </div>
      <p className="text-[#8B8298] text-[11px] px-5 pt-5">
        Voice rooms are demo screens. Live audio needs a voice service connection.
      </p>
    </div>
  );
}

function VoicePartyRoomView({
  room,
  diamonds,
  onSendGift,
  onLeave,
}: {
  room: VoiceRoom;
  diamonds: number;
  onSendGift: (gift: KhmerGift, recipientName: string) => void;
  onLeave: () => void;
}) {
  const [onStage, setOnStage] = useState(room.speakers.includes('You'));
  const [isMuted, setIsMuted] = useState(true);
  const [roomInput, setRoomInput] = useState('');
  const [lastReaction, setLastReaction] = useState<string | null>(null);
  const [showGiftDrawer, setShowGiftDrawer] = useState(false);
  const [selectedGift, setSelectedGift] = useState<KhmerGift>(KHMER_GIFTS[0]);
  const giftRecipients = room.speakers.filter((s) => s !== 'You');
  const recipientOptions = giftRecipients.length > 0 ? giftRecipients : ['Mina', 'Dara', 'Sophy'];
  const [selectedRecipient, setSelectedRecipient] = useState(recipientOptions[0]);
  const [giftBanner, setGiftBanner] = useState<string | null>(null);
  const [roomChat, setRoomChat] = useState<{ sender: string; text: string }[]>([
    { sender: 'Mina', text: `Welcome to ${room.title}! 💜` },
    { sender: 'Dara', text: 'Grab a mic seat or send a gift 🎙️🎁' },
  ]);

  const speakers = onStage && !room.speakers.includes('You') ? ['You', ...room.speakers] : room.speakers;

  return (
    <div className="min-h-screen bg-[#1A142D] text-white flex flex-col relative">
      <header className="px-4 py-3.5 flex items-center gap-3 border-b border-white/10">
        <button
          type="button"
          onClick={onLeave}
          aria-label="Back"
          className="w-11 h-11 rounded-full flex items-center justify-center hover:bg-white/10 cursor-pointer"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>
        {(() => {
          const mood = getRoomMood(room.mood);
          const MoodIcon = mood.icon;
          return (
            <>
              <div
                className="w-9 h-9 rounded-full flex items-center justify-center shrink-0"
                style={{ backgroundColor: mood.color }}
                title={mood.label}
              >
                <MoodIcon className="w-4 h-4 text-white" />
              </div>
              <div className="flex-1 min-w-0">
                <h1 className="font-extrabold text-[17px] truncate">{room.title}</h1>
                <p className="text-[#CBBEE6] text-[11px] tabular-nums">
                  {room.listeners + 1} listening · {mood.label} · 💎 {diamonds}
                </p>
              </div>
            </>
          );
        })()}
        <button
          type="button"
          onClick={onLeave}
          className="px-4 py-2 rounded-full bg-[#FF5C8A] text-white font-bold text-xs cursor-pointer"
        >
          Leave
        </button>
      </header>

      <div className="flex-1 max-w-3xl w-full mx-auto px-4 py-4 flex flex-col gap-4">
        {giftBanner && (
          <div className="rounded-xl bg-gradient-to-r from-[#68468E] to-[#3F2B63] px-3.5 py-2 flex items-center justify-between text-xs font-bold text-[#FFD77A]">
            <span>{giftBanner}</span>
            <button type="button" onClick={() => setGiftBanner(null)} className="text-white/70 cursor-pointer">
              <X className="w-4 h-4" />
            </button>
          </div>
        )}
        <div className="flex items-center justify-between">
          <span className="text-[#FFD77A] font-bold text-xs">Speakers on stage</span>
          {lastReaction && <span className="text-[#FF7EB6] font-bold text-xs">Reaction: {lastReaction}</span>}
        </div>
        <div className="grid grid-cols-3 sm:grid-cols-4 gap-2.5">
          {speakers.map((speaker, idx) => {
            const isMe = speaker === 'You';
            const speaking = isMe ? onStage && !isMuted : idx === 0;
            return (
              <div key={speaker} className="rounded-2xl bg-[#281F44] py-3 px-2 flex flex-col items-center">
                <div className="relative">
                  <div
                    className="w-14 h-14 rounded-full flex items-center justify-center text-xl font-extrabold"
                    style={{
                      background: speaking
                        ? 'linear-gradient(135deg, #FF7EB6, #8B5CF6)'
                        : 'linear-gradient(135deg, #56477E, #3C315D)',
                    }}
                  >
                    {speaker.slice(0, 1)}
                  </div>
                  <div
                    className={`absolute -bottom-0.5 -right-0.5 w-5 h-5 rounded-full flex items-center justify-center ${
                      speaking ? 'bg-emerald-500' : 'bg-[#1A142D]'
                    }`}
                  >
                    {speaking ? <Mic className="w-3 h-3" /> : <MicOff className="w-3 h-3" />}
                  </div>
                </div>
                <span className={`font-bold text-xs mt-2 ${isMe ? 'text-[#FFD77A]' : 'text-white'}`}>
                  {speaker}
                </span>
                <span className="text-[10px] text-[#CBBEE6]">{speaking ? 'Speaking' : 'Listening'}</span>
              </div>
            );
          })}
        </div>

        <div className="flex-1 flex flex-col gap-2">
          <span className="text-[#CBBEE6] font-bold text-xs">Room chat</span>
          <div className="space-y-1.5 max-h-56 overflow-y-auto">
            {roomChat.map((entry, idx) => (
              <div key={idx} className="rounded-xl bg-[#261D40] px-3 py-2 text-xs">
                <span className="text-[#FF7EB6] font-bold">{entry.sender}: </span>
                <span>{entry.text}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="bg-[#241C3D] border-t border-white/10 px-4 py-3 space-y-2.5 sticky bottom-0">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!roomInput.trim()) return;
            setRoomChat((prev) => [...prev, { sender: 'You', text: roomInput.trim() }]);
            setRoomInput('');
          }}
          className="max-w-3xl mx-auto flex items-center gap-2"
        >
          <input
            type="text"
            value={roomInput}
            onChange={(e) => setRoomInput(e.target.value)}
            placeholder="Say something in room..."
            className="flex-1 h-10 px-4 rounded-3xl bg-[#1A142D] border border-white/20 text-xs text-white placeholder:text-[#A799C4] focus:outline-none focus:border-[#8B5CF6]"
          />
          <button
            type="submit"
            aria-label="Send"
            className="w-10 h-10 rounded-full bg-[#8B5CF6] text-white flex items-center justify-center cursor-pointer"
          >
            <Send className="w-4 h-4" />
          </button>
        </form>
        <div className="max-w-3xl mx-auto flex items-center gap-2">
          <button
            type="button"
            onClick={() => {
              if (!onStage) {
                setOnStage(true);
                setIsMuted(false);
              } else {
                setIsMuted((m) => !m);
              }
            }}
            className={`flex-1 min-h-[42px] rounded-full font-bold text-xs flex items-center justify-center gap-1.5 cursor-pointer ${
              onStage && !isMuted ? 'bg-[#8B5CF6] text-white' : 'bg-[#392E5C] text-white'
            }`}
          >
            {onStage && !isMuted ? <Mic className="w-4 h-4" /> : <MicOff className="w-4 h-4" />}
            <span>{!onStage ? 'Take Mic' : isMuted ? 'Unmute' : 'Mic Live'}</span>
          </button>
          {onStage && (
            <button
              type="button"
              onClick={() => {
                setOnStage(false);
                setIsMuted(true);
              }}
              className="px-4 min-h-[42px] rounded-full border border-white/30 text-xs font-semibold cursor-pointer"
            >
              Leave Mic
            </button>
          )}
          <button
            type="button"
            onClick={() => setShowGiftDrawer(true)}
            aria-label="Send Party Gift"
            className="w-10 h-10 rounded-full bg-[#FFD16B] text-[#24152F] flex items-center justify-center cursor-pointer shrink-0"
          >
            <Gift className="w-4 h-4" />
          </button>
          {['❤️', '👏', '🔥'].map((emoji) => (
            <button
              key={emoji}
              type="button"
              onClick={() => {
                setLastReaction(emoji);
                setRoomChat((prev) => [...prev, { sender: 'You', text: `Sent ${emoji}` }]);
              }}
              className="w-10 h-10 rounded-full bg-[#392E5C] flex items-center justify-center text-base cursor-pointer shrink-0"
            >
              {emoji}
            </button>
          ))}
        </div>
      </div>

      {showGiftDrawer && (
        <div
          onClick={() => setShowGiftDrawer(false)}
          className="fixed inset-0 z-50 bg-[#0A0712]/70 flex items-end justify-center"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full max-w-2xl rounded-t-[26px] bg-[#211938] p-4 space-y-3"
          >
            <div className="flex items-center justify-between">
              <span className="text-[#FFD68A] font-extrabold text-base">Send Party Gift 🎁</span>
              <span className="text-[#70D9FF] font-bold text-sm tabular-nums">💎 {diamonds}</span>
            </div>
            <div className="flex items-center gap-2 flex-wrap">
              <span className="text-xs text-[#CBBEE6]">To:</span>
              {recipientOptions.slice(0, 5).map((person) => (
                <button
                  key={person}
                  type="button"
                  onClick={() => setSelectedRecipient(person)}
                  className={`px-3 py-1 rounded-full text-xs font-semibold cursor-pointer ${
                    selectedRecipient === person ? 'bg-[#FFD16B] text-[#24152F]' : 'bg-[#392E5C] text-white'
                  }`}
                >
                  {person}
                </button>
              ))}
            </div>
            <div className="grid grid-cols-4 gap-2">
              {KHMER_GIFTS.map((gift) => {
                const active = selectedGift.id === gift.id;
                return (
                  <button
                    key={gift.id}
                    type="button"
                    onClick={() => setSelectedGift(gift)}
                    className={`rounded-2xl p-2 flex flex-col items-center cursor-pointer ${
                      active ? 'bg-[#594078] ring-1 ring-[#FFD16B]' : 'bg-[#2C2347]'
                    }`}
                  >
                    <span className="text-2xl">{gift.emoji}</span>
                    <span className="text-[11px] font-semibold truncate w-full text-center mt-1">{gift.name}</span>
                    <span className="text-[10px] text-[#71D9FF] font-bold tabular-nums">💎 {gift.price}</span>
                  </button>
                );
              })}
            </div>
            <button
              type="button"
              onClick={() => {
                if (diamonds >= selectedGift.price) {
                  onSendGift(selectedGift, selectedRecipient);
                  setRoomChat((prev) => [
                    ...prev,
                    { sender: 'You', text: `Sent ${selectedGift.emoji} ${selectedGift.name} to ${selectedRecipient}!` },
                  ]);
                  setGiftBanner(`🎉 Sent ${selectedGift.emoji} ${selectedGift.name} to ${selectedRecipient}!`);
                  setShowGiftDrawer(false);
                } else {
                  setGiftBanner('ពេជ្រមិនគ្រប់គ្រាន់ទេ!');
                  setShowGiftDrawer(false);
                }
              }}
              className="w-full min-h-[44px] rounded-full bg-[#8B5CF6] text-white font-bold text-sm flex items-center justify-center gap-2 cursor-pointer"
            >
              <Gift className="w-4 h-4" />
              <span>Send {selectedGift.name} (💎 {selectedGift.price})</span>
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

function ProfileView({
  displayName,
  bio,
  profilePhoto,
  coverPhoto,
  giftHistory,
  onSave,
}: {
  displayName: string;
  bio: string;
  profilePhoto: string | null;
  coverPhoto: string | null;
  giftHistory: GiftRecord[];
  onSave: (next: { displayName: string; bio: string; profilePhoto: string | null; coverPhoto: string | null }) => void;
}) {
  const [name, setName] = useState(displayName);
  const [about, setAbout] = useState(bio);
  const [avatar, setAvatar] = useState(profilePhoto);
  const [cover, setCover] = useState(coverPhoto);
  const [saved, setSaved] = useState(false);
  const [historyFilter, setHistoryFilter] = useState<'all' | 'sent' | 'received'>('all');

  const pickFile = (e: React.ChangeEvent<HTMLInputElement>, setter: (v: string) => void) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => typeof reader.result === 'string' && setter(reader.result);
    reader.readAsDataURL(file);
  };

  const filteredHistory = giftHistory.filter((item) => {
    if (historyFilter === 'sent') return item.isSent;
    if (historyFilter === 'received') return !item.isSent;
    return true;
  });

  return (
    <div className="pb-10 max-w-2xl">
      <div className="px-5 py-4">
        <h1 className="text-[27px] font-extrabold text-[#251B3A]">My Profile</h1>
        <p className="text-[13px] text-[#8B8298]">Your space, your identity</p>
      </div>
      <div className="px-[18px]">
        <label
          className="w-full h-[140px] rounded-[20px] overflow-hidden flex items-center justify-center cursor-pointer"
          style={{ background: 'linear-gradient(135deg, #FF7EB6 0%, #8B5CF6 100%)' }}
        >
          <input type="file" accept="image/*" className="hidden" onChange={(e) => pickFile(e, setCover)} />
          {cover ? (
            <img src={cover} alt="Cover" className="w-full h-full object-cover" />
          ) : (
            <div className="flex flex-col items-center text-white">
              <ImagePlus className="w-7 h-7 mb-1" />
              <span className="text-[13px]">Tap to add cover photo</span>
            </div>
          )}
        </label>
      </div>
      <div className="flex flex-col items-center mt-3">
        <label
          className="w-[112px] h-[112px] rounded-full overflow-hidden flex items-center justify-center cursor-pointer"
          style={{ background: 'linear-gradient(135deg, #FF7EB6 0%, #8B5CF6 100%)' }}
        >
          <input type="file" accept="image/*" className="hidden" onChange={(e) => pickFile(e, setAvatar)} />
          {avatar ? (
            <img src={avatar} alt="Profile" className="w-full h-full object-cover" />
          ) : (
            <Camera className="w-10 h-10 text-white" />
          )}
        </label>
        <p className="text-[#8B8298] text-[11px] mt-1.5">Tap photo to choose from Gallery</p>
      </div>
      <div className="px-5 mt-4 space-y-3">
        <input
          type="text"
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Your name"
          className="w-full px-3.5 py-2.5 rounded-xl border border-[#8B8298]/40 bg-white text-sm"
        />
        <textarea
          rows={2}
          value={about}
          onChange={(e) => setAbout(e.target.value)}
          placeholder="Bio"
          className="w-full px-3.5 py-2.5 rounded-xl border border-[#8B8298]/40 bg-white text-sm resize-none"
        />
        <button
          type="button"
          onClick={() => {
            onSave({ displayName: name, bio: about, profilePhoto: avatar, coverPhoto: cover });
            setSaved(true);
            window.setTimeout(() => setSaved(false), 1800);
          }}
          className="w-full min-h-[48px] rounded-full bg-[#8B5CF6] text-white font-bold text-sm flex items-center justify-center gap-2 cursor-pointer"
        >
          {saved ? <Check className="w-5 h-5" /> : <Save className="w-5 h-5" />}
          <span>{saved ? 'Saved!' : 'Save profile'}</span>
        </button>
      </div>

      {/* Gift History Section */}
      <section className="px-5 mt-7">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-lg font-bold text-[#251B3A]">Gift History</h2>
            <p className="text-[11px] text-[#8B8298]">Khmer traditional gifts sent &amp; received</p>
          </div>
          <span className="text-xs font-semibold text-[#8B5CF6] tabular-nums">
            {filteredHistory.length} items
          </span>
        </div>

        <div className="flex items-center gap-2 mt-3">
          {(['all', 'sent', 'received'] as const).map((filterKey) => {
            const active = historyFilter === filterKey;
            const label = filterKey === 'all' ? 'All' : filterKey === 'sent' ? 'Sent' : 'Received';
            return (
              <button
                key={filterKey}
                type="button"
                onClick={() => setHistoryFilter(filterKey)}
                className={`px-3.5 py-1.5 rounded-full text-xs font-semibold transition-colors cursor-pointer ${
                  active ? 'bg-[#8B5CF6] text-white' : 'bg-[#F5F0FF] text-[#251B3A] hover:bg-[#EAE0FF]'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>

        <div className="mt-3 space-y-2">
          {filteredHistory.map((item) => (
            <div
              key={item.id}
              className="rounded-2xl bg-white border border-[#F5F0FF] p-3 flex items-center gap-3"
            >
              <div className="w-11 h-11 rounded-xl bg-[#F5F0FF] flex items-center justify-center text-2xl shrink-0">
                {item.emoji}
              </div>
              <div className="flex-1 min-w-0">
                <div className="font-bold text-sm text-[#251B3A] truncate">{item.giftName}</div>
                <div className="text-[11px] text-[#8B8298] truncate">
                  {item.isSent ? `Sent to ${item.peerName}` : `Received from ${item.peerName}`} ·{' '}
                  {formatTimestamp(item.timestamp)}
                </div>
              </div>
              <div className="text-right shrink-0">
                <div
                  className={`text-xs font-bold tabular-nums ${
                    item.isSent ? 'text-[#FF7EB6]' : 'text-[#8B5CF6]'
                  }`}
                >
                  {item.isSent ? `-💎 ${item.price}` : `+💎 ${item.price}`}
                </div>
                <div className="text-[10px] text-[#8B8298]">{item.isSent ? 'Sent' : 'Received'}</div>
              </div>
            </div>
          ))}
        </div>
      </section>

      <p className="text-[#8B8298] text-[11px] px-5 pt-5">
        រូបភាពបង្ហាញក្នុង App បច្ចុប្បន្ន។ ការរក្សាទុក Online ត្រូវភ្ជាប់ Firebase Storage បន្ថែម។
      </p>
    </div>
  );
}

function HumanBattleView() {
  const [selectedBet, setSelectedBet] = useState(100);
  const [seconds, setSeconds] = useState(21);
  const [joined, setJoined] = useState(false);

  useEffect(() => {
    const id = window.setInterval(() => setSeconds((s) => (s <= 1 ? 21 : s - 1)), 1000);
    return () => window.clearInterval(id);
  }, []);

  return (
    <div className="min-h-full bg-[#101A3B] text-white pb-6">
      <div className="flex items-center justify-between px-4 py-3">
        <div>
          <h1 className="text-[#FFD77A] font-extrabold text-[19px]">HUMAN BATTLE</h1>
          <p className="text-white/75 text-[11px]">Real people · Live competition</p>
        </div>
        <MoreHorizontal className="w-6 h-6 text-white" />
      </div>
      <div className="px-4">
        <div className="rounded-2xl bg-[#243A70] py-3.5 flex items-center justify-center gap-2">
          <Timer className="w-5 h-5 text-[#FFD77A]" />
          <span className="font-bold text-sm tabular-nums">ROUND STARTS IN 00:{String(seconds).padStart(2, '0')}</span>
        </div>
      </div>
      <h2 className="font-bold text-sm px-4 pt-3.5 pb-2">Choose a person to support</h2>
      <div className="px-3 grid grid-cols-2 md:grid-cols-4 gap-2.5">
        {BATTLE_PARTICIPANTS.map((p) => (
          <button
            key={p.id}
            type="button"
            onClick={() => setJoined(true)}
            className="rounded-[18px] bg-[#1C2D59] p-2 flex flex-col items-center cursor-pointer"
          >
            <div
              className="w-full h-[104px] rounded-[14px] relative flex items-end justify-center overflow-hidden"
              style={{ background: `linear-gradient(160deg, ${p.bgStart}, ${p.bgEnd})` }}
            >
              <svg viewBox="0 0 120 110" className="w-24 h-24">
                <path d="M24 110 C24 84 40 76 60 76 C80 76 96 84 96 110 Z" fill={p.shirtColor} />
                <circle cx="60" cy="42" r="24" fill={p.hairColor} />
                <circle cx="60" cy="47" r="20" fill={p.skinColor} />
              </svg>
              <span className="absolute bottom-1 rounded-[10px] bg-[#0B1535]/70 px-2 py-0.5 text-[10px]">
                {p.supporters} supporters
              </span>
            </div>
            <span className="font-bold text-sm mt-1.5">{p.name}</span>
            <span className="text-[10px] text-[#BFCBEB]">Live participant</span>
          </button>
        ))}
      </div>
      <h2 className="font-bold text-sm px-4 pt-4 pb-2">Support points</h2>
      <div className="px-2.5 grid grid-cols-5 gap-1.5">
        {[1, 10, 100, 1000, 10000].map((v) => (
          <button
            key={v}
            type="button"
            onClick={() => setSelectedBet(v)}
            className={`min-h-[44px] rounded-xl font-bold text-xs cursor-pointer ${
              selectedBet === v ? 'bg-[#FFC94A] text-[#33234C]' : 'bg-[#263D79] text-white'
            }`}
          >
            {v}
          </button>
        ))}
      </div>
      <div className="px-3 pt-3 grid grid-cols-2 gap-2.5 max-w-xl">
        <button
          type="button"
          onClick={() => setJoined(false)}
          className="min-h-[46px] rounded-full border border-white/40 text-white font-semibold text-sm cursor-pointer"
        >
          Back
        </button>
        <button
          type="button"
          onClick={() => setJoined(true)}
          className="min-h-[46px] rounded-full bg-[#FFC94A] text-[#33234C] font-bold text-sm cursor-pointer"
        >
          {joined ? 'Joined ✓' : 'Support'}
        </button>
      </div>
      <p className="text-[#BFCBEB] text-[10px] text-center px-4 pt-3">
        Demo screen: people, points and live results are sample data.
      </p>
    </div>
  );
}

function KhmerGiftShopView({
  diamonds,
  onSpend,
}: {
  diamonds: number;
  onSpend: (gift: KhmerGift, recipientName: string) => void;
}) {
  const [selected, setSelected] = useState<KhmerGift>(KHMER_GIFTS[0]);
  const [recipient, setRecipient] = useState('Mina');
  const [showModal, setShowModal] = useState(false);
  const [status, setStatus] = useState('ជ្រើសរើសនំខ្មែរដើម្បីផ្ញើជាកាដូ');

  return (
    <div className="min-h-full bg-[#171421] text-white pb-6 relative">
      <div className="flex items-center justify-between px-[18px] py-3.5">
        <div>
          <h1 className="text-[#FFD68A] font-extrabold text-[17px]">KHMER TRADITIONAL GIFTS 🇰🇭</h1>
          <p className="text-white/75 text-xs">ផ្ញើនំខ្មែរជូនមិត្តភក្តិ</p>
        </div>
        <span className="text-[#70D9FF] font-bold tabular-nums">💎 {diamonds}</span>
      </div>
      <div className="px-4 mb-3">
        <img
          src="/images/khmer_food_gifts.png"
          alt="Khmer traditional food gifts"
          className="w-full h-[180px] rounded-[18px] object-cover"
        />
      </div>
      <div className="px-3.5">
        <div className="rounded-2xl bg-[#302743] p-3 flex items-center gap-2 flex-wrap">
          <span className="text-sm">ផ្ញើជូន:</span>
          {['Mina', 'Dara', 'Sophy'].map((name) => (
            <button
              key={name}
              type="button"
              onClick={() => setRecipient(name)}
              className={`px-3 py-1.5 rounded-[18px] text-xs font-semibold cursor-pointer ${
                recipient === name ? 'bg-[#FFD16B] text-[#24152F]' : 'bg-[#514364] text-white'
              }`}
            >
              {name}
            </button>
          ))}
        </div>
      </div>
      <h2 className="font-bold text-sm px-4 pt-4 pb-2">ជ្រើសរើសកាដូ</h2>
      <div className="px-3 grid grid-cols-2 md:grid-cols-4 gap-2.5">
        {KHMER_GIFTS.map((g) => {
          const active = selected.id === g.id;
          return (
            <button
              key={g.id}
              type="button"
              onClick={() => setSelected(g)}
              className={`rounded-[18px] p-3 flex flex-col items-center cursor-pointer ${
                active ? 'bg-[#594078]' : 'bg-[#292337]'
              }`}
            >
              <div
                className="w-full h-[94px] rounded-[14px] flex items-center justify-center text-[50px]"
                style={{ background: 'linear-gradient(135deg, #61467D 0%, #302A48 100%)' }}
              >
                {g.emoji}
              </div>
              <span className="font-bold text-sm mt-2">{g.name}</span>
              <span className="text-[#C8BDD7] text-[10px]">{g.note}</span>
              <span className="text-[#71D9FF] font-bold text-sm mt-1">💎 {g.price}</span>
              {active && <span className="text-[#FFD16B] text-[11px]">✓ បានជ្រើសរើស</span>}
            </button>
          );
        })}
      </div>
      <p className="text-[#FFD68A] text-xs text-center py-2">{status}</p>
      <div className="px-3.5 flex items-center justify-between">
        <div>
          <div className="font-bold text-sm">{selected.name}</div>
          <div className="text-[#70D9FF] text-xs">តម្លៃ 💎 {selected.price}</div>
        </div>
        <button
          type="button"
          onClick={() => {
            if (diamonds >= selected.price) {
              onSpend(selected, recipient);
              setStatus(`អ្នកបានផ្ញើ ${selected.name} ទៅ ${recipient} ហើយ!`);
              setShowModal(true);
            } else {
              setStatus('ពេជ្រមិនគ្រប់គ្រាន់ទេ!');
            }
          }}
          className="min-h-[44px] px-5 rounded-3xl bg-[#9B70F5] text-white font-bold text-sm flex items-center gap-1.5 cursor-pointer"
        >
          <Send className="w-4 h-4" />
          <span>Send</span>
        </button>
      </div>
      {showModal && (
        <div
          onClick={() => setShowModal(false)}
          className="fixed inset-0 z-50 bg-[#0A0712]/70 flex items-center justify-center p-6"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full max-w-sm rounded-[28px] p-6 flex flex-col items-center text-center"
            style={{ background: 'linear-gradient(135deg, #68468E 0%, #342447 100%)' }}
          >
            <div className="text-[28px]">🎉 💖 ✨</div>
            <h3 className="text-[#FFD77A] text-[22px] font-extrabold">ទទួលបានកាដូ!</h3>
            <div className="text-[76px] leading-none my-2">{selected.emoji}</div>
            <div className="text-xl font-bold">{selected.name}</div>
            <p className="text-white/85 text-sm">ពីអ្នក ទៅកាន់ {recipient}</p>
            <button
              type="button"
              onClick={() => setShowModal(false)}
              className="mt-4 min-h-[44px] px-6 rounded-full bg-[#FFD16B] text-[#352344] font-bold text-sm cursor-pointer"
            >
              អស្ចារ្យ!
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

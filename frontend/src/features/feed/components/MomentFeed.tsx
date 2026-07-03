import MomentCard from './MomentCard';

// Mock Data for the WOW effect
const MOCK_MOMENTS = [
  {
    id: '1',
    imageUrl: 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?q=80&w=1000&auto=format&fit=crop',
    title: 'Dinner at Haidilao',
    author: 'Kien',
    time: '2 hours ago',
    expense: { amount: 1500000, split: 'You owe 500k' },
    reactions: ['🔥', '🤤', '💸']
  },
  {
    id: '2',
    imageUrl: 'https://images.unsplash.com/photo-1527529482837-4698179dc6ce?q=80&w=1000&auto=format&fit=crop',
    title: 'Weekend Coffee',
    author: 'Linh',
    time: 'Yesterday',
    expense: { amount: 120000, split: 'You lent 60k' },
    reactions: ['☕️', '✨']
  },
  {
    id: '3',
    imageUrl: 'https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?q=80&w=1000&auto=format&fit=crop',
    title: 'Salad Lunch',
    author: 'Minh',
    time: '3 days ago',
    expense: null,
    reactions: ['🥗', '💪']
  }
];

export default function MomentFeed() {
  return (
    <div className="flex flex-col gap-8 pb-[200px] pt-20 px-4">
      {MOCK_MOMENTS.map((moment) => (
        <MomentCard key={moment.id} moment={moment} />
      ))}
      
      <div className="text-center text-white/30 text-sm mt-8 pb-10 font-medium">
        You're all caught up! 📸
      </div>
    </div>
  );
}

import { motion } from 'framer-motion';
import { MessageCircle, Send } from 'lucide-react';

interface MomentCardProps {
  moment: {
    id: string;
    imageUrl: string;
    title: string;
    author: string;
    time: string;
    expense: { amount: number; split: string } | null;
    reactions: string[];
  }
}

export default function MomentCard({ moment }: MomentCardProps) {
  return (
    <motion.div 
      initial={{ opacity: 0, y: 50, scale: 0.95 }}
      whileInView={{ opacity: 1, y: 0, scale: 1 }}
      viewport={{ once: true, margin: "-50px" }}
      transition={{ duration: 0.4, type: "spring" }}
      className="relative w-full aspect-[4/5] rounded-[2.5rem] overflow-hidden bg-surface group flex flex-col"
    >
      {/* Background Image */}
      <img 
        src={moment.imageUrl} 
        alt={moment.title} 
        className="absolute inset-0 w-full h-full object-cover transition-transform duration-700 group-hover:scale-105"
      />
      
      {/* Dark overlay gradient for text readability */}
      <div className="absolute inset-0 bg-gradient-to-b from-black/40 via-transparent to-black/90 pointer-events-none" />

      {/* Top Meta Info */}
      <div className="relative z-10 p-5 flex justify-between items-start">
        <div className="bg-black/40 backdrop-blur-md rounded-full px-4 py-1.5 text-sm font-medium">
          <span className="text-primary font-bold">{moment.author}</span>
          <span className="text-white/70 ml-2">{moment.time}</span>
        </div>
      </div>

      <div className="flex-1" />

      {/* Bottom Content Area */}
      <div className="relative z-10 p-6 flex flex-col gap-4">
        
        {/* Reactions floating above content */}
        <div className="flex gap-2 mb-[-10px]">
          {moment.reactions.map((r, i) => (
             <div key={i} className="bg-black/50 backdrop-blur-md rounded-full w-8 h-8 flex items-center justify-center text-lg shadow-lg border border-white/10">
               {r}
             </div>
          ))}
          <div className="bg-white/20 backdrop-blur-md rounded-full w-8 h-8 flex items-center justify-center text-xl shadow-lg border border-white/10 text-white cursor-pointer hover:bg-white/30">
            +
          </div>
        </div>

        {/* Title and Expense */}
        <div>
          <h2 className="text-2xl font-bold tracking-tight mb-1 drop-shadow-md">{moment.title}</h2>
          {moment.expense && (
            <div className="inline-flex items-center gap-2 bg-primary/90 text-black px-3 py-1 rounded-xl text-sm font-bold shadow-lg">
              <span>💳 {(moment.expense.amount / 1000).toFixed(0)}k</span>
              <span className="w-1 h-1 bg-black/30 rounded-full" />
              <span>{moment.expense.split}</span>
            </div>
          )}
        </div>

        {/* Interaction Bar */}
        <div className="flex gap-3 mt-2">
          <div className="flex-1 bg-white/20 backdrop-blur-md border border-white/10 rounded-full flex items-center px-4 py-3">
            <input 
              type="text" 
              placeholder="Reply to moment..." 
              className="bg-transparent border-none outline-none text-white placeholder-white/60 w-full text-sm font-medium"
            />
          </div>
          <button className="w-12 h-12 rounded-full bg-white/20 backdrop-blur-md border border-white/10 flex items-center justify-center">
            <MessageCircle size={20} className="text-white" />
          </button>
          <button className="w-12 h-12 rounded-full bg-white text-black flex items-center justify-center">
            <Send size={20} className="ml-0.5" />
          </button>
        </div>

      </div>
    </motion.div>
  );
}

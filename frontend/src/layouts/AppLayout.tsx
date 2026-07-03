import { Outlet } from 'react-router-dom';
import BottomNav from '@/components/BottomNav';
import { Camera } from 'lucide-react';
import { motion } from 'framer-motion';

export default function AppLayout() {
  return (
    <div className="relative w-full h-[100dvh] bg-background text-white overflow-hidden flex flex-col max-w-md mx-auto sm:border-x sm:border-white/10">
      
      {/* Top Header - Glass effect */}
      <header className="absolute top-0 left-0 right-0 z-40 p-4 flex justify-between items-center bg-gradient-to-b from-black/80 to-transparent pt-safe-top">
        <h1 className="text-xl font-bold tracking-tight">Nonan</h1>
        <div className="flex gap-3">
          <button className="w-10 h-10 rounded-full bg-white/10 backdrop-blur-md flex items-center justify-center">
            <span className="text-sm">👥</span>
          </button>
          <button className="w-10 h-10 rounded-full bg-white/10 backdrop-blur-md flex items-center justify-center">
            <span className="text-sm">⚙️</span>
          </button>
        </div>
      </header>

      {/* Main Content Area */}
      <main className="flex-1 overflow-y-auto no-scrollbar relative z-10">
        <Outlet />
      </main>

      {/* Locket-style Big Camera Button (FAB) */}
      <div className="absolute bottom-[100px] left-1/2 -translate-x-1/2 z-50">
        <motion.button 
          whileTap={{ scale: 0.9 }}
          className="w-20 h-20 rounded-full bg-primary flex items-center justify-center shadow-[0_0_40px_rgba(254,168,0,0.4)] border-[4px] border-black"
        >
          <Camera size={32} className="text-black fill-black/20" />
        </motion.button>
      </div>

      {/* Bottom Navigation */}
      <BottomNav />
    </div>
  );
}

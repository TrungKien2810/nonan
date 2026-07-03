import { NavLink } from 'react-router-dom';
import { Home, Users, Search, UserCircle } from 'lucide-react';
import { motion } from 'framer-motion';

export default function BottomNav() {
  const navItems = [
    { icon: Home, path: '/', label: 'Feed' },
    { icon: Users, path: '/groups', label: 'Groups' },
    { icon: Search, path: '/search', label: 'Search' },
    { icon: UserCircle, path: '/profile', label: 'Profile' },
  ];

  return (
    <div className="absolute bottom-6 left-6 right-6 z-40">
      <div className="glass-panel rounded-[2rem] px-6 py-4 flex justify-between items-center">
        {navItems.map((item, idx) => (
          <NavLink 
            key={item.path} 
            to={item.path}
            className={({ isActive }) => 
              `relative flex flex-col items-center p-2 rounded-xl transition-colors ${isActive ? 'text-primary' : 'text-white/50 hover:text-white/80'}`
            }
          >
            {({ isActive }) => (
              <>
                <item.icon size={28} strokeWidth={isActive ? 2.5 : 2} className={isActive ? 'fill-primary/20' : ''} />
                {isActive && (
                  <motion.div 
                    layoutId="nav-indicator"
                    className="absolute -bottom-2 w-1.5 h-1.5 rounded-full bg-primary"
                  />
                )}
              </>
            )}
          </NavLink>
        ))}
      </div>
    </div>
  );
}

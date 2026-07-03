import { Routes, Route } from 'react-router-dom';
import AppLayout from '@/layouts/AppLayout';
import MomentFeed from '@/features/feed/components/MomentFeed';

function App() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route path="/" element={<MomentFeed />} />
        {/* Locket-style groups/friends view will be mapped here later */}
        <Route path="/groups" element={<div className="flex h-full items-center justify-center text-white/50">Groups Coming Soon</div>} />
        <Route path="/profile" element={<div className="flex h-full items-center justify-center text-white/50">Profile Coming Soon</div>} />
      </Route>
    </Routes>
  );
}

export default App;

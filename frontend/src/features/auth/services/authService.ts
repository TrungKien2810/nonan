import { api } from '@/lib/api';

export const authService = {
  login: async (credentials: any) => {
    const { data } = await api.post('/auth/login', credentials);
    return data.data; // Trả về { user, accessToken, refreshToken }
  },
  
  register: async (userData: any) => {
    const { data } = await api.post('/auth/register', userData);
    return data.data;
  },

  logout: async () => {
    await api.post('/auth/logout');
  }
};

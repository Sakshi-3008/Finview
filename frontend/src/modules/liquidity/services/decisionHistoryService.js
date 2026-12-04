import api from './api';

export const getDecisionHistory = async () => {
  const response = await api.get('/history');
  return response.data;
};

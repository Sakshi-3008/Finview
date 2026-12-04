import api from './api';

export const runOptimization = async (scenario = {}) => {
  const response = await api.post('/optimize', { scenario });
  return response.data;
};

export const solveHighs = async (highsModel) => {
  const response = await api.post('/optimize/highs', highsModel);
  return response.data;
};


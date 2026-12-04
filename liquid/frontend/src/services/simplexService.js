import api from './api';

export const solveSimplex = async (lpModel = null) => {
  const response = await api.post('/optimization/simplex/solve', lpModel || {});
  return response.data;
};

export const getDefaultLpModel = async () => {
  const response = await api.get('/optimization/simplex/default-model');
  return response.data;
};

export const getDemoModels = async () => {
  const response = await api.get('/simplex/models');
  return response.data;
};

export const getDemoModelById = async (id) => {
  const response = await api.get(`/simplex/models/${id}`);
  return response.data;
};

export const createDemoModel = async (modelData) => {
  const response = await api.post('/simplex/models', modelData);
  return response.data;
};

export const updateDemoModel = async (id, modelData) => {
  const response = await api.put(`/simplex/models/${id}`, modelData);
  return response.data;
};

export const deleteDemoModel = async (id) => {
  const response = await api.delete(`/simplex/models/${id}`);
  return response.data;
};

export const solveDemoModel = async (id) => {
  const response = await api.post(`/simplex/models/${id}/solve`);
  return response.data;
};

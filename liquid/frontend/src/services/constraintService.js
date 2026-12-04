import api from './api';

export const getConstraints = async () => {
  const response = await api.get('/constraints');
  return response.data;
};

export const createConstraint = async (constraintData) => {
  const response = await api.post('/constraints', constraintData);
  return response.data;
};

export const updateConstraint = async (code, constraintData) => {
  const response = await api.put(`/constraints/${code}`, constraintData);
  return response.data;
};

export const deleteConstraint = async (code) => {
  const response = await api.delete(`/constraints/${code}`);
  return response.data;
};

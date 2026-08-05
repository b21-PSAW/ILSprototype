export const getToken = () => localStorage.getItem('token');
export const getUser  = () => JSON.parse(localStorage.getItem('user') || 'null');
export const isAuthed = () => !!getToken();
export const logout   = () => { localStorage.clear(); window.location.href = '/login'; };

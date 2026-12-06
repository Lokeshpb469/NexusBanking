import api from './api';

import type { HealthResponse } from '../types/health';

export const getHealthStatus =
    async (): Promise<HealthResponse> => {

        const response =
            await api.get<HealthResponse>('/health');

        return response.data;

    };
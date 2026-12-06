import { useEffect, useState } from 'react';
import { getHealthStatus } from '../services/healthService';
import type { HealthResponse } from '../types/health';

function HealthPage() {

    const [health, setHealth] =
        useState<HealthResponse | null>(null);

    const [loading, setLoading] =
        useState(true);

    const [error, setError] =
        useState<string | null>(null);

    useEffect(() => {

        const fetchHealth = async () => {

            try {

                const data = await getHealthStatus();

                console.log('Backend response:', data);

                setHealth(data);

            } catch (err) {

                console.error('API Error:', err);

                setError('Unable to connect to backend');

            } finally {

                setLoading(false);

            }
        };

        fetchHealth();

    }, []);

    return (
        <div style={{
            minHeight: '100vh',
            backgroundColor: '#020617',
            color: 'white',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center'
        }}>

            <div style={{
                backgroundColor: '#0f172a',
                padding: '32px',
                borderRadius: '16px',
                width: '350px'
            }}>

                <h1 style={{ color: 'white' }}>NexusBank</h1>

                {loading && (
                    <p>Connecting to backend...</p>
                )}

                {error && (
                    <p style={{ color: 'red' }}>
                        {error}
                    </p>
                )}

                {health && (
                    <div>
                        <p>Application: {health.application}</p>

                        <p style={{ color: 'lightgreen' }}>
                            Status: {health.status}
                        </p>

                        <p>Version: {health.version}</p>
                    </div>
                )}

            </div>

        </div>
    );
}

export default HealthPage;


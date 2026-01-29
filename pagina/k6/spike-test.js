import http from 'k6/http';
import { sleep, check } from 'k6';
import { Rate } from 'k6/metrics';

// ==========================================
// PRUEBA DE SPIKE - Picos repentinos de tráfico
// ==========================================

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const errorRate = new Rate('errors');

// Configuración de prueba de spike
export const options = {
    scenarios: {
        spike: {
            executor: 'ramping-vus',
            startVUs: 1,
            stages: [
                { duration: '10s', target: 1 },    // Carga normal baja
                { duration: '5s', target: 100 },   // ¡SPIKE! Subir rápido a 100
                { duration: '1m', target: 100 },   // Mantener el pico
                { duration: '5s', target: 1 },     // Bajar rápido
                { duration: '30s', target: 1 },    // Recuperación
                { duration: '5s', target: 100 },   // ¡SPIKE de nuevo!
                { duration: '1m', target: 100 },   // Mantener
                { duration: '10s', target: 0 },    // Finalizar
            ],
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<3000'],  // Tolerancia más alta durante spikes
        http_req_failed: ['rate<0.1'],      // Hasta 10% de errores aceptable
    },
};

const headers = { 'Content-Type': 'application/json' };

export default function () {
    // Endpoints críticos más probables durante picos
    const criticalEndpoints = [
        '/api/juegos',
        '/api/reviews',
    ];

    const endpoint = criticalEndpoints[Math.floor(Math.random() * criticalEndpoints.length)];

    const res = http.get(`${BASE_URL}${endpoint}`, { headers });

    check(res, {
        'responde durante spike': (r) => r.status === 200,
        'no timeout': (r) => r.timings.duration < 5000,
    }) || errorRate.add(1);

    sleep(0.3);
}

export function handleSummary(data) {
    console.log('\n⚡ RESUMEN PRUEBA DE SPIKE');
    console.log('===========================');
    console.log(`📈 VUs máximos durante spike: ${data.metrics.vus_max?.values?.value || 0}`);
    console.log(`📊 Requests totales: ${data.metrics.http_reqs?.values?.count || 0}`);
    console.log(`⏱️  P95 durante spikes: ${(data.metrics.http_req_duration?.values['p(95)'] || 0).toFixed(2)}ms`);
    console.log(`❌ Errores: ${((data.metrics.http_req_failed?.values?.rate || 0) * 100).toFixed(2)}%`);
    console.log('===========================\n');

    return {
        'k6/spike-summary.json': JSON.stringify(data, null, 2),
    };
}

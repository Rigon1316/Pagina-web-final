import http from 'k6/http';
import { sleep, check } from 'k6';
import { Rate } from 'k6/metrics';

// ==========================================
// PRUEBA DE ESTRÉS - Encuentra límites del sistema
// ==========================================

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const errorRate = new Rate('errors');

// Configuración de prueba de estrés
export const options = {
    scenarios: {
        stress: {
            executor: 'ramping-vus',
            startVUs: 0,
            stages: [
                { duration: '2m', target: 50 },   // Subir a 50 usuarios en 2 min
                { duration: '3m', target: 50 },   // Mantener 50 usuarios
                { duration: '2m', target: 100 },  // Subir a 100 usuarios
                { duration: '3m', target: 100 },  // Mantener 100 usuarios
                { duration: '2m', target: 150 },  // Subir a 150 usuarios
                { duration: '3m', target: 150 },  // Mantener 150 usuarios
                { duration: '2m', target: 0 },    // Bajar a 0
            ],
            gracefulRampDown: '30s',
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<2000'],  // 95% < 2 segundos
        http_req_failed: ['rate<0.05'],     // Menos del 5% de errores
    },
};

const headers = { 'Content-Type': 'application/json' };

export default function () {
    // Simular carga mixta de endpoints
    const endpoints = [
        '/api/juegos',
        '/api/usuarios',
        '/api/reviews',
        '/api/logos',
        '/api/redes-sociales',
        '/api/marcas',
    ];

    // Seleccionar endpoint aleatorio
    const endpoint = endpoints[Math.floor(Math.random() * endpoints.length)];

    const res = http.get(`${BASE_URL}${endpoint}`, { headers });

    check(res, {
        'status es 200': (r) => r.status === 200,
        'tiempo respuesta < 2s': (r) => r.timings.duration < 2000,
    }) || errorRate.add(1);

    sleep(Math.random() * 2 + 0.5); // Sleep entre 0.5 y 2.5 segundos
}

export function handleSummary(data) {
    console.log('\n🔥 RESUMEN PRUEBA DE ESTRÉS');
    console.log('============================');
    console.log(`📈 VUs máximos: ${data.metrics.vus_max?.values?.value || 0}`);
    console.log(`📊 Requests totales: ${data.metrics.http_reqs?.values?.count || 0}`);
    console.log(`⏱️  P95: ${(data.metrics.http_req_duration?.values['p(95)'] || 0).toFixed(2)}ms`);
    console.log(`⏱️  P99: ${(data.metrics.http_req_duration?.values['p(99)'] || 0).toFixed(2)}ms`);
    console.log(`❌ Tasa de errores: ${((data.metrics.http_req_failed?.values?.rate || 0) * 100).toFixed(2)}%`);
    console.log('============================\n');

    return {
        'k6/stress-summary.json': JSON.stringify(data, null, 2),
    };
}

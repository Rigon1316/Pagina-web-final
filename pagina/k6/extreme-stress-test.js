
import http from 'k6/http';
import { sleep, check } from 'k6';
import { Rate } from 'k6/metrics';

// ==========================================
// EXTREME STRESS TEST - PRUEBA DE SATURACIÓN 
// ==========================================
// ADVERTENCIA: Esta prueba está diseñada para bloquear el servidor o causar timeouts masivos.
// ==========================================

const BASE_URL = __ENV.BASE_URL || 'http://localhost:9090'; // Default port corrected to 9090
const errorRate = new Rate('errors');

export const options = {
    scenarios: {
        // Escenario de avalancha: Subida muy agresiva
        avalancha: {
            executor: 'ramping-vus',
            startVUs: 0,
            stages: [
                { duration: '30s', target: 200 },   // Subida rápida a 200
                { duration: '1m', target: 500 },    // Subida a 500
                { duration: '1m', target: 1000 },   // Subida a 1000 usuarios simultáneos (Muy pesado para local)
                { duration: '2m', target: 1000 },   // Sostener el castigo
                { duration: '30s', target: 0 },     // Bajada rápida
            ],
            gracefulRampDown: '30s',
        },
    },
    thresholds: {
        http_req_failed: ['rate<0.1'], // Permitimos hasta 10% de fallo (es esperado en tests extremos)
    },
    // Desactivamos verificación de certificados SSL para evitar errores de red locales
    insecureSkipTLSVerify: true,
};

const headers = {
    'Content-Type': 'application/json',
    'User-Agent': 'k6-Extreme-Tester/1.0'
};

export default function () {
    // Lista de endpoints pesados y ligeros mezclados
    const endpoints = [
        { url: '/api/juegos', weight: 0.4 },      // 40% tráfico (Suele ser pesado por DB)
        { url: '/api/reviews', weight: 0.2 },     // 20% tráfico
        { url: '/api/usuarios', weight: 0.1 },    // 10% tráfico
        { url: '/api/encabezado/activo', weight: 0.3 } // 30% tráfico (Ligero)
    ];

    // Selección probabilística de endpoint
    const rand = Math.random();
    let accum = 0;
    let target = endpoints[0];

    for (const ep of endpoints) {
        accum += ep.weight;
        if (rand <= accum) {
            target = ep;
            break;
        }
    }

    const res = http.get(`${BASE_URL}${target.url}`, { headers });

    // Chequeos básicos
    const success = check(res, {
        'status es 200': (r) => r.status === 200,
    });

    if (!success) {
        errorRate.add(1);
    }

    // Sleep muy corto para maximizar RPS (Requests Per Second)
    sleep(Math.random() * 0.5);
}

export function handleSummary(data) {
    console.log('\n REPORTE DE DAÑOS (EXTREME TEST) ');
    console.log('========================================');
    console.log(` VUs Máximos: ${data.metrics.vus_max?.values?.value || 0}`);
    console.log(` Requests Totales: ${data.metrics.http_reqs?.values?.count || 0}`);
    console.log(` Errores Totales: ${data.metrics.http_req_failed?.values?.passes || 0}`);
    console.log(` Tiempo Medio: ${(data.metrics.http_req_duration?.values?.avg || 0).toFixed(2)}ms`);
    console.log(` P99 Latencia: ${(data.metrics.http_req_duration?.values['p(99)'] || 0).toFixed(2)}ms`);
    console.log('========================================\n');

    // Devolvemos vacío para evitar escribir ficheros que puedan fallar por permisos
    return {};
}

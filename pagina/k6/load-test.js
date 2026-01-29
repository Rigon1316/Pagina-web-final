import http from 'k6/http';
import { sleep, check, group } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// ==========================================
// CONFIGURACIÓN DE PRUEBA DE CARGA
// ==========================================

// URL base del servidor (cambiar según ambiente)
const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

// Métricas personalizadas
const errorRate = new Rate('errors');
const juegosLatency = new Trend('juegos_latency');
const usuariosLatency = new Trend('usuarios_latency');
const reviewsLatency = new Trend('reviews_latency');

// Opciones de la prueba
export const options = {
    // Escenarios de prueba
    scenarios: {
        // Prueba de carga gradual
        carga_gradual: {
            executor: 'ramping-vus',
            startVUs: 0,
            stages: [
                { duration: '30s', target: 10 },  // Subir a 10 usuarios en 30s
                { duration: '1m', target: 10 },   // Mantener 10 usuarios por 1 minuto
                { duration: '30s', target: 20 },  // Subir a 20 usuarios
                { duration: '1m', target: 20 },   // Mantener 20 usuarios por 1 minuto
                { duration: '30s', target: 0 },   // Bajar a 0 usuarios
            ],
            gracefulRampDown: '10s',
        },
    },
    // Umbrales de rendimiento
    thresholds: {
        http_req_duration: ['p(95)<500'],     // 95% de requests < 500ms
        http_req_failed: ['rate<0.01'],        // Menos del 1% de errores
        errors: ['rate<0.1'],                  // Menos del 10% de errores custom
    },
};

// ==========================================
// FUNCIONES AUXILIARES
// ==========================================

const headers = {
    'Content-Type': 'application/json',
};

function logResponse(name, response) {
    if (response.status >= 400) {
        console.log(`❌ ${name}: Status ${response.status}`);
    }
}

// ==========================================
// PRUEBAS DE ENDPOINTS
// ==========================================

export default function () {
    // --- GRUPO: Juegos ---
    group('API de Juegos', function () {
        // GET todos los juegos
        let res = http.get(`${BASE_URL}/api/juegos`, { headers });
        juegosLatency.add(res.timings.duration);

        check(res, {
            'GET /api/juegos - status 200': (r) => r.status === 200,
            'GET /api/juegos - es array': (r) => {
                try {
                    const body = JSON.parse(r.body);
                    return Array.isArray(body);
                } catch {
                    return false;
                }
            },
        }) || errorRate.add(1);

        logResponse('GET /api/juegos', res);

        // GET juego específico (ID 1)
        res = http.get(`${BASE_URL}/api/juegos/1`, { headers });
        check(res, {
            'GET /api/juegos/1 - status 200 o 404': (r) => r.status === 200 || r.status === 404,
        }) || errorRate.add(1);

        sleep(0.5);
    });

    // --- GRUPO: Usuarios ---
    group('API de Usuarios', function () {
        // GET todos los usuarios
        let res = http.get(`${BASE_URL}/api/usuarios`, { headers });
        usuariosLatency.add(res.timings.duration);

        check(res, {
            'GET /api/usuarios - status 200': (r) => r.status === 200,
            'GET /api/usuarios - es array': (r) => {
                try {
                    const body = JSON.parse(r.body);
                    return Array.isArray(body);
                } catch {
                    return false;
                }
            },
        }) || errorRate.add(1);

        logResponse('GET /api/usuarios', res);

        // GET usuario específico (ID 1)
        res = http.get(`${BASE_URL}/api/usuarios/1`, { headers });
        check(res, {
            'GET /api/usuarios/1 - status 200 o 404': (r) => r.status === 200 || r.status === 404,
        }) || errorRate.add(1);

        sleep(0.5);
    });

    // --- GRUPO: Reviews ---
    group('API de Reviews', function () {
        // GET todas las reviews
        let res = http.get(`${BASE_URL}/api/reviews`, { headers });
        reviewsLatency.add(res.timings.duration);

        check(res, {
            'GET /api/reviews - status 200': (r) => r.status === 200,
            'GET /api/reviews - es array': (r) => {
                try {
                    const body = JSON.parse(r.body);
                    return Array.isArray(body);
                } catch {
                    return false;
                }
            },
        }) || errorRate.add(1);

        logResponse('GET /api/reviews', res);

        // GET review específica (ID 1)
        res = http.get(`${BASE_URL}/api/reviews/1`, { headers });
        check(res, {
            'GET /api/reviews/1 - status 200 o 404': (r) => r.status === 200 || r.status === 404,
        }) || errorRate.add(1);

        sleep(0.5);
    });

    // --- GRUPO: Contenido Estático ---
    group('APIs de Contenido', function () {
        // Logos
        let res = http.get(`${BASE_URL}/api/logos`, { headers });
        check(res, {
            'GET /api/logos - status 200': (r) => r.status === 200,
        }) || errorRate.add(1);

        // Redes Sociales
        res = http.get(`${BASE_URL}/api/redes-sociales`, { headers });
        check(res, {
            'GET /api/redes-sociales - status 200': (r) => r.status === 200,
        }) || errorRate.add(1);

        // Marcas
        res = http.get(`${BASE_URL}/api/marcas`, { headers });
        check(res, {
            'GET /api/marcas - status 200': (r) => r.status === 200,
        }) || errorRate.add(1);

        // Pie de Página
        res = http.get(`${BASE_URL}/api/pie-pagina`, { headers });
        check(res, {
            'GET /api/pie-pagina - status 200': (r) => r.status === 200,
        }) || errorRate.add(1);

        // Info Footer
        res = http.get(`${BASE_URL}/api/informacion-footer`, { headers });
        check(res, {
            'GET /api/informacion-footer - status 200': (r) => r.status === 200,
        }) || errorRate.add(1);

        sleep(0.5);
    });

    // Pausa entre iteraciones completas
    sleep(1);
}

// ==========================================
// RESUMEN PERSONALIZADO
// ==========================================

export function handleSummary(data) {
    console.log('\n📊 RESUMEN DE PRUEBAS DE CARGA');
    console.log('================================');
    console.log(`✅ Checks pasados: ${data.metrics.checks?.values?.passes || 0}`);
    console.log(`❌ Checks fallidos: ${data.metrics.checks?.values?.fails || 0}`);
    console.log(`📈 Requests totales: ${data.metrics.http_reqs?.values?.count || 0}`);
    console.log(`⏱️  Duración promedio: ${(data.metrics.http_req_duration?.values?.avg || 0).toFixed(2)}ms`);
    console.log(`⏱️  P95 duración: ${(data.metrics.http_req_duration?.values['p(95)'] || 0).toFixed(2)}ms`);
    console.log('================================\n');

    return {
        'stdout': textSummary(data, { indent: ' ', enableColors: true }),
        'k6/summary.json': JSON.stringify(data, null, 2),
    };
}

import { textSummary } from 'https://jslib.k6.io/k6-summary/0.0.1/index.js';

import http from 'k6/http';
import { sleep, check } from 'k6';

// ==========================================
// SMOKE TEST - Verificación rápida de funcionalidad
// ==========================================

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

// Configuración mínima para verificar que todo funciona
export const options = {
    vus: 1,              // Solo 1 usuario virtual
    duration: '30s',     // Por 30 segundos
    thresholds: {
        http_req_duration: ['p(95)<500'],  // Debe ser rápido
        http_req_failed: ['rate==0'],       // 0% errores
    },
};

const headers = { 'Content-Type': 'application/json' };

export default function () {
    // Verificar cada endpoint una vez
    const endpoints = [
        { url: '/api/juegos', name: 'Juegos' },
        { url: '/api/usuarios', name: 'Usuarios' },
        { url: '/api/reviews', name: 'Reviews' },
        { url: '/api/logos', name: 'Logos' },
        { url: '/api/redes-sociales', name: 'Redes Sociales' },
        { url: '/api/marcas', name: 'Marcas' },
        { url: '/api/pie-pagina', name: 'Pie de Página' },
        { url: '/api/informacion-footer', name: 'Info Footer' },
    ];

    for (const ep of endpoints) {
        const res = http.get(`${BASE_URL}${ep.url}`, { headers });

        const passed = check(res, {
            [`${ep.name} - status 200`]: (r) => r.status === 200,
            [`${ep.name} - responde rápido`]: (r) => r.timings.duration < 500,
        });

        if (!passed) {
            console.log(`❌ Fallo en ${ep.name}: Status ${res.status}, Tiempo: ${res.timings.duration}ms`);
        }

        sleep(0.5);
    }

    sleep(2);
}

export function handleSummary(data) {
    const passed = data.metrics.checks?.values?.passes || 0;
    const failed = data.metrics.checks?.values?.fails || 0;
    const total = passed + failed;

    console.log('\n🔍 SMOKE TEST COMPLETADO');
    console.log('=========================');
    console.log(`✅ Checks pasados: ${passed}/${total}`);
    console.log(`❌ Checks fallidos: ${failed}/${total}`);

    if (failed === 0) {
        console.log('\n✅ Todos los endpoints funcionan correctamente!');
    } else {
        console.log('\n⚠️  Algunos endpoints tienen problemas');
    }
    console.log('=========================\n');

    return {};
}

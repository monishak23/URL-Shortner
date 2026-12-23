import http from 'k6/http';
import { check } from 'k6';

export const options = {
    vus: 20,
    duration: '30s',
    thresholds: { http_req_failed: ['rate<0.01'] },
};

const BASE = 'http://localhost:8080';

export function setup() {
    const codes = [];
    for (let i = 0; i < 50; i++) {
        const res = http.post(
            `${BASE}/api/links`,
            JSON.stringify({ destination: `https://example.com/load/${Date.now()}-${i}` }),
            { headers: { 'Content-Type': 'application/json' } }
        );
        if (res.status === 201) codes.push(res.json('shortCode'));
    }
    return { codes };
}

export default function (data) {
    const code = data.codes[Math.floor(Math.random() * data.codes.length)];
    const res = http.get(`${BASE}/${code}`, { redirects: 0 });
    check(res, { 'is 302': (r) => r.status === 302 });
}
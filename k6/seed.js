import http from 'k6/http';
import { check } from 'k6';

export const options = { vus: 1, iterations: 50 };

export default function () {
    const res = http.post(
        'http://localhost:8080/api/links',
        JSON.stringify({ destination: `https://example.com/page/${__ITER}` }),
        { headers: { 'Content-Type': 'application/json' } }
    );
    check(res, { 'created (201)': (r) => r.status === 201 });
    console.log(res.json('shortCode'));
}
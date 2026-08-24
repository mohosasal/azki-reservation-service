import http from 'k6/http';
import { check, sleep } from 'k6';

const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
const referenceTime = __ENV.REFERENCE_TIME || '2024-12-29T09:00:00';
const userCount = Number(__ENV.USER_COUNT || 5);

http.setResponseCallback(http.expectedStatuses({ min: 200, max: 399 }, 404));

export const options = {
    vus: Number(__ENV.VUS || 20),
    duration: __ENV.DURATION || '30s',
    thresholds: {
        http_req_duration: ['p(95)<100'],
        checks: ['rate>0.99'],
    },
};

export default function () {
    const userId = ((__VU - 1) % userCount) + 1;

    const response = http.post(
        `${baseUrl}/api/reservations`,
        JSON.stringify({
            userId,
            referenceTime,
        }),
        {
            headers: { 'Content-Type': 'application/json' },
        }
    );

    check(response, {
        'reservation accepted or inventory exhausted': (res) =>
            res.status === 201 || res.status === 404,
    });

    sleep(0.1);
}

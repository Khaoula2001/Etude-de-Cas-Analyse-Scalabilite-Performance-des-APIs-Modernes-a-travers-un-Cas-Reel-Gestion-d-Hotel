import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '30s', target: 100 },
        { duration: '30s', target: 0 },
    ],
};

const BASE_URL = 'http://localhost:8080/api/rest/reservations';

export default function () {
    // Create
    const payload = JSON.stringify({
        client: { id: 1 },
        chambre: { id: 1 },
        dateDebut: '2023-01-01',
        dateFin: '2023-01-05',
        preferences: 'Near elevator'
    });

    const params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const createRes = http.post(BASE_URL, payload, params);
    check(createRes, {
        'created status is 200': (r) => r.status === 200,
    });

    // Read
    const readRes = http.get(BASE_URL);
    check(readRes, {
        'read status is 200': (r) => r.status === 200,
    });

    sleep(1);
}

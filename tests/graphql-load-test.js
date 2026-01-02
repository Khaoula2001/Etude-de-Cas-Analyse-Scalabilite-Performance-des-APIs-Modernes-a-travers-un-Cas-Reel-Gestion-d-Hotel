import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '30s', target: 100 },
        { duration: '30s', target: 0 },
    ],
};

const BASE_URL = 'http://localhost:8080/graphql';

export default function () {
    const query = `
    query {
      getAllReservations {
        id
        preferences
      }
    }
  `;

    const headers = {
        'Content-Type': 'application/json',
    };

    const res = http.post(BASE_URL, JSON.stringify({ query: query }), { headers: headers });

    check(res, {
        'status is 200': (r) => r.status === 200,
    });

    sleep(1);
}
